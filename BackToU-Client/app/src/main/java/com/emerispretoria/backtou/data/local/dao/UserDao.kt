package com.emerispretoria.backtou.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.emerispretoria.backtou.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

//Interface Adopted from Android Developers (s.a.)
@Dao
interface UserDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(user: UserEntity)

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    suspend fun getUserOnce(userId: Int): UserEntity?

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    fun observeUser(userId: Int): Flow<UserEntity?>

    @Query("DELETE FROM users")
    suspend fun clearAll()
}
/** References
 * Android Developers (s.a.) Access data using Room DAOs. Available at: https://developer.android.com/training/data-storage/room/accessing-data (Accessed: 19 September 2026).
 */