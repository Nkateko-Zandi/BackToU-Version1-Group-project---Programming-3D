package com.emerispretoria.backtou.util

import android.util.Log
import com.emerispretoria.backtou.BuildConfig

/**
 * Thin wrapper around [android.util.Log] used across the app
 * Object adopted from Android Developers (2026)
 */
object AppLogger {

    private const val GLOBAL_PREFIX = "BackToU"

    fun v(tag: String, message: String) {
        if (BuildConfig.DEBUG) Log.v(prefixed(tag), message)
    }

    fun d(tag: String, message: String) {
        if (BuildConfig.DEBUG) Log.d(prefixed(tag), message)
    }

    fun i(tag: String, message: String) {
        Log.i(prefixed(tag), message)
    }

    fun w(tag: String, message: String, throwable: Throwable? = null) {
        Log.w(prefixed(tag), message, throwable)
    }

    fun e(tag: String, message: String, throwable: Throwable? = null) {
        Log.e(prefixed(tag), message, throwable)
    }

    private fun prefixed(tag: String) = "$GLOBAL_PREFIX/$tag"
}
/**
 * Android Developers., 2026. Guide to app architecture. Available at: https://developer.android.com/topic/architecture (Accessed: 19 September 2026).
 */