package ch.daisiesapps.despesas.data.local

import ch.daisiesapps.despesas.data.local.entity.CategoryEntity
import ch.daisiesapps.despesas.model.CategoryColor
import ch.daisiesapps.despesas.model.CategoryIcon

/**
 * Categories seeded on first launch. Declaration order = display position.
 * Their localized name/info are resolved in the UI layer (see `ui/common/CategoryUi.kt`).
 */
enum class DefaultCategory(val id: String, val icon: CategoryIcon, val color: CategoryColor) {
    Food("food", CategoryIcon.Food, CategoryColor.Orange),
    Transport("transport", CategoryIcon.Transport, CategoryColor.Blue),
    Home("home", CategoryIcon.Home, CategoryColor.Brown),
    Shopping("shopping", CategoryIcon.Shopping, CategoryColor.Pink),
    Health("health", CategoryIcon.Health, CategoryColor.Red),
    Leisure("leisure", CategoryIcon.Leisure, CategoryColor.Purple),
    Travel("travel", CategoryIcon.Travel, CategoryColor.Cyan),
    Education("education", CategoryIcon.Education, CategoryColor.Indigo),
    Gifts("gifts", CategoryIcon.Gift, CategoryColor.Coral),
    Pets("pets", CategoryIcon.Pets, CategoryColor.Lime),
    Clothing("clothing", CategoryIcon.Clothing, CategoryColor.Violet),
    Energy("energy", CategoryIcon.Energy, CategoryColor.Amber),
    Phone("phone", CategoryIcon.Phone, CategoryColor.Teal),
    Bills("bills", CategoryIcon.Bills, CategoryColor.Green),
    Other("other", CategoryIcon.Other, CategoryColor.BlueGrey);

    fun toEntity() = CategoryEntity(
        id = id,
        name = null,
        iconKey = icon.key,
        colorKey = color.key,
        position = ordinal + 1,
    )
}
