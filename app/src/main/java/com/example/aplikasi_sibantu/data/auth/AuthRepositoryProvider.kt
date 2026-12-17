package com.example.aplikasi_sibantu.data.auth

import android.content.Context
import com.example.aplikasi_sibantu.data.remote.ApiClient

object AuthRepositoryProvider {
    @Volatile
    private var instance: AuthRepository? = null

    fun get(context: Context): AuthRepository {
        return instance ?: synchronized(this) {
            instance ?: run {
                val appContext = context.applicationContext
                RemoteAuthRepository(
                    apiService = ApiClient.getApiService(appContext),
                    tokenManager = ApiClient.getTokenManager(appContext),
                )
            }.also { instance = it }
        }
    }
}
