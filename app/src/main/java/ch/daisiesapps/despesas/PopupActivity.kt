package ch.daisiesapps.despesas

import android.os.Bundle
import androidx.activity.compose.setContent
import ch.daisiesapps.despesas.ui.popups.CreateExpensePopup

class PopupActivity : androidx.activity.ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            CreateExpensePopup(
                onDismiss = { finish() },
            )
        }
    }
}

