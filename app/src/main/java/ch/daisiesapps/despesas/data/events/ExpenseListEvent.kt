package ch.daisiesapps.despesas.data.events

import ch.daisiesapps.despesas.data.models.Expense

sealed interface ExpenseListEvent {
    data class DeleteRequested(val expense: Expense) : ExpenseListEvent
    data class ToggleRead(val expense: Expense) : ExpenseListEvent
    data object DeleteConfirmed : ExpenseListEvent
    data object DeleteCancelled : ExpenseListEvent
    data object ErrorDismissed : ExpenseListEvent
}