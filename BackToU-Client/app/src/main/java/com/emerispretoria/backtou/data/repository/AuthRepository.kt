package com.emerispretoria.backtou.data.repository

import com.emerispretoria.backtou.data.local.dao.UserDao
import com.emerispretoria.backtou.data.local.entity.UserEntity
import com.emerispretoria.backtou.data.remote.ApiService
import com.emerispretoria.backtou.data.remote.dto.LoginRequest
import com.emerispretoria.backtou.data.remote.dto.UserDto
import com.emerispretoria.backtou.data.session.SessionManager
import com.emerispretoria.backtou.util.AppLogger
import com.emerispretoria.backtou.util.Resource
import java.io.IOException

/**
 * Exchanges a Firebase/Google ID token for a BackToU backend session, per
 * the "Android app -> ASP.NET Core Web API" flow in the Part 1 design: the
 * app never talks to the database directly, so login is just handing the
 * verified identity to `POST /api/auth/login` and caching what comes back.
 *
 * Google Sign-In / Firebase itself is driven from [com.emerispretoria.backtou.ui.auth.LoginActivity]
 * (it needs an Activity context for the sign-in intent); this repository
 * only owns what happens once we have an ID token, plus clearing local
 * state on logout.
 */
class AuthRepository(
    private val apiService: ApiService,
    private val userDao: UserDao,
    private val sessionManager: SessionManager
) {

    suspend fun loginWithGoogle(
        idToken: String,
        fullName: String?,
        email: String?
    ): Resource<UserEntity> {
        return try {
            val response = apiService.login(LoginRequest(idToken, fullName, email))
            val body = response.body()

            if (response.isSuccessful && body != null) {
                sessionManager.saveSession(body.sessionToken, body.user.id)
                val entity = body.user.toEntity()
                userDao.upsert(entity)
                AppLogger.i(TAG, "Login succeeded for user id=${body.user.id} (new=${body.isNewUser})")
                Resource.Success(entity)
            } else {
                AppLogger.w(TAG, "Login rejected by server: HTTP ${response.code()}")
                Resource.Error("Sign-in was rejected by the server (HTTP ${response.code()}).")
            }
        } catch (io: IOException) {
            AppLogger.e(TAG, "Login failed - no network", io)
            Resource.Error("No internet connection. Connect and try again.", io)
        } catch (t: Throwable) {
            AppLogger.e(TAG, "Login failed unexpectedly", t)
            Resource.Error("We couldn't sign you in. Please try again.", t)
        }
    }

    /** Clears the backend session and local cache. Firebase/Google sign-out happens in the UI layer. */
    suspend fun logout() {
        sessionManager.clearSession()
        userDao.clearAll()
        AppLogger.i(TAG, "Local session and cached user cleared")
    }

    fun isLoggedIn(): Boolean = sessionManager.isLoggedIn()

    companion object {
        private const val TAG = "AuthRepository"
    }
}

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