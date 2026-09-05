package ch.daisiesapps.despesas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.ExperimentalMaterial3Api
import ch.daisiesapps.despesas.ui.screens.MainScreen
import ch.daisiesapps.despesas.ui.theme.DespesasTheme

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DespesasTheme() {
                MainScreen()
            }
        }
    }
}