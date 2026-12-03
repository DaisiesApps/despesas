package ch.daisiesapps.despesas.data.local

import ch.daisiesapps.despesas.R
import ch.daisiesapps.despesas.data.local.entity.CategoryEntity
import ch.daisiesapps.despesas.data.local.entity.ExpenseEntity
import ch.daisiesapps.despesas.data.local.entity.ExpenseWithCategoryEntity
import ch.daisiesapps.despesas.model.Category
import ch.daisiesapps.despesas.model.CategoryIcon
import ch.daisiesapps.despesas.model.Expense
import ch.daisiesapps.despesas.model.ExpenseWithCategory
import ch.daisiesapps.despesas.ui.common.CategoryColor
import ch.daisiesapps.despesas.ui.common.UiText

private val defaultCategoryNames = mapOf(
    "food" to R.string.category_food,
    "transport" to R.string.category_transport,
    "home" to R.string.category_home,
    "shopping" to R.string.category_shopping,
    "health" to R.string.category_health,
    "leisure" to R.string.category_leisure,
    "travel" to R.string.category_travel,
    "education" to R.string.category_education,
    "gifts" to R.string.category_gifts,
    "pets" to R.string.category_pets,
    "clothing" to R.string.category_clothing,
    "energy" to R.string.category_energy,
    "phone" to R.string.category_phone,
    "bills" to R.string.category_bills,
    "other" to R.string.category_other,
)

private val defaultCategoryInfo = mapOf(
    "food" to R.string.category_food_info,
    "transport" to R.string.category_transport_info,
    "home" to R.string.category_home_info,
    "shopping" to R.string.category_shopping_info,
    "health" to R.string.category_health_info,
    "leisure" to R.string.category_leisure_info,
    "travel" to R.string.category_travel_info,
    "education" to R.string.category_education_info,
    "gifts" to R.string.category_gifts_info,
    "pets" to R.string.category_pets_info,
    "clothing" to R.string.category_clothing_info,
    "energy" to R.string.category_energy_info,
    "phone" to R.string.category_phone_info,
    "bills" to R.string.category_bills_info,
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
    color = CategoryColor.fromKey(colorKey),
    position = position,
    info = defaultCategoryInfo[id]?.let { UiText.Res(it) },
)

fun Category.toEntity() = CategoryEntity(
    id = id,
    name = when (val n = name) {
        is UiText.Plain -> n.value
        is UiText.Res -> null
    },
    iconKey = icon.key,
    colorKey = color.key,
    position = position
)

// ExpenseWithCategory mappers
fun ExpenseWithCategoryEntity.toDomain() = ExpenseWithCategory(
    expense = expense.toDomain(),
    category = category?.toDomain()
)