package ch.daisiesapps.despesas.data.local

import ch.daisiesapps.despesas.R
import ch.daisiesapps.despesas.data.local.entity.CategoryEntity
import ch.daisiesapps.despesas.data.local.entity.ExpenseEntity
import ch.daisiesapps.despesas.data.local.entity.ExpenseWithCategoryEntity
import ch.daisiesapps.despesas.model.Category
import ch.daisiesapps.despesas.model.CategoryIcon
import ch.daisiesapps.despesas.model.Expense
import ch.daisiesapps.despesas.model.ExpenseWithCategory
import ch.daisiesapps.despesas.ui.common.UiText

private val defaultCategoryNames = mapOf(
    "food" to R.string.category_food,
    "transport" to R.string.category_transport,
    "leisure" to R.string.category_leisure,
    "health" to R.string.category_health,
    "other" to R.string.category_other,
)

private val defaultCategoryInfo = mapOf(
    "food" to R.string.category_food_info,
    "transport" to R.string.category_transport_info,
    "leisure" to R.string.category_leisure_info,
    "health" to R.string.category_health_info,
    "other" to R.string.category_other_info,
)

// Expense mappers
fun ExpenseEntity.toDomain() = Expense(id, categoryId, description, amount, timestamp, isRead)
fun Expense.toEntity() = ExpenseEntity(id, amount, description, categoryId, isRead, timestamp)

// Category mappers
fun CategoryEntity.toDomain() = Category(
    id = id,
    name = name?.let { UiText.Plain(it) }
        ?: UiText.Res(defaultCategoryNames[id] ?: R.string.category_other),
    icon = CategoryIcon.fromKey(iconKey),
    position = position,
    info = defaultCategoryInfo[id]?.let { UiText.Res(it) }
)

// ExpenseWithCategory mappers
fun ExpenseWithCategoryEntity.toDomain() = ExpenseWithCategory(
    expense = expense.toDomain(),
    category = category?.toDomain()
)