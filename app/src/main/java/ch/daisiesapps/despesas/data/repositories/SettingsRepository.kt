package ch.daisiesapps.despesas.data.repositories

import android.content.Context
import androidx.core.content.edit
import ch.daisiesapps.despesas.data.enums.SettingsKeys

object SettingsRepository {
    private const val PREFS_NAME = "despesas"

    private val defaults: Map<String, Any> = mapOf(
        SettingsKeys.CURRENCY to "CHF",
        SettingsKeys.NOTIFICATIONS_ENABLED to false,
    )

    fun initializeDefaults(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit {
            defaults.forEach { (key, value) ->
                if (!prefs.contains(key)) {
                    when (value) {
                        is String -> putString(key, value)
                        is Boolean -> putBoolean(key, value)
                        is Int -> putInt(key, value)
                        is Long -> putLong(key, value)
                        is Float -> putFloat(key, value)
                    }
                }
            }
        }
    }

    fun getString(context: Context, key: String): String {
        val default = defaults[key] as? String ?: ""
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(key, default) ?: default
    }

    fun getBoolean(context: Context, key: String): Boolean {
        val default = defaults[key] as? Boolean ?: false
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(key, default)
    }

    fun getInt(context: Context, key: String): Int {
        val default = defaults[key] as? Int ?: 0
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getInt(key, default)
    }

    fun setString(context: Context, key: String, value: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit { putString(key, value) }
    }

    fun setBoolean(context: Context, key: String, value: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit { putBoolean(key, value) }
    }

    fun setInt(context: Context, key: String, value: Int) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit { putInt(key, value) }
    }
}