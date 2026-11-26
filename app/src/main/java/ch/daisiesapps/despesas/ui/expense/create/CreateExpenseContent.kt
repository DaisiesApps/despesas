package ch.daisiesapps.despesas.ui.expense.create

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel

@Composable
fun CreateExpenseContent(
    onSaved: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CreateExpenseViewModel = koinViewModel(),
    onCancel: (() -> Unit)? = null
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                CreateExpenseEffect.Saved -> onSaved()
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