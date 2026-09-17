package com.emerispretoria.backtou.data.remote.dto

import com.google.gson.annotations.SerializedName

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