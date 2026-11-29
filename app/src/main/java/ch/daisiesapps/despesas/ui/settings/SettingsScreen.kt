package ch.daisiesapps.despesas.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ch.daisiesapps.despesas.R
import org.koin.androidx.compose.koinViewModel

@Composable
@Preview
fun SettingsScreen(viewModel: SettingsViewModel = koinViewModel()) {
    val currency by viewModel.currency.collectAsStateWithLifecycle()
    var showCurrencyDialog by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        ListItem(
            modifier = Modifier.clickable { showCurrencyDialog = true },
            supportingContent = { Text("$currency · ${currencyDisplayName(currency)}") },
            content = { Text(stringResource(R.string.settings_currency)) },
        )

        if (showCurrencyDialog) {
            CurrencyDialog(
                selected = currency,
                onSelected = {
                    viewModel.onCurrencySelected(it)
                    showCurrencyDialog = false
                },
                onDismiss = { showCurrencyDialog = false },
            )
        }
    }
}

@Composable
private fun CurrencyDialog(
    selected: String,
    onSelected: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val options = remember(selected) {
        if (selected in supportedCurrencies) supportedCurrencies
        else listOf(selected) + supportedCurrencies
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.settings_currency)) },
        text = {
            LazyColumn {
                items(options, key = { it }) { code ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = code == selected,
                                onClick = { onSelected(code) },
                                role = Role.RadioButton,
                            )
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = code == selected, onClick = null)
                        Spacer(Modifier.width(16.dp))
                        Column {
                            Text(code, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                currencyDisplayName(code),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        },
    )
}