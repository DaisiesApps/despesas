package ch.daisiesapps.despesas.ui.expense.create

sealed interface CreateExpenseEffect {
    data object Saved : CreateExpenseEffect
}