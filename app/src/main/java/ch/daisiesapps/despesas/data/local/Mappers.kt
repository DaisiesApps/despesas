package ch.daisiesapps.despesas.data.local

import ch.daisiesapps.despesas.R
import ch.daisiesapps.despesas.data.local.entity.CategoryEntity
import ch.daisiesapps.despesas.data.local.entity.ExpenseEntity
import ch.daisiesapps.despesas.model.Category
import ch.daisiesapps.despesas.model.CategoryIcon
import ch.daisiesapps.despesas.model.Expense
import ch.daisiesapps.despesas.ui.common.UiText

private val defaultCategoryNames = mapOf(
    "food" to R.string.category_food,
    "transport" to R.string.category_transport,
    "leisure" to R.string.category_leisure,
    "health" to R.string.category_health,
    "other" to R.string.category_other,
)

fun ExpenseEntity.toDomain() = Expense(id, categoryId, description, amount, timestamp, isRead)
fun Expense.toEntity() = ExpenseEntity(id, categoryId, description, amount, timestamp, isRead)

fun CategoryEntity.toDomain() = Category(
    id = id,
    name = name?.let { UiText.Plain(it) }
        ?: UiText.Res(defaultCategoryNames[id] ?: R.string.category_other),
    icon = CategoryIcon.fromKey(iconKey),
    position = position
)

fun Category.toEntity() = CategoryEntity(
    id = id,
    name = when (val n = name) {
        is UiText.Plain -> n.value
        is UiText.Res -> null
    },
    iconKey = icon.key,
    position = position
)