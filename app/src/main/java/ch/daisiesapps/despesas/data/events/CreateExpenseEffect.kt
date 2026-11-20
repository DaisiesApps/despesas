package ch.daisiesapps.despesas.data.events

sealed interface CreateExpenseEffect {
    data object Saved : CreateExpenseEffect
}