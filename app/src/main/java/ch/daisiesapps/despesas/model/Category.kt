package ch.daisiesapps.despesas.model

/**
 * @param customName user-defined name; null for built-in categories, whose label is
 * resolved by the UI layer from [id].
 */
data class Category(
    val id: String,
    val customName: String?,
    val icon: CategoryIcon,
    val color: CategoryColor,
    val position: Int,
)
