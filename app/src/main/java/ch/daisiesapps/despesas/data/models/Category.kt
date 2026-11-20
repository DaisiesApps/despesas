package ch.daisiesapps.despesas.data.models

import ch.daisiesapps.despesas.data.enums.CategoryIcon
import kotlinx.serialization.Serializable

@Serializable
data class Category(
    val id: String,
    val name: String,
    val icon: CategoryIcon
)