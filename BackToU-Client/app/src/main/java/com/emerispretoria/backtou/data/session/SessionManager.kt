package com.emerispretoria.backtou.data.session

/**
 * Abstraction over "where the signed-in session is stored" so the
 * repositories in `data/repository` can be unit tested with a plain fake
 * instead of needing a real Android [android.content.Context] /
 * EncryptedSharedPreferences in every test. [SecureSessionManager] is the
 * real, on-device implementation used by the app.
 */
interface SessionManager {
    fun saveSession(sessionToken: String, userId: Int)
    fun getSessionToken(): String?
    fun getUserId(): Int?
    fun isLoggedIn(): Boolean
    fun clearSession()
}