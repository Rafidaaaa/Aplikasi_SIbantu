package com.example.aplikasi_sibantu.core.util

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import android.util.LruCache
import android.widget.ImageView
import androidx.annotation.DrawableRes
import com.example.aplikasi_sibantu.data.remote.ApiClient
import com.example.aplikasi_sibantu.data.remote.Config
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

/**
 * Pemuat gambar URL ringan tanpa library tambahan, memakai OkHttp + LruCache di memori.
 * Jika URL dari Laravel masih memakai localhost/127.0.0.1, host diselaraskan ke host Config.BASE_URL.
 */
object RemoteImageLoader {

    private val cache: LruCache<String, Bitmap> = object : LruCache<String, Bitmap>(8 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount / 1024
    }

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    fun load(
        scope: CoroutineScope,
        imageView: ImageView,
        rawUrl: String?,
        @DrawableRes fallbackRes: Int,
        fallbackScaleType: ImageView.ScaleType = ImageView.ScaleType.CENTER_CROP,
    ) {
        val resolvedUrl = normalizeUrl(rawUrl)
        imageView.tag = resolvedUrl

        if (resolvedUrl == null) {
            imageView.scaleType = fallbackScaleType
            imageView.setImageResource(fallbackRes)
            return
        }

        val cached = cache.get(resolvedUrl)
        if (cached != null && !cached.isRecycled) {
            imageView.scaleType = ImageView.ScaleType.CENTER_CROP
            imageView.setImageBitmap(cached)
            return
        }

        imageView.scaleType = fallbackScaleType
        imageView.setImageResource(fallbackRes)

        scope.launch {
            val bitmap = withContext(Dispatchers.IO) {
                fetchBitmap(resolvedUrl)
            }
            if (imageView.tag != resolvedUrl) return@launch
            if (bitmap != null) {
                cache.put(resolvedUrl, bitmap)
                imageView.scaleType = ImageView.ScaleType.CENTER_CROP
                imageView.setImageBitmap(bitmap)
            }
        }
    }

    private fun fetchBitmap(url: String): Bitmap? {
        return try {
            val request = Request.Builder().url(url).build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return null
                val bytes = response.body?.bytes() ?: return null
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            }
        } catch (t: Throwable) {
            Log.w(ApiClient.LOG_TAG, "[image_loader] Gagal memuat gambar $url: ${t.message}")
            null
        }
    }

    private fun normalizeUrl(rawUrl: String?): String? {
        val trimmed = rawUrl?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val baseUrl = Config.BASE_URL.toHttpUrlOrNull() ?: return trimmed

        if (trimmed.startsWith("/")) {
            return "${baseUrl.scheme}://${baseUrl.host}:${baseUrl.port}$trimmed"
        }

        val parsed = trimmed.toHttpUrlOrNull() ?: return trimmed
        if (parsed.host == "localhost" || parsed.host == "127.0.0.1") {
            return parsed.newBuilder()
                .scheme(baseUrl.scheme)
                .host(baseUrl.host)
                .port(baseUrl.port)
                .build()
                .toString()
        }

        return trimmed
    }
}
