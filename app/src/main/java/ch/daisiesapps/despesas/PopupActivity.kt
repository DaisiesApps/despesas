package ch.daisiesapps.despesas

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import ch.daisiesapps.despesas.ui.expense.create.CreateExpensePopup
import ch.daisiesapps.despesas.ui.theme.AppTheme
import ch.daisiesapps.despesas.widget.EXTRA_CATEGORY_ID

class PopupActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val initialCategoryId = intent.getStringExtra(EXTRA_CATEGORY_ID)

        setContent {
            AppTheme {
                CreateExpensePopup(
                    initialCategoryId = initialCategoryId,
                    // No category chosen from the widget: start by picking one
                    openCategoryPickerOnStart = initialCategoryId == null,
                    onDismiss = { finish() },
                )
            }
        }
    }
}

