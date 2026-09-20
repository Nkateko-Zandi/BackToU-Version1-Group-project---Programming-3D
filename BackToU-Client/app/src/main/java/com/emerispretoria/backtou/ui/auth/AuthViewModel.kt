package com.emerispretoria.backtou.ui.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emerispretoria.backtou.data.local.entity.UserEntity
import com.emerispretoria.backtou.data.repository.AuthRepository
import com.emerispretoria.backtou.util.AppLogger
import com.emerispretoria.backtou.util.Resource
import kotlinx.coroutines.launch

/**
 * Drives [LoginActivity]. Google/Firebase sign-in itself happens in the
 * Activity (it needs an Activity context for the sign-in intent); once
 * that yields a Firebase ID token, this ViewModel hands it to
 * [AuthRepository] to exchange for a BackToU backend session.
 */
class AuthViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _loginState = MutableLiveData<Resource<UserEntity>>()
    val loginState: LiveData<Resource<UserEntity>> = _loginState

    fun completeLogin(idToken: String, fullName: String?, email: String?) {
        _loginState.value = Resource.Loading
        viewModelScope.launch {
            AppLogger.d(TAG, "Exchanging Firebase ID token for a backend session")
            _loginState.value = authRepository.loginWithGoogle(idToken, fullName, email)
        }
    }

    fun isAlreadyLoggedIn(): Boolean = authRepository.isLoggedIn()

    fun register(fullName: String, email: String, password: String) {
        _loginState.value = Resource.Loading
        viewModelScope.launch {
            _loginState.value = authRepository.registerWithPassword(fullName, email, password)
        }
    }

    fun loginWithPassword(email: String, password: String) {
        _loginState.value = Resource.Loading
        viewModelScope.launch {
            _loginState.value = authRepository.loginWithPassword(email, password)
        }
    }
    companion object {
        private const val TAG = "AuthViewModel"
    }


}