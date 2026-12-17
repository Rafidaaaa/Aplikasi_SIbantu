package com.example.aplikasi_sibantu.data.notification

import android.util.Log
import com.example.aplikasi_sibantu.data.remote.ApiClient
import com.example.aplikasi_sibantu.data.remote.ApiErrorParser
import com.example.aplikasi_sibantu.data.remote.ApiService
import com.example.aplikasi_sibantu.data.remote.TokenManager
import com.example.aplikasi_sibantu.data.remote.model.NotificationDto
import com.example.aplikasi_sibantu.data.sync.AppLiveSyncBus
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class RemoteNotificationRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager,
) : NotificationRepository {

    override suspend fun getNotifications(): NotificationResult<List<NotificationItem>> =
        withContext(Dispatchers.IO) {
            if (tokenManager.getToken().isNullOrBlank()) {
                AppLiveSyncBus.updateUnreadCount(0)
                return@withContext NotificationResult.Unauthorized("Silakan masuk untuk melihat notifikasi.")
            }

            try {
                val response = apiService.getNotifications(page = 1, perPage = 50)
                val body = response.body()
                when {
                    response.isSuccessful && body?.status == true -> {
                        val items = body.data?.items.orEmpty().map { it.toDomain() }
                        val unread = items.count { !it.isRead }
                        AppLiveSyncBus.updateUnreadCount(unread)
                        Log.i(
                            ApiClient.LOG_TAG,
                            "[notifications] Berhasil memuat ${items.size} notifikasi (belum dibaca=$unread)",
                        )
                        NotificationResult.Success(items)
                    }
                    response.code() == 401 || response.code() == 403 -> {
                        val parsed = ApiErrorParser.parse(response, action = "notifications")
                        tokenManager.clearSession()
                        AppLiveSyncBus.clearOnLogout()
                        NotificationResult.Unauthorized(parsed.message)
                    }
                    else -> {
                        val parsed = ApiErrorParser.parse(response, action = "notifications")
                        NotificationResult.Error(parsed.message)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                val parsed = ApiErrorParser.fromThrowable(t, action = "notifications")
                NotificationResult.Error(parsed.message)
            }
        }

    override suspend fun getUnreadCount(): NotificationResult<Int> = withContext(Dispatchers.IO) {
        if (tokenManager.getToken().isNullOrBlank()) {
            AppLiveSyncBus.updateUnreadCount(0)
            return@withContext NotificationResult.Success(0)
        }

        try {
            val response = apiService.getUnreadNotificationCount()
            val body = response.body()
            when {
                response.isSuccessful && body?.status == true && body.data != null -> {
                    val count = body.data.unreadCount.coerceAtLeast(0)
                    AppLiveSyncBus.updateUnreadCount(count)
                    NotificationResult.Success(count)
                }
                response.code() == 401 || response.code() == 403 -> {
                    val parsed = ApiErrorParser.parse(response, action = "notifications_unread")
                    tokenManager.clearSession()
                    AppLiveSyncBus.clearOnLogout()
                    NotificationResult.Unauthorized(parsed.message)
                }
                else -> {
                    val parsed = ApiErrorParser.parse(response, action = "notifications_unread")
                    NotificationResult.Error(parsed.message)
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            val parsed = ApiErrorParser.fromThrowable(t, action = "notifications_unread")
            NotificationResult.Error(parsed.message)
        }
    }

    override suspend fun markAsRead(notificationId: Long): NotificationResult<NotificationItem> =
        withContext(Dispatchers.IO) {
            try {
                val response = apiService.markNotificationAsRead(notificationId)
                val body = response.body()
                when {
                    response.isSuccessful && body?.status == true && body.data != null -> {
                        NotificationResult.Success(body.data.toDomain())
                    }
                    response.code() == 401 || response.code() == 403 -> {
                        val parsed = ApiErrorParser.parse(response, action = "notification_read")
                        tokenManager.clearSession()
                        AppLiveSyncBus.clearOnLogout()
                        NotificationResult.Unauthorized(parsed.message)
                    }
                    else -> {
                        val parsed = ApiErrorParser.parse(response, action = "notification_read")
                        NotificationResult.Error(parsed.message)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                val parsed = ApiErrorParser.fromThrowable(t, action = "notification_read")
                NotificationResult.Error(parsed.message)
            }
        }

    override suspend fun markAllAsRead(unreadIds: List<Long>): NotificationResult<Unit> =
        withContext(Dispatchers.IO) {
            if (unreadIds.isEmpty()) {
                AppLiveSyncBus.updateUnreadCount(0)
                return@withContext NotificationResult.Success(Unit)
            }

            var lastError: String? = null
            for (id in unreadIds) {
                when (val result = markAsRead(id)) {
                    is NotificationResult.Unauthorized -> return@withContext result
                    is NotificationResult.Error -> lastError = result.message
                    is NotificationResult.Success -> Unit
                }
            }

            // Sinkronkan jumlah belum dibaca terbaru dari server
            getUnreadCount()

            if (lastError != null) {
                NotificationResult.Error(lastError)
            } else {
                NotificationResult.Success(Unit)
            }
        }

    override suspend fun deleteNotification(notificationId: Long): NotificationResult<Unit> =
        withContext(Dispatchers.IO) {
            try {
                val response = apiService.deleteNotification(notificationId)
                val body = response.body()
                when {
                    response.isSuccessful && body?.status == true -> {
                        NotificationResult.Success(Unit)
                    }
                    response.code() == 401 || response.code() == 403 -> {
                        val parsed = ApiErrorParser.parse(response, action = "notification_delete")
                        tokenManager.clearSession()
                        AppLiveSyncBus.clearOnLogout()
                        NotificationResult.Unauthorized(parsed.message)
                    }
                    else -> {
                        val parsed = ApiErrorParser.parse(response, action = "notification_delete")
                        NotificationResult.Error(parsed.message)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                val parsed = ApiErrorParser.fromThrowable(t, action = "notification_delete")
                NotificationResult.Error(parsed.message)
            }
        }

    private fun NotificationDto.toDomain(): NotificationItem {
        val raw = type.orEmpty().trim()
        val lower = raw.lowercase(Locale.ROOT)
        val mappedType = when {
            lower.contains("provider") || lower.contains("verif") -> NotificationType.PROVIDER_VERIFICATION
            lower.contains("payment") || lower.contains("escrow") || lower.contains("refund") -> NotificationType.PAYMENT
            lower.contains("complaint") || lower.contains("komplain") -> NotificationType.COMPLAINT
            lower.contains("order") || lower.contains("pesanan") || lower.contains("message") || lower.contains("chat") -> NotificationType.ORDER
            else -> NotificationType.SYSTEM
        }

        return NotificationItem(
            id = id,
            title = title.orEmpty().trim().ifEmpty { "Notifikasi SiBantu" },
            message = message.orEmpty().trim(),
            type = mappedType,
            rawType = raw,
            referenceId = referenceId,
            isRead = isRead,
            createdAtMillis = parseIsoTimestampToMillis(createdAt),
        )
    }

    private fun parseIsoTimestampToMillis(raw: String?): Long {
        val text = raw?.trim()?.takeIf { it.isNotEmpty() } ?: return System.currentTimeMillis()

        // Normalisasi mikrodetik ISO-8601 Laravel (mis. .000000Z -> .000Z) agar aman di API 24+
        val normalized = text.replace(Regex("\\.(\\d{3})\\d+"), ".$1")
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd HH:mm:ss",
        )

        for (pattern in patterns) {
            val parsed = runCatching {
                val sdf = SimpleDateFormat(pattern, Locale.US)
                if (pattern.endsWith("'Z'")) {
                    sdf.timeZone = TimeZone.getTimeZone("UTC")
                } else if (pattern == "yyyy-MM-dd HH:mm:ss") {
                    sdf.timeZone = TimeZone.getTimeZone("Asia/Jakarta")
                }
                sdf.parse(normalized)?.time
            }.getOrNull()
            if (parsed != null) return parsed
        }
        return System.currentTimeMillis()
    }
}
