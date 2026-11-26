package ch.daisiesapps.despesas.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import ch.daisiesapps.despesas.R
import ch.daisiesapps.despesas.ui.expense.create.CreateExpenseScreen
import ch.daisiesapps.despesas.ui.expense.list.ExpensesListScreen
import ch.daisiesapps.despesas.ui.settings.SettingsScreen
import kotlinx.coroutines.launch

@Composable
@Preview
fun AppLayoutPreview() {
    AppLayout()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppLayout() {
    val navController = rememberNavController()

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val drawerItems = listOf(Screen.Home, Screen.Settings)
    val drawerIcons = listOf(Icons.Default.Home, Icons.Default.Settings)

    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    val mainRoutes = setOf(Screen.Home.route, Screen.Settings.route)

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(modifier = Modifier.height(12.dp))
                drawerItems.forEachIndexed { index, screen ->
                    NavigationDrawerItem(
                        label = { Text(stringResource(screen.titleRes)) },
                        icon = { Icon(drawerIcons[index], contentDescription = null) },
                        selected = currentRoute == screen.route,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                            scope.launch { drawerState.close() }
                        },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(titleFor(currentRoute))
                    },
                    navigationIcon = {
                        if (currentRoute in mainRoutes) {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(
                                    Icons.Default.Menu,
                                    contentDescription = stringResource(R.string.menu_description)
                                )
                            }
                        } else {
                            IconButton(onClick = { navController.popBackStack() }) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = stringResource(R.string.back) // TODO - Put in resources
                                )
                            }
                        }
                    }
                )
            }
        ) { innerPadding ->
            if (LocalInspectionMode.current) {
                Column(
                    modifier = Modifier.padding(innerPadding)
                ) {
                    ExpensesListScreen { }
                }
            } else {
                NavHost(
                    navController = navController,
                    startDestination = Screen.Home.route,
                    modifier = Modifier.padding(innerPadding)
                ) {
                    composable(Screen.Home.route) {
                        ExpensesListScreen(
                            onAddClick = {
                                navController.navigate(Screen.Add.route)
                            }
                        )
                    }
                    composable(Screen.Settings.route) { SettingsScreen() }
                    composable(Screen.Add.route) {
                        CreateExpenseScreen(
                            onDismiss = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun titleFor(route: String?) = when (route) {
    Screen.Home.route -> stringResource(R.string.nav_home)
    Screen.Settings.route -> stringResource(R.string.nav_settings)
    Screen.Add.route -> stringResource(R.string.nav_add)
    else -> ""
}

sealed class Screen(val route: String, @param:StringRes val titleRes: Int) {
    object Home : Screen("home", R.string.nav_home)
    object Settings : Screen("settings", R.string.nav_settings)
    object Add : Screen(route="add", R.string.nav_add)
}