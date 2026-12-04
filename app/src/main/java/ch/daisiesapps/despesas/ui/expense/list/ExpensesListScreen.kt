package ch.daisiesapps.despesas.ui.expense.list

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ch.daisiesapps.despesas.R
import ch.daisiesapps.despesas.model.Expense
import ch.daisiesapps.despesas.model.ExpenseWithCategory
import ch.daisiesapps.despesas.ui.common.formatAmount
import ch.daisiesapps.despesas.ui.component.ExpenseRow
import ch.daisiesapps.despesas.ui.component.MonthSelector
import ch.daisiesapps.despesas.ui.component.MonthSummary
import org.koin.androidx.compose.koinViewModel

@Composable
fun ExpensesListScreen(
    viewModel: ExpenseListViewModel = koinViewModel(),
    onAddClick: () -> Unit,
    onEditClick: (String) -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val errorText = state.error?.asString()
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
    val listState = rememberLazyListState()
    val fabExpanded by remember { derivedStateOf { listState.firstVisibleItemIndex == 0 } }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddClick,
                expanded = fabExpanded,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text(stringResource(R.string.add_expense)) }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(Modifier.padding(innerPadding)) {
            MonthSelector(
                currentMonth = state.month,
                nextMonth = { onEvent(ExpenseListEvent.NextMonth) },
                previousMonth = { onEvent(ExpenseListEvent.PreviousMonth) },
            )

            when {
                state.isLoading -> Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center,
                ) { CircularProgressIndicator() }

                state.isEmpty -> EmptyList()

                else -> ExpensesList(
                    unread = state.unread,
                    read = state.read,
                    currency = state.currency,
                    toggleRead = { onEvent(ExpenseListEvent.ToggleRead(it)) },
                    delete = { onEvent(ExpenseListEvent.DeleteRequested(it)) },
                    edit = onEditClick,
                    listState = listState,
                    modifier = Modifier.weight(1f),
                    header = {
                        MonthSummary(
                            totalCents = state.totalCents,
                            count = state.count,
                            currency = state.currency,
                            breakdown = state.breakdown
                        )
                    }
                )
            }

            state.toDelete?.let { expense ->
                DeleteExpenseDialog(expense, state.currency, onEvent)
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
    listState: LazyListState,
    modifier: Modifier = Modifier,
    header: @Composable () -> Unit = {}
) {
    LazyColumn(
        state = listState,
        modifier = modifier,
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 96.dp),
    ) {
        item(key = "summary") {
            header()
        }

        expenseSection(
            key = "unread",
            titleRes = R.string.unread_expenses,
            emptyRes = R.string.no_unread_expense,
            items = unread,
            currency = currency,
            toggleRead = toggleRead,
            delete = delete,
            edit = edit,
        )

        expenseSection(
            key = "read",
            titleRes = R.string.read_expenses,
            emptyRes = R.string.no_read_expense,
            items = read,
            currency = currency,
            toggleRead = toggleRead,
            delete = delete,
            edit = edit,
        )
    }
}

private fun LazyListScope.expenseSection(
    key: String,
    @StringRes titleRes: Int,
    @StringRes emptyRes: Int,
    items: List<ExpenseWithCategory>,
    currency: String,
    toggleRead: (String) -> Unit,
    delete: (Expense) -> Unit,
    edit: (String) -> Unit,
) {
    item(key = "header-$key") {
        SectionTitle(titleRes, Modifier.padding(top = 24.dp, bottom = 4.dp))
    }

    if (items.isEmpty()) {
        item(key = "empty-$key") {
            SectionTitle(emptyRes, Modifier.padding(vertical = 8.dp))
        }
    }

    itemsIndexed(items, key = { _, item -> item.expense.id }) { index, item ->
        ExpenseRow(
            item = item,
            currency = currency,
            showDivider = index < items.lastIndex,
            toggleRead = { toggleRead(item.expense.id) },
            onEdit = { edit(item.expense.id) },
            onDelete = { delete(item.expense) },
            modifier = Modifier.animateItem()
        )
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
        icon = { Icon(Icons.Default.Delete, contentDescription = null) },
        title = { Text(stringResource(R.string.delete_expense_title)) },
        text = {
            Text(
                stringResource(
                    R.string.delete_expense_message,
                    formatAmount(currency, expense.amountCents),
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
