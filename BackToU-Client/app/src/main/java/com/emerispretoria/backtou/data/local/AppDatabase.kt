package com.emerispretoria.backtou.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.emerispretoria.backtou.data.local.dao.ItemDao
import com.emerispretoria.backtou.data.local.dao.ReferenceDao
import com.emerispretoria.backtou.data.local.dao.SettingsDao
import com.emerispretoria.backtou.data.local.dao.SupportDao
import com.emerispretoria.backtou.data.local.dao.UserDao
import com.emerispretoria.backtou.data.local.entity.CampusEntity
import com.emerispretoria.backtou.data.local.entity.CategoryEntity
import com.emerispretoria.backtou.data.local.entity.ChatEntity
import com.emerispretoria.backtou.data.local.entity.ChatParticipantEntity
import com.emerispretoria.backtou.data.local.entity.ClaimEntity
import com.emerispretoria.backtou.data.local.entity.DeviceTokenEntity
import com.emerispretoria.backtou.data.local.entity.ItemEntity
import com.emerispretoria.backtou.data.local.entity.ItemImageEntity
import com.emerispretoria.backtou.data.local.entity.LocationEntity
import com.emerispretoria.backtou.data.local.entity.MatchEntity
import com.emerispretoria.backtou.data.local.entity.MessageEntity
import com.emerispretoria.backtou.data.local.entity.NotificationEntity
import com.emerispretoria.backtou.data.local.entity.SettingsEntity
import com.emerispretoria.backtou.data.local.entity.UserEntity
import com.emerispretoria.backtou.util.AppLogger

/**
 * The prototype's offline/local database (Room over SQLite)
 * Adopted from Android Developers (s.a.)
 */
@Database(
    entities = [
        UserEntity::class,
        SettingsEntity::class,
        CampusEntity::class,
        LocationEntity::class,
        CategoryEntity::class,
        ItemEntity::class,
        ItemImageEntity::class,
        MatchEntity::class,
        ClaimEntity::class,
        ChatEntity::class,
        ChatParticipantEntity::class,
        MessageEntity::class,
        DeviceTokenEntity::class,
        NotificationEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun settingsDao(): SettingsDao
    abstract fun referenceDao(): ReferenceDao
    abstract fun itemDao(): ItemDao
    abstract fun supportDao(): SupportDao

    companion object {
        private const val TAG = "AppDatabase"
        private const val DATABASE_NAME = "backtou.db"

        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: build(context).also {
                    instance = it
                    AppLogger.i(TAG, "Room database '$DATABASE_NAME' initialised")
                }
            }

        private fun build(context: Context): AppDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                DATABASE_NAME
            ).build()
    }
}
/** References
 * Android Developers (s.a.) Save data in a local database using Room. Available at: https://developer.android.com/training/data-storage/room (Accessed: 19 September 2026).
 */