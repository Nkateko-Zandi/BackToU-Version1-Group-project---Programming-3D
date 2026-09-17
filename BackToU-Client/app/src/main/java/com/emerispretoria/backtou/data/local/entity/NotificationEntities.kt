package com.emerispretoria.backtou.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Local cache tables for `DeviceTokens` (push notification registration)
 * and `Notifications` from the Part 1 data model. Notifications are read
 * through here so the bell/notifications screen works offline; the FCM
 * wiring itself (POE-phase push notifications) registers tokens into
 * [DeviceTokenEntity] once implemented.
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