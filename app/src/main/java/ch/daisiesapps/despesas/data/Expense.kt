package ch.daisiesapps.compras.data

import kotlinx.serialization.Serializable

@Serializable
data class Expense(
    val category: String,
    val description: String,
    val amount: String,
    val timestamp: Long,
    val isRead: Boolean = false
)