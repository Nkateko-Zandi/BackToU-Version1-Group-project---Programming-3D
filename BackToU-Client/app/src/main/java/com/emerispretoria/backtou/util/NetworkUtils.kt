package com.emerispretoria.backtou.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

/** Small helper used to decide whether to hit the API or fall back to the Room cache. */
object NetworkUtils {

    fun isOnline(context: Context): Boolean {
        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return false

        val network = connectivityManager.activeNetwork ?: return false
        val capabilities =
            connectivityManager.getNetworkCapabilities(network) ?: return false

        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}