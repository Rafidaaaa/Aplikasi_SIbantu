package com.example.aplikasi_sibantu.data.remote

import android.util.Log
import com.example.aplikasi_sibantu.data.remote.model.ApiErrorResponse
import com.google.gson.JsonParseException
import com.google.gson.JsonSyntaxException
import com.google.gson.stream.MalformedJsonException
import retrofit2.HttpException
import retrofit2.Response
import java.io.EOFException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.net.UnknownServiceException

data class ParsedApiError(
    val message: String,
    val fieldErrors: Map<String, String> = emptyMap(),
)

object ApiErrorParser {

    fun parse(response: Response<*>, action: String = "api"): ParsedApiError {
        val statusCode = response.code()
        val rawBody = runCatching { response.errorBody()?.string() }.getOrNull()
        val request = response.raw().request

        Log.e(
            ApiClient.LOG_TAG,
            "[$action] HTTP $statusCode ${request.method} ${request.url} | errorBody=${rawBody ?: "<kosong>"}",
        )

        val parsed = if (!rawBody.isNullOrBlank()) {
            runCatching { ApiClient.gson.fromJson(rawBody, ApiErrorResponse::class.java) }.getOrNull()
        } else {
            null
        }

        val fieldErrors = parsed?.errors
            ?.mapNotNull { (field, messages) ->
                val firstMessage = messages.firstOrNull { it.isNotBlank() }
                if (firstMessage != null) field to firstMessage else null
            }
            ?.toMap()
            .orEmpty()

        val serverMessage = parsed?.message?.takeIf { it.isNotBlank() }
        val rawSnippet = rawBody?.trim()?.take(180)?.takeIf { it.isNotBlank() }

        val resolvedMessage = when {
            statusCode == 422 && fieldErrors.isNotEmpty() ->
                "[HTTP 422] ${fieldErrors.values.first()}"
            serverMessage != null ->
                "[HTTP $statusCode] $serverMessage"
            rawSnippet != null ->
                "[HTTP $statusCode] $rawSnippet"
            else ->
                "[HTTP $statusCode] ${defaultMessageForStatus(statusCode)}"
        }

        return ParsedApiError(
            message = resolvedMessage,
            fieldErrors = fieldErrors,
        )
    }

    fun fromThrowable(throwable: Throwable, action: String = "api"): ParsedApiError {
        val rawDetail = throwable.message?.takeIf { it.isNotBlank() } ?: "tanpa detail tambahan"
        val className = throwable.javaClass.simpleName

        val message = when (throwable) {
            is ConnectException -> {
                Log.e(ApiClient.LOG_TAG, "[$action] ConnectException: $rawDetail", throwable)
                "Koneksi ditolak (ConnectException): $rawDetail"
            }
            is SocketTimeoutException -> {
                Log.e(ApiClient.LOG_TAG, "[$action] SocketTimeoutException: $rawDetail", throwable)
                "Koneksi timeout (SocketTimeoutException): $rawDetail"
            }
            is UnknownHostException -> {
                Log.e(ApiClient.LOG_TAG, "[$action] UnknownHostException: $rawDetail", throwable)
                "Host tidak ditemukan (UnknownHostException): $rawDetail"
            }
            is UnknownServiceException -> {
                Log.e(ApiClient.LOG_TAG, "[$action] UnknownServiceException: $rawDetail", throwable)
                "HTTP diblokir Android (UnknownServiceException): $rawDetail"
            }
            is HttpException -> {
                val code = throwable.code()
                val errBody = runCatching { throwable.response()?.errorBody()?.string() }.getOrNull()
                Log.e(
                    ApiClient.LOG_TAG,
                    "[$action] HttpException $code: $rawDetail | body=${errBody ?: "<kosong>"}",
                    throwable,
                )
                val parsed = if (!errBody.isNullOrBlank()) {
                    runCatching { ApiClient.gson.fromJson(errBody, ApiErrorResponse::class.java) }.getOrNull()
                } else {
                    null
                }
                val serverMsg = parsed?.message?.takeIf { it.isNotBlank() }
                    ?: errBody?.trim()?.take(180)?.takeIf { it.isNotBlank() }
                    ?: rawDetail
                "Error HTTP (HttpException $code): $serverMsg"
            }
            is JsonSyntaxException, is JsonParseException, is MalformedJsonException, is EOFException -> {
                Log.e(ApiClient.LOG_TAG, "[$action] JSON Parsing Error ($className): $rawDetail", throwable)
                "Gagal membaca JSON ($className): $rawDetail"
            }
            is IOException -> {
                Log.e(ApiClient.LOG_TAG, "[$action] IOException ($className): $rawDetail", throwable)
                "Error jaringan ($className): $rawDetail"
            }
            else -> {
                Log.e(ApiClient.LOG_TAG, "[$action] Exception ($className): $rawDetail", throwable)
                "Error ($className): $rawDetail"
            }
        }

        return ParsedApiError(message = message)
    }

    private fun defaultMessageForStatus(statusCode: Int): String = when (statusCode) {
        401 -> "Email atau password salah, atau sesi telah berakhir."
        403 -> "Akun Anda tidak memiliki akses atau sedang dinonaktifkan."
        404 -> "Endpoint atau data tidak ditemukan di server."
        422 -> "Data yang dimasukkan tidak valid."
        429 -> "Terlalu banyak percobaan. Silakan tunggu sebentar lalu coba lagi."
        in 500..599 -> "Server Laravel mengembalikan error internal."
        else -> "Permintaan gagal diproses."
    }
}
