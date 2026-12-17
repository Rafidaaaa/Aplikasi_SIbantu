package com.example.aplikasi_sibantu.data.provider

import android.content.Context
import android.util.Log
import com.example.aplikasi_sibantu.data.auth.UserAccount
import com.example.aplikasi_sibantu.data.remote.ApiClient
import com.example.aplikasi_sibantu.data.remote.ApiErrorParser
import com.example.aplikasi_sibantu.data.remote.ApiService
import com.example.aplikasi_sibantu.data.remote.TokenManager
import com.example.aplikasi_sibantu.data.remote.model.ProviderDashboardStats
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlin.math.roundToLong

sealed class ProviderDashboardSummaryResult {
    data class Success(
        val stats: ProviderDashboardStats,
        val freshUser: UserAccount?,
    ) : ProviderDashboardSummaryResult()

    data class Unauthorized(val message: String) : ProviderDashboardSummaryResult()

    data class Error(val message: String) : ProviderDashboardSummaryResult()
}

/**
 * Mengambil ringkasan data nyata Dashboard Penyedia langsung dari endpoint API Laravel:
 * - GET /api/profile                                        -> nama & foto akun terbaru
 * - GET /api/orders?type=provider&status=pending&per_page=1 -> jumlah Pesanan baru
 * - GET /api/orders?type=provider&status=in_progress&per_page=1 -> jumlah Dikerjakan
 * - GET /api/orders?type=provider&status=completed&per_page=100 -> jumlah Selesai & total dana released
 * - GET /api/providers/{id}/rating                          -> rata-rata Rating & jumlah ulasan
 */
class ProviderDashboardRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager,
) {

    suspend fun fetchDashboardSummary(providerProfileId: Long): ProviderDashboardSummaryResult =
        withContext(Dispatchers.IO) {
            if (tokenManager.getToken().isNullOrBlank()) {
                return@withContext ProviderDashboardSummaryResult.Unauthorized(
                    "Sesi login tidak ditemukan. Silakan masuk kembali.",
                )
            }

            try {
                coroutineScope {
                    val profileDeferred = async {
                        runCatching { apiService.getProfile() }.getOrNull()
                    }
                    val pendingDeferred = async {
                        apiService.getOrders(
                            type = TYPE_PROVIDER,
                            status = STATUS_PENDING,
                            page = 1,
                            perPage = 1,
                        )
                    }
                    val inProgressDeferred = async {
                        apiService.getOrders(
                            type = TYPE_PROVIDER,
                            status = STATUS_IN_PROGRESS,
                            page = 1,
                            perPage = 1,
                        )
                    }
                    val completedDeferred = async {
                        fetchCompletedOrdersTotalAndReleasedBalance()
                    }
                    val ratingDeferred = async {
                        if (providerProfileId > 0L) {
                            apiService.getProviderRating(providerProfileId)
                        } else {
                            null
                        }
                    }

                    val profileResponse = profileDeferred.await()
                    val pendingResponse = pendingDeferred.await()
                    val inProgressResponse = inProgressDeferred.await()
                    val completedResult = completedDeferred.await()
                    val ratingResponse = ratingDeferred.await()

                    // Periksa sesi kadaluarsa (401)
                    val unauthorizedResponse = listOfNotNull(
                        profileResponse,
                        pendingResponse,
                        inProgressResponse,
                    ).firstOrNull { it.code() == 401 }

                    if (unauthorizedResponse != null) {
                        val parsed = ApiErrorParser.parse(unauthorizedResponse, action = "provider_dashboard")
                        return@coroutineScope ProviderDashboardSummaryResult.Unauthorized(parsed.message)
                    }

                    if (completedResult is CompletedOrdersSummary.Unauthorized) {
                        return@coroutineScope ProviderDashboardSummaryResult.Unauthorized(completedResult.message)
                    }

                    // Perbarui cache profil akun jika GET /api/profile berhasil
                    val freshUser = profileResponse
                        ?.takeIf { it.isSuccessful }
                        ?.body()
                        ?.takeIf { it.status }
                        ?.data
                        ?.toUserAccount()
                    if (freshUser != null) {
                        tokenManager.updateCachedUser(freshUser)
                    }

                    if (!pendingResponse.isSuccessful || pendingResponse.body()?.status != true) {
                        val parsed = ApiErrorParser.parse(pendingResponse, action = "provider_orders_pending")
                        return@coroutineScope ProviderDashboardSummaryResult.Error(parsed.message)
                    }

                    if (!inProgressResponse.isSuccessful || inProgressResponse.body()?.status != true) {
                        val parsed = ApiErrorParser.parse(inProgressResponse, action = "provider_orders_in_progress")
                        return@coroutineScope ProviderDashboardSummaryResult.Error(parsed.message)
                    }

                    val completedData = when (completedResult) {
                        is CompletedOrdersSummary.Success -> completedResult
                        is CompletedOrdersSummary.Error -> {
                            return@coroutineScope ProviderDashboardSummaryResult.Error(completedResult.message)
                        }
                        is CompletedOrdersSummary.Unauthorized -> {
                            return@coroutineScope ProviderDashboardSummaryResult.Unauthorized(completedResult.message)
                        }
                    }

                    val ratingBody = ratingResponse
                        ?.takeIf { it.isSuccessful }
                        ?.body()
                        ?.takeIf { it.status }
                        ?.data

                    val newCount = pendingResponse.body()?.data?.pagination?.total
                        ?: pendingResponse.body()?.data?.items?.size
                        ?: 0
                    val inProgressCount = inProgressResponse.body()?.data?.pagination?.total
                        ?: inProgressResponse.body()?.data?.items?.size
                        ?: 0

                    val stats = ProviderDashboardStats(
                        newOrdersCount = newCount,
                        inProgressCount = inProgressCount,
                        completedCount = completedData.totalCompleted,
                        averageRating = ratingBody?.averageRating ?: 0.0,
                        totalReviews = ratingBody?.totalReviews ?: 0,
                        releasedBalanceRupiah = completedData.releasedBalanceRupiah,
                    )

                    Log.i(
                        ApiClient.LOG_TAG,
                        "[provider_dashboard] Stats API: new=$newCount, inProgress=$inProgressCount, completed=${completedData.totalCompleted}, rating=${stats.averageRating}, releasedBalance=${stats.releasedBalanceRupiah}",
                    )

                    ProviderDashboardSummaryResult.Success(
                        stats = stats,
                        freshUser = freshUser,
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                val parsed = ApiErrorParser.fromThrowable(t, action = "provider_dashboard")
                ProviderDashboardSummaryResult.Error(parsed.message)
            }
        }

    /**
     * Mengambil seluruh pesanan selesai (per_page=100) agar jumlah Selesai dan total
     * pembayaran berstatus released (provider_amount) dihitung dari data nyata database.
     */
    private suspend fun fetchCompletedOrdersTotalAndReleasedBalance(): CompletedOrdersSummary {
        var page = 1
        var lastPage = 1
        var totalCompleted = 0
        var releasedTotal = 0.0

        do {
            val response = apiService.getOrders(
                type = TYPE_PROVIDER,
                status = STATUS_COMPLETED,
                page = page,
                perPage = MAX_PER_PAGE,
            )
            if (response.code() == 401) {
                val parsed = ApiErrorParser.parse(response, action = "provider_orders_completed")
                return CompletedOrdersSummary.Unauthorized(parsed.message)
            }
            val body = response.body()
            if (!response.isSuccessful || body?.status != true) {
                val parsed = ApiErrorParser.parse(response, action = "provider_orders_completed")
                return CompletedOrdersSummary.Error(parsed.message)
            }

            val data = body.data
            val items = data?.items.orEmpty()
            if (page == 1) {
                totalCompleted = data?.pagination?.total ?: items.size
                lastPage = (data?.pagination?.lastPage ?: 1).coerceAtLeast(1)
            }

            items.forEach { order ->
                val payment = order.payment
                if (payment != null && payment.isReleased && payment.providerAmount > 0.0) {
                    releasedTotal += payment.providerAmount
                }
            }

            page++
        } while (page <= lastPage && page <= MAX_PAGES_GUARD)

        return CompletedOrdersSummary.Success(
            totalCompleted = totalCompleted,
            releasedBalanceRupiah = releasedTotal.roundToLong(),
        )
    }

    private sealed class CompletedOrdersSummary {
        data class Success(
            val totalCompleted: Int,
            val releasedBalanceRupiah: Long,
        ) : CompletedOrdersSummary()

        data class Unauthorized(val message: String) : CompletedOrdersSummary()

        data class Error(val message: String) : CompletedOrdersSummary()
    }

    companion object {
        private const val TYPE_PROVIDER = "provider"
        private const val STATUS_PENDING = "pending"
        private const val STATUS_IN_PROGRESS = "in_progress"
        private const val STATUS_COMPLETED = "completed"
        private const val MAX_PER_PAGE = 100
        private const val MAX_PAGES_GUARD = 20
    }
}

object ProviderDashboardRepositoryProvider {

    @Volatile
    private var instance: ProviderDashboardRepository? = null

    fun get(context: Context): ProviderDashboardRepository {
        return instance ?: synchronized(this) {
            instance ?: ProviderDashboardRepository(
                apiService = ApiClient.getApiService(context.applicationContext),
                tokenManager = ApiClient.getTokenManager(context.applicationContext),
            ).also { instance = it }
        }
    }
}
