package com.emerispretoria.backtou.data.remote.dto

import com.google.gson.annotations.SerializedName

/** Mirrors the `Settings` table
class Adopted from Square Inc (2026).
 */
data class SettingsDto(
    @SerializedName("biometricEnabled") val biometricEnabled: Boolean,
    @SerializedName("notificationsEnabled") val notificationsEnabled: Boolean,
    @SerializedName("lostItemAlerts") val lostItemAlerts: Boolean,
    @SerializedName("matchAlerts") val matchAlerts: Boolean,
    @SerializedName("preferredLanguage") val preferredLanguage: String,
    @SerializedName("theme") val theme: String
)
/**
Square Inc., 2026. OkHttp. Available at: https://square.github.io/okhttp/ (Accessed: 22 September 2026).
 */