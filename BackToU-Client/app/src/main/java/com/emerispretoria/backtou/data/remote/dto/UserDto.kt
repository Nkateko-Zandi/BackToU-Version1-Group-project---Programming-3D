package com.emerispretoria.backtou.data.remote.dto

import com.google.gson.annotations.SerializedName

/** Mirrors the `Users` table
 * class Adopted from Square Inc (2026).
 */
data class UserDto(
    @SerializedName("id") val id: Int,
    @SerializedName("firebaseUid") val firebaseUid: String,
    @SerializedName("fullName") val fullName: String,
    @SerializedName("email") val email: String,
    @SerializedName("biometricEnabled") val biometricEnabled: Boolean,
    @SerializedName("campusId") val campusId: Int?,
    @SerializedName("campusName") val campusName: String?,
    @SerializedName("profileImageUrl") val profileImageUrl: String?,
    @SerializedName("phoneNumber") val phoneNumber: String?,
    @SerializedName("createdAt") val createdAt: String,
    @SerializedName("updatedAt") val updatedAt: String
)

/** Body for the profile-edit extension to `PUT /api/users/me`. */
data class UpdateProfileRequest(
    @SerializedName("fullName") val fullName: String,
    @SerializedName("phoneNumber") val phoneNumber: String?,
    @SerializedName("campusId") val campusId: Int?
)
/**
Square Inc., 2026. OkHttp. Available at: https://square.github.io/okhttp/ (Accessed: 22 September 2026).
 */