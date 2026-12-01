package ch.daisiesapps.despesas.data.repository

import ch.daisiesapps.despesas.data.local.dao.ExpenseDao
import ch.daisiesapps.despesas.data.local.entity.ExpenseEntity
import ch.daisiesapps.despesas.data.local.toDomain
import ch.daisiesapps.despesas.data.local.toEntity
import ch.daisiesapps.despesas.model.Expense
import ch.daisiesapps.despesas.model.ExpenseWithCategory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.time.YearMonth
import java.time.ZoneId

class RoomExpenseRepository(private val dao: ExpenseDao) : ExpenseRepository {
    override fun observeAll(): Flow<List<Expense>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeExpensesForMonth(yearMonth: YearMonth): Flow<List<ExpenseWithCategory>> {
        val zone = ZoneId.systemDefault()
        val start = yearMonth
            .atDay(1)
            .atStartOfDay(zone)
            .toInstant()
            .toEpochMilli()
        val end = yearMonth
            .plusMonths(1)
            .atDay(1)
            .atStartOfDay(zone)
            .toInstant()
            .toEpochMilli()

        return dao.observeBetween(start, end).map { list -> list.map { it.toDomain() } }
    }

    override fun observeFrequentCategoryIds(limit: Int): Flow<List<String>> =
        dao.observeFrequentCategoryIds(
            since = System.currentTimeMillis() - FREQUENT_WINDOW_MS,
            limit = limit
        ).distinctUntilChanged()

    override suspend fun getById(id: String): Expense? = dao.getById(id)?.toDomain()

    override suspend fun save(expense: Expense) = dao.upsert(expense.toEntity())

    override suspend fun insertAll(expenses: List<ExpenseEntity>) = dao.insertAll(expenses)

    override suspend fun setRead(expense: Expense, read: Boolean) = dao.setRead(expense.id, read)

    override suspend fun toggleRead(id: String) = dao.toggleRead(id)

    override suspend fun delete(expense: Expense) = dao.delete(expense.id)

    private companion object {
        const val FREQUENT_WINDOW_MS = 90L * 24 * 60 * 60 * 1000 // 90 days
    }
}