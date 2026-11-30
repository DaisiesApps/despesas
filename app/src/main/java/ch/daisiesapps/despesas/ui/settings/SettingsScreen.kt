package ch.daisiesapps.despesas.ui.settings

import android.widget.Toast
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ch.daisiesapps.despesas.R
import ch.daisiesapps.despesas.model.ThemeMode
import ch.daisiesapps.despesas.ui.component.ChoiceDialog
import org.koin.androidx.compose.koinViewModel

@StringRes
fun ThemeMode.labelRes(): Int = when (this) {
    ThemeMode.System -> R.string.theme_system
    ThemeMode.Light -> R.string.theme_light
    ThemeMode.Dark -> R.string.theme_dark
}

@Composable
@Preview
fun SettingsScreen(viewModel: SettingsViewModel = koinViewModel()) {
    val currency by viewModel.currency.collectAsStateWithLifecycle()
    val language by viewModel.language.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()

    var showCurrencyDialog by rememberSaveable { mutableStateOf(false) }
    var showLanguageDialog by rememberSaveable { mutableStateOf(false) }
    var showThemeDialog by rememberSaveable { mutableStateOf(false) }

    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { messageRes ->
            Toast.makeText(context, messageRes, Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        SettingsRow(
            title = stringResource(R.string.settings_currency),
            subtitle = "$currency · ${currencyDisplayName(currency)}",
            onClick = { showCurrencyDialog = true },
        )

        SettingsRow(
            title = stringResource(R.string.settings_language),
            subtitle = language?.let(AppLanguage::displayName)
                ?: stringResource(R.string.language_system),
            onClick = { showLanguageDialog = true },
        )

        SettingsRow(
            title = stringResource(R.string.settings_theme),
            subtitle = stringResource(themeMode.labelRes()),
            onClick = { showThemeDialog = true }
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

        if (showThemeDialog) {
            ChoiceDialog(
                title = stringResource(R.string.settings_theme),
                options = ThemeMode.entries,
                selected = themeMode,
                label = { stringResource(it.labelRes()) },
                onSelected = {
                    showThemeDialog = false
                    viewModel.onThemeSelected(it)
                },
                onDismiss = { showThemeDialog = false }
            )
        }
    }
}

@Composable
fun SettingsRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Text(title, style = MaterialTheme.typography.bodyLarge)
        Text(
            subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}