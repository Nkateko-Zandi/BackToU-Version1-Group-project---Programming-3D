package com.emerispretoria.backtou.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Mirrors the `Items` table.
 * //classes Adopted from Square Inc (2026).
 */
data class ItemDto(
    @SerializedName("id") val id: Int,
    @SerializedName("type") val type: String,
    @SerializedName("name") val name: String,
    @SerializedName("description") val description: String,
    @SerializedName("categoryId") val categoryId: Int?,
    @SerializedName("locationId") val locationId: Int?,
    @SerializedName("locationName") val locationName: String? = null,
    @SerializedName("dateReported") val dateReported: String,
    @SerializedName("timeReported") val timeReported: String?,
    @SerializedName("status") val status: String,
    @SerializedName("createdBy") val createdBy: Int,
    @SerializedName("safeCollectionLocation") val safeCollectionLocation: String?,
    @SerializedName("images") val images: List<String> = emptyList()
)

data class CreateItemRequest(
    @SerializedName("type") val type: String,
    @SerializedName("name") val name: String,
    @SerializedName("description") val description: String,
    @SerializedName("categoryId") val categoryId: Int?,
    @SerializedName("locationId") val locationId: Int?,
    @SerializedName("dateReported") val dateReported: String,
    @SerializedName("timeReported") val timeReported: String? = null,
    @SerializedName("safeCollectionLocation") val safeCollectionLocation: String? = null
)

fun String.toAbsoluteImageUrl(): String =
    if (this.startsWith("http")) this
    else com.emerispretoria.backtou.BuildConfig.API_BASE_URL.trimEnd('/') + this
/**
Square Inc., 2026. OkHttp. Available at: https://square.github.io/okhttp/ (Accessed: 22 September 2026).
 */