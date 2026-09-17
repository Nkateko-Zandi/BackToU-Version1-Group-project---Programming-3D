package com.emerispretoria.backtou.util

import android.util.Log
import com.emerispretoria.backtou.BuildConfig

/**
 * Thin wrapper around [android.util.Log] used across the app so every log
 * line is prefixed consistently and verbose/debug logs are automatically
 * dropped from release builds (they still run in debug so behaviour during
 * grading/demoing is unaffected).
 *
 * Every module should log through here rather than calling [Log] directly,
 * per the assignment requirement to "incorporate functional logging... to
 * demonstrate a clear programmatic understanding of the application's
 * lifecycle and state transitions".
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