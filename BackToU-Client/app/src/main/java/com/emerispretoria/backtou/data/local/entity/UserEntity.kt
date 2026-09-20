package com.emerispretoria.backtou.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

/**
 * Local cache of the signed-in user's profile row, mirroring the `Users`
 * table from the Part 1 data model. Populated from `GET /api/users/me`
 * after login and read back whenever the device is offline so Profile can
 * still render something meaningful.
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