package com.example.aplikasi_sibantu.ui.home

import com.example.aplikasi_sibantu.data.remote.model.ServiceDto
import kotlin.math.roundToLong

data class RecommendationItem(
    val id: Long,
    val serviceName: String,
    val providerName: String,
    val categoryName: String,
    val priceUnit: String,
    val price: Long,
    val rating: Double,
    val totalReviews: Int,
    val isReady: Boolean,
    val imageUrl: String?,
    val providerProfileId: Long?,
) {
    companion object {
        fun fromDto(dto: ServiceDto): RecommendationItem = RecommendationItem(
            id = dto.id,
            serviceName = dto.name.orEmpty().trim(),
            providerName = dto.provider?.name.orEmpty().trim(),
            categoryName = dto.category?.name.orEmpty().trim(),
            priceUnit = dto.priceUnit?.trim().takeIf { !it.isNullOrEmpty() } ?: "Mulai dari",
            price = dto.price.roundToLong(),
            rating = dto.provider?.averageRating ?: 0.0,
            totalReviews = dto.provider?.totalReviews ?: 0,
            isReady = dto.isReady,
            imageUrl = dto.imageUrl,
            providerProfileId = dto.resolvedProviderProfileId,
        )
    }
}
