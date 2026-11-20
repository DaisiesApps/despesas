package ch.daisiesapps.despesas.data.uiStates

import ch.daisiesapps.despesas.data.models.Expense

data class ExpenseListUiState(
    val expenses: List<Expense> = emptyList(),
    val isLoading: Boolean = true
)