package com.emerispretoria.backtou.data.session

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.emerispretoria.backtou.util.AppLogger

/**
 * Interface adopted from Android Developers (s.a.) which Persists the signed-in state (backend session token + current user id)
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

    //Android Developers (s.a.)
    companion object {
        private const val TAG = "SessionManager"
        private const val PREFS_FILE_NAME = "backtou_secure_session"
        private const val KEY_SESSION_TOKEN = "session_token"
        private const val KEY_USER_ID = "user_id"
        private const val NO_USER_ID = -1
    }
}

/**References
Android Developers (s.a.) Guide to app architecture. Available at: https://developer.android.com/topic/architecture (Accessed: 15 September 2026).
 */