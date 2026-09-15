package ch.daisiesapps.despesas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import ch.daisiesapps.despesas.ui.screens.MainScreen
import ch.daisiesapps.despesas.ui.theme.DespesasTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            DespesasTheme {
                MainScreen()
            }
        }
    }
}