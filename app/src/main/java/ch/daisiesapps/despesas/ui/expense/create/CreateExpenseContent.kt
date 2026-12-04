package ch.daisiesapps.despesas.ui.expense.create

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ch.daisiesapps.despesas.di.CreateExpenseArgs
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun CreateExpenseContent(
    modifier: Modifier = Modifier,
    expenseId: String? = null,
    initialCategoryId: String? = null,
    categoryMode: CategoryEntryMode = CategoryEntryMode.Browse,
    viewModel: CreateExpenseViewModel = koinViewModel(
        parameters = { parametersOf(CreateExpenseArgs(expenseId, initialCategoryId)) }
    ),
    onDismiss: () -> Unit,
    onCancel: (() -> Unit)? = null,
    autoFocus: Boolean = true,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val currentOnDismiss by rememberUpdatedState(onDismiss)

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                CreateExpenseEffect.Saved,
                CreateExpenseEffect.NotFound -> currentOnDismiss()
            }
        }
    }

    if (state.isLoading) {
        Box(
            modifier
                .fillMaxWidth()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else {
        CreateExpenseForm(
            state = state,
            categoryMode = categoryMode,
            onEvent = viewModel::onEvent,
            modifier = modifier,
            onCancel = onCancel,
            autoFocus = autoFocus
        )
    }
}