package ch.daisiesapps.despesas.data.repository

import ch.daisiesapps.despesas.data.local.dao.CategoryDao
import ch.daisiesapps.despesas.data.local.entity.CategoryEntity
import ch.daisiesapps.despesas.data.local.toDomain
import ch.daisiesapps.despesas.model.Category
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomCategoryRepository(private val dao: CategoryDao) : CategoryRepository {
    override suspend fun seedDefaultsIfEmpty() {
        if (dao.count() == 0) {
            dao.insertAll(
                listOf(
                    CategoryEntity("food", name = null, iconKey = "food", position = 1),
                    CategoryEntity("transport", name = null, iconKey = "transport", position = 2),
                    CategoryEntity("leisure", name = null, iconKey = "leisure", position = 3),
                    CategoryEntity("health", name = null, iconKey = "health", position = 4),
                    CategoryEntity("other", name = null, iconKey = "other", position = 5),
                )
            )
        }
    }

    override fun observeCategories(): Flow<List<Category>> = dao.observeAll().map { list ->
        list.map { it.toDomain() }
    }
}