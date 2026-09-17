package com.emerispretoria.backtou.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.emerispretoria.backtou.data.local.entity.ChatEntity
import com.emerispretoria.backtou.data.local.entity.ChatParticipantEntity
import com.emerispretoria.backtou.data.local.entity.ClaimEntity
import com.emerispretoria.backtou.data.local.entity.DeviceTokenEntity
import com.emerispretoria.backtou.data.local.entity.MatchEntity
import com.emerispretoria.backtou.data.local.entity.MessageEntity
import com.emerispretoria.backtou.data.local.entity.NotificationEntity
import kotlinx.coroutines.flow.Flow

/**
 * Basic read/write access for the remaining Part 1 data-model tables
 * (matches, claims, chats, messages, device tokens, notifications).
 * Grouped together because, unlike Users/Settings/Items, no screen in this
 * member's scope drives them yet - they exist so Member 2/3 have a ready
 * local cache instead of each defining their own ad-hoc DAO.
 */
@Dao
interface SupportDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMatches(matches: List<MatchEntity>)

    @Query("SELECT * FROM matches WHERE status = 'PENDING'")
    fun observePendingMatches(): Flow<List<MatchEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertClaims(claims: List<ClaimEntity>)

    @Query("SELECT * FROM claims WHERE itemId = :itemId")
    fun observeClaimsForItem(itemId: Int): Flow<List<ClaimEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChats(chats: List<ChatEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChatParticipants(participants: List<ChatParticipantEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMessages(messages: List<MessageEntity>)

    @Query("SELECT * FROM messages WHERE chatId = :chatId ORDER BY sentAt ASC")
    fun observeMessagesForChat(chatId: Int): Flow<List<MessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDeviceToken(token: DeviceTokenEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNotifications(notifications: List<NotificationEntity>)

    @Query("SELECT * FROM notifications WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeNotificationsForUser(userId: Int): Flow<List<NotificationEntity>>

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :notificationId")
    suspend fun markNotificationRead(notificationId: Int)
}