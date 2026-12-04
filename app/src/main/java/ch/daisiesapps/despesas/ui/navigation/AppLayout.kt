package ch.daisiesapps.despesas.ui.navigation

import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import ch.daisiesapps.despesas.R
import ch.daisiesapps.despesas.ui.expense.create.CreateExpenseContent
import ch.daisiesapps.despesas.ui.expense.list.ExpensesListScreen
import ch.daisiesapps.despesas.ui.settings.SettingsScreen
import kotlinx.serialization.Serializable

@Serializable
data object ExpenseList
@Serializable
data object CreateExpense
@Serializable
data class EditExpense(val id: String)
@Serializable
data object SettingsList

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppLayout() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination

    val isHome = destination == null || destination.hasRoute<ExpenseList>()

    val titleRes = when {
        destination?.hasRoute<ExpenseList>() == true -> R.string.expenses_title
        destination?.hasRoute<CreateExpense>() == true -> R.string.new_expense_title
        destination?.hasRoute<EditExpense>() == true -> R.string.edit_expense_title
        destination?.hasRoute<SettingsList>() == true -> R.string.settings_title
        else -> R.string.app_name
    }

    val formModifier = Modifier
        .padding(horizontal = 16.dp, vertical = 8.dp)
        .imePadding()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(titleRes),
                        fontWeight = if (isHome) FontWeight.SemiBold else null,
                    )
                },
                navigationIcon = {
                    if (!isHome) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.back)
                            )
                        }
                    }
                },
                actions = {
                    if (isHome) {
                        IconButton(onClick = {
                            navController.navigate(SettingsList) { launchSingleTop = true }
                        }) {
                            Icon(
                                Icons.Default.Settings,
                                contentDescription = stringResource(R.string.settings_description)
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = ExpenseList,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable<ExpenseList> {
                ExpensesListScreen(
                    onAddClick = { navController.navigate(CreateExpense) },
                    onEditClick = { id -> navController.navigate(EditExpense(id)) }
                )
            }
            composable<SettingsList> { SettingsScreen() }
            composable<CreateExpense> {
                CreateExpenseContent(
                    onDismiss = { navController.popBackStack() },
                    modifier = formModifier,
                )
            }
            composable<EditExpense> { entry ->
                CreateExpenseContent(
                    expenseId = entry.toRoute<EditExpense>().id,
                    onDismiss = { navController.popBackStack() },
                    modifier = formModifier,
                )
            }
        }
    }
}
