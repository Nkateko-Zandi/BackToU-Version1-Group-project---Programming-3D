package com.emerispretoria.backtou.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Local cache/offline draft of a user's `Settings` row.
 * Class adopted from Android Developers (s.a.)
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
/** References
 * Android Developers (s.a.) Defining data using Room entities. Available at: https://developer.android.com/training/data-storage/room/defining-data (Accessed: 19 September 2026).
 */