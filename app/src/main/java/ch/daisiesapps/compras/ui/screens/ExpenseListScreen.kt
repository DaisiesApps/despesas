package ch.daisiesapps.compras.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import ch.daisiesapps.compras.R
import ch.daisiesapps.compras.data.Expense
import ch.daisiesapps.compras.data.ExpenseRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Preview()
@Composable()
fun ExpenseListScreenPreview() {
    ExpenseListScreen()
}

@Composable
fun ExpenseListScreen() {
    val context = LocalContext.current
    var expenses by remember { mutableStateOf(ExpenseRepository.getExpenses(context)) }

    // Recharge la liste à chaque fois que l'écran redevient visible (RESUME)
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

    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }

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
                    text = "Lues",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            if (unreadExpenses.isNotEmpty()) {
                items(unreadExpenses, key = { it.timestamp }) { expense ->
                    ExpenseItem(
                        expense = expense,
                        dateFormat = dateFormat,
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
                        text = "Aucune dépense non-lue"
                    )
                }
            }

            item {
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
            }

            if (readExpenses.isNotEmpty()) {
                item {
                    Text(
                        text = "Lues",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
                items(readExpenses, key = { it.timestamp }) { expense ->
                    ExpenseItem(
                        expense = expense,
                        dateFormat = dateFormat,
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
                        text = "Aucune dépense lue"
                    )
                }
            }
        }
    }
}

@Composable
fun ExpenseItem(
    expense: Expense,
    dateFormat: SimpleDateFormat,
    onMarkAsRead: (() -> Unit)?,
    onMarkAsUnread: (() -> Unit)?,
    onDelete: (() -> Unit)?
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    expense.category,
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (expense.isRead) TextDecoration.LineThrough else TextDecoration.None

                )
                Text(
                    dateFormat.format(Date(expense.timestamp)),
                    style = MaterialTheme.typography.bodySmall,
                    textDecoration = if (expense.isRead) TextDecoration.LineThrough else TextDecoration.None
                )
            }
            Text(
                stringResource(R.string.amount_display, expense.amount),
                style = MaterialTheme.typography.titleMedium
            )

            if (onMarkAsRead != null) {
                IconButton(onClick = onMarkAsRead) {
                    Icon(Icons.Default.Check, contentDescription = "Marquer comme lu")
                }
            }

            if (onMarkAsUnread != null) {
                IconButton(onClick = onMarkAsUnread) {
                    Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Marquer comme lu")
                }
            }

            if (onDelete != null) {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Marquer comme lu")
                }
            }
        }
    }
}