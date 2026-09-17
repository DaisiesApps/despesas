package ch.daisiesapps.despesas.data.repositories

import android.content.Context
import ch.daisiesapps.despesas.R
import ch.daisiesapps.despesas.data.enums.CategoryIcon
import ch.daisiesapps.despesas.data.models.Category

object CategoryRepository {
    fun getCategories(context: Context): List<Category> {
        val categories = listOf(
            Category(1, context.getString(R.string.category_food), CategoryIcon.Food),
            Category(2, context.getString(R.string.category_transport), CategoryIcon.Transport),
            Category(3, context.getString(R.string.category_leisure), CategoryIcon.Leisure),
            Category(4, context.getString(R.string.category_health), CategoryIcon.Transport)
        )

        return categories
    }
}