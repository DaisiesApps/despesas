package ch.daisiesapps.despesas.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ch.daisiesapps.despesas.R
import ch.daisiesapps.despesas.model.Category
import ch.daisiesapps.despesas.ui.common.UiText
import ch.daisiesapps.despesas.ui.common.colors
import ch.daisiesapps.despesas.ui.expense.create.CategoryEntryMode

@Composable
fun CategoryPicker(
    frequent: List<Category>,
    all: List<Category>,
    selected: Category?,
    onSelected: (Category) -> Unit,
    modifier: Modifier = Modifier,
    error: UiText? = null,
    mode: CategoryEntryMode = CategoryEntryMode.Browse,
    onPickerClosed: () -> Unit = {}
) {
    var showAll by rememberSaveable { mutableStateOf(mode.openPickerOnStart) }
    val errorText = error?.asString()

    val chips = remember(frequent, selected) {
        if (selected != null && frequent.none { it.id == selected.id }) {
            listOf(selected) + frequent
        } else {
            frequent
        }
    }

    Column(modifier) {
        when {
            // Categories not yet loaded
            mode.compactWhenSelected && all.isEmpty() -> Spacer(Modifier.height(48.dp))

            // "Widget" display
            mode.compactWhenSelected && selected != null -> SelectedCategoryRow(
                category = selected,
                onChange = { showAll = true }
            )

            else -> {
                Text(
                    text = stringResource(R.string.dialog_category_label),
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    chips.forEach { category ->
                        val colors = category.color.colors()

                        FilterChip(
                            selected = category.id == selected?.id,
                            onClick = { onSelected(category) },
                            label = { Text(category.name.asString()) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.container,
                                selectedLabelColor = colors.content,
                                selectedLeadingIconColor = colors.content,
                                iconColor = colors.content,
                            ),
                            leadingIcon = {
                                Icon(
                                    category.icon.imageVector,
                                    contentDescription = null,
                                    modifier = Modifier.size(FilterChipDefaults.IconSize)
                                )
                            }
                        )
                    }
                    AssistChip(
                        onClick = { showAll = true },
                        label = { Text(stringResource(R.string.category_all)) },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Apps,
                                contentDescription = null,
                                modifier = Modifier.size(FilterChipDefaults.IconSize)
                            )
                        }
                    )
                }

                Text(
                    text = errorText ?: " ",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 4.dp, start = 16.dp),
                )
            }
        }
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
private fun SelectedCategoryRow(
    category: Category,
    onChange: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        val colors = category.color.colors()

        FilterChip(
            selected = true,
            onClick = onChange,
            label = { Text(category.name.asString()) },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = colors.container,
                selectedLabelColor = colors.content,
                selectedLeadingIconColor = colors.content,
                iconColor = colors.content,
            ),
            leadingIcon = {
                Icon(
                    category.icon.imageVector,
                    contentDescription = null,
                    modifier = Modifier.size(FilterChipDefaults.IconSize),
                )
            },
        )
        TextButton(onClick = onChange) {
            Text(stringResource(R.string.change))
        }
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
                    val isSelected = category.id == selectedId

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .combinedClickable(
                                onClick = { onSelected(category) },
                                onLongClick = category.info?.let {
                                    {
                                        infoCategoryId = category.id
                                    }
                                }
                            )
                            .padding(vertical = 6.dp)
                    ) {
                        val colors = category.color.colors()

                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(colors.container)
                                .then(
                                    if (isSelected) Modifier.border(
                                        2.dp,
                                        MaterialTheme.colorScheme.primary,
                                        CircleShape
                                    )
                                    else Modifier
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = category.icon.imageVector,
                                contentDescription = null,
                                tint = colors.content,
                            )
                        }

                        Text(
                            text = category.name.asString(),
                            style = MaterialTheme.typography.labelMedium,
                            textAlign = TextAlign.Center,
                            maxLines = 2
                        )
                    }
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
            title = { Text(infoCategory.name.asString()) },
            text = { Text(infoText) },
            confirmButton = {
                TextButton(onClick = {
                    infoCategoryId = null
                }) { Text(stringResource(R.string.close)) }
            },
        )
    }
}