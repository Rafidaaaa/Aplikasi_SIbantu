package com.example.aplikasi_sibantu.data.remote.model

import com.google.gson.annotations.SerializedName

/**
 * Cocok dengan ServiceResource Laravel:
 * id, name, description, price, price_unit, image, image_url, status,
 * user_id, provider_profile_id, category, provider, distance_km (opsional).
 */
data class ServiceDto(
    @SerializedName("id") val id: Long = 0L,
    @SerializedName("name") val name: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("price") val price: Double = 0.0,
    @SerializedName("price_unit") val priceUnit: String? = null,
    @SerializedName("image") val image: String? = null,
    @SerializedName("image_url") val imageUrl: String? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("user_id") val userId: Long = 0L,
    @SerializedName("provider_profile_id") val providerProfileId: Long? = null,
    @SerializedName("category") val category: ServiceCategoryDto? = null,
    @SerializedName("provider") val provider: ServiceProviderSummaryDto? = null,
    @SerializedName("distance_km") val distanceKm: Double? = null,
) {
    val resolvedProviderProfileId: Long?
        get() = provider?.providerProfileId ?: providerProfileId

    val isReady: Boolean
        get() = provider?.availability.equals("ready", ignoreCase = true)

    val isActive: Boolean
        get() = status == null || status.equals("active", ignoreCase = true)
}

data class ServiceCategoryDto(
    @SerializedName("id") val id: Long = 0L,
    @SerializedName("name") val name: String? = null,
)

data class ServiceProviderSummaryDto(
    @SerializedName("provider_profile_id") val providerProfileId: Long? = null,
    @SerializedName("user_id") val userId: Long = 0L,
    @SerializedName("name") val name: String? = null,
    @SerializedName("photo_url") val photoUrl: String? = null,
    @SerializedName("availability") val availability: String? = null,
    @SerializedName("district") val district: String? = null,
    @SerializedName("village") val village: String? = null,
    @SerializedName("city") val city: String? = null,
    @SerializedName("average_rating") val averageRating: Double = 0.0,
    @SerializedName("total_reviews") val totalReviews: Int = 0,
) {
    val isReady: Boolean
        get() = availability.equals("ready", ignoreCase = true)

    fun formatPublicArea(): String {
        val parts = buildList {
            village?.trim()?.takeIf { it.isNotEmpty() }?.let { add(it) }
            district?.trim()?.takeIf { it.isNotEmpty() }?.let { d ->
                add(if (d.startsWith("Kec.", ignoreCase = true)) d else "Kec. $d")
            }
            if (isEmpty()) {
                city?.trim()?.takeIf { it.isNotEmpty() }?.let { add(it) }
            }
        }
        return if (parts.isEmpty()) "Bengkalis, Riau" else parts.joinToString(", ")
    }
}

/**
 * Cocok dengan ProviderResource Laravel.
 * Field sensitif seperti address/latitude/longitude tidak ditampilkan di UI publik.
 */
data class ProviderDto(
    @SerializedName("id") val id: Long = 0L,
    @SerializedName("provider_profile_id") val providerProfileId: Long = 0L,
    @SerializedName("user_id") val userId: Long = 0L,
    @SerializedName("name") val name: String? = null,
    @SerializedName("photo_url") val photoUrl: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("skills") val skills: String? = null,
    @SerializedName("service_area") val serviceArea: String? = null,
    @SerializedName("village") val village: String? = null,
    @SerializedName("district") val district: String? = null,
    @SerializedName("city") val city: String? = null,
    @SerializedName("availability") val availability: String? = null,
    @SerializedName("verified") val verified: String? = null,
    @SerializedName("work_experience") val workExperience: String? = null,
    @SerializedName("average_rating") val averageRating: Double = 0.0,
    @SerializedName("total_reviews") val totalReviews: Int = 0,
    @SerializedName("services_count") val servicesCount: Int? = null,
    @SerializedName("services") val services: List<ServiceDto>? = null,
) {
    val resolvedProfileId: Long
        get() = if (providerProfileId > 0L) providerProfileId else id

    val isReady: Boolean
        get() = availability.equals("ready", ignoreCase = true)

    val isApproved: Boolean
        get() = verified == null || verified.equals("approved", ignoreCase = true)

    fun formatPublicArea(): String {
        val parts = buildList {
            village?.trim()?.takeIf { it.isNotEmpty() }?.let { add(it) }
            district?.trim()?.takeIf { it.isNotEmpty() }?.let { d ->
                add(if (d.startsWith("Kec.", ignoreCase = true)) d else "Kec. $d")
            }
            city?.trim()?.takeIf { it.isNotEmpty() }?.let { c ->
                if (none { it.equals(c, ignoreCase = true) }) add(c)
            }
        }
        return if (parts.isEmpty()) "Bengkalis, Riau" else parts.joinToString(", ")
    }
}

/**
 * Cocok dengan ReviewResource Laravel (ulasan publik tanpa email/phone customer).
 */
data class ReviewDto(
    @SerializedName("id") val id: Long = 0L,
    @SerializedName("order_id") val orderId: Long = 0L,
    @SerializedName("rating") val rating: Int = 0,
    @SerializedName("comment") val comment: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("customer") val customer: ReviewCustomerDto? = null,
)

data class ReviewCustomerDto(
    @SerializedName("id") val id: Long = 0L,
    @SerializedName("name") val name: String? = null,
    @SerializedName("photo_url") val photoUrl: String? = null,
)
