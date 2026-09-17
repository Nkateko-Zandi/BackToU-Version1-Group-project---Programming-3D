package com.emerispretoria.backtou.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Local cache/offline draft of a user's `Settings` row. `isSynced` tracks
 * whether this copy still needs to be pushed to `PUT /api/users/settings`
 * (e.g. the user changed a preference while offline).
 */
@Entity(tableName = "settings")
data class SettingsEntity(
    @PrimaryKey
    val userId: Int,
    val biometricEnabled: Boolean,
    val notificationsEnabled: Boolean,
    val lostItemAlerts: Boolean,
    val matchAlerts: Boolean,
    val preferredLanguage: String,
    val theme: String,
    val isSynced: Boolean = true
)