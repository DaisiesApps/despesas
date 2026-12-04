package ch.daisiesapps.despesas.ui.common

data class FieldState<T>(
    val value: T,
    val error: UiText? = null,
)
