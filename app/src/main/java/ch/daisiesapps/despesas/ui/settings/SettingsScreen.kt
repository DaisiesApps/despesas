package ch.daisiesapps.despesas.ui.settings

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ch.daisiesapps.despesas.R
import ch.daisiesapps.despesas.ui.component.ChoiceDialog
import org.koin.androidx.compose.koinViewModel

@Composable
@Preview
fun SettingsScreen(viewModel: SettingsViewModel = koinViewModel()) {
    val currency by viewModel.currency.collectAsStateWithLifecycle()
    val language by viewModel.language.collectAsStateWithLifecycle()

    var showCurrencyDialog by rememberSaveable { mutableStateOf(false) }
    var showLanguageDialog by rememberSaveable { mutableStateOf(false) }

    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { messageRes ->
            Toast.makeText(context, messageRes, Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        ListItem(
            modifier = Modifier.clickable { showCurrencyDialog = true },
            supportingContent = { Text("$currency · ${currencyDisplayName(currency)}") },
            content = { Text(stringResource(R.string.settings_currency)) },
        )
        ListItem(
            modifier = Modifier.clickable { showLanguageDialog = true },
            supportingContent = {
                Text(
                    language?.let(AppLanguage::displayName)
                        ?: stringResource(R.string.language_system)
                )
            },
            content = { Text(stringResource(R.string.settings_language)) },
        )

        if (showCurrencyDialog) {
            ChoiceDialog(
                title = stringResource(R.string.settings_currency),
                options = supportedCurrencies,
                selected = currency,
                label = { it },
                supportingText = { currencyDisplayName(it) },
                onSelected = {
                    showCurrencyDialog = false
                    viewModel.onCurrencySelected(it)
                },
                onDismiss = { showCurrencyDialog = false },
            )
        }

        if (showLanguageDialog) {
            ChoiceDialog(
                title = stringResource(R.string.settings_language),
                options = listOf<String?>(null) + AppLanguage.supported,
                selected = language,
                label = { tag ->
                    tag?.let(AppLanguage::displayName) ?: stringResource(R.string.language_system)
                },
                onSelected = {
                    showLanguageDialog = false
                    viewModel.onLanguageSelected(it)
                },
                onDismiss = { showLanguageDialog = false }
            )
        }
    }
}