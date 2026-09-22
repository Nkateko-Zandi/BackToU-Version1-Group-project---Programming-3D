package com.emerispretoria.backtou.ui.settings

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emerispretoria.backtou.data.local.entity.SettingsEntity
import com.emerispretoria.backtou.data.repository.SettingsRepository
import com.emerispretoria.backtou.util.AppLogger
import com.emerispretoria.backtou.util.Resource
import kotlinx.coroutines.launch

/**
 * Drives the Settings screen: loads the user's saved preferences
 * Class adopted from Android Developers (s.a.) & Android Developers (2026)
 */
class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val currentUserId: Int
) : ViewModel() {

    private val _settingsState = MutableLiveData<Resource<SettingsEntity>>()
    val settingsState: LiveData<Resource<SettingsEntity>> = _settingsState

    private val _saveState = MutableLiveData<Resource<SettingsEntity>?>()
    val saveState: LiveData<Resource<SettingsEntity>?> = _saveState

    fun loadSettings() {
        _settingsState.value = Resource.Loading
        viewModelScope.launch {
            _settingsState.value = settingsRepository.getSettings()
        }
    }
    //Adopted from Android Developers (s.a.)
    fun saveSettings(
        biometricEnabled: Boolean,
        notificationsEnabled: Boolean,
        lostItemAlerts: Boolean,
        matchAlerts: Boolean,
        preferredLanguage: String,
        theme: String
    ) {
        _saveState.value = Resource.Loading
        val entity = SettingsEntity(
            userId = currentUserId,
            biometricEnabled = biometricEnabled,
            notificationsEnabled = notificationsEnabled,
            lostItemAlerts = lostItemAlerts,
            matchAlerts = matchAlerts,
            preferredLanguage = preferredLanguage,
            theme = theme
        )
        viewModelScope.launch {
            AppLogger.d(TAG, "Saving settings for user id=$currentUserId")
            _saveState.value = settingsRepository.saveSettings(entity)
        }
    }
    //Adopted from Android Developers (2026)
    fun consumeSaveState() {
        _saveState.value = null
    }

    companion object {
        private const val TAG = "SettingsViewModel"
    }
}
/**
 * Android Developers (s.a.) ViewModel overview. Available at: https://developer.android.com/topic/libraries/architecture/viewmodel (Accessed: 19 September 2026).
 * Android Developers (2026) LiveData overview. Available at: https://developer.android.com/topic/libraries/architecture/livedata (Accessed: 19 September 2026).
 */