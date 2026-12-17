package com.example.aplikasi_sibantu.data.provider

import android.content.Context
import com.example.aplikasi_sibantu.data.remote.ApiClient

object ServerProviderStatusRepositoryProvider {
    @Volatile
    private var instance: ServerProviderStatusRepository? = null

    fun get(context: Context): ServerProviderStatusRepository {
        return instance ?: synchronized(this) {
            instance ?: run {
                val appContext = context.applicationContext
                ServerProviderStatusRepository(
                    appContext = appContext,
                    apiService = ApiClient.getApiService(appContext),
                    tokenManager = ApiClient.getTokenManager(appContext),
                )
            }.also { instance = it }
        }
    }
}
