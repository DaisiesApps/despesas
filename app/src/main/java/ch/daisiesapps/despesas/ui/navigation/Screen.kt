package ch.daisiesapps.despesas.ui.navigation

import androidx.annotation.StringRes
import ch.daisiesapps.despesas.R

sealed class Screen(val route: String, @param:StringRes val titleRes: Int) {
    object Home : Screen("home", R.string.nav_home)
    object Settings : Screen("settings", R.string.nav_settings)
    object Add : Screen(route="add", R.string.nav_add)
}