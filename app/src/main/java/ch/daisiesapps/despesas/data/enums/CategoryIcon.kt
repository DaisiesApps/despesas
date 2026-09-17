package ch.daisiesapps.despesas.data.enums

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.ui.graphics.vector.ImageVector

enum class CategoryIcon(val imageVector: ImageVector) {
    Food(Icons.Default.ShoppingCart),
    Transport(Icons.Default.DirectionsCar),
    Health(Icons.Default.LocalHospital),
    Leisure(Icons.Default.SportsEsports)
}