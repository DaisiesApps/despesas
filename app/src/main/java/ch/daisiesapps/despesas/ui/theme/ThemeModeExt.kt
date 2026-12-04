package ch.daisiesapps.despesas.ui.theme

import androidx.appcompat.app.AppCompatDelegate
import ch.daisiesapps.despesas.model.ThemeMode

val ThemeMode.nightMode: Int
    get() = when (this) {
        ThemeMode.System -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        ThemeMode.Light -> AppCompatDelegate.MODE_NIGHT_NO
        ThemeMode.Dark -> AppCompatDelegate.MODE_NIGHT_YES
    }
