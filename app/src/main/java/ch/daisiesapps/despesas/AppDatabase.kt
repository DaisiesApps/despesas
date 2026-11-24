package ch.daisiesapps.despesas

import androidx.room.Database
import androidx.room.RoomDatabase
import ch.daisiesapps.despesas.data.daos.CategoryDao
import ch.daisiesapps.despesas.data.daos.ExpenseDao
import ch.daisiesapps.despesas.data.entities.CategoryEntity
import ch.daisiesapps.despesas.data.entities.ExpenseEntity

@Database(
    entities = [ExpenseEntity::class, CategoryEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun expenseDao(): ExpenseDao
    abstract fun categoryDao(): CategoryDao
}