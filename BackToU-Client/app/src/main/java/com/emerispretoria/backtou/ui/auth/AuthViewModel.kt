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
 * Drives [LoginActivity] and [CreateAccountActivity]. Google/Firebase
 * sign-in itself happens in the Activity (it needs an Activity context for
 * the sign-in intent); everything else - password login, registration -
 * goes straight through [AuthRepository].
 *
 * [registerState] is deliberately separate from [loginState]: creating an
 * account does not sign the user in (see [AuthRepository.registerWithPassword]),
 * so it can't share the same `Resource<UserEntity>` result type.
 */
class AuthViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _loginState = MutableLiveData<Resource<UserEntity>>()
    val loginState: LiveData<Resource<UserEntity>> = _loginState

    private val _registerState = MutableLiveData<Resource<Unit>>()
    val registerState: LiveData<Resource<Unit>> = _registerState

    fun completeLogin(idToken: String, fullName: String?, email: String?) {
        _loginState.value = Resource.Loading
        viewModelScope.launch {
            AppLogger.d(TAG, "Exchanging Firebase ID token for a backend session")
            _loginState.value = authRepository.loginWithGoogle(idToken, fullName, email)
        }
    }

    fun loginWithPassword(email: String, password: String) {
        _loginState.value = Resource.Loading
        viewModelScope.launch {
            _loginState.value = authRepository.loginWithPassword(email, password)
        }
    }

    fun register(fullName: String, email: String, password: String) {
        _registerState.value = Resource.Loading
        viewModelScope.launch {
            _registerState.value = authRepository.registerWithPassword(fullName, email, password)
        }
    }

    fun isAlreadyLoggedIn(): Boolean = authRepository.isLoggedIn()

    companion object {
        private const val TAG = "AuthViewModel"
    }
}