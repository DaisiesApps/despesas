package ch.daisiesapps.despesas.data.states

import ch.daisiesapps.despesas.ui.common.UiText

data class FieldState<T>(
    val value: T,
    val error: UiText? = null,
)