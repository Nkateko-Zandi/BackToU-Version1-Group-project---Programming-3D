package com.emerispretoria.backtou.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.emerispretoria.backtou.data.local.entity.SettingsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SettingsDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(settings: SettingsEntity)

    @Query("SELECT * FROM settings WHERE userId = :userId LIMIT 1")
    suspend fun getSettingsOnce(userId: Int): SettingsEntity?

    @Query("SELECT * FROM settings WHERE userId = :userId LIMIT 1")
    fun observeSettings(userId: Int): Flow<SettingsEntity?>

    @Query("SELECT * FROM settings WHERE isSynced = 0 LIMIT 1")
    suspend fun getUnsyncedSettings(): SettingsEntity?
}