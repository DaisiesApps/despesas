package ch.daisiesapps.despesas.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ch.daisiesapps.despesas.R
import ch.daisiesapps.despesas.data.models.Expense
import ch.daisiesapps.despesas.data.enums.SettingsKeys
import ch.daisiesapps.despesas.data.repositories.SettingsRepository
import java.util.Calendar

@Preview(widthDp = 500)
@Composable
private fun ExpenseItemPreview() {
    val expense = remember { Expense("category", "description", 12.35, 12567000L, false) }
    ExpenseItem(expense, {}, {}, {})
}

@Composable
fun ExpenseItem(
    expense: Expense,
    onMarkAsRead: (() -> Unit)?,
    onMarkAsUnread: (() -> Unit)?,
    onDelete: (() -> Unit)?
) {
    val context = LocalContext.current
    val calendar = Calendar.getInstance().apply {
        timeInMillis = expense.timestamp
    }
    val day = calendar.get(Calendar.DAY_OF_MONTH)
    //val month = calendar.get(Calendar.MONTH) + 1

    val currency = SettingsRepository.getString(context, SettingsKeys.CURRENCY)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(
                        modifier = Modifier.padding(start = 6.dp, end = 24.dp),
                        verticalArrangement = Arrangement.SpaceAround,
                    ) {
                        Text(
                            day.toString(),
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {

                            Column(modifier = Modifier.padding(end = 12.dp)) {
                                Text(
                                    expense.category,
                                    style = MaterialTheme.typography.titleMedium,
                                    textDecoration = if (expense.isRead) TextDecoration.LineThrough else TextDecoration.None
                                )
                            }
                            Column {
                                Text(
                                    stringResource(
                                        R.string.amount_display,
                                        currency,
                                        expense.amount
                                    ),
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }
                        Row {
                            Text(
                                expense.description,
                                style = MaterialTheme.typography.bodySmall,
                                textDecoration = if (expense.isRead) TextDecoration.LineThrough else TextDecoration.None
                            )
                        }
                    }
                }
            }

            Column {
                Row {
                    if (onMarkAsRead != null) {
                        IconButton(onClick = onMarkAsRead) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = stringResource(R.string.mark_as_read)
                            )
                        }
                    }

                    if (onMarkAsUnread != null) {
                        IconButton(onClick = onMarkAsUnread) {
                            Icon(
                                Icons.AutoMirrored.Filled.Undo, contentDescription = stringResource(
                                    R.string.mark_as_unread
                                )
                            )
                        }
                    }

                    if (onDelete != null) {
                        IconButton(onClick = onDelete) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = stringResource(R.string.delete)
                            )
                        }
                    }
                }
            }
        }
    }
}