package com.emerispretoria.backtou.data.remote

import com.emerispretoria.backtou.data.session.SessionManager
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Attaches the signed-in user's session token (see [SessionManager]) to
 * every outgoing API request as a bearer token, so the ASP.NET Core API
 * can identify who is calling without each repository having to remember
 * to add the header itself.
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