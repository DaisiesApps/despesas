package ch.daisiesapps.despesas.ui.expense.create

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ch.daisiesapps.despesas.R
import ch.daisiesapps.despesas.data.repository.CategoryRepository
import ch.daisiesapps.despesas.data.repository.ExpenseRepository
import ch.daisiesapps.despesas.data.repository.SettingsRepository
import ch.daisiesapps.despesas.ui.common.FieldState
import ch.daisiesapps.despesas.model.Category
import ch.daisiesapps.despesas.model.Expense
import ch.daisiesapps.despesas.model.pickFrequent
import ch.daisiesapps.despesas.ui.common.UiText
import ch.daisiesapps.despesas.ui.validation.Invalid
import ch.daisiesapps.despesas.ui.validation.Valid
import ch.daisiesapps.despesas.ui.validation.formatAmountInput
import ch.daisiesapps.despesas.ui.validation.isValidAmountInput
import ch.daisiesapps.despesas.ui.validation.validateAmount
import ch.daisiesapps.despesas.ui.validation.validateCategory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class CreateExpenseUiState(
    val amount: FieldState<String> = FieldState(""),
    val category: FieldState<String?> = FieldState(null),
    val description: FieldState<String> = FieldState(""),

    val categories: List<Category> = emptyList(),
    val frequentCategories: List<Category> = emptyList(),
    val currency: String = SettingsRepository.DEFAULT_CURRENCY,

    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val saveError: UiText? = null
) {
    val selectedCategory: Category? get() = categories.firstOrNull { it.id == category.value }
}

sealed interface CreateExpenseEvent {
    data class AmountChanged(val value: String) : CreateExpenseEvent
    data class CategorySelected(val id: String) : CreateExpenseEvent
    data class DescriptionChanged(val value: String) : CreateExpenseEvent

    data object Submit : CreateExpenseEvent
}

sealed interface CreateExpenseEffect {
    data object Saved : CreateExpenseEffect
    data object NotFound : CreateExpenseEffect
}

class CreateExpenseViewModel(
    expenseId: String?,
    initialCategoryId: String?,
    private val expenseRepository: ExpenseRepository,
    private val categoryRepository: CategoryRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {
    private val _state = MutableStateFlow(
        CreateExpenseUiState(
            isLoading = expenseId != null,
            category = FieldState(initialCategoryId)
        )
    )
    val state = _state.asStateFlow()

    private var original: Expense? = null

    // One-shot events: "saved", "not found"
    private val _effects = Channel<CreateExpenseEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    init {
        expenseId?.let(::load)

        viewModelScope.launch {
            combine(
                categoryRepository.observeCategories(),
                expenseRepository.observeFrequentCategoryIds(FREQUENT_COUNT)
            ) { all, frequentIds ->
                all to pickFrequent(all, frequentIds, FREQUENT_COUNT)
            }.collect { (all, frequent) ->
                _state.update { s ->
                    s.copy(
                        categories = all,
                        frequentCategories = frequent,
                        category = s.category.copy(
                            value = s.category.value?.takeIf { id ->
                                all.isEmpty() || all.any { it.id == id }
                            },
                        )
                    )
                }
            }
        }

        viewModelScope.launch {
            settingsRepository.observeCurrency().collect { currency ->
                _state.update { state ->
                    state.copy(currency = currency)
                }
            }
        }
    }

    private fun load(id: String) {
        viewModelScope.launch {
            val expense = expenseRepository.getById(id)
            if (expense == null) {
                _effects.send(CreateExpenseEffect.NotFound)
                return@launch
            }

            original = expense

            _state.update {
                it.copy(
                    amount = FieldState(formatAmountInput(expense.amountCents)),
                    description = FieldState(expense.description),
                    category = FieldState(expense.categoryId),
                    isLoading = false
                )
            }
        }
    }

    fun onEvent(event: CreateExpenseEvent) {
        when (event) {
            is CreateExpenseEvent.DescriptionChanged -> _state.update {
                it.copy(description = FieldState(event.value))
            }

            is CreateExpenseEvent.CategorySelected -> _state.update {
                it.copy(category = FieldState(event.id))
            }

            is CreateExpenseEvent.AmountChanged -> _state.update {
                val value = event.value
                if (isValidAmountInput(value)) {
                    it.copy(
                        amount = FieldState(value)
                    )
                } else it
            }

            CreateExpenseEvent.Submit -> submit()
        }
    }

    private fun submit() {
        val s = _state.value
        if (s.isSaving) return

        val amount = validateAmount(s.amount.value)
        val category = validateCategory(s.category.value)
        val results = listOf(amount, category)

        if (results.any { it is Invalid }) {
            _state.update {
                it.copy(
                    amount = it.amount.copy(error = (amount as? Invalid)?.message),
                    category = it.category.copy(error = (category as? Invalid)?.message)
                )
            }
            return
        }

        _state.update { it.copy(isSaving = true, saveError = null) }

        viewModelScope.launch {
            try {
                expenseRepository.save(
                    Expense(
                        id = original?.id ?: UUID.randomUUID().toString(),
                        categoryId = (category as Valid).value,
                        description = s.description.value.trim(),
                        amountCents = (amount as Valid).value,
                        timestamp = original?.timestamp ?: System.currentTimeMillis(),
                        isRead = original?.isRead ?: false
                    )
                )
                _effects.send(CreateExpenseEffect.Saved)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(saveError = UiText.Res(R.string.error_save_failed)) }
            } finally {
                _state.update { it.copy(isSaving = false) }
            }
        }
    }

    private companion object {
        const val FREQUENT_COUNT = 4
    }
}
