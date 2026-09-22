package com.emerispretoria.backtou.data.remote

import com.emerispretoria.backtou.BuildConfig
import com.emerispretoria.backtou.data.session.SessionManager
import com.emerispretoria.backtou.util.AppLogger
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Builds the single [ApiService] instance used across the app.
 * Object adopted from Square Inc (2026)
 */
object RetrofitClient {

    private const val TAG = "RetrofitClient"
    private const val TIMEOUT_SECONDS = 30L

    fun create(sessionManager: SessionManager): ApiService {
        val loggingInterceptor = HttpLoggingInterceptor { message ->
            AppLogger.d(TAG, message)
        }.apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .addInterceptor(AuthInterceptor(sessionManager))
            .addInterceptor(loggingInterceptor)
            .build()

        AppLogger.i(TAG, "Retrofit client created for base URL: ${BuildConfig.API_BASE_URL}")

        return Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
/** References
Square Inc., 2026. Retrofit. Available at: https://square.github.io/retrofit/ (Accessed: 22 September 2026).
 */