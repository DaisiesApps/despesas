package ch.daisiesapps.despesas.model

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

enum class CategoryIcon(val key: String, val imageVector: ImageVector) {
    Food("food", Icons.Default.Restaurant),
    Transport("transport", Icons.Default.DirectionsCar),
    Home("home", Icons.Default.Home),
    Shopping("shopping", Icons.Default.ShoppingCart),
    Health("health", Icons.Default.Favorite),
    Leisure("leisure", Icons.Default.SportsEsports),
    Travel("travel", Icons.Default.Flight),
    Education("education", Icons.Default.School),
    Gift("gift", Icons.Default.CardGiftcard),
    Pets("pets", Icons.Default.Pets),
    Clothing("clothing", Icons.Default.Checkroom),
    Energy("energy", Icons.Default.Bolt),
    Phone("phone", Icons.Default.PhoneAndroid),
    Bills("bills", Icons.Default.Receipt),
    Other("other", Icons.Default.Category);

    companion object {
        fun fromKey(key: String): CategoryIcon = entries.firstOrNull { it.key == key } ?: Other
    }
}