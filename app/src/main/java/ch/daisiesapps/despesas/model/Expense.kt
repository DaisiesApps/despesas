package ch.daisiesapps.despesas.model

data class Expense(
    val id: String,
    val categoryId: String,
    val description: String,
    /** Amount in cents (1/100 of the currency unit). */
    val amountCents: Long,
    val timestamp: Long,
    val isRead: Boolean = false
)
