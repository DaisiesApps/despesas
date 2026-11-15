package ch.daisiesapps.despesas.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import ch.daisiesapps.despesas.R
import ch.daisiesapps.despesas.data.repositories.ExpenseRepository
import ch.daisiesapps.despesas.ui.components.ExpenseItem
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

@Preview()
@Composable
fun ExpensesListScreenPreview() {
    ExpensesListScreen { }
}

@Composable
fun ExpensesListScreen(onAddClick: () -> Unit) {
    val context = LocalContext.current
    var currentMonth by remember { mutableStateOf(YearMonth.now()) }
    var expenses by remember { mutableStateOf(ExpenseRepository.getExpenses(context)) }

    LaunchedEffect(currentMonth) {
        expenses = ExpenseRepository.getExpensesForMonth(context, currentMonth)
    }

    // Reload list every time this screen becomes visible
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                expenses = ExpenseRepository.getExpensesForMonth(context, currentMonth)
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val formatter = remember { DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault()) }
    val currentMonthDisplay = currentMonth.format(formatter)
        .replaceFirstChar { it.uppercase() }

    val unreadExpenses = expenses.filter { !it.isRead }
    val readExpenses = expenses.filter { it.isRead }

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
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            contentPadding = innerPadding
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                ) {
                    IconButton(
                        onClick = { currentMonth = currentMonth.minusMonths(1) },
                        modifier = Modifier.align(Alignment.CenterStart)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ChevronLeft,
                            contentDescription = "Previous"
                        )
                    }

                    Text(
                        text = currentMonthDisplay,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.align(Alignment.Center)
                    )

                    IconButton(
                        onClick = { currentMonth = currentMonth.plusMonths(1) },
                        modifier = Modifier.align(Alignment.CenterEnd)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ChevronRight,
                            contentDescription = "Next"
                        )
                    }
                }
            }

            if (expenses.isEmpty()) {
                item {
                    Box(modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)){
                    Text(
                        text = stringResource(R.string.expenses_empty),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.Center)
                    )}
                }
            } else {
                item {
                    Text(
                        text = stringResource(R.string.unread_expenses),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                if (unreadExpenses.isNotEmpty()) {
                    items(unreadExpenses, key = { it.timestamp }) { expense ->
                        ExpenseItem(
                            expense = expense,
                            onMarkAsRead = {
                                ExpenseRepository.markAsRead(context, expense)
                                expenses = ExpenseRepository.getExpenses(context)
                            },
                            onMarkAsUnread = null,
                            onDelete = null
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
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                    items(readExpenses, key = { it.timestamp }) { expense ->
                        ExpenseItem(
                            expense = expense,
                            onMarkAsRead = null,
                            onMarkAsUnread = {
                                ExpenseRepository.markAsUnread(context, expense)
                                expenses = ExpenseRepository.getExpenses(context)
                            },
                            onDelete = {
                                ExpenseRepository.deleteExpense(context, expense)
                                expenses = ExpenseRepository.getExpenses(context)
                            },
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
    }
}