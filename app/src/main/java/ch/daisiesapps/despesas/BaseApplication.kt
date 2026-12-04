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
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import org.koin.android.ext.koin.androidContext
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.core.context.startKoin
import java.time.YearMonth

private const val WIDGET_REFRESH_START_DELAY_MS = 2_000L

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

            // Don't compete with the first frame on a cold start (e.g. popup opened from the
            // widget): the first emission is dropped anyway, so subscribe a bit later.
            delay(WIDGET_REFRESH_START_DELAY_MS)

            // Refresh the widget when anything it displays changes
            combine(
                categoryRepository.observeCategories(),
                expenseRepository.observeFrequentCategoryIds(ExpenseWidget.SHORTCUT_COUNT),
                expenseRepository.observeExpensesForMonth(YearMonth.now())
                    .map { items -> items.sumOf { it.expense.amountCents } },
                settingsRepository.observeCurrency(),
            ) { categories, ids, total, currency ->
                WidgetSnapshot(categories.map { it.id }, ids, total, currency)
            }
                .distinctUntilChanged()
                .drop(1)
                .collect { ExpenseWidget().updateAll(this@BaseApplication) }
        }
    }
}

private data class WidgetSnapshot(
    val categoryIds: List<String>,
    val frequentIds: List<String>,
    val monthTotalCents: Long,
    val currency: String,
)
