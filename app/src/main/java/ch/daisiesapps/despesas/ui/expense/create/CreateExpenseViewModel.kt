package ch.daisiesapps.despesas.ui.expense.create

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ch.daisiesapps.despesas.model.Expense
import ch.daisiesapps.despesas.data.repository.CategoryRepository
import ch.daisiesapps.despesas.data.repository.ExpenseRepository
import ch.daisiesapps.despesas.data.states.FieldState
import ch.daisiesapps.despesas.ui.validation.Invalid
import ch.daisiesapps.despesas.ui.validation.Valid
import ch.daisiesapps.despesas.ui.validation.isValidAmountInput
import ch.daisiesapps.despesas.ui.validation.validateAmount
import ch.daisiesapps.despesas.ui.validation.validateCategory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

class CreateExpenseViewModel(
    private val expenseRepository: ExpenseRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {
    private val _state = MutableStateFlow(CreateExpenseUiState())
    val state: StateFlow<CreateExpenseUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            categoryRepository.observeCategories().collect { list ->
                _state.update { state ->
                    state.copy(
                        categories = list,
                        category = state.category.copy(
                            value = state.category.value?.takeIf { id ->
                                list.any { it.id == id }
                            }
                        )
                    )
                }
            }
        }
    }

    // One-shot events : "it's saved"
    private val _effects = Channel<CreateExpenseEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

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

        viewModelScope.launch {
            _state.update { it.copy(isSaving = true, saveError = null) }

            try {
                expenseRepository.insert(
                    Expense(
                        id = UUID.randomUUID().toString(),
                        categoryId = (category as Valid).value,
                        description = s.description.value.trim(),
                        amount = (amount as Valid).value,
                        timestamp = System.currentTimeMillis(),
                        isRead = false
                    )
                )
                _effects.send(CreateExpenseEffect.Saved)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(saveError = e.message) }
            } finally {
                _state.update { it.copy(isSaving = false) }
            }
        }
    }
}