package ch.daisiesapps.despesas.ui.expense.create

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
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
    categoryMode: CategoryEntryMode = CategoryEntryMode.Browse,
    onCancel: (() -> Unit)? = null
) {
    val amountFocus = remember { FocusRequester() }

    LaunchedEffect(autoFocus) {
        if (autoFocus && !categoryMode.openPickerOnStart) {
            amountFocus.requestFocus()
        }
    }

    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FormTextField(
            label = stringResource(R.string.dialog_amount_label),
            field = state.amount,
            onChange = { onEvent(CreateExpenseEvent.AmountChanged(it)) },
            keyboardType = KeyboardType.Decimal,
            suffix = state.currency,
            focusRequester = amountFocus
        )

        CategoryPicker(
            frequent = state.frequentCategories,
            all = state.categories,
            selected = state.selectedCategory,
            onSelected = { onEvent(CreateExpenseEvent.CategorySelected(it.id)) },
            error = state.category.error,
            mode = categoryMode,
            onPickerClosed = {
                if (autoFocus) {
                    amountFocus.requestFocus()
                }
            }
        )

        FormTextField(
            label = stringResource(R.string.dialog_description_label),
            field = state.description,
            modifier = Modifier.padding(0.dp, 0.dp, 0.dp, 16.dp),
            onChange = { onEvent(CreateExpenseEvent.DescriptionChanged(it)) }
        )

        state.saveError?.let { error ->
            Text(
                text = error.asString(),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
        ) {
            if (onCancel != null) {
                TextButton(onClick = onCancel) {
                    Text(stringResource(R.string.dialog_dismiss))
                }
            }

            Button(
                onClick = { onEvent(CreateExpenseEvent.Submit) },
                enabled = !state.isSaving,
            ) {
                Text(stringResource(R.string.dialog_save))
            }
        }
    }
}