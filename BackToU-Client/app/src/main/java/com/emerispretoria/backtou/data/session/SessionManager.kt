package com.emerispretoria.backtou.data.session

/**
 * Abstraction over "where the signed-in session is stored" so the
 * repositories in `data/repository` can be unit tested with a plain fake
 * instead of needing a real Android [android.content.Context]
 */
//Interface adopted from Android Developers (s.a.)
interface SessionManager {
    fun saveSession(sessionToken: String, userId: Int)
    fun getSessionToken(): String?
    fun getUserId(): Int?
    fun isLoggedIn(): Boolean
    fun clearSession()
}
/**References
Android Developers (s.a.) Guide to app architecture. Available at: https://developer.android.com/topic/architecture (Accessed: 15 September 2026).
 */