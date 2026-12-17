package com.example.aplikasi_sibantu.data.remote.model

import com.google.gson.annotations.SerializedName

/**
 * Format respons standar dari ApiResponse Laravel:
 * { "status": true/false, "message": "...", "data": ..., "errors": ... }
 */
data class ApiEnvelope<T>(
    @SerializedName("status") val status: Boolean = false,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: T? = null,
    @SerializedName("errors") val errors: Map<String, List<String>>? = null,
)

data class ApiErrorResponse(
    @SerializedName("status") val status: Boolean = false,
    @SerializedName("message") val message: String? = null,
    @SerializedName("errors") val errors: Map<String, List<String>>? = null,
)
