package ch.daisiesapps.despesas.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.glance.Button
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalSize
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.Alignment
import androidx.glance.layout.Row
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import ch.daisiesapps.despesas.PopupActivity
import ch.daisiesapps.despesas.R
import ch.daisiesapps.despesas.data.repository.CategoryRepository
import ch.daisiesapps.despesas.data.repository.ExpenseRepository
import ch.daisiesapps.despesas.model.pickFrequent
import ch.daisiesapps.despesas.ui.common.label
import kotlinx.coroutines.flow.first
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

private data class WidgetShortcut(val label: String, val intent: Intent)

class ExpenseWidget : GlanceAppWidget(), KoinComponent {
    private val expenseRepository: ExpenseRepository by inject()
    private val categoryRepository: CategoryRepository by inject()

    override val sizeMode = SizeMode.Exact

    override suspend fun provideGlance(
        context: Context, id: GlanceId
    ) {
        val all = categoryRepository.observeCategories().first()
        val frequentIds = expenseRepository.observeFrequentCategoryIds(SHORTCUT_COUNT).first()

        val shortcuts = pickFrequent(all, frequentIds, SHORTCUT_COUNT).map { category ->
            WidgetShortcut(
                label = category.label.asString(context),
                intent = Intent(context, PopupActivity::class.java).apply {
                    action = "$ACTION_NEW_EXPENSE.${category.id}"
                    putExtra(EXTRA_CATEGORY_ID, category.id)
                }
            )
        }
        val moreLabel = context.getString(R.string.widget_more)
        val moreIntent = Intent(context, PopupActivity::class.java).apply {
            action = ACTION_NEW_EXPENSE
        }

        provideContent { WidgetContent(shortcuts, moreLabel, moreIntent) }
    }

    private companion object {
        const val SHORTCUT_COUNT = 3
    }
}

@Composable
private fun WidgetContent(shortcuts: List<WidgetShortcut>, moreLabel: String, moreIntent: Intent) {
    val width = LocalSize.current.width
    val visible = if (width < 200.dp) shortcuts.take(1) else shortcuts

    Row(
        modifier = GlanceModifier.fillMaxSize().padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        visible.forEach { shortcut ->
            Button(
                text = shortcut.label,
                onClick = actionStartActivity(shortcut.intent),
                modifier = GlanceModifier.defaultWeight()
            )
        }

        Button(
            text = moreLabel,
            onClick = actionStartActivity(moreIntent),
            modifier = GlanceModifier.defaultWeight(),
        )
    }
}