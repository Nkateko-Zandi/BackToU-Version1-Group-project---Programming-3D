package com.emerispretoria.backtou.data.remote

import com.emerispretoria.backtou.data.session.SessionManager
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Attaches the signed-in user's session token
 * class Adopted from Square Inc (2026).
 */
class AuthInterceptor(private val sessionManager: SessionManager) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val token = sessionManager.getSessionToken()

        val request = if (token.isNullOrBlank()) {
            original
        } else {
            original.newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
        }

        return chain.proceed(request)
    }
}
/**
Square Inc., 2026. OkHttp. Available at: https://square.github.io/okhttp/ (Accessed: 22 September 2026).
 */