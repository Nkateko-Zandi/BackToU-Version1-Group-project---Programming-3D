package com.emerispretoria.backtou.data.remote.dto

import com.google.gson.annotations.SerializedName

//classes Adopted from Square Inc (2026).
data class NotificationDto(
    @SerializedName("id") val id: Int,
    @SerializedName("type") val type: String,
    @SerializedName("title") val title: String,
    @SerializedName("body") val body: String,
    @SerializedName("relatedItemId") val relatedItemId: Int?,
    @SerializedName("isRead") val isRead: Boolean,
    @SerializedName("createdAt") val createdAt: String
)

/** Body for `POST /api/sync/items` - pushes offline-created reports up once back online. */
data class SyncItemsRequest(
    @SerializedName("items") val items: List<CreateItemRequest>
)
/**
Square Inc., 2026. OkHttp. Available at: https://square.github.io/okhttp/ (Accessed: 22 September 2026).
 */