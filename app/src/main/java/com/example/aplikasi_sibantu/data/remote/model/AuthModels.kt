package com.example.aplikasi_sibantu.data.remote.model

import com.example.aplikasi_sibantu.data.auth.UserAccount
import com.google.gson.annotations.SerializedName

data class RegisterRequest(
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("phone") val phone: String?,
    @SerializedName("password") val password: String,
    @SerializedName("role") val role: String = ROLE_CUSTOMER,
) {
    companion object {
        const val ROLE_CUSTOMER = "customer"
    }
}

data class LoginRequest(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String,
)

data class AuthDataResponse(
    @SerializedName("token") val token: String? = null,
    @SerializedName("user") val user: UserDto? = null,
)

data class UserDto(
    @SerializedName("id") val id: Long = 0L,
    @SerializedName("name") val name: String? = null,
    @SerializedName("email") val email: String? = null,
    @SerializedName("phone") val phone: String? = null,
    @SerializedName("role") val role: String? = null,
    @SerializedName("photo") val photo: String? = null,
    @SerializedName("photo_url") val photoUrl: String? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("has_provider_profile") val hasProviderProfile: Boolean = false,
    @SerializedName("provider_profile") val providerProfile: ProviderProfileSummaryDto? = null,
) {
    fun toUserAccount(): UserAccount = UserAccount(
        id = id,
        fullName = name.orEmpty(),
        email = email.orEmpty(),
        phone = phone.orEmpty(),
        role = role ?: "user",
        status = status ?: "active",
        photoUrl = photoUrl,
        hasProviderProfile = hasProviderProfile,
        providerVerified = providerProfile?.verified,
        providerAvailability = providerProfile?.availability,
    )
}

data class ProviderProfileSummaryDto(
    @SerializedName("id") val id: Long = 0L,
    @SerializedName("verified") val verified: String? = null,
    @SerializedName("availability") val availability: String? = null,
)
