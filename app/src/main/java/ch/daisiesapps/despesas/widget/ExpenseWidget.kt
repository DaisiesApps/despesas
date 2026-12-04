package ch.daisiesapps.despesas.widget

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.provideContent
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import ch.daisiesapps.despesas.MainActivity
import ch.daisiesapps.despesas.PopupActivity
import ch.daisiesapps.despesas.R
import ch.daisiesapps.despesas.data.repository.CategoryRepository
import ch.daisiesapps.despesas.data.repository.ExpenseRepository
import ch.daisiesapps.despesas.data.repository.SettingsRepository
import ch.daisiesapps.despesas.model.Category
import ch.daisiesapps.despesas.model.pickFrequent
import ch.daisiesapps.despesas.ui.common.colorsFor
import ch.daisiesapps.despesas.ui.common.formatAmount
import ch.daisiesapps.despesas.ui.common.imageVector
import ch.daisiesapps.despesas.ui.common.label
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.time.YearMonth
import java.time.format.DateTimeFormatter

private val ICON_SIZE = 18.dp

/** One round badge of the widget: either a category shortcut or the "+" button. */
private class WidgetShortcut(
    val label: String,
    val icon: Bitmap,
    /** null = use the theme's surfaceVariant / onSurfaceVariant (for "+"). */
    val container: ColorProvider?,
    val content: ColorProvider?,
    val intent: Intent,
)

private data class Loaded(
    val categories: List<Category>,
    val frequentIds: List<String>,
    val totalCents: Long,
    val currency: String,
)

private class WidgetState(
    val monthLabel: String,
    val total: String,
    val shortcuts: List<WidgetShortcut>,
    val more: WidgetShortcut,
)

class ExpenseWidget : GlanceAppWidget(), KoinComponent {
    private val expenseRepository: ExpenseRepository by inject()
    private val categoryRepository: CategoryRepository by inject()
    private val settingsRepository: SettingsRepository by inject()

    override val sizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val state = loadState(context)
        provideContent {
            GlanceTheme { WidgetContent(state) }
        }
    }

    private suspend fun loadState(context: Context): WidgetState {
        val locale = context.resources.configuration.locales[0]
        val iconPx = (ICON_SIZE.value * context.resources.displayMetrics.density).toInt()

        val month = YearMonth.now()

        // Independent reads: run them in parallel
        val (all, frequentIds, totalCents, currency) = coroutineScope {
            val all = async { categoryRepository.observeCategories().first() }
            val frequentIds = async {
                expenseRepository.observeFrequentCategoryIds(SHORTCUT_COUNT).first()
            }
            val totalCents = async {
                expenseRepository.observeExpensesForMonth(month).first()
                    .sumOf { it.expense.amountCents }
            }
            val currency = async { settingsRepository.observeCurrency().first() }
            Loaded(all.await(), frequentIds.await(), totalCents.await(), currency.await())
        }

        val shortcuts = pickFrequent(all, frequentIds, SHORTCUT_COUNT).map { category ->
            val day = category.color.colorsFor(dark = false)
            val night = category.color.colorsFor(dark = true)
            WidgetShortcut(
                label = category.label.asString(context),
                icon = category.icon.imageVector.cachedBitmap(iconPx),
                container = ColorProvider(day.container, night.container),
                content = ColorProvider(day.content, night.content),
                intent = Intent(context, PopupActivity::class.java).apply {
                    // Distinct action per category so each PendingIntent is unique
                    action = "$ACTION_NEW_EXPENSE.${category.id}"
                    putExtra(EXTRA_CATEGORY_ID, category.id)
                },
            )
        }

        return WidgetState(
            monthLabel = month
                .format(DateTimeFormatter.ofPattern("MMMM", locale))
                .replaceFirstChar { it.titlecase(locale) },
            total = formatAmount(currency, totalCents, locale),
            shortcuts = shortcuts,
            more = WidgetShortcut(
                label = context.getString(R.string.widget_more),
                icon = Icons.Default.Add.cachedBitmap(iconPx),
                container = null,
                content = null,
                intent = Intent(context, PopupActivity::class.java).apply {
                    action = ACTION_NEW_EXPENSE
                },
            ),
        )
    }

    companion object {
        const val SHORTCUT_COUNT = 4
    }
}

@Composable
private fun WidgetContent(state: WidgetState) {
    // The widget is a single cell high (4x1): everything must fit in that height.
    // Cell height varies by launcher/device, so degrade gracefully when it's short.
    val size = LocalSize.current
    val showHeader = size.height >= 84.dp
    val showLabels = size.height >= 64.dp
    val badgeSize = if (size.height >= 100.dp) 38.dp else 32.dp
    val categoryCount = when {
        size.width < 180.dp -> 2
        size.width < 250.dp -> 3
        else -> ExpenseWidget.SHORTCUT_COUNT
    }

    Box(modifier = GlanceModifier.fillMaxSize().appWidgetBackground()) {
        // Rounded background drawn as an image so corners are rounded on every API level
        Image(
            provider = ImageProvider(R.drawable.widget_background),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            colorFilter = ColorFilter.tint(GlanceTheme.colors.widgetBackground),
            modifier = GlanceModifier.fillMaxSize(),
        )

        Column(
            modifier = GlanceModifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (showHeader) {
                Header(state)
                Spacer(GlanceModifier.height(8.dp))
            }

            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                (state.shortcuts.take(categoryCount) + state.more).forEach { shortcut ->
                    Badge(
                        shortcut = shortcut,
                        badgeSize = badgeSize,
                        showLabel = showLabels,
                        modifier = GlanceModifier.defaultWeight(),
                    )
                }
            }
        }
    }
}

@Composable
private fun Header(state: WidgetState) {
    Row(
        modifier = GlanceModifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
            .clickable(actionStartActivity<MainActivity>()),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = state.monthLabel,
            style = TextStyle(
                color = GlanceTheme.colors.onSurfaceVariant,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
            ),
            maxLines = 1,
            modifier = GlanceModifier.defaultWeight(),
        )
        Text(
            text = state.total,
            style = TextStyle(
                color = GlanceTheme.colors.onSurface,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
            ),
            maxLines = 1,
        )
    }
}

@Composable
private fun Badge(
    shortcut: WidgetShortcut,
    badgeSize: Dp,
    showLabel: Boolean,
    modifier: GlanceModifier = GlanceModifier,
) {
    Column(
        modifier = modifier.clickable(actionStartActivity(shortcut.intent)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = GlanceModifier.size(badgeSize),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                provider = ImageProvider(R.drawable.widget_circle),
                contentDescription = null,
                colorFilter = ColorFilter.tint(
                    shortcut.container ?: GlanceTheme.colors.surfaceVariant
                ),
                modifier = GlanceModifier.size(badgeSize),
            )
            Image(
                provider = ImageProvider(shortcut.icon),
                contentDescription = shortcut.label,
                colorFilter = ColorFilter.tint(
                    shortcut.content ?: GlanceTheme.colors.onSurfaceVariant
                ),
                modifier = GlanceModifier.size(ICON_SIZE),
            )
        }

        if (showLabel) {
            Text(
                text = shortcut.label,
                style = TextStyle(
                    color = GlanceTheme.colors.onSurfaceVariant,
                    fontSize = 10.sp,
                    textAlign = TextAlign.Center,
                ),
                maxLines = 1,
                modifier = GlanceModifier.padding(top = 1.dp),
            )
        }
    }
}
