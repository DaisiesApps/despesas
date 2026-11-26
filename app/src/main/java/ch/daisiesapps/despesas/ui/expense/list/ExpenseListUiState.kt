package ch.daisiesapps.despesas.ui.expense.list

import ch.daisiesapps.despesas.model.Expense

data class ExpenseListUiState(
    val expenses: List<Expense> = emptyList(),
    val toDelete: Expense? = null,
    val error: String? = null,
    val isLoading: Boolean = true
)