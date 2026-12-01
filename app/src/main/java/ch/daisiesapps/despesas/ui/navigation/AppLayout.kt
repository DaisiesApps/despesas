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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import ch.daisiesapps.despesas.R
import ch.daisiesapps.despesas.ui.expense.create.CreateExpenseContent
import ch.daisiesapps.despesas.ui.expense.list.ExpensesListScreen
import ch.daisiesapps.despesas.ui.settings.SettingsScreen
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlin.reflect.KClass

@Serializable
data object ExpenseList
@Serializable
data object CreateExpense
@Serializable
data class EditExpense(val id: String)
@Serializable
data object SettingsList

private data class TopLevelDestination(
    val route: Any,
    val routeClass: KClass<*>,
    @StringRes val titleRes: Int,
    val icon: ImageVector,
)

private val topLevelDestinations = listOf(
    TopLevelDestination(ExpenseList, ExpenseList::class, R.string.nav_home, Icons.Default.Home),
    TopLevelDestination(
        SettingsList,
        SettingsList::class,
        R.string.nav_settings,
        Icons.Default.Settings
    ),
)

@Composable
@Preview
fun AppLayoutPreview() {
    AppLayout()
}

@Composable
fun AppLayout() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val titleRes = when {
        destination?.hasRoute<ExpenseList>() == true -> R.string.expenses_title
        destination?.hasRoute<CreateExpense>() == true -> R.string.new_expense_title
        destination?.hasRoute<EditExpense>() == true -> R.string.edit_expense_title
        destination?.hasRoute<SettingsList>() == true -> R.string.settings_title
        else -> R.string.app_name
    }

    val isTopLevel = topLevelDestinations.any { destination?.hasRoute(it.routeClass) == true }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(modifier = Modifier.height(12.dp))
                topLevelDestinations.forEach { item ->
                    NavigationDrawerItem(
                        label = { Text(stringResource(item.titleRes)) },
                        icon = { Icon(item.icon, contentDescription = null) },
                        selected = destination?.hasRoute(item.routeClass) == true,
                        onClick = {
                            navController.navigate(item.route) {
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
                        Text(stringResource(titleRes))
                    },
                    navigationIcon = {
                        if (isTopLevel) {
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
                                    contentDescription = stringResource(R.string.back)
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
                    ExpensesListScreen(onAddClick = {}, onEditClick = {})
                }
            } else {
                AppNavHost(navController, Modifier.padding(innerPadding))
            }
        }
    }
}

@Composable
private fun AppNavHost(navController: NavHostController, modifier: Modifier = Modifier) {
    NavHost(
        navController = navController,
        startDestination = ExpenseList,
        modifier = modifier
    ) {
        composable<ExpenseList> {
            ExpensesListScreen(
                onAddClick = {
                    navController.navigate(CreateExpense)
                },
                onEditClick = { id ->
                    navController.navigate(EditExpense(id))
                }
            )
        }
        composable<SettingsList> { SettingsScreen() }
        composable<CreateExpense> {
            CreateExpenseContent(
                expenseId = null,
                onSaved = { navController.popBackStack() },
                autoFocus = true,
                modifier = Modifier.padding(16.dp)
            )
        }
        composable<EditExpense> { entry ->
            CreateExpenseContent(
                expenseId = entry.toRoute<EditExpense>().id,
                onSaved = { navController.popBackStack() },
                autoFocus = true,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}