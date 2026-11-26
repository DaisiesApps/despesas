package ch.daisiesapps.despesas.ui.expense.create

sealed interface CreateExpenseEvent {
    data class AmountChanged(val value: String) : CreateExpenseEvent
    data class CategorySelected(val id: String) : CreateExpenseEvent
    data class DescriptionChanged(val value: String) : CreateExpenseEvent

    data object Submit : CreateExpenseEvent
}