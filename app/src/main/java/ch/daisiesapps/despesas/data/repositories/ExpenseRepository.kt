package ch.daisiesapps.despesas.data.repositories

import android.content.Context
import androidx.core.content.edit
import ch.daisiesapps.despesas.data.models.Expense
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId

interface ExpenseRepository {
    fun getExpensesForMonth(yearMonth: YearMonth): List<Expense>
    suspend fun save(expense: Expense)
    suspend fun setRead(expense: Expense, read: Boolean)
    fun deleteExpense(expense: Expense)
    fun observeExpenses(): Flow<List<Expense>>
}

class SharedPrefsExpenseRepository(context: Context) : ExpenseRepository {
    private val prefs =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val expenses = MutableStateFlow(load())

    override fun observeExpenses(): Flow<List<Expense>> = expenses.asStateFlow()

    override fun getExpensesForMonth(yearMonth: YearMonth): List<Expense> {
        return load().filter { expense ->
            val expenseDate = Instant.ofEpochMilli(expense.timestamp)
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
            YearMonth.from(expenseDate) == yearMonth
        }
    }

    override suspend fun save(expense: Expense) = withContext(Dispatchers.IO) {
        expenses.update { it + expense }
        persist(expenses.value)
    }

    override suspend fun setRead(expense: Expense, read: Boolean) = withContext(Dispatchers.IO) {
        expenses.update { list ->
            list.map { if (it.timestamp == expense.timestamp) it.copy(isRead = read) else it }
        }
        persist(expenses.value)
    }

    override fun deleteExpense(expense: Expense) {
        // TODO
    }

    private fun load(): List<Expense> =
        prefs.getString(KEY_EXPENSES, null)
            ?.let { Json.decodeFromString<List<Expense>>(it) }
            ?: emptyList()

    private fun persist(list: List<Expense>) {
        prefs.edit(commit = true) { putString(KEY_EXPENSES, Json.encodeToString(list)) }
    }

    private companion object {
        const val PREFS_NAME = "despesas"

        const val KEY_EXPENSES = "expenses"
    }
}
