package ch.daisiesapps.despesas.ui.screens

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import ch.daisiesapps.despesas.ui.components.CreateExpenseContent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateExpenseScreen(
    onDismiss: () -> Unit
) {
    CreateExpenseContent(
        onSaved = onDismiss
    )
}