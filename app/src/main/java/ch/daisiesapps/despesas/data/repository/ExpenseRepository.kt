package ch.daisiesapps.despesas.data.repository

import ch.daisiesapps.despesas.data.local.entity.ExpenseEntity
import ch.daisiesapps.despesas.model.Expense
import kotlinx.coroutines.flow.Flow
import java.time.YearMonth

interface ExpenseRepository {
    fun observeAll(): Flow<List<Expense>>
    fun observeExpensesForMonth(yearMonth: YearMonth): Flow<List<Expense>>
    suspend fun insert(expense: Expense)
    suspend fun insertAll(expenses: List<ExpenseEntity>)
    suspend fun setRead(expense: Expense, read: Boolean)
    suspend fun toggleRead(expense: Expense)
    suspend fun delete(expense: Expense)
}