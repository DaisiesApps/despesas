package ch.daisiesapps.despesas.data.repositories

import android.content.Context
import ch.daisiesapps.despesas.R
import ch.daisiesapps.despesas.data.enums.CategoryIcon
import ch.daisiesapps.despesas.data.models.Category
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

interface CategoryRepository {
    fun observeCategories(): Flow<List<Category>>
}

class SharedPrefsCategoryRepository(private val context: Context) : CategoryRepository{

    private val categories = MutableStateFlow(load())

    private fun load(): List<Category> {
        val categories = listOf(
            Category("1", context.getString(R.string.category_food), CategoryIcon.Food),
            Category("2", context.getString(R.string.category_transport), CategoryIcon.Transport),
            Category("3", context.getString(R.string.category_leisure), CategoryIcon.Leisure),
            Category("4", context.getString(R.string.category_health), CategoryIcon.Health)
        )

        return categories
    }

    override fun observeCategories(): Flow<List<Category>> = categories.asStateFlow()
}