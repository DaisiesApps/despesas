package ch.daisiesapps.despesas.data.local

import ch.daisiesapps.despesas.data.local.entity.CategoryEntity
import ch.daisiesapps.despesas.data.local.entity.ExpenseEntity
import ch.daisiesapps.despesas.data.local.entity.ExpenseWithCategoryEntity
import ch.daisiesapps.despesas.model.Category
import ch.daisiesapps.despesas.model.CategoryColor
import ch.daisiesapps.despesas.model.CategoryIcon
import ch.daisiesapps.despesas.model.Expense
import ch.daisiesapps.despesas.model.ExpenseWithCategory

// Expense mappers
fun ExpenseEntity.toDomain() = Expense(id, categoryId, description, amountCents, timestamp, isRead)
fun Expense.toEntity() = ExpenseEntity(id, amountCents, description, categoryId, isRead, timestamp)

// Category mappers
fun CategoryEntity.toDomain() = Category(
    id = id,
    customName = name,
    icon = CategoryIcon.fromKey(iconKey),
    color = CategoryColor.fromKey(colorKey),
    position = position,
)

// ExpenseWithCategory mappers
fun ExpenseWithCategoryEntity.toDomain() = ExpenseWithCategory(
    expense = expense.toDomain(),
    category = category?.toDomain()
)
