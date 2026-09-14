package ch.daisiesapps.despesas.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Row
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.size
import androidx.glance.preview.ExperimentalGlancePreviewApi
import androidx.glance.preview.Preview
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import ch.daisiesapps.despesas.PopupActivity
import ch.daisiesapps.despesas.R

@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = 240, heightDp = 80)
@Composable
private fun WidgetComponentPreview() {
    WidgetComponent()
}

@Composable
fun WidgetComponent() {
    val context = LocalContext.current

    Row(
        modifier = GlanceModifier
            .cornerRadius(12.dp)
            .background(ImageProvider(R.mipmap.ic_add_background))
            .fillMaxWidth()
            .clickable(actionStartActivity<PopupActivity>()),
        verticalAlignment = Alignment.Vertical.CenterVertically
    ) {
        Image(
            provider = ImageProvider(R.mipmap.ic_add_foreground),
            contentDescription = null,
            modifier = GlanceModifier.size(80.dp)
        )

        Text(
            text = context.getString(R.string.widget_add_label),
            style = TextStyle(
                color = ColorProvider(Color.DarkGray, Color.DarkGray),
                fontSize = 14.sp
            )
        )
    }
}