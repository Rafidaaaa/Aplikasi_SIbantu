package com.example.aplikasi_sibantu.data.remote.model

import com.google.gson.annotations.SerializedName

/**
 * Cocok dengan NotificationResource Laravel (GET /api/notifications & PUT /api/notifications/{id}/read).
 */
data class NotificationDto(
    @SerializedName("id") val id: Long = 0L,
    @SerializedName("title") val title: String? = null,
    @SerializedName("message") val message: String? = null,
    @SerializedName("type") val type: String? = null,
    @SerializedName("reference_id") val referenceId: Long? = null,
    @SerializedName("is_read") val isRead: Boolean = false,
    @SerializedName("created_at") val createdAt: String? = null,
)

/**
 * Cocok dengan GET /api/notifications/unread-count:
 * { "status": true, "message": "...", "data": { "unread_count": 2 } }
 */
data class UnreadCountDto(
    @SerializedName("unread_count") val unreadCount: Int = 0,
)
