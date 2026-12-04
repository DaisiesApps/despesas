package ch.daisiesapps.despesas.data.repository

import ch.daisiesapps.despesas.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface SettingsRepository {
    fun observeCurrency(): Flow<String>
    suspend fun setCurrency(code: String)
    val themeMode: StateFlow<ThemeMode>
    suspend fun setThemeMode(mode: ThemeMode)

    companion object {
        const val DEFAULT_CURRENCY = "CHF"
    }
}