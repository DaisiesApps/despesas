package ch.daisiesapps.despesas.data.repository

import ch.daisiesapps.despesas.data.local.DefaultCategory
import ch.daisiesapps.despesas.data.local.dao.CategoryDao
import ch.daisiesapps.despesas.data.local.toDomain
import ch.daisiesapps.despesas.model.Category
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomCategoryRepository(private val dao: CategoryDao) : CategoryRepository {
    override suspend fun seedDefaultsIfEmpty() {
        if (dao.count() == 0) {
            dao.insertAll(DefaultCategory.entries.map { it.toEntity() })
        }
    }

    override fun observeCategories(): Flow<List<Category>> = dao.observeAll().map { list ->
        list.map { it.toDomain() }
    }
}
