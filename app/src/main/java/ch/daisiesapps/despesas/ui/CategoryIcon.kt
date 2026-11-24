package ch.daisiesapps.despesas.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.ui.graphics.vector.ImageVector

enum class CategoryIcon(val key: String, val imageVector: ImageVector) {
    Food("food", Icons.Default.Restaurant),
    Transport("transport", Icons.Default.DirectionsCar),
    Health("home", Icons.Default.LocalHospital),
    Shopping("shopping", Icons.Default.ShoppingCart),
    Leisure("leisure", Icons.Default.SportsEsports),
    Other("other", Icons.Default.Category);

    companion object {
        fun fromKey(key: String): CategoryIcon =
            entries.firstOrNull { it.key == key } ?: Other   // repli si clé inconnue
    }
}