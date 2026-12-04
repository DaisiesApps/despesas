package ch.daisiesapps.despesas.ui.component

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ch.daisiesapps.despesas.R
import ch.daisiesapps.despesas.model.ExpenseWithCategory
import ch.daisiesapps.despesas.ui.common.colors
import ch.daisiesapps.despesas.ui.common.formatAmount
import ch.daisiesapps.despesas.ui.common.imageVector
import ch.daisiesapps.despesas.ui.common.label
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun ExpenseRow(
    item: ExpenseWithCategory,
    currency: String,
    showDivider: Boolean,
    toggleRead: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val expense = item.expense
    val category = item.category
    val isRead = expense.isRead
    var expanded by rememberSaveable(expense.id) { mutableStateOf(false) }

    val locale = LocalConfiguration.current.locales[0]
    val date = remember(expense.timestamp, locale) {
        Instant.ofEpochMilli(expense.timestamp)
            .atZone(ZoneId.systemDefault())
            .format(DateTimeFormatter.ofPattern("d MMM", locale))
    }
    val subtitle = if (expense.description.isBlank()) date else "$date · ${expense.description}"
    val categoryName = category?.label?.asString() ?: stringResource(R.string.category_unknown)
    val amountText = formatAmount(currency, expense.amountCents)

    val categoryColors = category?.color?.colors()
    val iconBackground by animateColorAsState(
        targetValue = if (isRead || categoryColors == null) MaterialTheme.colorScheme.surfaceVariant
        else categoryColors.container,
        label = "iconBackground",
    )
    val iconTint by animateColorAsState(
        targetValue = if (isRead || categoryColors == null) MaterialTheme.colorScheme.onSurfaceVariant
        else categoryColors.content,
        label = "iconTint",
    )
    val textColor by animateColorAsState(
        targetValue = if (isRead) MaterialTheme.colorScheme.onSurfaceVariant
        else MaterialTheme.colorScheme.onSurface,
        label = "textColor",
    )
    val decoration = if (isRead) TextDecoration.LineThrough else TextDecoration.None

    Column(
        modifier
            .fillMaxWidth()
            .animateContentSize()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(iconBackground),
                contentAlignment = Alignment.Center,
            ) {
                category?.let {
                    Icon(it.icon.imageVector, contentDescription = null, tint = iconTint)
                }
            }

            Column(Modifier.weight(1f)) {
                Text(
                    text = categoryName,
                    style = MaterialTheme.typography.bodyLarge,
                    color = textColor,
                    textDecoration = decoration,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = if (expanded) Int.MAX_VALUE else 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = amountText,
                style = MaterialTheme.typography.titleMedium,
                color = textColor,
                textDecoration = decoration,
                maxLines = 1,
            )
        }

        AnimatedVisibility(visible = expanded) {
            Row(
                modifier = Modifier.padding(start = 54.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (isRead) {
                    RowAction(Icons.AutoMirrored.Filled.Undo, R.string.mark_as_unread, toggleRead)
                    RowAction(
                        Icons.Default.Delete,
                        R.string.delete,
                        onDelete,
                        contentColor = MaterialTheme.colorScheme.error,
                    )
                } else {
                    RowAction(Icons.Default.Check, R.string.mark_as_read, toggleRead)
                    RowAction(Icons.Default.Edit, R.string.edit, onEdit)
                }
            }
        }

        if (showDivider) {
            HorizontalDivider(Modifier.padding(start = 54.dp))
        }
    }
}

@Composable
private fun RowAction(
    icon: ImageVector,
    @StringRes labelRes: Int,
    onClick: () -> Unit,
    contentColor: Color = MaterialTheme.colorScheme.primary,
) {
    TextButton(
        onClick = onClick,
        colors = ButtonDefaults.textButtonColors(contentColor = contentColor),
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(stringResource(labelRes))
    }
}
