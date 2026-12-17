package com.example.aplikasi_sibantu.data.catalog

import android.content.Context
import com.example.aplikasi_sibantu.data.remote.ApiClient

object CatalogRepositoryProvider {
    @Volatile
    private var instance: CatalogRepository? = null

    fun get(context: Context): CatalogRepository {
        return instance ?: synchronized(this) {
            instance ?: CatalogRepository(ApiClient.getApiService(context.applicationContext))
                .also { instance = it }
        }
    }
}
