package ch.daisiesapps.despesas.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "expenses",
    indices = [Index("timestamp")]
)
data class ExpenseEntity (
    @PrimaryKey val id: String,
    val categoryId: String,
    val description: String,
    val amount: Double,
    val timestamp: Long,
    val isRead: Boolean = false
)