package ch.daisiesapps.despesas.data.repositories

import ch.daisiesapps.despesas.R
import ch.daisiesapps.despesas.data.daos.CategoryDao
import ch.daisiesapps.despesas.data.entities.CategoryEntity
import ch.daisiesapps.despesas.data.models.Category
import ch.daisiesapps.despesas.ui.CategoryIcon
import ch.daisiesapps.despesas.ui.UiText
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map


private val defaultCategoryNames = mapOf(
    "food" to R.string.category_food,
    "transport" to R.string.category_transport,
    "leisure" to R.string.category_leisure,
    "health" to R.string.category_health,
    "other" to R.string.category_other,
)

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

    override fun observeCategories(): Flow<List<Category>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }
}

fun CategoryEntity.toDomain() = Category(
    id = id,
    name = name?.let { UiText.Plain(it) }
        ?: UiText.Res(defaultCategoryNames[id] ?: R.string.category_other),
    icon = CategoryIcon.fromKey(iconKey)
)

/*fun Category.toEntity() = CategoryEntity(
    id = id,
     ,
    iconKey = icon.key,
)*/