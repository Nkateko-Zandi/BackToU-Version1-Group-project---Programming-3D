package com.emerispretoria.backtou.util

/**
 * Wraps the outcome of a repository operation so the UI layer always
 * handles loading/success/error explicitly instead of assuming the happy
 * path - this is how invalid input and network failures are surfaced
 * without crashing the app (offline, a bad response, etc.).
 *
 * [Success.fromCache] lets a repository tell the UI "this is the last
 * good value we had, not a fresh one" so screens like Profile can show a
 * cached copy plus an offline badge instead of a blank error state.
 */
sealed class Resource<out T> {
    data class Success<T>(val data: T, val fromCache: Boolean = false) : Resource<T>()
    data class Error(val message: String, val cause: Throwable? = null) : Resource<Nothing>()
    data object Loading : Resource<Nothing>()
}