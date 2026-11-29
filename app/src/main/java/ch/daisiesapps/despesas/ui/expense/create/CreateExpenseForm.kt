package ch.daisiesapps.despesas.ui.expense.create

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ch.daisiesapps.despesas.R
import ch.daisiesapps.despesas.ui.component.CategoryDropdown
import ch.daisiesapps.despesas.ui.common.FormTextField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateExpenseForm(
    state: CreateExpenseUiState,
    onEvent: (CreateExpenseEvent) -> Unit,
    modifier: Modifier = Modifier,
    onCancel: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        FormTextField(
            label = stringResource(R.string.dialog_amount_label),
            field = state.amount,
            modifier = Modifier.padding(0.dp, 0.dp, 0.dp, 16.dp),
            onChange = { onEvent(CreateExpenseEvent.AmountChanged(it)) },
            keyboardType = KeyboardType.Decimal,
            suffix = state.currency
        )

        CategoryDropdown(
            state.categories,
            state.selectedCategory,
            onSelected = { onEvent(CreateExpenseEvent.CategorySelected(it.id)) },
            errorMessage = state.category.error?.asString(),
            modifier = Modifier.padding(0.dp, 0.dp, 0.dp, 16.dp),
        )

        FormTextField(
            label = stringResource(R.string.dialog_description_label),
            field = state.description,
            modifier = Modifier.padding(0.dp, 0.dp, 0.dp, 16.dp),
            onChange = { onEvent(CreateExpenseEvent.DescriptionChanged(it)) }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
        ) {
            if (onCancel != null) {
                TextButton(onClick = onCancel) {
                    Text(stringResource(R.string.dialog_dismiss))
                }
            }

            Button(onClick = { onEvent(CreateExpenseEvent.Submit) }) {
                Text(stringResource(R.string.dialog_save))
            }
        }
    }
}