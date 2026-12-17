package com.example.aplikasi_sibantu.data.remote

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {

    const val LOG_TAG = "SiBantuApi"

    val gson: Gson = GsonBuilder().create()

    @Volatile
    private var tokenManagerInstance: TokenManager? = null

    @Volatile
    private var apiServiceInstance: ApiService? = null

    fun getTokenManager(context: Context): TokenManager {
        return tokenManagerInstance ?: synchronized(this) {
            tokenManagerInstance ?: TokenManager(context.applicationContext).also {
                tokenManagerInstance = it
            }
        }
    }

    fun getApiService(context: Context): ApiService {
        return apiServiceInstance ?: synchronized(this) {
            apiServiceInstance ?: buildRetrofit(getTokenManager(context))
                .create(ApiService::class.java)
                .also { apiServiceInstance = it }
        }
    }

    private fun buildRetrofit(tokenManager: TokenManager): Retrofit {
        val headerAndAuthInterceptor = Interceptor { chain ->
            val original = chain.request()
            val builder = original.newBuilder()
                .header("Accept", "application/json")

            // Jangan timpa header Authorization jika sudah dipasang secara eksplisit
            if (original.header("Authorization") == null) {
                val token = tokenManager.getToken()
                if (!token.isNullOrBlank()) {
                    builder.header("Authorization", "Bearer $token")
                }
            }

            chain.proceed(builder.build())
        }

        val bodyLogger = HttpLoggingInterceptor { message ->
            Log.d(LOG_TAG, message)
        }.apply {
            level = HttpLoggingInterceptor.Level.BODY
            redactHeader("Authorization")
        }

        val basicLogger = HttpLoggingInterceptor { message ->
            Log.d(LOG_TAG, message)
        }.apply {
            level = HttpLoggingInterceptor.Level.BASIC
            redactHeader("Authorization")
        }

        // Hindari mencetak byte biner foto KTP/dokumen saat multipart upload, tetapi tetap cetak BODY untuk JSON
        val smartLoggingInterceptor = Interceptor { chain ->
            val request = chain.request()
            val isMultipart = request.body?.contentType()?.type.equals("multipart", ignoreCase = true)
            if (isMultipart) {
                basicLogger.intercept(chain)
            } else {
                bodyLogger.intercept(chain)
            }
        }

        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(Config.TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(Config.TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(Config.TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .addInterceptor(headerAndAuthInterceptor)
            .addInterceptor(smartLoggingInterceptor)
            .build()

        return Retrofit.Builder()
            .baseUrl(Config.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }
}
