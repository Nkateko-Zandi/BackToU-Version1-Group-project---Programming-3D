package com.emerispretoria.backtou.data.remote.dto

import com.google.gson.annotations.SerializedName

//classes Adopted from Square Inc (2026).
data class MessageDto(
    @SerializedName("id") val id: Int,
    @SerializedName("chatId") val chatId: Int,
    @SerializedName("senderId") val senderId: Int,
    @SerializedName("content") val content: String,
    @SerializedName("sentAt") val sentAt: String,
    @SerializedName("isRead") val isRead: Boolean
)

data class SendMessageRequest(
    @SerializedName("chatId") val chatId: Int,
    @SerializedName("content") val content: String
)
/**
Square Inc., 2026. OkHttp. Available at: https://square.github.io/okhttp/ (Accessed: 22 September 2026).
 */