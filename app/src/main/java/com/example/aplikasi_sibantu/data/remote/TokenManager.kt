package com.example.aplikasi_sibantu.data.remote

import android.content.Context
import com.example.aplikasi_sibantu.data.auth.UserAccount

/**
 * Menyimpan token Sanctum dan ringkasan profil user aktif di SharedPreferences.
 * Password tidak pernah disimpan di perangkat.
 */
class TokenManager(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE,
    )

    fun saveSession(token: String, user: UserAccount, rememberMe: Boolean? = null) {
        val editor = prefs.edit()
            .putString(KEY_AUTH_TOKEN, token)
            .putLong(KEY_USER_ID, user.id)
            .putString(KEY_USER_NAME, user.fullName)
            .putString(KEY_USER_EMAIL, user.email)
            .putString(KEY_USER_PHONE, user.phone)
            .putString(KEY_USER_ROLE, user.role)
            .putString(KEY_USER_STATUS, user.status)
            .putString(KEY_USER_PHOTO_URL, user.photoUrl)
            .putBoolean(KEY_HAS_PROVIDER_PROFILE, user.hasProviderProfile)
            .putString(KEY_PROVIDER_VERIFIED, user.providerVerified)
            .putString(KEY_PROVIDER_AVAILABILITY, user.providerAvailability)
            .putBoolean(KEY_HAS_RETURNING_USER, true)

        if (rememberMe != null) {
            editor.putBoolean(KEY_REMEMBER_ME, rememberMe)
            if (rememberMe) {
                editor.putString(KEY_REMEMBERED_EMAIL, user.email)
            } else {
                editor.remove(KEY_REMEMBERED_EMAIL)
            }
        }

        editor.apply()
    }

    fun updateCachedUser(user: UserAccount) {
        prefs.edit()
            .putLong(KEY_USER_ID, user.id)
            .putString(KEY_USER_NAME, user.fullName)
            .putString(KEY_USER_EMAIL, user.email)
            .putString(KEY_USER_PHONE, user.phone)
            .putString(KEY_USER_ROLE, user.role)
            .putString(KEY_USER_STATUS, user.status)
            .putString(KEY_USER_PHOTO_URL, user.photoUrl)
            .putBoolean(KEY_HAS_PROVIDER_PROFILE, user.hasProviderProfile)
            .putString(KEY_PROVIDER_VERIFIED, user.providerVerified)
            .putString(KEY_PROVIDER_AVAILABILITY, user.providerAvailability)
            .apply()
    }

    /**
     * Memperbarui cache tampilan status penyedia di perangkat.
     * PENTING: Hanya untuk cache tampilan, TIDAK BOLEH dipakai untuk memberi akses Dashboard Penyedia.
     */
    fun updateProviderDisplayCache(
        hasProviderProfile: Boolean,
        verified: String?,
        availability: String?,
    ) {
        prefs.edit()
            .putBoolean(KEY_HAS_PROVIDER_PROFILE, hasProviderProfile)
            .putString(KEY_PROVIDER_VERIFIED, verified)
            .putString(KEY_PROVIDER_AVAILABILITY, availability)
            .apply()
    }

    fun getToken(): String? {
        val token = prefs.getString(KEY_AUTH_TOKEN, null)
        return if (token.isNullOrBlank()) null else token
    }

    fun getCurrentUser(): UserAccount? {
        if (getToken() == null) return null
        val email = prefs.getString(KEY_USER_EMAIL, null)
        val fullName = prefs.getString(KEY_USER_NAME, null)
        if (email.isNullOrBlank() || fullName.isNullOrBlank()) return null

        return UserAccount(
            id = prefs.getLong(KEY_USER_ID, 0L),
            fullName = fullName,
            email = email,
            phone = prefs.getString(KEY_USER_PHONE, "").orEmpty(),
            role = prefs.getString(KEY_USER_ROLE, "user").orEmpty(),
            status = prefs.getString(KEY_USER_STATUS, "active").orEmpty(),
            photoUrl = prefs.getString(KEY_USER_PHOTO_URL, null),
            hasProviderProfile = prefs.getBoolean(KEY_HAS_PROVIDER_PROFILE, false),
            providerVerified = prefs.getString(KEY_PROVIDER_VERIFIED, null),
            providerAvailability = prefs.getString(KEY_PROVIDER_AVAILABILITY, null),
        )
    }

    fun isLoggedIn(): Boolean = getToken() != null && getCurrentUser() != null

    fun clearSession() {
        prefs.edit()
            .remove(KEY_AUTH_TOKEN)
            .remove(KEY_USER_ID)
            .remove(KEY_USER_NAME)
            .remove(KEY_USER_EMAIL)
            .remove(KEY_USER_PHONE)
            .remove(KEY_USER_ROLE)
            .remove(KEY_USER_STATUS)
            .remove(KEY_USER_PHOTO_URL)
            .remove(KEY_HAS_PROVIDER_PROFILE)
            .remove(KEY_PROVIDER_VERIFIED)
            .remove(KEY_PROVIDER_AVAILABILITY)
            .putBoolean(KEY_HAS_RETURNING_USER, true)
            .apply()
    }

    fun markReturningUser() {
        prefs.edit()
            .putBoolean(KEY_HAS_RETURNING_USER, true)
            .apply()
    }

    fun isReturningUser(): Boolean = prefs.getBoolean(KEY_HAS_RETURNING_USER, false)

    fun getRememberedEmail(): String? {
        if (!prefs.getBoolean(KEY_REMEMBER_ME, false)) return null
        return prefs.getString(KEY_REMEMBERED_EMAIL, null)
    }

    companion object {
        private const val PREFS_NAME = "sibantu_session_prefs"
        private const val KEY_AUTH_TOKEN = "auth_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_USER_PHONE = "user_phone"
        private const val KEY_USER_ROLE = "user_role"
        private const val KEY_USER_STATUS = "user_status"
        private const val KEY_USER_PHOTO_URL = "user_photo_url"
        private const val KEY_HAS_PROVIDER_PROFILE = "has_provider_profile"
        private const val KEY_PROVIDER_VERIFIED = "provider_verified"
        private const val KEY_PROVIDER_AVAILABILITY = "provider_availability"
        private const val KEY_HAS_RETURNING_USER = "has_returning_user"
        private const val KEY_REMEMBER_ME = "remember_me"
        private const val KEY_REMEMBERED_EMAIL = "remembered_email"
    }
}
