package ch.daisiesapps.despesas.data.repository

import ch.daisiesapps.despesas.model.Category
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    suspend fun seedDefaultsIfEmpty()
    fun observeCategories(): Flow<List<Category>>
}
