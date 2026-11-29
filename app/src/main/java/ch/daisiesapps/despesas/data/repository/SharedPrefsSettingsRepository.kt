package ch.daisiesapps.despesas.data.repository

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import ch.daisiesapps.despesas.data.SettingsKeys
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.withContext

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

    override fun observeCurrency(): Flow<String> = callbackFlow<String> {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == KEY_CURRENCY) trySend(readCurrency())
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        trySend(readCurrency())
        awaitClose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }.distinctUntilChanged()

    override suspend fun setCurrency(code: String) = withContext(Dispatchers.IO) {
        prefs.edit(commit = true) { putString(KEY_CURRENCY, code) }
    }

    private fun readCurrency(): String = prefs.getString(KEY_CURRENCY, null) ?: DEFAULT_CURRENCY


    private companion object {
        const val PREFS_NAME = "settings"
        const val KEY_CURRENCY = "currency"
        const val DEFAULT_CURRENCY = "CHF"
    }
}