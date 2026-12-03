package ch.daisiesapps.despesas.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Preview
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import ch.daisiesapps.despesas.R
import ch.daisiesapps.despesas.model.ExpenseWithCategory
import ch.daisiesapps.despesas.ui.common.colors
import java.time.Instant
import java.time.ZoneId

@Composable
fun ExpenseItem(
    item: ExpenseWithCategory,
    currency: String,
    toggleRead: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isRead = item.expense.isRead
    val hasDescription = item.expense.description.isNotBlank()

    var expanded by rememberSaveable(item.expense.id) { mutableStateOf(false) }

    val day = remember(item.expense.timestamp) {
        Instant.ofEpochMilli(item.expense.timestamp)
            .atZone(ZoneId.systemDefault())
            .dayOfMonth
    }

    val categoryColors = item.category?.color?.colors()
    val iconBackground by animateColorAsState(
        targetValue = when {
            isRead -> MaterialTheme.colorScheme.surfaceVariant
            categoryColors != null -> categoryColors.container
            else -> MaterialTheme.colorScheme.primaryContainer
        },
        label = "iconBackground",
    )
    val iconTint by animateColorAsState(
        targetValue = when {
            isRead -> MaterialTheme.colorScheme.onSurfaceVariant
            categoryColors != null -> categoryColors.content
            else -> MaterialTheme.colorScheme.onPrimaryContainer
        },
        label = "iconTint",
    )
    val textColor by animateColorAsState(
        targetValue = if (isRead) MaterialTheme.colorScheme.onSurfaceVariant
        else MaterialTheme.colorScheme.onSurface,
        label = "textColor",
    )
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "chevronRotation",
    )
    val textDecoration = if (isRead) TextDecoration.LineThrough else TextDecoration.None

    Card(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = hasDescription) { expanded = !expanded }
                .padding(12.dp, 4.dp, 8.dp, 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = day.toString(),
                style = MaterialTheme.typography.titleMedium,
                color = textColor,
                textDecoration = textDecoration,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(24.dp)
            )

            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(iconBackground),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.category?.icon?.imageVector ?: Icons.Default.Preview,
                    contentDescription = null,
                    tint = iconTint, // TODO - Each category icon has a different background color
                    modifier = Modifier.size(16.dp)
                )
            }

            Text(
                text = stringResource(R.string.amount_display, currency, item.expense.amount),
                style = MaterialTheme.typography.titleMedium,
                color = textColor,
                textDecoration = textDecoration,
                maxLines = 1,
                modifier = Modifier.weight(1f)
            )

            Crossfade(targetState = isRead, label = "actions") { read ->
                Row {
                    if (read) {
                        IconButton(onClick = toggleRead, modifier = Modifier.size(36.dp)) {
                            Icon(
                                Icons.AutoMirrored.Filled.Undo,
                                contentDescription = stringResource(R.string.mark_as_unread),
                            )
                        }
                        IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = stringResource(R.string.delete),
                                tint = MaterialTheme.colorScheme.error,
                            )
                        }
                    } else {
                        IconButton(onClick = toggleRead, modifier = Modifier.size(36.dp)) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = stringResource(R.string.mark_as_read),
                            )
                        }
                        IconButton(onClick = onEdit, modifier = Modifier.size(36.dp)) {
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = stringResource(R.string.edit),
                            )
                        }
                    }
                }
            }

            if (hasDescription) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = stringResource(
                        if (expanded) R.string.hide_description else R.string.show_description
                    ),
                    modifier = Modifier
                        .size(28.dp)
                        .rotate(chevronRotation),
                )
            } else {
                Spacer(Modifier.size(28.dp))
            }
        }

        AnimatedVisibility(visible = expanded && hasDescription) {
            Text(
                text = item.expense.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textDecoration = textDecoration,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
            )
        }

    }
}