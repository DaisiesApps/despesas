package ch.daisiesapps.despesas.widget

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import java.util.concurrent.ConcurrentHashMap
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.VectorGroup
import androidx.compose.ui.graphics.vector.VectorPath
import androidx.compose.ui.graphics.vector.toPath
import androidx.core.graphics.createBitmap

private val bitmapCache = ConcurrentHashMap<Pair<ImageVector, Int>, Bitmap>()

/** Same as [toBitmap], cached for the process lifetime (icons never change). */
fun ImageVector.cachedBitmap(sizePx: Int): Bitmap =
    bitmapCache.getOrPut(this to sizePx) { toBitmap(sizePx) }

/**
 * Renders a (Material) [ImageVector] as a white bitmap so it can be shown in Glance,
 * which can't display Compose vectors. Tint it with a ColorFilter on the Glance Image.
 *
 * Group transforms are ignored: Material icons are a flat list of filled paths.
 */
fun ImageVector.toBitmap(sizePx: Int): Bitmap {
    val bitmap = createBitmap(sizePx, sizePx)
    val canvas = Canvas(bitmap)
    canvas.scale(sizePx / viewportWidth, sizePx / viewportHeight)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.FILL
    }
    root.drawInto(canvas, paint)
    return bitmap
}

private fun VectorGroup.drawInto(canvas: Canvas, paint: Paint) {
    forEach { node ->
        when (node) {
            is VectorPath -> {
                val path = node.pathData.toPath().asAndroidPath()
                path.fillType = when (node.pathFillType) {
                    androidx.compose.ui.graphics.PathFillType.EvenOdd -> android.graphics.Path.FillType.EVEN_ODD
                    else -> android.graphics.Path.FillType.WINDING
                }
                canvas.drawPath(path, paint)
            }
            is VectorGroup -> node.drawInto(canvas, paint)
        }
    }
}
