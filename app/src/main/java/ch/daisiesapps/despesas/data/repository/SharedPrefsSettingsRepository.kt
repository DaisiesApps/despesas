package ch.daisiesapps.despesas.data.repository

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import ch.daisiesapps.despesas.model.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.withContext

class SharedPrefsSettingsRepository(context: Context) : SettingsRepository {
    private val prefs =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _themeMode = MutableStateFlow(ThemeMode.fromKey(prefs.getString(KEY_THEME, null)))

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

    override val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    override suspend fun setThemeMode(mode: ThemeMode) = withContext(Dispatchers.IO) {
        prefs.edit(commit = true) { putString(KEY_THEME, mode.key) }
        _themeMode.value = mode
    }

    private fun readCurrency(): String = prefs.getString(KEY_CURRENCY, null) ?: DEFAULT_CURRENCY

    private companion object {
        const val PREFS_NAME = "settings"
        const val KEY_CURRENCY = "currency"
        const val DEFAULT_CURRENCY = "CHF"
        const val KEY_THEME = "theme_mode"
    }
}