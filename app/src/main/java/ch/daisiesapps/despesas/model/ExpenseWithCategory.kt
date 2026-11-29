package ch.daisiesapps.despesas.model

data class ExpenseWithCategory(
    val expense: Expense,
    val category: Category?
)