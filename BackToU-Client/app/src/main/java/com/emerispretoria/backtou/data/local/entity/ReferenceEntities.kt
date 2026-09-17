package com.emerispretoria.backtou.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Small, mostly-static lookup tables from the Part 1 data model
 * (`Campuses`, `Locations`, `Categories`). Grouped in one file since each
 * is only a handful of fields; they back campus/category pickers used
 * across Profile, Settings and (later) the report-item screens.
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