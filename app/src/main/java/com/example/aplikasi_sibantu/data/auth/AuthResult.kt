package com.example.aplikasi_sibantu.data.auth

sealed class AuthResult {
    data class Success(val user: UserAccount) : AuthResult()

    data class Error(
        val message: String,
        val fieldErrors: Map<String, String> = emptyMap(),
    ) : AuthResult()
}
