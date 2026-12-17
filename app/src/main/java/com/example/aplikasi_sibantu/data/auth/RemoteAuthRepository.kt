package com.example.aplikasi_sibantu.data.auth

import android.util.Log
import com.example.aplikasi_sibantu.data.remote.ApiClient
import com.example.aplikasi_sibantu.data.remote.ApiErrorParser
import com.example.aplikasi_sibantu.data.remote.ApiService
import com.example.aplikasi_sibantu.data.remote.TokenManager
import com.example.aplikasi_sibantu.data.remote.model.LoginRequest
import com.example.aplikasi_sibantu.data.remote.model.RegisterRequest
import com.example.aplikasi_sibantu.data.sync.AppLiveSyncBus
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class RemoteAuthRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager,
) : AuthRepository {

    override suspend fun register(
        fullName: String,
        email: String,
        phone: String,
        password: String,
    ): AuthResult = withContext(Dispatchers.IO) {
        try {
            val request = RegisterRequest(
                name = fullName.trim(),
                email = email.trim().lowercase(),
                phone = phone.trim().ifEmpty { null },
                password = password,
                role = RegisterRequest.ROLE_CUSTOMER,
            )

            val response = apiService.register(request)
            val body = response.body()

            if (response.isSuccessful) {
                val data = body?.data
                val userDto = data?.user
                if (body?.status == true && userDto != null) {
                    tokenManager.markReturningUser()

                    // Cabut token hasil registrasi karena alur aplikasi mengarahkan user masuk lewat layar Login
                    val registerToken = data.token
                    if (!registerToken.isNullOrBlank()) {
                        runCatching {
                            apiService.logoutWithToken("Bearer $registerToken")
                        }
                    }

                    AuthResult.Success(userDto.toUserAccount())
                } else {
                    val detail = body?.message ?: "Format JSON respons register tidak memiliki data.user"
                    Log.e(ApiClient.LOG_TAG, "[register] HTTP ${response.code()} tetapi respons tidak valid: $detail")
                    AuthResult.Error(message = "[HTTP ${response.code()}] $detail")
                }
            } else {
                val parsedError = ApiErrorParser.parse(response, action = "register")
                AuthResult.Error(
                    message = parsedError.message,
                    fieldErrors = parsedError.fieldErrors,
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            val parsedError = ApiErrorParser.fromThrowable(t, action = "register")
            AuthResult.Error(message = parsedError.message)
        }
    }

    override suspend fun login(
        email: String,
        password: String,
        rememberMe: Boolean,
    ): AuthResult = withContext(Dispatchers.IO) {
        try {
            val request = LoginRequest(
                email = email.trim().lowercase(),
                password = password,
            )

            val response = apiService.login(request)
            val body = response.body()

            if (response.isSuccessful) {
                val data = body?.data
                val token = data?.token
                val userDto = data?.user
                if (body?.status == true && !token.isNullOrBlank() && userDto != null) {
                    val user = userDto.toUserAccount()
                    tokenManager.saveSession(
                        token = token,
                        user = user,
                        rememberMe = rememberMe,
                    )
                    AppLiveSyncBus.clearOnLogout()
                    AuthResult.Success(user)
                } else {
                    val detail = body?.message ?: "Format JSON respons login tidak memiliki data.token atau data.user"
                    Log.e(ApiClient.LOG_TAG, "[login] HTTP ${response.code()} tetapi respons tidak valid: $detail")
                    AuthResult.Error(message = "[HTTP ${response.code()}] $detail")
                }
            } else {
                val parsedError = ApiErrorParser.parse(response, action = "login")
                AuthResult.Error(
                    message = parsedError.message,
                    fieldErrors = parsedError.fieldErrors,
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            val parsedError = ApiErrorParser.fromThrowable(t, action = "login")
            AuthResult.Error(message = parsedError.message)
        }
    }

    override suspend fun logout(): Result<String> = withContext(Dispatchers.IO) {
        val hadToken = !tokenManager.getToken().isNullOrBlank()
        try {
            if (!hadToken) {
                return@withContext Result.success("Berhasil keluar. Kembali ke mode tamu.")
            }

            val response = apiService.logout()
            val body = response.body()

            when {
                response.isSuccessful && body?.status == true -> {
                    Result.success(body.message ?: "Logout berhasil.")
                }
                response.code() == 401 -> {
                    Result.success("Berhasil keluar. Kembali ke mode tamu.")
                }
                else -> {
                    val parsedError = ApiErrorParser.parse(response, action = "logout")
                    Result.failure(IllegalStateException(parsedError.message))
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            val parsedError = ApiErrorParser.fromThrowable(t, action = "logout")
            Result.failure(IllegalStateException(parsedError.message, t))
        } finally {
            // Sesi dan token lokal selalu dibersihkan agar pengguna tetap bisa kembali ke mode tamu
            tokenManager.clearSession()
            AppLiveSyncBus.clearOnLogout()
        }
    }

    override fun getCurrentUser(): UserAccount? = tokenManager.getCurrentUser()

    override fun getToken(): String? = tokenManager.getToken()

    override fun isLoggedIn(): Boolean = tokenManager.isLoggedIn()

    override fun isReturningUser(): Boolean = tokenManager.isReturningUser()

    override fun getRememberedEmail(): String? = tokenManager.getRememberedEmail()
}
