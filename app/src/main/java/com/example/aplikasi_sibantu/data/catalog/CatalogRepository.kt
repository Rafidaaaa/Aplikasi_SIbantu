package com.example.aplikasi_sibantu.data.catalog

import android.util.Log
import com.example.aplikasi_sibantu.data.remote.ApiClient
import com.example.aplikasi_sibantu.data.remote.ApiErrorParser
import com.example.aplikasi_sibantu.data.remote.ApiService
import com.example.aplikasi_sibantu.data.remote.model.CategoryDto
import com.example.aplikasi_sibantu.data.remote.model.ProviderDto
import com.example.aplikasi_sibantu.data.remote.model.ReviewDto
import com.example.aplikasi_sibantu.data.remote.model.ServiceDto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CatalogRepository(
    private val apiService: ApiService,
) {

    suspend fun getCategories(): CatalogResult<List<CategoryDto>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getCategories()
            val body = response.body()
            if (response.isSuccessful && body?.status == true) {
                val items = body.data?.items.orEmpty()
                    .filter { !it.name.isNullOrBlank() && (it.status == null || it.status.equals("active", true)) }
                Log.i(ApiClient.LOG_TAG, "[categories] Berhasil memuat ${items.size} kategori aktif")
                CatalogResult.Success(items)
            } else {
                val parsed = ApiErrorParser.parse(response, action = "categories")
                CatalogResult.Error(parsed.message)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            CatalogResult.Error(ApiErrorParser.fromThrowable(t, action = "categories").message)
        }
    }

    suspend fun getServices(categoryId: Long? = null): CatalogResult<List<ServiceDto>> =
        withContext(Dispatchers.IO) {
            try {
                val response = apiService.getServices(categoryId = categoryId)
                val body = response.body()
                if (response.isSuccessful && body?.status == true) {
                    val items = body.data?.items.orEmpty()
                        .filter { it.isActive && !it.name.isNullOrBlank() }
                    Log.i(
                        ApiClient.LOG_TAG,
                        "[services] Berhasil memuat ${items.size} layanan (categoryId=$categoryId)",
                    )
                    CatalogResult.Success(items)
                } else {
                    val parsed = ApiErrorParser.parse(response, action = "services")
                    CatalogResult.Error(parsed.message)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                CatalogResult.Error(ApiErrorParser.fromThrowable(t, action = "services").message)
            }
        }

    suspend fun searchServices(
        query: String? = null,
        categoryId: Long? = null,
        readyOnly: Boolean = false,
    ): CatalogResult<List<ServiceDto>> = withContext(Dispatchers.IO) {
        try {
            val cleanQuery = query?.trim()?.takeIf { it.isNotEmpty() }
            val readyParam = if (readyOnly) 1 else null
            val response = apiService.searchServices(
                query = cleanQuery,
                categoryId = categoryId,
                readyOnly = readyParam,
            )
            val body = response.body()
            if (response.isSuccessful && body?.status == true) {
                val items = body.data?.items.orEmpty()
                    .filter { it.isActive && !it.name.isNullOrBlank() }
                Log.i(
                    ApiClient.LOG_TAG,
                    "[services_search] Hasil '${cleanQuery.orEmpty()}' (categoryId=$categoryId, readyOnly=$readyOnly): ${items.size} layanan",
                )
                CatalogResult.Success(items)
            } else {
                val parsed = ApiErrorParser.parse(response, action = "services_search")
                CatalogResult.Error(parsed.message)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            CatalogResult.Error(ApiErrorParser.fromThrowable(t, action = "services_search").message)
        }
    }

    suspend fun getServiceDetail(serviceId: Long): CatalogResult<ServiceDto> =
        withContext(Dispatchers.IO) {
            try {
                val response = apiService.getServiceDetail(serviceId)
                val body = response.body()
                val data = body?.data
                if (response.isSuccessful && body?.status == true && data != null) {
                    Log.i(ApiClient.LOG_TAG, "[service_detail] Berhasil memuat layanan #$serviceId (${data.name})")
                    CatalogResult.Success(data)
                } else {
                    val parsed = ApiErrorParser.parse(response, action = "service_detail")
                    CatalogResult.Error(parsed.message)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                CatalogResult.Error(ApiErrorParser.fromThrowable(t, action = "service_detail").message)
            }
        }

    suspend fun getProviders(): CatalogResult<List<ProviderDto>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getProviders()
            val body = response.body()
            if (response.isSuccessful && body?.status == true) {
                val items = body.data?.items.orEmpty()
                    .filter { it.isApproved && !it.name.isNullOrBlank() }
                Log.i(ApiClient.LOG_TAG, "[providers] Berhasil memuat ${items.size} penyedia terverifikasi")
                CatalogResult.Success(items)
            } else {
                val parsed = ApiErrorParser.parse(response, action = "providers")
                CatalogResult.Error(parsed.message)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            CatalogResult.Error(ApiErrorParser.fromThrowable(t, action = "providers").message)
        }
    }

    suspend fun getProviderDetail(providerProfileId: Long): CatalogResult<ProviderDto> =
        withContext(Dispatchers.IO) {
            try {
                val response = apiService.getProviderDetail(providerProfileId)
                val body = response.body()
                val data = body?.data
                if (response.isSuccessful && body?.status == true && data != null) {
                    Log.i(
                        ApiClient.LOG_TAG,
                        "[provider_detail] Berhasil memuat penyedia #$providerProfileId (${data.name})",
                    )
                    CatalogResult.Success(data)
                } else {
                    val parsed = ApiErrorParser.parse(response, action = "provider_detail")
                    CatalogResult.Error(parsed.message)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                CatalogResult.Error(ApiErrorParser.fromThrowable(t, action = "provider_detail").message)
            }
        }

    suspend fun getProviderReviews(providerProfileId: Long): CatalogResult<List<ReviewDto>> =
        withContext(Dispatchers.IO) {
            try {
                val response = apiService.getProviderReviews(providerProfileId)
                val body = response.body()
                if (response.isSuccessful && body?.status == true) {
                    val items = body.data?.items.orEmpty()
                    Log.i(
                        ApiClient.LOG_TAG,
                        "[provider_reviews] Berhasil memuat ${items.size} ulasan untuk penyedia #$providerProfileId",
                    )
                    CatalogResult.Success(items)
                } else {
                    val parsed = ApiErrorParser.parse(response, action = "provider_reviews")
                    CatalogResult.Error(parsed.message)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                CatalogResult.Error(ApiErrorParser.fromThrowable(t, action = "provider_reviews").message)
            }
        }
}
