package ch.daisiesapps.despesas.ui.screens

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import ch.daisiesapps.despesas.ui.components.CreateExpenseForm

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateExpenseScreen(
    onConfirmation: (category: String, amount: Double, description: String) -> Unit
) {
    CreateExpenseForm(
        onConfirmation = onConfirmation,
        onDismiss = {},
        hasCancelButton = false
    )
}