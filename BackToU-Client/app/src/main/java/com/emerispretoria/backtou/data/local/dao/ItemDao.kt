package com.emerispretoria.backtou.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.emerispretoria.backtou.data.local.entity.ItemEntity
import com.emerispretoria.backtou.data.local.entity.ItemImageEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO for the lost/found report tables. Provided as part of the shared
 * database setup for Member 2 (report creation) and Member 3
 * (browse/search/recovery) to build against; this member does not use it
 * directly beyond seeding/reading for offline-sync groundwork.
 */
@Dao
interface ItemDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: ItemEntity): Long

    @Update
    suspend fun updateItem(item: ItemEntity)

    @Query("SELECT * FROM items ORDER BY dateReported DESC")
    fun observeAllItems(): Flow<List<ItemEntity>>

    @Query("SELECT * FROM items WHERE type = :type ORDER BY dateReported DESC")
    fun observeItemsByType(type: String): Flow<List<ItemEntity>>

    @Query("SELECT * FROM items WHERE syncStatus = 'PENDING'")
    suspend fun getPendingSyncItems(): List<ItemEntity>

    @Query("SELECT * FROM items WHERE createdBy = :userId ORDER BY dateReported DESC")
    fun observeItemsForUser(userId: Int): Flow<List<ItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertImages(images: List<ItemImageEntity>)

    @Query("SELECT * FROM item_images WHERE itemLocalId = :itemLocalId")
    fun observeImagesForItem(itemLocalId: Long): Flow<List<ItemImageEntity>>
}