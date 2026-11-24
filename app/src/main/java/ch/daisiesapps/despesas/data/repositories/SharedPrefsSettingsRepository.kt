package ch.daisiesapps.despesas.data.repositories

import android.content.Context
import androidx.core.content.edit
import ch.daisiesapps.despesas.data.SettingsKeys

class SharedPrefsSettingsRepository(context: Context) : SettingsRepository {
    private val prefs =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val defaults: Map<String, Any> = mapOf(
        SettingsKeys.CURRENCY to "CHF",
        SettingsKeys.NOTIFICATIONS_ENABLED to false,
    )

    override fun initializeDefaults() {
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

    fun getString(key: String): String {
        val default = defaults[key] as? String ?: ""
        return prefs.getString(key, default) ?: default
    }

    fun getBoolean(key: String): Boolean {
        val default = defaults[key] as? Boolean ?: false
        return prefs.getBoolean(key, default)
    }

    fun getInt(key: String): Int {
        val default = defaults[key] as? Int ?: 0
        return prefs.getInt(key, default)
    }

    fun setString(key: String, value: String) {
        prefs.edit { putString(key, value) }
    }

    fun setBoolean(key: String, value: Boolean) {
        prefs.edit { putBoolean(key, value) }
    }

    fun setInt(key: String, value: Int) {
        prefs.edit { putInt(key, value) }
    }

    private companion object {
        const val PREFS_NAME = "despesas"
    }
}