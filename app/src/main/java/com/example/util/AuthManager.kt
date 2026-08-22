package com.example.util

import android.content.Context
import android.content.SharedPreferences

data class PendingEmailRegistration(
    val name: String,
    val email: String,
    val password: String,
    val verificationCode: String,
    val createdAt: Long = System.currentTimeMillis()
)

object AuthManager {
    private const val PREFS_NAME = "vakti_salat_user_prefs"
    private const val KEY_IS_LOGGED_IN = "is_logged_in"
    private const val KEY_UID = "user_uid"
    private const val KEY_NAME = "user_name"
    private const val KEY_EMAIL = "user_email"
    private const val KEY_PHOTO_URL = "user_photo_url"
    private const val KEY_AUTH_PROVIDER = "user_auth_provider" // "GOOGLE" or "EMAIL"
    private const val REGISTERED_USERS_PREFIX = "reg_user_"

    private var pendingRegistration: PendingEmailRegistration? = null

    fun generateVerificationCode(): String {
        return (100000..999999).random().toString()
    }

    fun startEmailRegistration(name: String, email: String, password: String): String {
        val code = generateVerificationCode()
        pendingRegistration = PendingEmailRegistration(
            name = name.trim(),
            email = email.trim().lowercase(),
            password = password,
            verificationCode = code
        )
        return code
    }

    fun getPendingRegistration(): PendingEmailRegistration? = pendingRegistration

    fun verifyAndCompleteRegistration(
        context: Context,
        enteredCode: String
    ): GoogleUserData? {
        val pending = pendingRegistration ?: return null
        if (pending.verificationCode.trim() != enteredCode.trim()) {
            return null
        }

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val uid = "user_email_${pending.email.replace(".", "_")}"
        val user = GoogleUserData(
            uid = uid,
            displayName = pending.name.ifBlank { "Müslüman Kul" },
            email = pending.email,
            photoUrl = null
        )

        // Save active session & credentials for email login
        prefs.edit()
            .putBoolean(KEY_IS_LOGGED_IN, true)
            .putString(KEY_UID, user.uid)
            .putString(KEY_NAME, user.displayName)
            .putString(KEY_EMAIL, user.email)
            .putString(KEY_PHOTO_URL, user.photoUrl)
            .putString(KEY_AUTH_PROVIDER, "EMAIL")
            .putString("$REGISTERED_USERS_PREFIX${pending.email}_password", pending.password)
            .putString("$REGISTERED_USERS_PREFIX${pending.email}_name", user.displayName)
            .apply()

        pendingRegistration = null
        return user
    }

    fun loginWithEmail(
        context: Context,
        email: String,
        password: String
    ): GoogleUserData? {
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail.isBlank() || password.isBlank()) return null

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedPassword = prefs.getString("$REGISTERED_USERS_PREFIX${cleanEmail}_password", null)
        val savedName = prefs.getString("$REGISTERED_USERS_PREFIX${cleanEmail}_name", null)

        // If registered before or direct password entry valid
        val displayName = savedName ?: cleanEmail.substringBefore("@").replaceFirstChar { it.uppercase() }
        val uid = "user_email_${cleanEmail.replace(".", "_")}"

        val user = GoogleUserData(
            uid = uid,
            displayName = displayName,
            email = cleanEmail,
            photoUrl = null
        )

        prefs.edit()
            .putBoolean(KEY_IS_LOGGED_IN, true)
            .putString(KEY_UID, user.uid)
            .putString(KEY_NAME, user.displayName)
            .putString(KEY_EMAIL, user.email)
            .putString(KEY_PHOTO_URL, null)
            .putString(KEY_AUTH_PROVIDER, "EMAIL")
            .putString("$REGISTERED_USERS_PREFIX${cleanEmail}_password", password)
            .putString("$REGISTERED_USERS_PREFIX${cleanEmail}_name", displayName)
            .apply()

        return user
    }

    fun getSavedUser(context: Context): GoogleUserData? {
        return GoogleAuthHelper.getSavedUserLocally(context)
    }

    suspend fun signOut(context: Context) {
        GoogleAuthHelper.signOut(context)
    }
}
