package ch.daisiesapps.despesas.data.repository

import ch.daisiesapps.despesas.R
import ch.daisiesapps.despesas.data.local.dao.CategoryDao
import ch.daisiesapps.despesas.data.local.toDomain
import ch.daisiesapps.despesas.data.local.toEntity
import ch.daisiesapps.despesas.model.Category
import ch.daisiesapps.despesas.model.CategoryIcon
import ch.daisiesapps.despesas.ui.common.CategoryColor
import ch.daisiesapps.despesas.ui.common.UiText
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val defaultCategories = listOf(
    Category(
        "food",
        UiText.Res(R.string.category_food),
        CategoryIcon.Food,
        CategoryColor.Orange,
        1
    ),
    Category(
        "transport",
        UiText.Res(R.string.category_transport),
        CategoryIcon.Transport,
        CategoryColor.Blue,
        2
    ),
    Category("home", UiText.Res(R.string.category_home), CategoryIcon.Home, CategoryColor.Brown, 3),
    Category(
        "shopping",
        UiText.Res(R.string.category_shopping),
        CategoryIcon.Shopping,
        CategoryColor.Pink,
        4
    ),
    Category(
        "health",
        UiText.Res(R.string.category_health),
        CategoryIcon.Health,
        CategoryColor.Red,
        5
    ),
    Category(
        "leisure",
        UiText.Res(R.string.category_leisure),
        CategoryIcon.Leisure,
        CategoryColor.Purple,
        6
    ),
    Category(
        "travel",
        UiText.Res(R.string.category_travel),
        CategoryIcon.Travel,
        CategoryColor.Cyan,
        7
    ),
    Category(
        "education",
        UiText.Res(R.string.category_education),
        CategoryIcon.Education,
        CategoryColor.Indigo,
        8
    ),
    Category(
        "gifts",
        UiText.Res(R.string.category_gifts),
        CategoryIcon.Gift,
        CategoryColor.Coral,
        9
    ),
    Category("pets", UiText.Res(R.string.category_pets), CategoryIcon.Pets, CategoryColor.Lime, 10),
    Category(
        "clothing",
        UiText.Res(R.string.category_clothing),
        CategoryIcon.Clothing,
        CategoryColor.Violet,
        11
    ),
    Category(
        "energy",
        UiText.Res(R.string.category_energy),
        CategoryIcon.Energy,
        CategoryColor.Amber,
        12
    ),
    Category(
        "phone",
        UiText.Res(R.string.category_phone),
        CategoryIcon.Phone,
        CategoryColor.Teal,
        13
    ),
    Category(
        "bills",
        UiText.Res(R.string.category_bills),
        CategoryIcon.Bills,
        CategoryColor.Green,
        14
    ),
    Category(
        "other",
        UiText.Res(R.string.category_other),
        CategoryIcon.Other,
        CategoryColor.BlueGrey,
        15
    ),
)

class RoomCategoryRepository(private val dao: CategoryDao) : CategoryRepository {
    override suspend fun seedDefaultsIfEmpty() {
        if (dao.count() == 0) {
            dao.insertAll(defaultCategories.mapIndexed { index, category -> category.toEntity() })
        }
    }

    override fun observeCategories(): Flow<List<Category>> = dao.observeAll().map { list ->
        list.map { it.toDomain() }
    }
}