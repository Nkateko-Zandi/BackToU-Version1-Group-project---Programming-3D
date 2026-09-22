package com.emerispretoria.backtou

import android.app.Application
import com.emerispretoria.backtou.data.local.AppDatabase
import com.emerispretoria.backtou.data.remote.RetrofitClient
import com.emerispretoria.backtou.data.session.SecureSessionManager
import com.emerispretoria.backtou.data.session.SessionManager
import com.emerispretoria.backtou.util.AppLogger
/**
 * Application entry point. Owns the process-wide singletons (database,
 * network client, session manager)
 * Class adopted from Android Developers (s.a)
 */
class BackToUApplication : Application() {

    lateinit var database: AppDatabase
        private set

    lateinit var sessionManager: SessionManager
        private set

    val apiService by lazy {
        RetrofitClient.create(sessionManager)
    }

    override fun onCreate() {
        super.onCreate()
        AppLogger.i(TAG, "BackToU application starting")

        database = AppDatabase.getInstance(this)
        sessionManager = SecureSessionManager(this)

        AppLogger.i(TAG, "Core singletons initialised (database, session manager)")
    }

    companion object {
        private const val TAG = "BackToUApplication"
    }
}
/**
 * Android Developers (s.a) Navigate between destinations. Available at: https://developer.android.com/guide/navigation/navigate (Accessed: 19 September 2026).
 */