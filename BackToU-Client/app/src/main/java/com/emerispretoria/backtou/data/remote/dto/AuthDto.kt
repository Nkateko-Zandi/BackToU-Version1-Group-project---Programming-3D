package com.emerispretoria.backtou.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Body for `POST /api/auth/login`.
 * //classes Adopted from Square Inc (2026).
 */
data class LoginRequest(
    @SerializedName("idToken") val idToken: String,
    @SerializedName("fullName") val fullName: String?,
    @SerializedName("email") val email: String?
)

data class LoginResponse(
    @SerializedName("sessionToken") val sessionToken: String,
    @SerializedName("user") val user: UserDto,
    @SerializedName("isNewUser") val isNewUser: Boolean
)
data class RegisterRequest(
    @SerializedName("fullName") val fullName: String,
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

data class PasswordLoginRequest(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)
/**
Square Inc., 2026. OkHttp. Available at: https://square.github.io/okhttp/ (Accessed: 22 September 2026).
 */