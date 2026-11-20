package ch.daisiesapps.despesas

import android.app.Application
import ch.daisiesapps.despesas.data.repositories.SettingsRepository
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class BaseApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@BaseApplication)
            modules(appModule)
        }
        
        SettingsRepository.initializeDefaults(this)
    }
}