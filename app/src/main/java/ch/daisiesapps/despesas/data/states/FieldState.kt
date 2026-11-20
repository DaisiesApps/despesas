package ch.daisiesapps.despesas.data.states

data class FieldState<T>(
    val value: T,
    val error: String? = null,
)