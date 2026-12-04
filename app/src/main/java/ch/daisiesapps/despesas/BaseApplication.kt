package ch.daisiesapps.despesas

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import androidx.glance.appwidget.updateAll
import ch.daisiesapps.despesas.data.repository.CategoryRepository
import ch.daisiesapps.despesas.data.repository.ExpenseRepository
import ch.daisiesapps.despesas.data.repository.SettingsRepository
import ch.daisiesapps.despesas.di.appModule
import ch.daisiesapps.despesas.ui.theme.nightMode
import ch.daisiesapps.despesas.widget.ExpenseWidget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import org.koin.android.ext.koin.androidContext
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.core.context.startKoin

class BaseApplication : Application(), KoinComponent {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val expenseRepository: ExpenseRepository by inject()
    private val categoryRepository: CategoryRepository by inject()
    private val settingsRepository: SettingsRepository by inject()


    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@BaseApplication)
            modules(appModule)
        }

        AppCompatDelegate.setDefaultNightMode(settingsRepository.themeMode.value.nightMode)

        appScope.launch {
            categoryRepository.seedDefaultsIfEmpty()

            combine(
                categoryRepository.observeCategories(),
                expenseRepository.observeFrequentCategoryIds(3),
            ) { categories, ids -> categories.map { it.id } to ids }
                .distinctUntilChanged()
                .drop(1)
                .collect { ExpenseWidget().updateAll(this@BaseApplication) }
        }
    }
}