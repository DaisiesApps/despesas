package ch.daisiesapps.despesas.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import ch.daisiesapps.despesas.data.local.entity.ExpenseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses ORDER BY rowid DESC")
    fun observeAll(): Flow<List<ExpenseEntity>>

    @Query("""
        SELECT * FROM expenses
    WHERE timestamp >= :start AND timestamp < :end
    ORDER BY timestamp DESC
    """)
    fun observeBetween(start: Long, end: Long): Flow<List<ExpenseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(expense: ExpenseEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(expenses: List<ExpenseEntity>)

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun delete(id: String)

    @Query("UPDATE expenses SET isRead = :read WHERE id = :id")
    suspend fun setRead(id: String, read: Boolean)

    @Query("UPDATE expenses SET isRead = NOT isRead WHERE id = :id")
    suspend fun toggleRead(id: String)

    @Query("SELECT COUNT(*) FROM expenses")
    suspend fun count(): Int
}