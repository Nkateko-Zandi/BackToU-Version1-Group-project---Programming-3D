package com.emerispretoria.backtou.data.repository

import com.emerispretoria.backtou.data.local.dao.UserDao
import com.emerispretoria.backtou.data.local.entity.UserEntity
import com.emerispretoria.backtou.data.remote.ApiService
import com.emerispretoria.backtou.data.remote.dto.LoginRequest
import com.emerispretoria.backtou.data.remote.dto.LoginResponse
import com.emerispretoria.backtou.data.remote.dto.PasswordLoginRequest
import com.emerispretoria.backtou.data.remote.dto.RegisterRequest
import com.emerispretoria.backtou.data.remote.dto.UserDto
import com.emerispretoria.backtou.data.session.SessionManager
import com.emerispretoria.backtou.util.AppLogger
import com.emerispretoria.backtou.util.Resource
import java.io.IOException
import retrofit2.Response

//Class adopted from Android Developers (s.a.)
class AuthRepository(
        private val apiService: ApiService,
        private val userDao: UserDao,
        private val sessionManager: SessionManager
) {

    suspend fun loginWithGoogle(idToken: String, fullName: String?, email: String?): Resource<UserEntity> =
        runAuthCall("Google login") { apiService.login(LoginRequest(idToken, fullName, email)) }

    suspend fun loginWithPassword(email: String, password: String): Resource<UserEntity> =
        runAuthCall("Password login") { apiService.loginWithPassword(PasswordLoginRequest(email, password)) }

    suspend fun registerWithPassword(fullName: String, email: String, password: String): Resource<Unit> {
        return try {
            val response = apiService.register(RegisterRequest(fullName, email, password))
        when {
            response.isSuccessful && response.body() != null -> {
            AppLogger.i(TAG, "Register succeeded for email=$email (session discarded, user must log in)")
            Resource.Success(Unit)
    }
    response.code() == 409 -> Resource.Error("An account with this email already exists.")
    else -> {
        AppLogger.w(TAG, "Register rejected by server: HTTP ${response.code()}")
        Resource.Error("Request was rejected by the server (HTTP ${response.code()}).")
        }
    }
    } catch (io: IOException) {
        AppLogger.e(TAG, "Register failed - no network", io)
        Resource.Error("No internet connection. Connect and try again.", io)
    } catch (t: Throwable) {
        AppLogger.e(TAG, "Register failed unexpectedly", t)
        Resource.Error("Something went wrong. Please try again.", t)
    }
}
    //Android Developers (s.a.)
private suspend fun runAuthCall(
    action: String,
    call: suspend () -> Response<LoginResponse>
): Resource<UserEntity> {
    return try {
        val response = call()
        val body = response.body()
    when {
        response.isSuccessful && body != null -> {
        sessionManager.saveSession(body.sessionToken, body.user.id)
        val entity = body.user.toEntity()
        userDao.upsert(entity)
        AppLogger.i(TAG, "$action succeeded for user id=${body.user.id} (new=${body.isNewUser})")
        Resource.Success(entity)
    }
        response.code() == 409 -> Resource.Error("An account with this email already exists.")
        response.code() == 401 -> Resource.Error("Incorrect email or password.")
    else -> {
        AppLogger.w(TAG, "$action rejected by server: HTTP ${response.code()}")
        Resource.Error("Request was rejected by the server (HTTP ${response.code()}).")
        }
    }
    } catch (io: IOException) {
        AppLogger.e(TAG, "$action failed - no network", io)
        Resource.Error("No internet connection. Connect and try again.", io)
    } catch (t: Throwable) {
        AppLogger.e(TAG, "$action failed unexpectedly", t)
        Resource.Error("Something went wrong. Please try again.", t)
    }
}


/** Clears the backend session and local cache.
 * Android Developers (s.a.)
 */
suspend fun logout() {
    sessionManager.clearSession()
    userDao.clearAll()
    AppLogger.i(TAG, "Local session and cached user cleared")
}

    //Android Developers (s.a.)
fun isLoggedIn(): Boolean = sessionManager.isLoggedIn()

companion object {
private const val TAG = "AuthRepository"
}
}

//Android Developers (s.a.)
fun UserDto.toEntity(): UserEntity = UserEntity(
    id = id,
    firebaseUid = firebaseUid,
    fullName = fullName,
    email = email,
    biometricEnabled = biometricEnabled,
    campusId = campusId,
    campusName = campusName,
    profileImageUrl = profileImageUrl,
    phoneNumber = phoneNumber,
    createdAt = createdAt,
    updatedAt = updatedAt
)
/**
 * Android Developers (s.a.) Guide to app architecture. Available at: https://developer.android.com/topic/architecture (Accessed: 18 September 2026)
 */