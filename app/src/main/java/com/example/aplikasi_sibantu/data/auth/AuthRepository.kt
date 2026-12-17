package com.example.aplikasi_sibantu.data.auth

/**
 * Kontrak autentikasi SiBantu yang tersambung ke API Laravel via Retrofit.
 */
interface AuthRepository {
    suspend fun register(
        fullName: String,
        email: String,
        phone: String,
        password: String,
    ): AuthResult

    suspend fun login(
        email: String,
        password: String,
        rememberMe: Boolean,
    ): AuthResult

    suspend fun logout(): Result<String>

    fun getCurrentUser(): UserAccount?

    fun getToken(): String?

    fun isLoggedIn(): Boolean

    fun isReturningUser(): Boolean

    fun getRememberedEmail(): String?
}
