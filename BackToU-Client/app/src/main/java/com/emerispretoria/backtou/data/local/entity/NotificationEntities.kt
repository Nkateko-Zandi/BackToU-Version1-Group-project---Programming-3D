package com.emerispretoria.backtou.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Local cache tables for `DeviceTokens` (push notification registration)
 * Class adopted from Android Developers (s.a.)
 */

@Entity(tableName = "device_tokens")
data class DeviceTokenEntity(
    @PrimaryKey
    val id: Int,
    val userId: Int,
    val token: String,
    val platform: String = "ANDROID",
    val registeredAt: String
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey
    val id: Int,
    val userId: Int,
    val type: String, // "MATCH" | "MESSAGE" | "CLAIM_UPDATE" | "STATUS_CHANGE"
    val title: String,
    val body: String,
    val relatedItemId: Int?,
    val isRead: Boolean,
    val createdAt: String
)
/** References
 * Android Developers (s.a.) Defining data using Room entities. Available at: https://developer.android.com/training/data-storage/room/defining-data (Accessed: 19 September 2026).
 */