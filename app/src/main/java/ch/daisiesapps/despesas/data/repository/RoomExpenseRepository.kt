package ch.daisiesapps.despesas.data.repository

import ch.daisiesapps.despesas.data.local.dao.ExpenseDao
import ch.daisiesapps.despesas.data.local.entity.ExpenseEntity
import ch.daisiesapps.despesas.data.local.toDomain
import ch.daisiesapps.despesas.data.local.toEntity
import ch.daisiesapps.despesas.model.Expense
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.YearMonth
import java.time.ZoneId

class RoomExpenseRepository(private val dao: ExpenseDao) : ExpenseRepository {
    override fun observeAll(): Flow<List<Expense>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeExpensesForMonth(yearMonth: YearMonth): Flow<List<Expense>> {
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

    override suspend fun insert(expense: Expense) = dao.insert(expense.toEntity())

    override suspend fun insertAll(expenses: List<ExpenseEntity>) = dao.insertAll(expenses)

    override suspend fun setRead(expense: Expense, read: Boolean) = dao.setRead(expense.id, read)

    override suspend fun toggleRead(expense: Expense) = dao.toggleRead(expense.id)

    override suspend fun delete(expense: Expense) = dao.delete(expense.id)
}