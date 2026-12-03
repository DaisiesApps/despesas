package ch.daisiesapps.despesas.ui.common

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

enum class CategoryColor(
    val key: String,
    val lightContainer: Color, val lightContent: Color,
    val darkContainer: Color, val darkContent: Color
) {
    Orange("orange", Color(0xFFFFDCC2), Color(0xFF8A3C00), Color(0xFF5C2A00), Color(0xFFFFB77C)),
    Blue("blue", Color(0xFFD3E4FF), Color(0xFF0B57A8), Color(0xFF0D3F73), Color(0xFFA4C8FF)),
    Brown("brown", Color(0xFFEBDACD), Color(0xFF5D4037), Color(0xFF43302A), Color(0xFFD7BBAA)),
    Pink("pink", Color(0xFFFFD8E7), Color(0xFF9C1F5B), Color(0xFF5E1038), Color(0xFFFFB0D0)),
    Red("red", Color(0xFFFFDAD6), Color(0xFFB3261E), Color(0xFF601410), Color(0xFFFFB4AB)),
    Purple("purple", Color(0xFFF0DBFF), Color(0xFF6A1B9A), Color(0xFF4A1A66), Color(0xFFE1B5FF)),
    Cyan("cyan", Color(0xFFC5EDF7), Color(0xFF00596A), Color(0xFF004E5C), Color(0xFF7AD3E8)),
    Indigo("indigo", Color(0xFFDDE1FF), Color(0xFF2F3F9E), Color(0xFF253277), Color(0xFFB7C4FF)),
    Coral("coral", Color(0xFFFFD9CF), Color(0xFF8F2E10), Color(0xFF5E1F0A), Color(0xFFFFB59D)),
    Lime("lime", Color(0xFFE3F0A8), Color(0xFF4A5A00), Color(0xFF3A4500), Color(0xFFCADB6A)),
    Violet("violet", Color(0xFFE6DEFF), Color(0xFF4F37A6), Color(0xFF352A6B), Color(0xFFCFBCFF)),
    Amber("amber", Color(0xFFFFE7A8), Color(0xFF6B4F00), Color(0xFF4F3A00), Color(0xFFF2C94C)),
    Teal("teal", Color(0xFFBDF0E6), Color(0xFF00574B), Color(0xFF00403A), Color(0xFF6FD6C4)),
    Green("green", Color(0xFFC8F0C9), Color(0xFF1B5E20), Color(0xFF1E4A22), Color(0xFF8FDB93)),
    BlueGrey(
        "blue_grey",
        Color(0xFFDCE3E9),
        Color(0xFF455A64),
        Color(0xFF36424A),
        Color(0xFFB8C7D1)
    );

    companion object {
        fun fromKey(key: String): CategoryColor = entries.firstOrNull { it.key == key } ?: BlueGrey
    }
}

data class CategoryColors(val container: Color, val content: Color)

@Composable
fun CategoryColor.colors(): CategoryColors =
    if (isSystemInDarkTheme()) CategoryColors(darkContainer, darkContent)
    else CategoryColors(lightContainer, lightContent)