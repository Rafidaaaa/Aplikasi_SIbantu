package com.example.aplikasi_sibantu.data.auth

data class UserAccount(
    val id: Long = 0L,
    val fullName: String,
    val email: String,
    val phone: String,
    val role: String = "user",
    val status: String = "active",
    val photoUrl: String? = null,
    val hasProviderProfile: Boolean = false,
    val providerVerified: String? = null,
    val providerAvailability: String? = null,
)
