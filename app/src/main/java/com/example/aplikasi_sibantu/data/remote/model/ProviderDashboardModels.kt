package com.example.aplikasi_sibantu.data.remote.model

import com.google.gson.annotations.SerializedName

/**
 * Cocok dengan respons GET /api/providers/{id}/rating (PublicProviderService::getProviderRating).
 */
data class ProviderRatingDto(
    @SerializedName("provider_profile_id") val providerProfileId: Long = 0L,
    @SerializedName("user_id") val userId: Long = 0L,
    @SerializedName("average_rating") val averageRating: Double = 0.0,
    @SerializedName("total_reviews") val totalReviews: Int = 0,
)

/**
 * Ringkasan item pesanan dari GET /api/orders?type=provider (OrderResource Laravel).
 */
data class ProviderOrderSummaryDto(
    @SerializedName("id") val id: Long = 0L,
    @SerializedName("order_code") val orderCode: String? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("total_price") val totalPrice: Double = 0.0,
    @SerializedName("payment") val payment: ProviderOrderPaymentDto? = null,
)

/**
 * Ringkasan pembayaran pada OrderResource (PaymentResource Laravel).
 */
data class ProviderOrderPaymentDto(
    @SerializedName("id") val id: Long = 0L,
    @SerializedName("status") val status: String? = null,
    @SerializedName("provider_amount") val providerAmount: Double = 0.0,
) {
    val isReleased: Boolean
        get() = status.equals("released", ignoreCase = true)
}

/**
 * Ringkasan statistik nyata Dashboard Penyedia yang diambil langsung dari endpoint API Laravel.
 */
data class ProviderDashboardStats(
    val newOrdersCount: Int,
    val inProgressCount: Int,
    val completedCount: Int,
    val averageRating: Double,
    val totalReviews: Int,
    val releasedBalanceRupiah: Long,
)
