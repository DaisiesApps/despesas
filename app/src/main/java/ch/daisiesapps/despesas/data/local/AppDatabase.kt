package ch.daisiesapps.despesas.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import ch.daisiesapps.despesas.data.local.dao.CategoryDao
import ch.daisiesapps.despesas.data.local.dao.ExpenseDao
import ch.daisiesapps.despesas.data.local.entity.CategoryEntity
import ch.daisiesapps.despesas.data.local.entity.ExpenseEntity

@Database(
    entities = [ExpenseEntity::class, CategoryEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun expenseDao(): ExpenseDao
    abstract fun categoryDao(): CategoryDao
}