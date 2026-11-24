package ch.daisiesapps.despesas.data.models

import kotlinx.serialization.Serializable

@Serializable
data class Expense(
    val id: String,
    val categoryId: String,
    val description: String,
    val amount: Double,
    val timestamp: Long,
    val isRead: Boolean = false
)