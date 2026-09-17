package com.emerispretoria.backtou.data.remote.dto

import com.google.gson.annotations.SerializedName

/** Mirrors the `Settings` table used by `GET/PUT /api/users/settings`. */
data class SettingsDto(
    @SerializedName("biometricEnabled") val biometricEnabled: Boolean,
    @SerializedName("notificationsEnabled") val notificationsEnabled: Boolean,
    @SerializedName("lostItemAlerts") val lostItemAlerts: Boolean,
    @SerializedName("matchAlerts") val matchAlerts: Boolean,
    @SerializedName("preferredLanguage") val preferredLanguage: String,
    @SerializedName("theme") val theme: String
)