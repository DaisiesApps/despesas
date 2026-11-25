package ch.daisiesapps.despesas.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ch.daisiesapps.despesas.R
import ch.daisiesapps.despesas.data.events.ExpenseListEvent
import ch.daisiesapps.despesas.data.models.Expense
import ch.daisiesapps.despesas.data.viewModels.ExpenseListViewModel
import ch.daisiesapps.despesas.ui.components.ExpenseItem
import ch.daisiesapps.despesas.ui.components.MonthSelector
import org.koin.androidx.compose.koinViewModel
import java.time.YearMonth

@Preview
@Composable
fun ExpensesListScreenPreview() {
    ExpensesListScreen { }
}

@Composable
fun ExpensesListScreen(
    viewModel: ExpenseListViewModel = koinViewModel(),
    onAddClick: () -> Unit
) {
    var currentMonth by remember { mutableStateOf(YearMonth.now()) }
    val snackbarHostState = remember { SnackbarHostState() }
    val state by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick,
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Previous"
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            MonthSelector(
                currentMonth,
                { currentMonth = currentMonth.minusMonths(1) },
                { currentMonth = currentMonth.plusMonths(1) }
            )

            when {
                state.isLoading -> CircularProgressIndicator()
                state.expenses.isEmpty() -> EmptyList()
                else -> ExpensesList(
                    innerPadding,
                    state.expenses,
                    toggleRead = { expense ->
                        viewModel.onEvent(ExpenseListEvent.ToggleRead(expense))
                    },
                    delete = { expense ->
                        viewModel.onEvent(ExpenseListEvent.DeleteRequested(expense))
                    }
                )
            }

            state.toDelete?.let { expense ->
                AlertDialog(
                    onDismissRequest = { viewModel.onEvent(ExpenseListEvent.DeleteCancelled) },
                    icon = {
                        Icon(Icons.Default.Delete, contentDescription = null)
                    },
                    title = {
                        Text(stringResource(R.string.delete_expense_title))
                    },
                    text = {
                        Text(
                            stringResource(
                                R.string.delete_expense_message,
                                "CHF",
                                expense.amount,
                            )
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = { viewModel.onEvent(ExpenseListEvent.DeleteConfirmed) }) {
                            Text(stringResource(R.string.delete))
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { viewModel.onEvent(ExpenseListEvent.DeleteCancelled) }) {
                            Text(stringResource(R.string.cancel))
                        }
                    }
                )
            }

            state.error?.let { message ->
                LaunchedEffect(message) {
                    snackbarHostState.showSnackbar(message)
                    viewModel.onEvent(ExpenseListEvent.ErrorDismissed)
                }
            }
        }
    }
}

@Composable
fun EmptyList() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(R.string.expenses_empty),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.Center)
        )
    }
}

@Composable
fun ExpensesList(
    padding: PaddingValues,
    expenses: List<Expense>,
    toggleRead: (expense: Expense) -> Unit,
    delete: (expense: Expense) -> Unit
) {
    val unreadExpenses = expenses.filter { !it.isRead }
    val readExpenses = expenses.filter { it.isRead }

    LazyColumn(
        contentPadding = padding,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (unreadExpenses.isNotEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.unread_expenses),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            items(unreadExpenses, key = { it.timestamp }) { expense ->
                ExpenseItem(
                    expense = expense,
                    toggleRead = { toggleRead(expense) },
                    onDelete = { delete(expense) },
                    onEdit = {},
                    currency = "CHF",
                    modifier = Modifier.animateItem()
                )
            }
        } else {
            item {
                Text(
                    text = stringResource(R.string.no_unread_expense)
                )
            }
        }

        item {
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
        }

        if (readExpenses.isNotEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.read_expenses),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            items(readExpenses, key = { it.timestamp }) { expense ->
                ExpenseItem(
                    expense = expense,
                    toggleRead = { toggleRead(expense) },
                    onDelete = { delete(expense) },
                    onEdit = {},
                    currency = "CHF",
                    modifier = Modifier.animateItem()
                )
            }
        } else {
            item {
                Text(
                    text = stringResource(R.string.no_read_expense)
                )
            }
        }
    }
}