package ch.daisiesapps.despesas.ui.expense.create

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import ch.daisiesapps.despesas.R
import ch.daisiesapps.despesas.ui.common.FormTextField
import ch.daisiesapps.despesas.ui.component.CategoryPicker

@Composable
fun CreateExpenseForm(
    state: CreateExpenseUiState,
    onEvent: (CreateExpenseEvent) -> Unit,
    modifier: Modifier = Modifier,
    autoFocus: Boolean = false,
    openCategoryPickerOnStart: Boolean = false,
) {
    val amountFocus = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current

    LaunchedEffect(autoFocus) {
        if (autoFocus && !openCategoryPickerOnStart) {
            amountFocus.requestFocus()
        }
    }

    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        AmountInput(
            value = state.amount.value,
            onValueChange = { onEvent(CreateExpenseEvent.AmountChanged(it)) },
            currency = state.currency,
            error = state.amount.error,
            focusRequester = amountFocus,
        )

        CategoryPicker(
            frequent = state.frequentCategories,
            all = state.categories,
            selected = state.selectedCategory,
            onSelected = { onEvent(CreateExpenseEvent.CategorySelected(it.id)) },
            error = state.category.error,
            openPickerOnStart = openCategoryPickerOnStart,
            onPickerClosed = {
                if (autoFocus) {
                    amountFocus.requestFocus()
                }
            }
        )

        FormTextField(
            label = stringResource(R.string.dialog_description_label),
            field = state.description,
            onChange = { onEvent(CreateExpenseEvent.DescriptionChanged(it)) },
            imeAction = ImeAction.Done,
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
        )

        state.saveError?.let { error ->
            Text(
                text = error.asString(),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
            )
        }

        Button(
            onClick = { onEvent(CreateExpenseEvent.Submit) },
            enabled = !state.isSaving,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
        ) {
            if (state.isSaving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = LocalContentColor.current,
                )
            } else {
                Text(
                    stringResource(R.string.dialog_save),
                    style = MaterialTheme.typography.titleSmall,
                )
            }
        }
    }
}
