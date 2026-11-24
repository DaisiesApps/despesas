package ch.daisiesapps.despesas.data.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ch.daisiesapps.despesas.data.events.CreateExpenseEffect
import ch.daisiesapps.despesas.data.events.CreateExpenseEvent
import ch.daisiesapps.despesas.data.models.Expense
import ch.daisiesapps.despesas.data.repositories.CategoryRepository
import ch.daisiesapps.despesas.data.repositories.ExpenseRepository
import ch.daisiesapps.despesas.data.states.FieldState
import ch.daisiesapps.despesas.data.uiStates.CreateExpenseUiState
import ch.daisiesapps.despesas.data.validators.Invalid
import ch.daisiesapps.despesas.data.validators.Valid
import ch.daisiesapps.despesas.data.validators.validateAmount
import ch.daisiesapps.despesas.data.validators.validateCategory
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
                        // garde la sélection si elle existe encore, sinon prend la première
                        category = state.category.copy(
                            value = state.category.value?.takeIf { id -> list.any { it.id == id } }
                        )
                    )
                }
            }
        }
    }

    val decimalRegex = "^\\d*[.,]?\\d{0,2}$" // TODO - Move
    val regex = Regex(decimalRegex)

    // Événement one-shot : "c'est sauvegardé"
    private val _effects = Channel<CreateExpenseEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    fun onAmountChange(v: String) = _state.update {
        if (v.isEmpty() || v.matches(regex)) {
            it.copy(
                amount = FieldState(v)
            )
        } else it
    }

    fun onCategorySelected(id: String) =
        _state.update { it.copy(category = FieldState(id)) }

    fun onDescriptionChange(v: String) = _state.update { it.copy(description = FieldState(v)) }

    fun onEvent(event: CreateExpenseEvent) {
        when (event) {
            is CreateExpenseEvent.DescriptionChanged -> onDescriptionChange(event.value)
            is CreateExpenseEvent.CategorySelected -> onCategorySelected(event.id)
            is CreateExpenseEvent.AmountChanged -> onAmountChange(event.value)

            CreateExpenseEvent.Submit -> submit()
        }
    }

    private fun submit() {
        val s = _state.value

        // Validation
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
