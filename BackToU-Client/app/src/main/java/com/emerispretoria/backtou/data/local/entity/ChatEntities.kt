package com.emerispretoria.backtou.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Local cache tables for messaging
 * Class adopted from Android Developers (s.a.)
 */

@Entity(tableName = "chats")
data class ChatEntity(
    @PrimaryKey
    val id: Int,
    val itemId: Int?,
    val createdAt: String
)

@Entity(tableName = "chat_participants", primaryKeys = ["chatId", "userId"])
data class ChatParticipantEntity(
    val chatId: Int,
    val userId: Int,
    val joinedAt: String
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey
    val id: Int,
    val chatId: Int,
    val senderId: Int,
    val content: String,
    val sentAt: String,
    val isRead: Boolean
)
/** References
 * Android Developers (s.a.) Defining data using Room entities. Available at: https://developer.android.com/training/data-storage/room/defining-data (Accessed: 19 September 2026).
 */