package khw315.diceritain.ui.settings

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import khw315.diceritain.data.Repository
import kotlinx.coroutines.launch

class SettingsViewModel(private val repository: Repository) : ViewModel() {

    // Expose dark mode preference and allow updating it
    val darkMode: LiveData<Boolean> = repository.getDarkMode().asLiveData()
    fun setDarkMode(enabled: Boolean) = viewModelScope.launch {
        repository.setDarkMode(enabled)
    }

    // Expose language preference and allow updating it
    val language: LiveData<String> = repository.getLanguage().asLiveData()
    fun setLanguage(code: String) = viewModelScope.launch {
        repository.setLanguage(code)
    }

    // Clear the user session
    fun logout() = viewModelScope.launch {
        repository.logout()
    }
}