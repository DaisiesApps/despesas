package ch.daisiesapps.despesas

import android.os.Bundle
import androidx.activity.compose.setContent
import ch.daisiesapps.despesas.ui.expense.create.CreateExpensePopup
import ch.daisiesapps.despesas.ui.theme.AppTheme

class PopupActivity : androidx.activity.ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            AppTheme {
                CreateExpensePopup(
                    onDismiss = { finish() },
                )
            }
        }
    }
}

