package ch.daisiesapps.despesas.ui.popups

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ch.daisiesapps.despesas.R
import ch.daisiesapps.despesas.ui.components.CreateExpenseContent
import kotlinx.coroutines.launch

@Preview(widthDp = 360, heightDp = 400)
@Composable
private fun CreateExpensePopupPreview() {
    CreateExpensePopup { }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateExpensePopup(
    onDismiss: () -> Unit,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    )

    val scope = rememberCoroutineScope()

    fun close() {
        scope.launch { sheetState.hide() }.invokeOnCompletion { onDismiss() }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.dialog_description),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            CreateExpenseContent(
                onSaved = ::close,
                onCancel = ::close,
                modifier = Modifier
                    .padding(bottom = 16.dp)
                    .navigationBarsPadding()
                    .imePadding()
            )
        }


    }
}