package ch.daisiesapps.despesas.data.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ch.daisiesapps.despesas.data.models.Expense
import ch.daisiesapps.despesas.data.repositories.ExpenseRepository
import ch.daisiesapps.despesas.data.uiStates.ExpenseListUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface ExpenseListEvent {
    data class DeleteRequested(val expense: Expense) : ExpenseListEvent
    data class MarkToggled(val expense: Expense) : ExpenseListEvent
    data object DeleteConfirmed : ExpenseListEvent
    data object DeleteCancelled : ExpenseListEvent
    data object ErrorDismissed : ExpenseListEvent
}

class ExpenseListViewModel(
    private val repository: ExpenseRepository
) : ViewModel() {
    private data class Local(
        val toDelete: Expense? = null,
        val error: String? = null
    )

    private val local = MutableStateFlow(Local())

    val state: StateFlow<ExpenseListUiState> = combine(
        repository.observeExpenses(),
        local,
    ) { expenses, _ ->
        ExpenseListUiState(
            expenses = expenses,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ExpenseListUiState(),
    )

    fun onEvent(event: ExpenseListEvent) {
        when (event) {
            is ExpenseListEvent.DeleteRequested ->
                local.update { it.copy(toDelete = event.expense) }

            is ExpenseListEvent.MarkToggled -> mark(event.expense)

            ExpenseListEvent.DeleteCancelled ->
                local.update { it.copy(toDelete = null) }

            ExpenseListEvent.DeleteConfirmed -> confirmDelete()

            ExpenseListEvent.ErrorDismissed ->
                local.update { it.copy(error = null) }

        }
    }

    private fun confirmDelete() {
        val target = local.value.toDelete ?: return
        local.update { it.copy(toDelete = null) }

        viewModelScope.launch {
            try {
                repository.deleteExpense(target)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                local.update { it.copy(error = e.message ?: "Suppression impossible") }
            }
        }
    }

    private fun mark(expense: Expense) {
        viewModelScope.launch {
            try {
                repository.setRead(expense, !expense.isRead)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                local.update { it.copy(error = e.message ?: "Action impossible") }
            }
        }
    }
}