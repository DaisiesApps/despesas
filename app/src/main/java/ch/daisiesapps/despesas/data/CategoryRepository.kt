package ch.daisiesapps.despesas.data

import android.content.Context
import androidx.core.content.edit
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

object CategoryRepository {
    private const val PREFS_NAME = "widget"
    private const val KEY_EXPENSES = "categories"

    fun getCategories(context: Context): List<Category> {
        val json = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_EXPENSES, null) ?: return emptyList()
        return try {
            Json.Default.decodeFromString(json)
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun createCategory(context: Context, category: Category) {
        val current = getCategories(context).toMutableList()
        current.add(0, category)

        val json = Json.encodeToString(current)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit { putString(KEY_EXPENSES, json) }
    }

    fun deleteCategory(context: Context, category: Category) {
        val current = getCategories(context).toMutableList()
        current.removeAll { it.id == category.id }
        val json = Json.encodeToString(current)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit { putString(KEY_EXPENSES, json) }
    }
}