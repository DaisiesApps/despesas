package ch.daisiesapps.despesas.model

import androidx.appcompat.app.AppCompatDelegate

enum class ThemeMode(val key: String, val nightMode: Int) {
    System("system", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM),
    Light("light", AppCompatDelegate.MODE_NIGHT_NO),
    Dark("dark", AppCompatDelegate.MODE_NIGHT_YES);

    companion object {
        fun fromKey(key: String?): ThemeMode = entries.firstOrNull { it.key == key } ?: System
    }
}