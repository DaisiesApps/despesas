package ch.daisiesapps.despesas.data

import kotlinx.serialization.Serializable

@Serializable
data class Category(
    val id: Int,
    val category: String,
    val description: String
)