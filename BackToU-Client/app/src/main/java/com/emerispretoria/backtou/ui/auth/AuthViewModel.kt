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
 * Class Adopted from Android DevelopersA (s.a.) & Android DevelopersB (s.a.),
 * Drives [LoginActivity] and [CreateAccountActivity].
 */
class AuthViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _loginState = MutableLiveData<Resource<UserEntity>>()
    val loginState: LiveData<Resource<UserEntity>> = _loginState

    private val _registerState = MutableLiveData<Resource<Unit>>()
    val registerState: LiveData<Resource<Unit>> = _registerState

    //DevelopersA (s.a.)
    fun completeLogin(idToken: String, fullName: String?, email: String?) {
        _loginState.value = Resource.Loading
        viewModelScope.launch {
            AppLogger.d(TAG, "Exchanging Firebase ID token for a backend session")
            _loginState.value = authRepository.loginWithGoogle(idToken, fullName, email)
        }
    }
    //Android DevelopersB (s.a.)
    fun loginWithPassword(email: String, password: String) {
        _loginState.value = Resource.Loading
        viewModelScope.launch {
            _loginState.value = authRepository.loginWithPassword(email, password)
        }
    }
    //Android DevelopersB (s.a.)
    fun register(fullName: String, email: String, password: String) {
        _registerState.value = Resource.Loading
        viewModelScope.launch {
            _registerState.value = authRepository.registerWithPassword(fullName, email, password)
        }
    }

    fun isAlreadyLoggedIn(): Boolean = authRepository.isLoggedIn()

    //Android DevelopersA (s.a.)
    companion object {
        private const val TAG = "AuthViewModel"
    }
}
/** References
 * Android DevelopersA (s.a.) ViewModel overview. Available at: https://developer.android.com/topic/libraries/architecture/viewmodel (Accessed: 18 September 2026).
 * Android DevelopersB (s.a.) LiveData overview. Available at: https://developer.android.com/topic/libraries/architecture/livedata (Accessed: 18 September 2026). JetBrains (n.d.) Coroutines guide. Kotlin documentation. Available at: https://kotlinlang.org/docs/coroutines-guide.html (Accessed: 22 September 2026).
 */