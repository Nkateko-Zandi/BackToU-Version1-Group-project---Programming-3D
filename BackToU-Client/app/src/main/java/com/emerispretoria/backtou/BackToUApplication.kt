package com.emerispretoria.backtou

import android.app.Application
import com.emerispretoria.backtou.data.local.AppDatabase
import com.emerispretoria.backtou.data.remote.RetrofitClient
import com.emerispretoria.backtou.data.session.SecureSessionManager
import com.emerispretoria.backtou.data.session.SessionManager
import com.emerispretoria.backtou.util.AppLogger
/**
 * Application entry point. Owns the process-wide singletons (database,
 * network client, session manager) so every screen reaches them the same
 * way instead of each constructing its own copy.
 *
 * There is no DI framework (Hilt/Koin) in this prototype: with three people
 * touching the same module concurrently, a hand-rolled service locator is
 * easier for everyone to read and merge than debugging annotation
 * processing across branches. It can be swapped for Hilt later without
 * touching call sites, since screens only ever reach these through
 * [BackToUApplication.database] / [.sessionManager] / [.apiService].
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