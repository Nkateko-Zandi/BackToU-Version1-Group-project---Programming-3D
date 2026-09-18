package com.emerispretoria.backtou.ui.profile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emerispretoria.backtou.data.local.entity.UserEntity
import com.emerispretoria.backtou.data.repository.AuthRepository
import com.emerispretoria.backtou.data.repository.UserRepository
import com.emerispretoria.backtou.util.AppLogger
import com.emerispretoria.backtou.util.Resource
import com.emerispretoria.backtou.util.Validators
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _profileState = MutableLiveData<Resource<UserEntity>>()
    val profileState: LiveData<Resource<UserEntity>> = _profileState

    private val _saveState = MutableLiveData<Resource<UserEntity>?>()
    val saveState: LiveData<Resource<UserEntity>?> = _saveState

    private val _logoutComplete = MutableLiveData<Boolean>()
    val logoutComplete: LiveData<Boolean> = _logoutComplete

    fun loadProfile() {
        _profileState.value = Resource.Loading
        viewModelScope.launch {
            _profileState.value = userRepository.getProfile()
        }
    }

    /**
     * Validates locally before ever hitting the network, per the
     * requirement that invalid input is handled gracefully rather than
     * crashing or silently failing server-side.
     */
    fun saveProfile(fullName: String, phone: String, campusId: Int?) {
        if (!Validators.isValidFullName(fullName)) {
            _saveState.value = Resource.Error(VALIDATION_NAME_ERROR)
            return
        }
        if (!Validators.isValidOptionalPhone(phone)) {
            _saveState.value = Resource.Error(VALIDATION_PHONE_ERROR)
            return
        }

        _saveState.value = Resource.Loading
        viewModelScope.launch {
            val result = userRepository.updateProfile(
                fullName = fullName.trim(),
                phoneNumber = phone.trim().ifBlank { null },
                campusId = campusId
            )
            _saveState.value = result
            if (result is Resource.Success) {
                AppLogger.i(TAG, "Profile save applied, refreshing profile state")
                _profileState.value = result
            }
        }
    }

    fun consumeSaveState() {
        _saveState.value = null
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _logoutComplete.value = true
        }
    }

    companion object {
        private const val TAG = "ProfileViewModel"
        const val VALIDATION_NAME_ERROR = "error_invalid_name"
        const val VALIDATION_PHONE_ERROR = "error_invalid_phone"
    }
}