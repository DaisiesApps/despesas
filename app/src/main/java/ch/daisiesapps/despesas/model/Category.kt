package ch.daisiesapps.despesas.model

import ch.daisiesapps.despesas.ui.common.UiText
import kotlinx.serialization.Serializable

@Serializable
data class Category(
    val id: String,
    val name: UiText,
    val icon: CategoryIcon,
    val position: Int,
    val info: UiText? = null
)