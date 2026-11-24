package ch.daisiesapps.despesas.data.repositories

import ch.daisiesapps.despesas.data.models.Category
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    suspend fun seedDefaultsIfEmpty()
    fun observeCategories(): Flow<List<Category>>
}