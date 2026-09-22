package com.emerispretoria.backtou.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Local cache/offline-draft tables backing the "Items" (lost + found
 * reports)
 * Class adopted from Android Developers (s.a.)
 */
@Entity(
    tableName = "items",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"]
        ),
        ForeignKey(
            entity = LocationEntity::class,
            parentColumns = ["id"],
            childColumns = ["locationId"]
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["createdBy"]
        )
    ],
    indices = [Index("categoryId"), Index("locationId"), Index("createdBy")]
)
data class ItemEntity(
    @PrimaryKey(autoGenerate = true)
    val localId: Long = 0,
    val id: Int?,
    val type: String, // "LOST" | "FOUND"
    val name: String,
    val description: String,
    val categoryId: Int?,
    val locationId: Int?,
    val dateReported: String,
    val timeReported: String?,
    val status: String, // "ACTIVE" | "POTENTIAL_MATCH" | "CLAIMED" | "RESOLVED"
    val createdBy: Int,
    val safeCollectionLocation: String?,
    val createdAt: String,
    val updatedAt: String,
    val syncStatus: String = "SYNCED" // "PENDING" | "SYNCED" | "FAILED"
)

@Entity(
    tableName = "item_images",
    foreignKeys = [
        ForeignKey(
            entity = ItemEntity::class,
            parentColumns = ["localId"],
            childColumns = ["itemLocalId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("itemLocalId")]
)
data class ItemImageEntity(
    @PrimaryKey(autoGenerate = true)
    val localId: Long = 0,
    val itemLocalId: Long,
    val remoteId: Int?,
    val imageUrl: String,
    val uploadedAt: String
)
/** References
 * Android Developers (s.a.) Defining data using Room entities. Available at: https://developer.android.com/training/data-storage/room/defining-data (Accessed: 19 September 2026).
 */