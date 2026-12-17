package com.example.aplikasi_sibantu.data.remote.model

import com.google.gson.annotations.SerializedName

/**
 * Cocok dengan ProviderServiceResource Laravel:
 * id, provider_id, category_id, category { id, name, status }, name, description,
 * price, price_unit, image, image_url, status, created_at, updated_at.
 */
data class ProviderServiceDto(
    @SerializedName("id") val id: Long = 0L,
    @SerializedName("provider_id") val providerId: Long = 0L,
    @SerializedName("category_id") val categoryId: Long = 0L,
    @SerializedName("category") val category: ProviderServiceCategoryDto? = null,
    @SerializedName("name") val name: String = "",
    @SerializedName("description") val description: String = "",
    @SerializedName("price") val price: Double = 0.0,
    @SerializedName("price_unit") val priceUnit: String = "",
    @SerializedName("image") val image: String? = null,
    @SerializedName("image_url") val imageUrl: String? = null,
    @SerializedName("status") val status: String = "active",
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null,
) {
    val isActive: Boolean
        get() = status.equals("active", ignoreCase = true)

    val resolvedCategoryName: String
        get() = category?.name?.trim()?.takeIf { it.isNotEmpty() } ?: "Layanan"
}

data class ProviderServiceCategoryDto(
    @SerializedName("id") val id: Long = 0L,
    @SerializedName("name") val name: String? = null,
    @SerializedName("status") val status: String? = null,
)

/**
 * Payload POST /api/provider/services (provider ditentukan otomatis dari token Bearer).
 */
data class CreateProviderServiceRequest(
    @SerializedName("category_id") val categoryId: Long,
    @SerializedName("name") val name: String,
    @SerializedName("description") val description: String,
    @SerializedName("price") val price: Double,
    @SerializedName("price_unit") val priceUnit: String,
    @SerializedName("status") val status: String = "active",
)

/**
 * Payload PUT /api/provider/services/{id} (mendukung pembaruan parsial maupun toggle status).
 */
data class UpdateProviderServiceRequest(
    @SerializedName("category_id") val categoryId: Long? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("price") val price: Double? = null,
    @SerializedName("price_unit") val priceUnit: String? = null,
    @SerializedName("status") val status: String? = null,
)
