package ch.daisiesapps.despesas.data.repositories

import ch.daisiesapps.despesas.data.daos.CategoryDao
import ch.daisiesapps.despesas.data.entities.CategoryEntity
import ch.daisiesapps.despesas.data.models.Category
import ch.daisiesapps.despesas.ui.CategoryIcon
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomCategoryRepository(private val dao: CategoryDao) : CategoryRepository {
    private val defaultCategories = listOf(
        Category("food", "Alimentation", CategoryIcon.Food),
        Category("transport", "Transport", CategoryIcon.Transport),
        Category("leisure", "Loisirs", CategoryIcon.Leisure),
        Category("shopping", "Shopping", CategoryIcon.Shopping),
        Category("health", "Santé", CategoryIcon.Health),
        Category("other", "Autre", CategoryIcon.Other),
    )

    override suspend fun seedDefaultsIfEmpty() {
        if (dao.count() == 0) {
            dao.insertAll(defaultCategories.map { it.toEntity() })
        }
    }

    override fun observeCategories(): Flow<List<Category>> = dao.observeAll().map { list -> list.map { it.toDomain() } }
}

fun CategoryEntity.toDomain() = Category(id, name, CategoryIcon.fromKey(iconKey))

fun Category.toEntity() = CategoryEntity(
    id = id,
    name = name,
    iconKey = icon.key,
)