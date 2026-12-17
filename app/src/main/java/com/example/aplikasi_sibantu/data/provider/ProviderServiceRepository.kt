package com.example.aplikasi_sibantu.data.provider

import android.content.Context
import android.util.Log
import com.example.aplikasi_sibantu.data.remote.ApiClient
import com.example.aplikasi_sibantu.data.remote.ApiErrorParser
import com.example.aplikasi_sibantu.data.remote.ApiService
import com.example.aplikasi_sibantu.data.remote.TokenManager
import com.example.aplikasi_sibantu.data.remote.model.CategoryDto
import com.example.aplikasi_sibantu.data.remote.model.CreateProviderServiceRequest
import com.example.aplikasi_sibantu.data.remote.model.ProviderServiceDto
import com.example.aplikasi_sibantu.data.remote.model.UpdateProviderServiceRequest
import com.example.aplikasi_sibantu.data.sync.AppLiveSyncBus
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

sealed interface ProviderServiceResult<out T> {
    data class Success<T>(val data: T, val message: String? = null) : ProviderServiceResult<T>
    data class Unauthorized(val message: String) : ProviderServiceResult<Nothing>
    data class Forbidden(val message: String) : ProviderServiceResult<Nothing>
    data class ValidationError(
        val message: String,
        val fieldErrors: Map<String, String>,
    ) : ProviderServiceResult<Nothing>
    data class Error(val message: String) : ProviderServiceResult<Nothing>
}

/**
 * Repository layanan milik penyedia jasa terverifikasi langsung ke API Laravel:
 * - GET    /api/categories
 * - GET    /api/provider/services
 * - POST   /api/provider/services
 * - PUT    /api/provider/services/{id}
 * - DELETE /api/provider/services/{id}
 */
class ProviderServiceRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager,
) {

    suspend fun getAllActiveCategories(): ProviderServiceResult<List<CategoryDto>> =
        withContext(Dispatchers.IO) {
            try {
                val collected = mutableListOf<CategoryDto>()
                var currentPage = 1
                var lastPage = 1

                while (currentPage <= lastPage && currentPage <= MAX_PAGES) {
                    val response = apiService.getCategories(page = currentPage)
                    val body = response.body()
                    if (response.isSuccessful && body?.status == true) {
                        val items = body.data?.items.orEmpty()
                            .filter { it.status == null || it.status.equals("active", ignoreCase = true) }
                        collected.addAll(items)
                        lastPage = body.data?.pagination?.lastPage ?: currentPage
                        currentPage++
                    } else {
                        val parsed = ApiErrorParser.parse(response, action = "provider_categories")
                        return@withContext ProviderServiceResult.Error(parsed.message)
                    }
                }

                ProviderServiceResult.Success(collected)
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                val parsed = ApiErrorParser.fromThrowable(t, action = "provider_categories")
                ProviderServiceResult.Error(parsed.message)
            }
        }

    suspend fun getAllOwnServices(): ProviderServiceResult<List<ProviderServiceDto>> =
        withContext(Dispatchers.IO) {
            if (tokenManager.getToken().isNullOrBlank()) {
                return@withContext ProviderServiceResult.Unauthorized(
                    "Sesi login berakhir. Silakan masuk kembali.",
                )
            }

            try {
                val collected = mutableListOf<ProviderServiceDto>()
                var currentPage = 1
                var lastPage = 1

                while (currentPage <= lastPage && currentPage <= MAX_PAGES) {
                    val response = apiService.getOwnProviderServices(page = currentPage)
                    val body = response.body()
                    when {
                        response.isSuccessful && body?.status == true -> {
                            collected.addAll(body.data?.items.orEmpty())
                            lastPage = body.data?.pagination?.lastPage ?: currentPage
                            currentPage++
                        }
                        response.code() == 401 -> {
                            val parsed = ApiErrorParser.parse(response, action = "provider_services_list")
                            tokenManager.clearSession()
                            AppLiveSyncBus.clearOnLogout()
                            return@withContext ProviderServiceResult.Unauthorized(parsed.message)
                        }
                        response.code() == 403 -> {
                            val parsed = ApiErrorParser.parse(response, action = "provider_services_list")
                            return@withContext ProviderServiceResult.Forbidden(parsed.message)
                        }
                        else -> {
                            val parsed = ApiErrorParser.parse(response, action = "provider_services_list")
                            return@withContext ProviderServiceResult.Error(parsed.message)
                        }
                    }
                }

                Log.i(ApiClient.LOG_TAG, "[provider_services] Berhasil memuat ${collected.size} layanan milik penyedia")
                ProviderServiceResult.Success(collected)
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                val parsed = ApiErrorParser.fromThrowable(t, action = "provider_services_list")
                ProviderServiceResult.Error(parsed.message)
            }
        }

    suspend fun createService(
        categoryId: Long,
        name: String,
        description: String,
        price: Double,
        priceUnit: String,
    ): ProviderServiceResult<ProviderServiceDto> = withContext(Dispatchers.IO) {
        if (tokenManager.getToken().isNullOrBlank()) {
            return@withContext ProviderServiceResult.Unauthorized(
                "Sesi login berakhir. Silakan masuk kembali.",
            )
        }

        try {
            val request = CreateProviderServiceRequest(
                categoryId = categoryId,
                name = name.trim(),
                description = description.trim(),
                price = price,
                priceUnit = priceUnit.trim(),
                status = "active",
            )
            val response = apiService.createProviderService(request)
            val body = response.body()

            when {
                response.isSuccessful && body?.status == true && body.data != null -> {
                    Log.i(ApiClient.LOG_TAG, "[provider_service_create] Tersimpan id=${body.data.id} (${body.data.name})")
                    ProviderServiceResult.Success(body.data, body.message)
                }
                response.code() == 401 -> {
                    val parsed = ApiErrorParser.parse(response, action = "provider_service_create")
                    tokenManager.clearSession()
                    AppLiveSyncBus.clearOnLogout()
                    ProviderServiceResult.Unauthorized(parsed.message)
                }
                response.code() == 403 -> {
                    val parsed = ApiErrorParser.parse(response, action = "provider_service_create")
                    ProviderServiceResult.Forbidden(parsed.message)
                }
                response.code() == 422 -> {
                    val parsed = ApiErrorParser.parse(response, action = "provider_service_create")
                    ProviderServiceResult.ValidationError(parsed.message, parsed.fieldErrors)
                }
                else -> {
                    val parsed = ApiErrorParser.parse(response, action = "provider_service_create")
                    ProviderServiceResult.Error(parsed.message)
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            val parsed = ApiErrorParser.fromThrowable(t, action = "provider_service_create")
            ProviderServiceResult.Error(parsed.message)
        }
    }

    suspend fun updateService(
        serviceId: Long,
        categoryId: Long? = null,
        name: String? = null,
        description: String? = null,
        price: Double? = null,
        priceUnit: String? = null,
        status: String? = null,
    ): ProviderServiceResult<ProviderServiceDto> = withContext(Dispatchers.IO) {
        if (tokenManager.getToken().isNullOrBlank()) {
            return@withContext ProviderServiceResult.Unauthorized(
                "Sesi login berakhir. Silakan masuk kembali.",
            )
        }

        try {
            val request = UpdateProviderServiceRequest(
                categoryId = categoryId,
                name = name?.trim(),
                description = description?.trim(),
                price = price,
                priceUnit = priceUnit?.trim(),
                status = status,
            )
            val response = apiService.updateProviderService(serviceId, request)
            val body = response.body()

            when {
                response.isSuccessful && body?.status == true && body.data != null -> {
                    Log.i(ApiClient.LOG_TAG, "[provider_service_update] Diperbarui id=${body.data.id} status=${body.data.status}")
                    ProviderServiceResult.Success(body.data, body.message)
                }
                response.code() == 401 -> {
                    val parsed = ApiErrorParser.parse(response, action = "provider_service_update")
                    tokenManager.clearSession()
                    AppLiveSyncBus.clearOnLogout()
                    ProviderServiceResult.Unauthorized(parsed.message)
                }
                response.code() == 403 -> {
                    val parsed = ApiErrorParser.parse(response, action = "provider_service_update")
                    ProviderServiceResult.Forbidden(parsed.message)
                }
                response.code() == 422 -> {
                    val parsed = ApiErrorParser.parse(response, action = "provider_service_update")
                    ProviderServiceResult.ValidationError(parsed.message, parsed.fieldErrors)
                }
                else -> {
                    val parsed = ApiErrorParser.parse(response, action = "provider_service_update")
                    ProviderServiceResult.Error(parsed.message)
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            val parsed = ApiErrorParser.fromThrowable(t, action = "provider_service_update")
            ProviderServiceResult.Error(parsed.message)
        }
    }

    suspend fun toggleServiceStatus(
        serviceId: Long,
        active: Boolean,
    ): ProviderServiceResult<ProviderServiceDto> = updateService(
        serviceId = serviceId,
        status = if (active) "active" else "inactive",
    )

    companion object {
        private const val MAX_PAGES = 10
    }
}

object ProviderServiceRepositoryProvider {
    @Volatile
    private var instance: ProviderServiceRepository? = null

    fun get(context: Context): ProviderServiceRepository {
        return instance ?: synchronized(this) {
            instance ?: run {
                val appContext = context.applicationContext
                ProviderServiceRepository(
                    apiService = ApiClient.getApiService(appContext),
                    tokenManager = ApiClient.getTokenManager(appContext),
                ).also { instance = it }
            }
        }
    }
}
