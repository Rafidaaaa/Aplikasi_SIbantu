package com.example.aplikasi_sibantu.data.provider

import com.example.aplikasi_sibantu.data.remote.model.ProviderOwnProfileDto

/**
 * Hasil pengecekan status verifikasi penyedia langsung dari API Laravel (database).
 * Akses Dashboard Penyedia HANYA diizinkan jika hasilnya Approved.
 */
sealed class ServerProviderStatusResult {
    data class Approved(val profile: ProviderOwnProfileDto) : ServerProviderStatusResult()
    data class Pending(val profile: ProviderOwnProfileDto) : ServerProviderStatusResult()
    data class Rejected(val profile: ProviderOwnProfileDto) : ServerProviderStatusResult()
    data object NotRegistered : ServerProviderStatusResult()
    data class Unauthorized(val message: String) : ServerProviderStatusResult()
    data class Error(val message: String) : ServerProviderStatusResult()
}

/**
 * Hasil pengiriman formulir pendaftaran / pengajuan ulang penyedia ke POST /api/provider/profile.
 */
sealed class ProviderSubmitResult {
    data class Success(
        val profile: ProviderOwnProfileDto,
        val message: String,
    ) : ProviderSubmitResult()

    data class Error(
        val message: String,
        val fieldErrors: Map<String, String> = emptyMap(),
    ) : ProviderSubmitResult()
}
