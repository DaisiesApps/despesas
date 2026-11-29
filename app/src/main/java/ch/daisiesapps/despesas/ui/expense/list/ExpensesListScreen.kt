package ch.daisiesapps.despesas.ui.expense.list

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ch.daisiesapps.despesas.R
import ch.daisiesapps.despesas.model.Expense
import ch.daisiesapps.despesas.model.ExpenseWithCategory
import ch.daisiesapps.despesas.ui.component.ExpenseItem
import ch.daisiesapps.despesas.ui.component.MonthSelector
import org.koin.androidx.compose.koinViewModel

@Preview
@Composable
fun ExpensesListScreenPreview() {
    ExpensesListScreen(
        onAddClick = {},
        onEditClick = {}
    )
}

@Composable
fun ExpensesListScreen(
    viewModel: ExpenseListViewModel = koinViewModel(),
    onAddClick: () -> Unit,
    onEditClick: (String) -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val errorText = state.error
    LaunchedEffect(errorText) {
        errorText?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.onEvent(ExpenseListEvent.ErrorDismissed)
        }
    }

    ExpensesListContent(state, snackbarHostState, viewModel::onEvent, onAddClick, onEditClick)
}

@Composable
fun ExpensesListContent(
    state: ExpenseListUiState,
    snackbarHostState: SnackbarHostState,
    onEvent: (ExpenseListEvent) -> Unit,
    onAddClick: () -> Unit,
    onEditClick: (String) -> Unit
) {
    Scaffold(
        contentWindowInsets = WindowInsets(0),
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick,
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = stringResource(R.string.new_expense)
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier.padding(innerPadding)
        ) {
            val currency = "CHF" // TODO - Get from repository

            MonthSelector(
                state.month,
                { onEvent(ExpenseListEvent.NextMonth) },
                { onEvent(ExpenseListEvent.PreviousMonth) }
            )

            when {
                state.isLoading -> CircularProgressIndicator()
                state.isEmpty -> EmptyList()
                else -> ExpensesList(
                    unread = state.unread,
                    read = state.read,
                    currency = currency,
                    toggleRead = { onEvent(ExpenseListEvent.ToggleRead(it)) },
                    delete = { onEvent(ExpenseListEvent.DeleteRequested(it)) },
                    edit = onEditClick
                )
            }

            state.toDelete?.let { expense ->
                DeleteExpenseDialog(expense, currency, onEvent)
            }

            state.error?.let { message ->
                LaunchedEffect(message) {
                    snackbarHostState.showSnackbar(message)
                    onEvent(ExpenseListEvent.ErrorDismissed)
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
    unread: List<ExpenseWithCategory>,
    read: List<ExpenseWithCategory>,
    currency: String,
    toggleRead: (String) -> Unit,
    delete: (Expense) -> Unit,
    edit: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "header-unread") {
            SectionTitle(R.string.unread_expenses)
        }

        if (unread.isEmpty()) {
            item(key = "empty-unread") {
                SectionTitle(R.string.no_unread_expense)
            }
        }

        items(unread, key = { it.expense.id }) { item ->
            ExpenseItem(
                item = item,
                toggleRead = { toggleRead(item.expense.id) },
                onDelete = { delete(item.expense) },
                onEdit = { edit(item.expense.id) },
                currency = currency,
                modifier = Modifier.animateItem()
            )
        }

        item(key = "divider") {
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
        }

        item(key = "header-read") {
            SectionTitle(R.string.read_expenses)
        }

        if (read.isEmpty()) {
            item(key = "empty-read") {
                Text(
                    text = stringResource(R.string.no_read_expense)
                )
            }
        }

        items(read, key = { it.expense.id }) { item ->
            ExpenseItem(
                item = item,
                toggleRead = { toggleRead(item.expense.id) },
                onDelete = { delete(item.expense) },
                onEdit = { edit(item.expense.id) },
                currency = currency,
                modifier = Modifier.animateItem()
            )
        }

    }
}

@Composable
private fun SectionTitle(
    @StringRes titleRes: Int,
    modifier: Modifier = Modifier,
) {
    Text(
        text = stringResource(titleRes),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier,
    )
}

@Composable
fun DeleteExpenseDialog(
    expense: Expense,
    currency: String,
    onEvent: (ExpenseListEvent) -> Unit,
) {
    AlertDialog(
        onDismissRequest = { onEvent(ExpenseListEvent.DeleteCancelled) },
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
                    currency,
                    expense.amount,
                )
            )
        },
        confirmButton = {
            TextButton(onClick = { onEvent(ExpenseListEvent.DeleteConfirmed) }) {
                Text(stringResource(R.string.delete))
            }
        },
        dismissButton = {
            TextButton(onClick = { onEvent(ExpenseListEvent.DeleteCancelled) }) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}
