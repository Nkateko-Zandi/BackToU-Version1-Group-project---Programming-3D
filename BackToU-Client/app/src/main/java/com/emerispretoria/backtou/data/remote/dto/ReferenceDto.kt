package com.emerispretoria.backtou.data.remote.dto

import com.google.gson.annotations.SerializedName

//classes Adopted from Square Inc (2026).
data class CategoryDto(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("iconKey") val iconKey: String?
)

data class LocationDto(
    @SerializedName("id") val id: Int,
    @SerializedName("campusId") val campusId: Int,
    @SerializedName("building") val building: String,
    @SerializedName("latitude") val latitude: Double?,
    @SerializedName("longitude") val longitude: Double?
)

data class CampusDto(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("city") val city: String
)
/**
Square Inc., 2026. OkHttp. Available at: https://square.github.io/okhttp/ (Accessed: 22 September 2026).
 */
