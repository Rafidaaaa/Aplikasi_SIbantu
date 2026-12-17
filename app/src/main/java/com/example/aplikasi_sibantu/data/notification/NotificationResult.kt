package com.example.aplikasi_sibantu.data.notification

sealed class NotificationResult<out T> {
    data class Success<T>(val data: T) : NotificationResult<T>()
    data class Unauthorized(val message: String) : NotificationResult<Nothing>()
    data class Error(val message: String) : NotificationResult<Nothing>()
}
