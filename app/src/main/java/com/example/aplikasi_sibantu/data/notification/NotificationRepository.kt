package com.example.aplikasi_sibantu.data.notification

/**
 * Kontrak pengelolaan notifikasi yang tersambung langsung ke API Laravel.
 */
interface NotificationRepository {
    suspend fun getNotifications(): NotificationResult<List<NotificationItem>>

    suspend fun getUnreadCount(): NotificationResult<Int>

    suspend fun markAsRead(notificationId: Long): NotificationResult<NotificationItem>

    suspend fun markAllAsRead(unreadIds: List<Long>): NotificationResult<Unit>

    suspend fun deleteNotification(notificationId: Long): NotificationResult<Unit>
}
