package ch.daisiesapps.despesas.ui.settings

import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ch.daisiesapps.despesas.R
import ch.daisiesapps.despesas.data.repository.SettingsRepository
import ch.daisiesapps.despesas.model.ThemeMode
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(private val settingsRepository: SettingsRepository) : ViewModel() {
    private val _messages = Channel<Int>(Channel.BUFFERED)
    val messages: Flow<Int> = _messages.receiveAsFlow()

    private val _language = MutableStateFlow(AppLanguage.current())
    val language: StateFlow<String?> = _language.asStateFlow()

    //private val _themeMode = MutableStateFlow(ThemeMode.fromKey(prefs))
    val themeMode: StateFlow<ThemeMode> = settingsRepository.themeMode

    val currency: StateFlow<String> = settingsRepository.observeCurrency().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        "CHF" // TODO - Set a constant
    )

    fun onLanguageSelected(tag: String?) {
        _language.value = tag
        _messages.trySend(R.string.language_changed)
        AppLanguage.set(tag)
    }

    fun onCurrencySelected(code: String) {
        viewModelScope.launch { settingsRepository.setCurrency(code) }
    }

    fun onThemeSelected(mode: ThemeMode) {
        viewModelScope.launch {
            settingsRepository.setThemeMode(mode)
            _messages.trySend(R.string.theme_changed)
            AppCompatDelegate.setDefaultNightMode(mode.nightMode)
        }
    }
}