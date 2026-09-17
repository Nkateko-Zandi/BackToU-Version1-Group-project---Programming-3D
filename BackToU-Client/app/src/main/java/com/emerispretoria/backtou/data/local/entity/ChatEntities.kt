package com.emerispretoria.backtou.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Local cache tables for messaging (`Chats`, `ChatParticipant`, `Messages`
 * in the Part 1 data model). Set up here as part of the shared database;
 * the chat UI itself is a user-defined feature owned by another member.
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