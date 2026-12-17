package com.example.aplikasi_sibantu.data.provider

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import com.example.aplikasi_sibantu.data.remote.ApiClient
import com.example.aplikasi_sibantu.data.remote.ApiErrorParser
import com.example.aplikasi_sibantu.data.remote.ApiService
import com.example.aplikasi_sibantu.data.remote.TokenManager
import com.example.aplikasi_sibantu.data.remote.model.UpdateProviderAvailabilityRequest
import com.example.aplikasi_sibantu.data.sync.AppLiveSyncBus
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream

/**
 * Mengelola status verifikasi dan pengiriman formulir penyedia langsung ke API Laravel:
 * - GET  /api/provider/profile
 * - POST /api/provider/profile (multipart/form-data)
 *
 * Tidak pernah memakai SharedPreferences untuk memberi izin masuk ke Dashboard Penyedia,
 * dan tidak pernah menyimpan salinan foto KTP ke penyimpanan HP.
 */
class ServerProviderStatusRepository(
    private val appContext: Context,
    private val apiService: ApiService,
    private val tokenManager: TokenManager,
) {

    suspend fun fetchLiveStatus(): ServerProviderStatusResult = withContext(Dispatchers.IO) {
        val token = tokenManager.getToken()
        if (token.isNullOrBlank()) {
            val unauthorized = ServerProviderStatusResult.Unauthorized(
                "Sesi login tidak ditemukan. Silakan masuk terlebih dahulu.",
            )
            AppLiveSyncBus.updateProviderStatus(unauthorized)
            return@withContext unauthorized
        }

        try {
            val response = apiService.getOwnProviderProfile()
            val statusCode = response.code()
            val body = response.body()

            val result = when {
                response.isSuccessful && body?.status == true && body.data != null -> {
                    val profile = body.data
                    val verified = profile.verified?.trim()?.lowercase()

                    // Simpan hanya sebagai cache tampilan (tidak pernah dipakai untuk hak akses)
                    tokenManager.updateProviderDisplayCache(
                        hasProviderProfile = true,
                        verified = verified,
                        availability = profile.availability,
                    )

                    Log.i(
                        ApiClient.LOG_TAG,
                        "[provider_status] Status live dari API: verified=$verified, district=${profile.district}",
                    )

                    when (verified) {
                        "approved" -> ServerProviderStatusResult.Approved(profile)
                        "pending" -> ServerProviderStatusResult.Pending(profile)
                        "rejected" -> ServerProviderStatusResult.Rejected(profile)
                        else -> ServerProviderStatusResult.Error(
                            "Status verifikasi penyedia dari server tidak dikenali ($verified).",
                        )
                    }
                }
                statusCode == 404 -> {
                    tokenManager.updateProviderDisplayCache(
                        hasProviderProfile = false,
                        verified = null,
                        availability = null,
                    )
                    Log.i(ApiClient.LOG_TAG, "[provider_status] Akun belum terdaftar sebagai penyedia (404)")
                    ServerProviderStatusResult.NotRegistered
                }
                statusCode == 401 || statusCode == 403 -> {
                    val parsed = ApiErrorParser.parse(response, action = "provider_status")
                    tokenManager.clearSession()
                    AppLiveSyncBus.clearOnLogout()
                    ServerProviderStatusResult.Unauthorized(parsed.message)
                }
                else -> {
                    val parsed = ApiErrorParser.parse(response, action = "provider_status")
                    ServerProviderStatusResult.Error(parsed.message)
                }
            }

            AppLiveSyncBus.updateProviderStatus(result)
            result
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            val parsed = ApiErrorParser.fromThrowable(t, action = "provider_status")
            val err = ServerProviderStatusResult.Error(parsed.message)
            AppLiveSyncBus.updateProviderStatus(err)
            err
        }
    }

    /**
     * Memperbarui status ketersediaan penyedia (ready / not_ready) langsung ke API Laravel
     * melalui PUT /api/provider/availability (hanya untuk penyedia berstatus approved).
     */
    suspend fun updateAvailability(ready: Boolean): ServerProviderStatusResult = withContext(Dispatchers.IO) {
        if (tokenManager.getToken().isNullOrBlank()) {
            val unauthorized = ServerProviderStatusResult.Unauthorized(
                "Sesi login tidak ditemukan. Silakan masuk kembali.",
            )
            AppLiveSyncBus.updateProviderStatus(unauthorized)
            return@withContext unauthorized
        }

        val targetValue = if (ready) "ready" else "not_ready"
        try {
            val response = apiService.updateProviderAvailability(
                UpdateProviderAvailabilityRequest(availability = targetValue),
            )
            val statusCode = response.code()
            val body = response.body()

            when {
                response.isSuccessful && body?.status == true && body.data != null -> {
                    val profile = body.data
                    val verified = profile.verified?.trim()?.lowercase()
                    tokenManager.updateProviderDisplayCache(
                        hasProviderProfile = true,
                        verified = verified,
                        availability = profile.availability,
                    )
                    Log.i(
                        ApiClient.LOG_TAG,
                        "[provider_availability] Berhasil diperbarui ke API: availability=${profile.availability}",
                    )
                    val result = when (verified) {
                        "approved" -> ServerProviderStatusResult.Approved(profile)
                        "pending" -> ServerProviderStatusResult.Pending(profile)
                        "rejected" -> ServerProviderStatusResult.Rejected(profile)
                        else -> ServerProviderStatusResult.Error(
                            "Status verifikasi penyedia dari server tidak dikenali ($verified).",
                        )
                    }
                    AppLiveSyncBus.updateProviderStatus(result)
                    result
                }
                statusCode == 401 -> {
                    val parsed = ApiErrorParser.parse(response, action = "provider_availability")
                    tokenManager.clearSession()
                    AppLiveSyncBus.clearOnLogout()
                    ServerProviderStatusResult.Unauthorized(parsed.message)
                }
                statusCode == 403 -> {
                    // Middleware approved.provider menolak -> cek ulang status terbaru dari server
                    Log.w(ApiClient.LOG_TAG, "[provider_availability] Ditolak 403 oleh server, mengecek ulang status live")
                    fetchLiveStatus()
                }
                else -> {
                    val parsed = ApiErrorParser.parse(response, action = "provider_availability")
                    ServerProviderStatusResult.Error(parsed.message)
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            val parsed = ApiErrorParser.fromThrowable(t, action = "provider_availability")
            ServerProviderStatusResult.Error(parsed.message)
        }
    }

    suspend fun submitProviderProfile(
        gender: String,
        districtLabel: String,
        village: String,
        address: String,
        workExperience: String,
        ktpUri: Uri?,
        supportingDocUri: Uri?,
        termsAccepted: Boolean,
    ): ProviderSubmitResult = withContext(Dispatchers.IO) {
        try {
            val normalizedDistrict = normalizeDistrictForApi(districtLabel)
            val textMediaType = "text/plain".toMediaType()
            val fields = linkedMapOf<String, RequestBody>(
                "gender" to gender.trim().toRequestBody(textMediaType),
                "district" to normalizedDistrict.toRequestBody(textMediaType),
                "village" to village.trim().toRequestBody(textMediaType),
                "address" to address.trim().toRequestBody(textMediaType),
                "terms_accepted" to (if (termsAccepted) "1" else "0").toRequestBody(textMediaType),
            )

            val cleanExp = workExperience.trim()
            if (cleanExp.isNotEmpty()) {
                fields["work_experience"] = cleanExp.toRequestBody(textMediaType)
            }

            val ktpPart = if (ktpUri != null) {
                buildInMemoryKtpPart(ktpUri)
                    ?: return@withContext ProviderSubmitResult.Error(
                        message = "Gagal membaca foto KTP yang dipilih. Pastikan file berupa gambar JPG/PNG dan tidak melebihi 4 MB.",
                        fieldErrors = mapOf("ktp_photo" to "Foto KTP tidak dapat dibaca atau terlalu besar."),
                    )
            } else {
                null
            }

            val supportingPart = if (supportingDocUri != null) {
                buildInMemorySupportingDocPart(supportingDocUri)
                    ?: return@withContext ProviderSubmitResult.Error(
                        message = "Dokumen pendukung harus berformat JPG, PNG, atau PDF maksimal 5 MB.",
                        fieldErrors = mapOf("supporting_document" to "Format atau ukuran dokumen pendukung tidak valid (maks 5 MB)."),
                    )
            } else {
                null
            }

            val response = apiService.submitProviderProfile(
                fields = fields,
                ktpPhoto = ktpPart,
                supportingDocument = supportingPart,
            )
            val body = response.body()

            if (response.isSuccessful && body?.status == true && body.data != null) {
                val profile = body.data
                tokenManager.updateProviderDisplayCache(
                    hasProviderProfile = true,
                    verified = profile.verified ?: "pending",
                    availability = profile.availability ?: "not_ready",
                )
                AppLiveSyncBus.updateProviderStatus(ServerProviderStatusResult.Pending(profile))
                Log.i(ApiClient.LOG_TAG, "[provider_submit] Formulir penyedia terkirim (verified=${profile.verified})")
                ProviderSubmitResult.Success(
                    profile = profile,
                    message = body.message ?: "Pendaftaran penyedia berhasil dikirim dan menunggu verifikasi admin.",
                )
            } else {
                val parsed = ApiErrorParser.parse(response, action = "provider_submit")
                ProviderSubmitResult.Error(
                    message = parsed.message,
                    fieldErrors = parsed.fieldErrors,
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            val parsed = ApiErrorParser.fromThrowable(t, action = "provider_submit")
            ProviderSubmitResult.Error(message = parsed.message)
        }
    }

    /**
     * Memetakan pilihan dropdown ("Kec. Bengkalis" / "Kec. Bantan") ke format resmi API
     * (config/sibantu.php -> ['Bengkalis', 'Bantan']).
     */
    private fun normalizeDistrictForApi(rawDistrict: String): String {
        val cleaned = rawDistrict.trim()
        return cleaned
            .removePrefix("Kec.")
            .removePrefix("kec.")
            .removePrefix("Kecamatan")
            .removePrefix("kecamatan")
            .trim()
    }

    /**
     * Membaca foto KTP hanya di memori (tidak menyimpan salinan permanen ke disk HP)
     * dan mengompres otomatis ke JPEG <= 3,8 MB jika foto kamera terlalu besar / non-JPG.
     */
    private fun buildInMemoryKtpPart(uri: Uri): MultipartBody.Part? {
        val resolver = appContext.contentResolver
        val rawMime = resolver.getType(uri)?.lowercase().orEmpty()
        val rawBytes = resolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
        if (rawBytes.isEmpty()) return null

        val isAllowedImageMime = rawMime == "image/jpeg" || rawMime == "image/jpg" || rawMime == "image/png"
        if (isAllowedImageMime && rawBytes.size <= MAX_KTP_BYTES) {
            val ext = if (rawMime == "image/png") "png" else "jpg"
            val mediaType = (if (rawMime == "image/png") "image/png" else "image/jpeg").toMediaType()
            return MultipartBody.Part.createFormData(
                "ktp_photo",
                "ktp_upload.$ext",
                rawBytes.toRequestBody(mediaType),
            )
        }

        // Kompres di RAM agar foto kamera resolusi tinggi / HEIC tetap lolos batas 4MB & mimes jpg/png Laravel
        val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, boundsOptions)
        if (boundsOptions.outWidth <= 0 || boundsOptions.outHeight <= 0) return null

        var sampleSize = 1
        while (boundsOptions.outWidth / sampleSize > MAX_KTP_DIMENSION ||
            boundsOptions.outHeight / sampleSize > MAX_KTP_DIMENSION
        ) {
            sampleSize *= 2
        }

        val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val bitmap = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, decodeOptions)
            ?: return null

        val compressed = try {
            var quality = 85
            var outputBytes: ByteArray
            do {
                val stream = ByteArrayOutputStream()
                bitmap.compress(Bitmap.CompressFormat.JPEG, quality, stream)
                outputBytes = stream.toByteArray()
                quality -= 15
            } while (outputBytes.size > MAX_KTP_BYTES && quality >= 40)
            outputBytes
        } finally {
            bitmap.recycle()
        }

        if (compressed.size > MAX_KTP_BYTES) return null

        return MultipartBody.Part.createFormData(
            "ktp_photo",
            "ktp_upload.jpg",
            compressed.toRequestBody("image/jpeg".toMediaType()),
        )
    }

    private fun buildInMemorySupportingDocPart(uri: Uri): MultipartBody.Part? {
        val resolver = appContext.contentResolver
        val rawMime = resolver.getType(uri)?.lowercase().orEmpty()
        val rawBytes = resolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
        if (rawBytes.isEmpty() || rawBytes.size > MAX_SUPPORTING_DOC_BYTES) return null

        val (mediaTypeStr, fallbackExt) = when (rawMime) {
            "application/pdf" -> "application/pdf" to "pdf"
            "image/png" -> "image/png" to "png"
            "image/jpeg", "image/jpg" -> "image/jpeg" to "jpg"
            else -> return null
        }

        val displayName = resolveDisplayName(uri)
            ?.takeIf { it.isNotBlank() }
            ?: "dokumen_pendukung.$fallbackExt"

        return MultipartBody.Part.createFormData(
            "supporting_document",
            displayName,
            rawBytes.toRequestBody(mediaTypeStr.toMediaType()),
        )
    }

    private fun resolveDisplayName(uri: Uri): String? {
        return runCatching {
            appContext.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) cursor.getString(idx) else null
                    } else {
                        null
                    }
                }
        }.getOrNull()
    }

    companion object {
        // Sedikit di bawah batas 4096 KB & 5120 KB Laravel agar aman terhadap overhead multipart
        private const val MAX_KTP_BYTES = 3_800_000
        private const val MAX_SUPPORTING_DOC_BYTES = 5_000_000
        private const val MAX_KTP_DIMENSION = 1600
    }
}
