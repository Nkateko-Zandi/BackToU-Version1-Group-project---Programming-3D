package com.emerispretoria.backtou.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Body for `POST /api/auth/login`. The Android app never talks to the
 * database directly (per the Part 1 design) - it signs the user in with
 * Google/Firebase, then hands the Firebase ID token to the custom API so
 * the server can verify it (via the Firebase Admin SDK) and return/create
 * the matching `Users` row.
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