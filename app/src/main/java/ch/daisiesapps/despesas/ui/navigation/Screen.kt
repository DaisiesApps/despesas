package ch.daisiesapps.compras.ui.navigation

import androidx.annotation.StringRes
import ch.daisiesapps.compras.R

sealed class Screen(val route: String, @param:StringRes val titleRes: Int) {
    object Home : Screen("Home", R.string.nav_home)
    object Settings : Screen("settings", R.string.nav_settings)
}