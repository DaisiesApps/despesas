package ch.daisiesapps.despesas.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import ch.daisiesapps.despesas.data.local.entity.ExpenseEntity
import ch.daisiesapps.despesas.data.local.entity.ExpenseWithCategoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {
    @Transaction
    @Query("""
        SELECT * FROM expenses
        WHERE timestamp >= :start AND timestamp < :end
        ORDER BY timestamp DESC
    """)
    fun observeBetween(start: Long, end: Long): Flow<List<ExpenseWithCategoryEntity>>

    @Query("""
        SELECT categoryId FROM expenses
        WHERE timestamp >= :since
        GROUP BY categoryId
        ORDER BY COUNT(*) DESC, MAX(timestamp) DESC
        LIMIT :limit
    """)
    fun observeFrequentCategoryIds(since: Long, limit: Int): Flow<List<String>>

    @Query("SELECT * FROM expenses WHERE id = :id")
    suspend fun getById(id: String): ExpenseEntity?

    @Upsert
    suspend fun upsert(expense: ExpenseEntity)

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun delete(id: String)

    @Query("UPDATE expenses SET isRead = NOT isRead WHERE id = :id")
    suspend fun toggleRead(id: String)
}
