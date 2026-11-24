package ch.daisiesapps.despesas

import android.app.Application
import ch.daisiesapps.despesas.data.repositories.CategoryRepository
import ch.daisiesapps.despesas.data.repositories.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.android.ext.koin.androidContext
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.core.context.startKoin

class BaseApplication : Application(), KoinComponent {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val settingsRepository: SettingsRepository by inject()
    private val categoryRepository: CategoryRepository by inject()

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@BaseApplication)
            modules(appModule)
        }

        appScope.launch {
            settingsRepository.initializeDefaults()
            categoryRepository.seedDefaultsIfEmpty()
        }
    }
}