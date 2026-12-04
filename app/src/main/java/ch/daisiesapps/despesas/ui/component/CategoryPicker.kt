package ch.daisiesapps.despesas.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ch.daisiesapps.despesas.R
import ch.daisiesapps.despesas.model.Category
import ch.daisiesapps.despesas.ui.common.UiText
import ch.daisiesapps.despesas.ui.common.colors
import ch.daisiesapps.despesas.ui.common.imageVector
import ch.daisiesapps.despesas.ui.common.info
import ch.daisiesapps.despesas.ui.common.label

private const val ROW_CATEGORIES = 4
private val RowBadgeSize = 52.dp
private val GridBadgeSize = 48.dp

@Composable
fun CategoryPicker(
    frequent: List<Category>,
    all: List<Category>,
    selected: Category?,
    onSelected: (Category) -> Unit,
    modifier: Modifier = Modifier,
    error: UiText? = null,
    openPickerOnStart: Boolean = false,
    onPickerClosed: () -> Unit = {}
) {
    var showAll by rememberSaveable { mutableStateOf(openPickerOnStart) }

    // Selected category first if it isn't a frequent one, so it stays visible
    val shown = remember(frequent, selected) {
        (listOfNotNull(selected?.takeIf { s -> frequent.none { it.id == s.id } }) + frequent)
            .take(ROW_CATEGORIES)
    }

    Column(modifier) {
        Text(
            text = stringResource(R.string.dialog_category_label),
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        if (all.isEmpty()) {
            // Categories not loaded yet: keep the same height to avoid a layout jump
            Spacer(Modifier.height(RowBadgeSize + 24.dp))
        } else {
            Row(Modifier.fillMaxWidth()) {
                shown.forEach { category ->
                    CategoryItem(
                        category = category,
                        selected = category.id == selected?.id,
                        badgeSize = RowBadgeSize,
                        onClick = { onSelected(category) },
                        modifier = Modifier.weight(1f),
                    )
                }
                // Keep "All" in the last slot even when there are fewer categories
                repeat(ROW_CATEGORIES - shown.size) { Spacer(Modifier.weight(1f)) }
                PickerItem(
                    label = stringResource(R.string.category_all),
                    selected = false,
                    badgeSize = RowBadgeSize,
                    icon = Icons.Default.Apps,
                    container = MaterialTheme.colorScheme.surfaceVariant,
                    content = MaterialTheme.colorScheme.onSurfaceVariant,
                    onClick = { showAll = true },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Text(
            text = error?.asString() ?: " ",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(top = 4.dp, start = 4.dp),
        )
    }

    if (showAll && all.isNotEmpty()) {
        CategoryGridDialog(
            categories = all,
            selectedId = selected?.id,
            onSelected = {
                showAll = false
                onSelected(it)
                onPickerClosed()
            },
            onDismiss = {
                showAll = false
                onPickerClosed()
            }
        )
    }
}

@Composable
private fun CategoryItem(
    category: Category,
    selected: Boolean,
    badgeSize: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
) {
    val colors = category.color.colors()
    PickerItem(
        label = category.label.asString(),
        selected = selected,
        badgeSize = badgeSize,
        icon = category.icon.imageVector,
        container = colors.container,
        content = colors.content,
        onClick = onClick,
        onLongClick = onLongClick,
        modifier = modifier,
    )
}

/** Round colored badge with a label below; selected badges get a ring around them. */
@Composable
private fun PickerItem(
    label: String,
    selected: Boolean,
    badgeSize: Dp,
    icon: ImageVector,
    container: Color,
    content: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(vertical = 4.dp, horizontal = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(badgeSize)
                .border(
                    width = 2.dp,
                    color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    shape = CircleShape,
                )
                .padding(4.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(container),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = content)
            }
        }

        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) MaterialTheme.colorScheme.onSurface
            else MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun CategoryGridDialog(
    categories: List<Category>,
    selectedId: String?,
    onSelected: (Category) -> Unit,
    onDismiss: () -> Unit
) {
    var infoCategoryId by rememberSaveable { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.category_all_title)) },
        text = {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 76.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(categories, key = { it.id }) { category ->
                    CategoryItem(
                        category = category,
                        selected = category.id == selectedId,
                        badgeSize = GridBadgeSize,
                        onClick = { onSelected(category) },
                        onLongClick = category.info?.let { { infoCategoryId = category.id } },
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )

    // Category information (on long click)
    val infoCategory = categories.firstOrNull { it.id == infoCategoryId }
    val infoText = infoCategory?.info?.asString()
    if (infoCategory != null && infoText != null) {
        AlertDialog(
            onDismissRequest = { infoCategoryId = null },
            icon = { Icon(infoCategory.icon.imageVector, contentDescription = null) },
            title = { Text(infoCategory.label.asString()) },
            text = { Text(infoText) },
            confirmButton = {
                TextButton(onClick = { infoCategoryId = null }) {
                    Text(stringResource(R.string.close))
                }
            },
        )
    }
}
