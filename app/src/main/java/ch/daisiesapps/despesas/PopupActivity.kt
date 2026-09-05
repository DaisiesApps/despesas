package ch.daisiesapps.despesas

import android.os.Bundle
import android.view.Gravity
import android.widget.Toast
import androidx.activity.compose.setContent
import ch.daisiesapps.despesas.data.Expense
import ch.daisiesapps.despesas.data.ExpenseRepository
import ch.daisiesapps.despesas.ui.screens.PopupScreen

class PopupActivity : androidx.activity.ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            PopupScreen(
                onDismiss = { onDismissRequest() },
                onConfirmation = { category, amount, description ->
                    onConfirmation(
                        category,
                        amount,
                        description
                    )
                })
        }
    }

    private fun onConfirmation(category: String, amount: String, description: String) {
        val expense = Expense(
            category = category,
            amount = amount,
            description = description,
            timestamp = System.currentTimeMillis()
        )
        ExpenseRepository.saveExpense(this, expense)

        Toast.makeText(this, getString(R.string.dialog_confirmed_toast), Toast.LENGTH_SHORT).apply {
            setGravity(Gravity.BOTTOM, 0, 100)
            show()
        }

        finish()
    }

    private fun onDismissRequest() {
        finish()
    }
}

