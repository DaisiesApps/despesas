package ch.daisiesapps.despesas.data.repositories

import android.content.Context
import androidx.core.content.edit
import ch.daisiesapps.despesas.data.models.Expense
import kotlinx.serialization.json.Json
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId

object ExpenseRepository {
    private const val PREFS_NAME = "despesas"
    private const val KEY_EXPENSES = "expenses"

    fun getExpenses(context: Context): List<Expense> {
        val json = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_EXPENSES, null) ?: return emptyList()
        return try {
            Json.Default.decodeFromString(json)
        } catch (_: Exception) {
            // TODO - Handle this issue (toast?)
            emptyList()
        }
    }

    fun getExpensesForMonth(context: Context, yearMonth: YearMonth): List<Expense> {
        return getExpenses(context).filter { expense ->
            val expenseDate = Instant.ofEpochMilli(expense.timestamp)
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
            YearMonth.from(expenseDate) == yearMonth
        }
    }

    fun saveExpense(context: Context, expense: Expense) {
        val current = getExpenses(context).toMutableList()
        current.add(0, expense)

        val json = Json.encodeToString(current)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit { putString(KEY_EXPENSES, json) }
    }

    fun markAsRead(context: Context, expense: Expense) {
        val current = getExpenses(context).toMutableList()
        val index = current.indexOfFirst { it.timestamp == expense.timestamp }
        if (index != -1) {
            current[index] = current[index].copy(isRead = true)
            val json = Json.encodeToString(current)
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit { putString(KEY_EXPENSES, json) }
        }
    }

    fun markAsUnread(context: Context, expense: Expense) {
        val current = getExpenses(context).toMutableList()
        val index = current.indexOfFirst { it.timestamp == expense.timestamp }
        if (index != -1) {
            current[index] = current[index].copy(isRead = false)
            val json = Json.encodeToString(current)
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit { putString(KEY_EXPENSES, json) }
        }
    }

    fun deleteExpense(context: Context, expense: Expense) {
        val current = getExpenses(context).toMutableList()
        current.removeAll { it.timestamp == expense.timestamp }
        val json = Json.encodeToString(current)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit { putString(KEY_EXPENSES, json) }
    }
}