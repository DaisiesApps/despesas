package ch.daisiesapps.despesas.ui.common

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.ui.graphics.vector.ImageVector
import ch.daisiesapps.despesas.R
import ch.daisiesapps.despesas.model.Category
import ch.daisiesapps.despesas.model.CategoryIcon

val CategoryIcon.imageVector: ImageVector
    get() = when (this) {
        CategoryIcon.Food -> Icons.Default.Restaurant
        CategoryIcon.Transport -> Icons.Default.DirectionsCar
        CategoryIcon.Home -> Icons.Default.Home
        CategoryIcon.Shopping -> Icons.Default.ShoppingCart
        CategoryIcon.Health -> Icons.Default.Favorite
        CategoryIcon.Leisure -> Icons.Default.SportsEsports
        CategoryIcon.Travel -> Icons.Default.Flight
        CategoryIcon.Education -> Icons.Default.School
        CategoryIcon.Gift -> Icons.Default.CardGiftcard
        CategoryIcon.Pets -> Icons.Default.Pets
        CategoryIcon.Clothing -> Icons.Default.Checkroom
        CategoryIcon.Energy -> Icons.Default.Bolt
        CategoryIcon.Phone -> Icons.Default.PhoneAndroid
        CategoryIcon.Bills -> Icons.Default.Receipt
        CategoryIcon.Other -> Icons.Default.Category
    }

private class BuiltInText(@StringRes val name: Int, @StringRes val info: Int)

/** Localized texts of the built-in categories, keyed by category id. */
private val builtInTexts = mapOf(
    "food" to BuiltInText(R.string.category_food, R.string.category_food_info),
    "transport" to BuiltInText(R.string.category_transport, R.string.category_transport_info),
    "home" to BuiltInText(R.string.category_home, R.string.category_home_info),
    "shopping" to BuiltInText(R.string.category_shopping, R.string.category_shopping_info),
    "health" to BuiltInText(R.string.category_health, R.string.category_health_info),
    "leisure" to BuiltInText(R.string.category_leisure, R.string.category_leisure_info),
    "travel" to BuiltInText(R.string.category_travel, R.string.category_travel_info),
    "education" to BuiltInText(R.string.category_education, R.string.category_education_info),
    "gifts" to BuiltInText(R.string.category_gifts, R.string.category_gifts_info),
    "pets" to BuiltInText(R.string.category_pets, R.string.category_pets_info),
    "clothing" to BuiltInText(R.string.category_clothing, R.string.category_clothing_info),
    "energy" to BuiltInText(R.string.category_energy, R.string.category_energy_info),
    "phone" to BuiltInText(R.string.category_phone, R.string.category_phone_info),
    "bills" to BuiltInText(R.string.category_bills, R.string.category_bills_info),
    "other" to BuiltInText(R.string.category_other, R.string.category_other_info),
)

val Category.label: UiText
    get() = customName?.let { UiText.Plain(it) }
        ?: UiText.Res(builtInTexts[id]?.name ?: R.string.category_other)

val Category.info: UiText?
    get() = builtInTexts[id]?.let { UiText.Res(it.info) }
