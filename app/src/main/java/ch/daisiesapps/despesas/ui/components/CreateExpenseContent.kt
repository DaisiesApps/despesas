package ch.daisiesapps.despesas.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ch.daisiesapps.despesas.R
import ch.daisiesapps.despesas.data.events.CreateExpenseEffect
import ch.daisiesapps.despesas.data.events.CreateExpenseEvent
import ch.daisiesapps.despesas.data.uiStates.CreateExpenseUiState
import ch.daisiesapps.despesas.data.viewModels.CreateExpenseViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun CreateExpenseContent(
    onSaved: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CreateExpenseViewModel = koinViewModel(),
    onCancel: (() -> Unit)? = null
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    // Garde toujours la dernière lambda, sans relancer le collecteur
    val currentOnSaved by rememberUpdatedState(onSaved)

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                CreateExpenseEffect.Saved -> currentOnSaved()
            }
        }
    }

    CreateExpenseForm(
        state = state,
        onEvent = viewModel::onEvent,
        modifier = modifier,
        onCancel = onCancel
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateExpenseForm(
    state: CreateExpenseUiState,
    onEvent: (CreateExpenseEvent) -> Unit,
    modifier: Modifier = Modifier,
    onCancel: (() -> Unit)? = null
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        FormTextField(
            label = "Montant123",
            field = state.amount,
            onChange = { onEvent(CreateExpenseEvent.AmountChanged(it)) },
            keyboardType = KeyboardType.Decimal
        )

        CategoryDropdown(
           state.categories,
            state.selectedCategory,
            onSelected = { onEvent(CreateExpenseEvent.CategorySelected(it.id)) },
            errorMessage = state.category.error,
            modifier = Modifier.fillMaxWidth()
        )

        FormTextField(
            label = "Description",
            field = state.description,
            onChange = { onEvent(CreateExpenseEvent.DescriptionChanged(it)) }
        )

        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
        ) {
            if (onCancel != null) {
                TextButton(
                    onClick = onCancel,
                    modifier = modifier.padding(8.dp),
                ) {
                    Text(stringResource(R.string.dialog_dismiss))
                }
            }

            TextButton(
                onClick = { onEvent(CreateExpenseEvent.Submit) },
                modifier = modifier.padding(8.dp),
            ) {
                Text(stringResource(R.string.dialog_save))
            }
        }
    }
}