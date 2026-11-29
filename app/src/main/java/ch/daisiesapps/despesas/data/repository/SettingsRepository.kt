package ch.daisiesapps.despesas.data.repository

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun initializeDefaults()
    fun observeCurrency(): Flow<String>
    suspend fun setCurrency(code: String)
}