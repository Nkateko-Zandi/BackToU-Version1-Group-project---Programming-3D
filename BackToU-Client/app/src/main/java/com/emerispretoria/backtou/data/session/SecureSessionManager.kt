package com.emerispretoria.backtou.data.session

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.emerispretoria.backtou.util.AppLogger

/**
 * Persists the signed-in state (backend session token + current user id)
 * in an [EncryptedSharedPreferences] file so the token is not readable if
 * the device storage is extracted, and so the app can auto-sign-in a
 * returning user without re-hitting Google every launch.
 *
 * Used by [com.emerispretoria.backtou.data.remote.AuthInterceptor] to
 * attach the bearer token to outgoing requests, and by
 * [com.emerispretoria.backtou.ui.auth.LoginActivity] /
 * [com.emerispretoria.backtou.ui.profile.ProfileFragment] to decide
 * whether the user is logged in and to clear the session on logout.
 */
class SecureSessionManager(context: Context) : SessionManager {

    private val prefs: SharedPreferences by lazy {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        EncryptedSharedPreferences.create(
            context,
            PREFS_FILE_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    override fun saveSession(sessionToken: String, userId: Int) {
        prefs.edit()
            .putString(KEY_SESSION_TOKEN, sessionToken)
            .putInt(KEY_USER_ID, userId)
            .apply()
        AppLogger.i(TAG, "Session saved for user id=$userId")
    }

    override fun getSessionToken(): String? = prefs.getString(KEY_SESSION_TOKEN, null)

    override fun getUserId(): Int? {
        val id = prefs.getInt(KEY_USER_ID, NO_USER_ID)
        return if (id == NO_USER_ID) null else id
    }

    override fun isLoggedIn(): Boolean = getSessionToken() != null && getUserId() != null

    override fun clearSession() {
        prefs.edit().clear().apply()
        AppLogger.i(TAG, "Session cleared (logout)")
    }

    companion object {
        private const val TAG = "SessionManager"
        private const val PREFS_FILE_NAME = "backtou_secure_session"
        private const val KEY_SESSION_TOKEN = "session_token"
        private const val KEY_USER_ID = "user_id"
        private const val NO_USER_ID = -1
    }
}