package com.example.aplikasi_sibantu.data.remote.model

import com.google.gson.annotations.SerializedName

/**
 * Format respons terpaginasi dari ApiResponse::paginated Laravel:
 * { "status": true, "message": "...", "data": { "items": [...], "pagination": {...} } }
 */
data class PaginatedData<T>(
    @SerializedName("items") val items: List<T>? = null,
    @SerializedName("pagination") val pagination: PaginationMetaDto? = null,
)

data class PaginationMetaDto(
    @SerializedName("current_page") val currentPage: Int = 1,
    @SerializedName("per_page") val perPage: Int = 10,
    @SerializedName("total") val total: Int = 0,
    @SerializedName("last_page") val lastPage: Int = 1,
)

/**
 * Cocok dengan CategoryResource Laravel:
 * id, name, description (nullable), icon (nullable), status
 */
data class CategoryDto(
    @SerializedName("id") val id: Long = 0L,
    @SerializedName("name") val name: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("icon") val icon: String? = null,
    @SerializedName("status") val status: String? = null,
)
