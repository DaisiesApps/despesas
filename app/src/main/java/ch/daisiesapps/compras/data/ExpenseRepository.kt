package ch.daisiesapps.compras.data

import android.content.Context
import android.util.Log
import androidx.core.content.edit
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

object ExpenseRepository {
    private const val PREFS_NAME = "widget"
    private const val KEY_EXPENSES = "expenses"

    fun saveExpense(context: Context, expense: ch.daisiesapps.compras.data.Expense) {
        try {
            val current = getExpenses(context).toMutableList()
            current.add(0, expense)

            val json = Json.encodeToString(current)
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit { putString(KEY_EXPENSES, json) }

        } catch (e: Exception) {
            Log.e("ExpenseRepository", "Erreur encodage JSON", e)
            throw e
        }
    }

    fun getExpenses(context: Context): List<ch.daisiesapps.compras.data.Expense> {
        val json = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_EXPENSES, null) ?: return emptyList()
        return try {
            Json.Default.decodeFromString(json)
        } catch (e: Exception) {
            emptyList()
        }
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