package ch.daisiesapps.despesas.data.repository

import ch.daisiesapps.despesas.model.Expense
import ch.daisiesapps.despesas.model.ExpenseWithCategory
import kotlinx.coroutines.flow.Flow
import java.time.YearMonth

interface ExpenseRepository {
    fun observeExpensesForMonth(yearMonth: YearMonth): Flow<List<ExpenseWithCategory>>
    fun observeFrequentCategoryIds(limit: Int): Flow<List<String>>
    suspend fun getById(id: String): Expense?
    suspend fun save(expense: Expense)
    suspend fun toggleRead(id: String)
    suspend fun delete(expense: Expense)
}
