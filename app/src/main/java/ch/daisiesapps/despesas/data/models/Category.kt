package ch.daisiesapps.despesas.data.models

import ch.daisiesapps.despesas.ui.CategoryIcon
import ch.daisiesapps.despesas.ui.UiText
import kotlinx.serialization.Serializable

@Serializable
data class Category(
    val id: String,
    val name: UiText,
    val icon: CategoryIcon
)