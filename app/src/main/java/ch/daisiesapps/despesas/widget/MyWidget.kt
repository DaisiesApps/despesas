package ch.daisiesapps.despesas.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.glance.Image
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.ImageProvider
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.Column
import androidx.glance.layout.size
import ch.daisiesapps.despesas.PopupActivity
import ch.daisiesapps.despesas.R

object MyWidget : GlanceAppWidget() {
    override suspend fun provideGlance(
        context: Context,
        id: GlanceId
    ) {
        provideContent { WidgetContent() }
    }

    @Composable
    private fun WidgetContent() {
        Column {
            Image(
                provider = ImageProvider(R.mipmap.ic_add),
                contentDescription = "Ajouter une dépense",
                modifier = GlanceModifier
                    .size(64.dp)
                    .clickable(actionStartActivity<PopupActivity>())
            )
        }
    }
}