package com.example.aplikasi_sibantu.data.remote

import com.example.aplikasi_sibantu.data.remote.model.ApiEnvelope
import com.example.aplikasi_sibantu.data.remote.model.AuthDataResponse
import com.example.aplikasi_sibantu.data.remote.model.CategoryDto
import com.example.aplikasi_sibantu.data.remote.model.CreateProviderServiceRequest
import com.example.aplikasi_sibantu.data.remote.model.LoginRequest
import com.example.aplikasi_sibantu.data.remote.model.NotificationDto
import com.example.aplikasi_sibantu.data.remote.model.PaginatedData
import com.example.aplikasi_sibantu.data.remote.model.ProviderDto
import com.example.aplikasi_sibantu.data.remote.model.ProviderOrderSummaryDto
import com.example.aplikasi_sibantu.data.remote.model.ProviderOwnProfileDto
import com.example.aplikasi_sibantu.data.remote.model.ProviderRatingDto
import com.example.aplikasi_sibantu.data.remote.model.ProviderServiceDto
import com.example.aplikasi_sibantu.data.remote.model.RegisterRequest
import com.example.aplikasi_sibantu.data.remote.model.ReviewDto
import com.example.aplikasi_sibantu.data.remote.model.ServiceDto
import com.example.aplikasi_sibantu.data.remote.model.UnreadCountDto
import com.example.aplikasi_sibantu.data.remote.model.UpdateProviderAvailabilityRequest
import com.example.aplikasi_sibantu.data.remote.model.UpdateProviderServiceRequest
import com.example.aplikasi_sibantu.data.remote.model.UserDto
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.PartMap
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Seluruh path relatif terhadap Config.BASE_URL (http://127.0.0.1:8000/api/).
 * Jangan pakai "/" di awal path agar "/api/" tidak terpotong oleh Retrofit.
 */
interface ApiService {

    // ==================== AUTENTIKASI & PROFIL ====================

    @POST("register")
    suspend fun register(
        @Body request: RegisterRequest,
    ): Response<ApiEnvelope<AuthDataResponse>>

    @POST("login")
    suspend fun login(
        @Body request: LoginRequest,
    ): Response<ApiEnvelope<AuthDataResponse>>

    @POST("logout")
    suspend fun logout(): Response<ApiEnvelope<Any?>>

    @POST("logout")
    suspend fun logoutWithToken(
        @Header("Authorization") bearerToken: String,
    ): Response<ApiEnvelope<Any?>>

    @GET("profile")
    suspend fun getProfile(): Response<ApiEnvelope<UserDto>>

    // ==================== PENDAFTARAN & STATUS PENYEDIA ====================

    @GET("provider/profile")
    suspend fun getOwnProviderProfile(): Response<ApiEnvelope<ProviderOwnProfileDto>>

    @Multipart
    @POST("provider/profile")
    suspend fun submitProviderProfile(
        @PartMap fields: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part ktpPhoto: MultipartBody.Part?,
        @Part supportingDocument: MultipartBody.Part?,
    ): Response<ApiEnvelope<ProviderOwnProfileDto>>

    // ==================== LAYANAN PENYEDIA (WAJIB APPROVED) ====================

    @PUT("provider/availability")
    suspend fun updateProviderAvailability(
        @Body request: UpdateProviderAvailabilityRequest,
    ): Response<ApiEnvelope<ProviderOwnProfileDto>>

    @GET("provider/services")
    suspend fun getOwnProviderServices(
        @Query("page") page: Int? = null,
    ): Response<ApiEnvelope<PaginatedData<ProviderServiceDto>>>

    @POST("provider/services")
    suspend fun createProviderService(
        @Body request: CreateProviderServiceRequest,
    ): Response<ApiEnvelope<ProviderServiceDto>>

    @PUT("provider/services/{id}")
    suspend fun updateProviderService(
        @Path("id") id: Long,
        @Body request: UpdateProviderServiceRequest,
    ): Response<ApiEnvelope<ProviderServiceDto>>

    @DELETE("provider/services/{id}")
    suspend fun deleteProviderService(
        @Path("id") id: Long,
    ): Response<ApiEnvelope<Any?>>

    // ==================== PESANAN (CUSTOMER / PROVIDER) ====================

    @GET("orders")
    suspend fun getOrders(
        @Query("type") type: String,
        @Query("status") status: String? = null,
        @Query("page") page: Int? = null,
        @Query("per_page") perPage: Int? = null,
    ): Response<ApiEnvelope<PaginatedData<ProviderOrderSummaryDto>>>

    // ==================== NOTIFIKASI ====================

    @GET("notifications")
    suspend fun getNotifications(
        @Query("page") page: Int? = null,
        @Query("per_page") perPage: Int? = 50,
    ): Response<ApiEnvelope<PaginatedData<NotificationDto>>>

    @GET("notifications/unread-count")
    suspend fun getUnreadNotificationCount(): Response<ApiEnvelope<UnreadCountDto>>

    @PUT("notifications/{id}/read")
    suspend fun markNotificationAsRead(
        @Path("id") id: Long,
    ): Response<ApiEnvelope<NotificationDto>>

    @DELETE("notifications/{id}")
    suspend fun deleteNotification(
        @Path("id") id: Long,
    ): Response<ApiEnvelope<Any?>>

    // ==================== KATALOG & PENCARIAN PUBLIK ====================

    @GET("categories")
    suspend fun getCategories(
        @Query("page") page: Int? = null,
    ): Response<ApiEnvelope<PaginatedData<CategoryDto>>>

    @GET("services")
    suspend fun getServices(
        @Query("category_id") categoryId: Long? = null,
        @Query("page") page: Int? = null,
    ): Response<ApiEnvelope<PaginatedData<ServiceDto>>>

    @GET("services/search")
    suspend fun searchServices(
        @Query("q") query: String? = null,
        @Query("category_id") categoryId: Long? = null,
        @Query("ready_only") readyOnly: Int? = null,
        @Query("page") page: Int? = null,
    ): Response<ApiEnvelope<PaginatedData<ServiceDto>>>

    @GET("services/{id}")
    suspend fun getServiceDetail(
        @Path("id") id: Long,
    ): Response<ApiEnvelope<ServiceDto>>

    @GET("providers")
    suspend fun getProviders(
        @Query("page") page: Int? = null,
    ): Response<ApiEnvelope<PaginatedData<ProviderDto>>>

    @GET("providers/{id}")
    suspend fun getProviderDetail(
        @Path("id") id: Long,
    ): Response<ApiEnvelope<ProviderDto>>

    @GET("providers/{id}/rating")
    suspend fun getProviderRating(
        @Path("id") id: Long,
    ): Response<ApiEnvelope<ProviderRatingDto>>

    @GET("providers/{id}/reviews")
    suspend fun getProviderReviews(
        @Path("id") id: Long,
        @Query("page") page: Int? = null,
    ): Response<ApiEnvelope<PaginatedData<ReviewDto>>>
}
