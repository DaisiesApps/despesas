package ch.daisiesapps.despesas.data.uiStates

import ch.daisiesapps.despesas.data.models.Expense

data class ExpenseListUiState(
    val expenses: List<Expense> = emptyList(),
    val toDelete: Expense? = null,
    val error: String? = null,
    val isLoading: Boolean = true
)