package com.emerispretoria.backtou.util

/**
 * Pure, Android-free input validation used by the auth/profile/settings
 * screens. Kept dependency-free (no Context, no Android APIs) so it is
 * trivial to unit test on the JVM and reusable from any screen in the app,
 * including ones other members add later (report forms, chat, etc.).
 */
object Validators {

    private val EMAIL_REGEX = Regex(
        "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    )

    // Accepts 06xxxxxxxx / 07xxxxxxxx / 08xxxxxxxx (10 digits) or +27 followed
    // by 9 digits, with optional spaces - the common South African formats.
    private val SA_PHONE_REGEX = Regex(
        "^(\\+27\\s?\\d{9}|0\\d{9})$"
    )

    private val NAME_REGEX = Regex("^[A-Za-z][A-Za-z '-]{1,}$")

    fun isValidEmail(email: String): Boolean =
        email.isNotBlank() && EMAIL_REGEX.matches(email.trim())

    fun isValidFullName(name: String): Boolean =
        name.trim().length >= 2 && NAME_REGEX.matches(name.trim())


    /** Phone number is optional across the app, so a blank value is valid. */
    fun isValidOptionalPhone(phone: String): Boolean =
        phone.isBlank() || SA_PHONE_REGEX.matches(phone.trim())

    fun isValidPassword(password: String): Boolean = password.length >= 8

    fun isNotBlank(value: String): Boolean = value.isNotBlank()
}