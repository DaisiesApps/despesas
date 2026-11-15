package ch.daisiesapps.despesas.ui.popups

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import ch.daisiesapps.despesas.R
import ch.daisiesapps.despesas.ui.components.CreateExpenseForm

@Preview(widthDp = 360, heightDp = 400)
@Composable
private fun CreateExpensePopupPreview() {
    CreateExpensePopup(
        { }, { _, _, _ -> },
    )
}

@Composable
fun CreateExpensePopup(
    onDismiss: () -> Unit,
    onConfirmation: (category: String, amount: Double, description: String) -> Unit,
) {
    Dialog(onDismissRequest = { onDismiss() }) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            shape = RoundedCornerShape(16.dp),
        ) {
            Text(
                text = stringResource(R.string.dialog_description),
                modifier = Modifier.padding(
                    start = 16.dp,
                    top = 16.dp,
                    end = 16.dp,
                    bottom = 8.dp
                ),
                style = MaterialTheme.typography.titleLarge
            )

            CreateExpenseForm(
                onConfirmation = onConfirmation,
                onDismiss = onDismiss,
                hasCancelButton = true
            )
        }
    }
}