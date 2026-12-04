package ch.daisiesapps.despesas.ui.common

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import ch.daisiesapps.despesas.model.CategoryColor

data class CategoryColors(val container: Color, val content: Color)

private class Palette(val light: CategoryColors, val dark: CategoryColors)

private fun palette(lightContainer: Long, lightContent: Long, darkContainer: Long, darkContent: Long) =
    Palette(
        light = CategoryColors(Color(lightContainer), Color(lightContent)),
        dark = CategoryColors(Color(darkContainer), Color(darkContent)),
    )

private fun CategoryColor.palette(): Palette = when (this) {
    CategoryColor.Orange -> palette(0xFFFFDCC2, 0xFF8A3C00, 0xFF5C2A00, 0xFFFFB77C)
    CategoryColor.Blue -> palette(0xFFD3E4FF, 0xFF0B57A8, 0xFF0D3F73, 0xFFA4C8FF)
    CategoryColor.Brown -> palette(0xFFEBDACD, 0xFF5D4037, 0xFF43302A, 0xFFD7BBAA)
    CategoryColor.Pink -> palette(0xFFFFD8E7, 0xFF9C1F5B, 0xFF5E1038, 0xFFFFB0D0)
    CategoryColor.Red -> palette(0xFFFFDAD6, 0xFFB3261E, 0xFF601410, 0xFFFFB4AB)
    CategoryColor.Purple -> palette(0xFFF0DBFF, 0xFF6A1B9A, 0xFF4A1A66, 0xFFE1B5FF)
    CategoryColor.Cyan -> palette(0xFFC5EDF7, 0xFF00596A, 0xFF004E5C, 0xFF7AD3E8)
    CategoryColor.Indigo -> palette(0xFFDDE1FF, 0xFF2F3F9E, 0xFF253277, 0xFFB7C4FF)
    CategoryColor.Coral -> palette(0xFFFFD9CF, 0xFF8F2E10, 0xFF5E1F0A, 0xFFFFB59D)
    CategoryColor.Lime -> palette(0xFFE3F0A8, 0xFF4A5A00, 0xFF3A4500, 0xFFCADB6A)
    CategoryColor.Violet -> palette(0xFFE6DEFF, 0xFF4F37A6, 0xFF352A6B, 0xFFCFBCFF)
    CategoryColor.Amber -> palette(0xFFFFE7A8, 0xFF6B4F00, 0xFF4F3A00, 0xFFF2C94C)
    CategoryColor.Teal -> palette(0xFFBDF0E6, 0xFF00574B, 0xFF00403A, 0xFF6FD6C4)
    CategoryColor.Green -> palette(0xFFC8F0C9, 0xFF1B5E20, 0xFF1E4A22, 0xFF8FDB93)
    CategoryColor.BlueGrey -> palette(0xFFDCE3E9, 0xFF455A64, 0xFF36424A, 0xFFB8C7D1)
}

/** Non-composable access, e.g. for the widget which needs both day and night colors. */
fun CategoryColor.colorsFor(dark: Boolean): CategoryColors =
    palettes.getValue(this).let { if (dark) it.dark else it.light }

// Computed once instead of allocating new colors on every call
private val palettes: Map<CategoryColor, Palette> =
    CategoryColor.entries.associateWith { it.palette() }

@Composable
fun CategoryColor.colors(): CategoryColors = colorsFor(isSystemInDarkTheme())
