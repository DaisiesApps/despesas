package ch.daisiesapps.despesas.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ch.daisiesapps.despesas.data.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(private val settingsRepository: SettingsRepository) : ViewModel() {
    private val _language = MutableStateFlow(AppLanguage.current())
    val language: StateFlow<String?> = _language.asStateFlow()

    val currency: StateFlow<String> = settingsRepository.observeCurrency().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        "CHF" // TODO - Set a constant
    )

    fun onLanguageSelected(tag: String?) {
        _language.value = tag
        AppLanguage.set(tag)
    }

    fun onCurrencySelected(code: String) {
        viewModelScope.launch { settingsRepository.setCurrency(code) }
    }
}