package ch.daisiesapps.despesas.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import ch.daisiesapps.despesas.data.ExpenseRepository
import ch.daisiesapps.despesas.ui.components.ExpenseItem

@Preview
@Composable
private fun ExpenseListScreenPreview() {
    ExpenseListScreen()
}

@Composable
fun ExpenseListScreen() {
    val context = LocalContext.current
    var expenses by remember { mutableStateOf(ExpenseRepository.getExpenses(context)) }

    // Reload list every time this screen becomes visible
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                expenses = ExpenseRepository.getExpenses(context)
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val unreadExpenses = expenses.filter { !it.isRead }
    val readExpenses = expenses.filter { it.isRead }

    if (expenses.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.expenses_empty),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            item {
                Text(
                    text = stringResource(R.string.read_expenses),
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