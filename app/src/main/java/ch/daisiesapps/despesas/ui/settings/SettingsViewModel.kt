package ch.daisiesapps.despesas.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ch.daisiesapps.despesas.data.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(private val settingsRepository: SettingsRepository) : ViewModel() {
    val currency: StateFlow<String> = settingsRepository.observeCurrency().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        "CHF" // TODO - Set a constant
    )

    fun onCurrencySelected(code: String) {
        viewModelScope.launch { settingsRepository.setCurrency(code) }
    }
}