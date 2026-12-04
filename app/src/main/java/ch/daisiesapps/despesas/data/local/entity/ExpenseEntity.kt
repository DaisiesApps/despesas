package ch.daisiesapps.despesas.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "expenses",
    indices = [Index("timestamp"), Index("categoryId")]
)
data class ExpenseEntity(
    @PrimaryKey val id: String,
    val amountCents: Long,
    val description: String,
    val categoryId: String,
    val isRead: Boolean = false,
    val timestamp: Long
)