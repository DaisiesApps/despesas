package ch.daisiesapps.despesas.ui.component

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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

private val DayWidth = 20.dp
private val BadgeSize = 36.dp
private val ContentGap = 12.dp

@Composable
fun ExpenseRow(
    item: ExpenseWithCategory,
    currency: String,
    toggleRead: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val expense = item.expense
    val category = item.category
    val isRead = expense.isRead
    var expanded by rememberSaveable(expense.id) { mutableStateOf(false) }

    val day = remember(expense.timestamp) {
        Instant.ofEpochMilli(expense.timestamp).atZone(ZoneId.systemDefault()).dayOfMonth
    }
    val categoryName = category?.label?.asString() ?: stringResource(R.string.category_unknown)
    val details = if (expense.description.isBlank()) categoryName
    else "$categoryName · ${expense.description}"

    val categoryColors = category?.color?.colors()
    val badgeBackground by animateColorAsState(
        targetValue = if (isRead || categoryColors == null) MaterialTheme.colorScheme.surfaceVariant
        else categoryColors.container,
        label = "badgeBackground",
    )
    val badgeTint by animateColorAsState(
        targetValue = if (isRead || categoryColors == null) MaterialTheme.colorScheme.onSurfaceVariant
        else categoryColors.content,
        label = "badgeTint",
    )
    val contentAlpha by animateFloatAsState(if (isRead) 0.6f else 1f, label = "contentAlpha")
    val decoration = if (isRead) TextDecoration.LineThrough else TextDecoration.None

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            Modifier
                .clickable { expanded = !expanded }
                .animateContentSize()
                .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .alpha(contentAlpha),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(ContentGap),
                ) {
                    Text(
                        text = day.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        textDecoration = decoration,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.width(DayWidth),
                    )
                    Box(
                        modifier = Modifier
                            .size(BadgeSize)
                            .clip(CircleShape)
                            .background(badgeBackground),
                        contentAlignment = Alignment.Center,
                    ) {
                        category?.let {
                            Icon(
                                it.icon.imageVector,
                                contentDescription = categoryName,
                                tint = badgeTint,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    Text(
                        text = formatAmount(currency, expense.amountCents),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = decoration,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                if (isRead) {
                    RowAction(Icons.AutoMirrored.Filled.Undo, R.string.mark_as_unread, toggleRead)
                } else {
                    RowAction(Icons.Default.Check, R.string.mark_as_read, toggleRead)
                }
                RowAction(
                    Icons.Default.Delete,
                    R.string.delete,
                    onDelete,
                    tint = if (isRead) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                RowAction(Icons.Default.Edit, R.string.edit, onEdit)
            }

            AnimatedVisibility(visible = expanded) {
                Text(
                    text = details,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(
                        start = DayWidth + BadgeSize + ContentGap * 2,
                        end = 12.dp,
                        bottom = 6.dp,
                    ),
                )
            }
        }
    }
}

@Composable
private fun RowAction(
    icon: ImageVector,
    @StringRes labelRes: Int,
    onClick: () -> Unit,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    IconButton(onClick = onClick) {
        Icon(icon, contentDescription = stringResource(labelRes), tint = tint)
    }
}
