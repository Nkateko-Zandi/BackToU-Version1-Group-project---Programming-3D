package com.emerispretoria.backtou.util

/**
 * Wraps the outcome of a repository operation so the UI layer
 * Class adopted from Android Developers (2026)
 */
sealed class Resource<out T> {
    data class Success<T>(val data: T, val fromCache: Boolean = false) : Resource<T>()
    data class Error(val message: String, val cause: Throwable? = null) : Resource<Nothing>()
    data object Loading : Resource<Nothing>()
}
/**
 * Android Developers., 2026. Guide to app architecture. Available at: https://developer.android.com/topic/architecture (Accessed: 19 September 2026).
 */