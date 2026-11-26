package ch.daisiesapps.despesas.ui.expense.create

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateExpenseScreen(
    onDismiss: () -> Unit
) {
    CreateExpenseContent(
        onSaved = onDismiss
    )
}