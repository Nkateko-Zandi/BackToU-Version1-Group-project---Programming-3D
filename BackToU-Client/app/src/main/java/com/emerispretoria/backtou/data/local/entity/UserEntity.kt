package com.emerispretoria.backtou.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

/**
 * Local cache of the signed-in user's profile row.
 * class adopted from Android Developers (s.a.)
 */
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val id: Int,
    @SerializedName("firebaseUid") val firebaseUid: String?,
    val fullName: String,
    val email: String,
    val biometricEnabled: Boolean,
    val campusId: Int?,
    val campusName: String?,
    val profileImageUrl: String?,
    val phoneNumber: String?,
    val createdAt: String,
    val updatedAt: String
)
/**
 * Android Developers (s.a.) Defining data using Room entities. Available at: https://developer.android.com/training/data-storage/room/defining-data (Accessed: 19 September 2026).
 */