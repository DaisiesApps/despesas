package ch.daisiesapps.despesas.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.glance.Button
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.Column
import androidx.glance.layout.padding
import ch.daisiesapps.despesas.PopupActivity

object MyWidget : GlanceAppWidget() {
    override suspend fun provideGlance(
        context: Context,
        id: GlanceId
    ) {
        provideContent { WidgetContent() }
    }

    @Composable
    private fun WidgetContent() {
        Column(modifier = GlanceModifier.padding(16.dp)) {
            Button(text = "Ajouter", onClick = actionStartActivity<PopupActivity>())
        }
    }
}