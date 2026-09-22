package com.emerispretoria.backtou.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
Class adopted from Android Developers (s.a.)
 */

@Entity(tableName = "campuses")
data class CampusEntity(
    @PrimaryKey
    val id: Int,
    val name: String,
    val city: String
)

@Entity(
    tableName = "locations",
    foreignKeys = [
        ForeignKey(
            entity = CampusEntity::class,
            parentColumns = ["id"],
            childColumns = ["campusId"]
        )
    ],
    indices = [Index("campusId")]
)
data class LocationEntity(
    @PrimaryKey
    val id: Int,
    val campusId: Int,
    val building: String,
    val latitude: Double?,
    val longitude: Double?
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey
    val id: Int,
    val name: String,
    val iconKey: String?
)
/** References
 * Android Developers (s.a.) Defining data using Room entities. Available at: https://developer.android.com/training/data-storage/room/defining-data (Accessed: 19 September 2026).
 */