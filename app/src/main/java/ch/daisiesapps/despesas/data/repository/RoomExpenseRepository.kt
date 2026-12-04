package ch.daisiesapps.despesas.data.repository

import ch.daisiesapps.despesas.data.local.dao.ExpenseDao
import ch.daisiesapps.despesas.data.local.toDomain
import ch.daisiesapps.despesas.data.local.toEntity
import ch.daisiesapps.despesas.model.Expense
import ch.daisiesapps.despesas.model.ExpenseWithCategory
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import java.time.YearMonth
import java.time.ZoneId

class RoomExpenseRepository(private val dao: ExpenseDao) : ExpenseRepository {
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

    /**
     * The 90-day window is recomputed periodically so that long-lived collectors
     * (e.g. the widget refresher in BaseApplication) don't keep a stale lower bound.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeFrequentCategoryIds(limit: Int): Flow<List<String>> =
        periodicNow(WINDOW_REFRESH_MS)
            .flatMapLatest { now ->
                dao.observeFrequentCategoryIds(since = now - FREQUENT_WINDOW_MS, limit = limit)
            }
            .distinctUntilChanged()

    private fun periodicNow(periodMs: Long): Flow<Long> = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(periodMs)
        }
    }

    override suspend fun getById(id: String): Expense? = dao.getById(id)?.toDomain()

    override suspend fun save(expense: Expense) = dao.upsert(expense.toEntity())

    override suspend fun toggleRead(id: String) = dao.toggleRead(id)

    override suspend fun delete(expense: Expense) = dao.delete(expense.id)

    private companion object {
        const val DAY_MS = 24L * 60 * 60 * 1000
        const val FREQUENT_WINDOW_MS = 90 * DAY_MS
        const val WINDOW_REFRESH_MS = DAY_MS
    }
}