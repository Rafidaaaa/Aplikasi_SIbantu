package com.example.aplikasi_sibantu.data.notification

import android.content.Context
import com.example.aplikasi_sibantu.data.remote.ApiClient

object NotificationRepositoryProvider {
    @Volatile
    private var instance: NotificationRepository? = null

    fun get(context: Context): NotificationRepository {
        return instance ?: synchronized(this) {
            instance ?: run {
                val appContext = context.applicationContext
                RemoteNotificationRepository(
                    apiService = ApiClient.getApiService(appContext),
                    tokenManager = ApiClient.getTokenManager(appContext),
                )
            }.also { instance = it }
        }
    }
}
