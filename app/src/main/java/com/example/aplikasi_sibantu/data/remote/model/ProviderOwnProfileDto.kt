package com.example.aplikasi_sibantu.data.remote.model

import com.google.gson.annotations.SerializedName

/**
 * Cocok dengan ProviderOwnProfileResource Laravel (GET /api/provider/profile).
 * Digunakan sebagai sumber kebenaran status verifikasi penyedia langsung dari database server.
 */
data class ProviderOwnProfileDto(
    @SerializedName("id") val id: Long = 0L,
    @SerializedName("user_id") val userId: Long = 0L,
    @SerializedName("description") val description: String? = null,
    @SerializedName("skills") val skills: String? = null,
    @SerializedName("service_area") val serviceArea: String? = null,
    @SerializedName("address") val address: String? = null,
    @SerializedName("village") val village: String? = null,
    @SerializedName("district") val district: String? = null,
    @SerializedName("city") val city: String? = null,
    @SerializedName("availability") val availability: String? = null,
    @SerializedName("verified") val verified: String? = null,
    @SerializedName("rejection_reason") val rejectionReason: String? = null,
    @SerializedName("gender") val gender: String? = null,
    @SerializedName("work_experience") val workExperience: String? = null,
    @SerializedName("has_ktp_photo") val hasKtpPhoto: Boolean = false,
    @SerializedName("has_supporting_document") val hasSupportingDocument: Boolean = false,
    @SerializedName("terms_accepted_at") val termsAcceptedAt: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
) {
    val isReady: Boolean
        get() = availability.equals("ready", ignoreCase = true)

    val isApproved: Boolean
        get() = verified.equals("approved", ignoreCase = true)
}

/**
 * Payload PUT /api/provider/availability (hanya "ready" atau "not_ready").
 */
data class UpdateProviderAvailabilityRequest(
    @SerializedName("availability") val availability: String,
)
