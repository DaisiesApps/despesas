package ch.daisiesapps.despesas

import android.app.Application
import ch.daisiesapps.despesas.data.repositories.SettingsRepository

class BaseApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        SettingsRepository.initializeDefaults(this)
    }
}