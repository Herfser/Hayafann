package com.example.hayyafann.mpesa

import android.util.Base64
import com.example.hayyafann.BuildConfig
import com.squareup.moshi.Moshi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object MpesaRepository {

    private val moshi = Moshi.Builder().build()

    private val logging: Interceptor by lazy {
        HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
        }
    }

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()
    }

    private val api: MpesaApiService by lazy {
        Retrofit.Builder()
            .baseUrl(MpesaConfig.baseUrl)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .client(httpClient)
            .build()
            .create(MpesaApiService::class.java)
    }

    suspend fun initiateStkPush(
        phoneNumber: String,
        amount: Double,
        accountReference: String,
        description: String
    ): Result<MpesaStkPushResponse> = withContext(Dispatchers.IO) {
        if (!MpesaConfig.isConfigured) {
            return@withContext Result.failure(IllegalStateException("M-Pesa credentials are missing. Add them to local.properties."))
        }

        val token = fetchAccessToken().getOrElse { return@withContext Result.failure(it) }
        val timestamp = currentTimestamp()
        val password = encodePassword(timestamp)
        val normalizedReference = accountReference.take(20).ifBlank { "HayyaFann" }

        val request = MpesaStkPushRequest(
            businessShortCode = MpesaConfig.shortCode,
            password = password,
            timestamp = timestamp,
            amount = amount.toInt(),
            partyA = phoneNumber,
            partyB = MpesaConfig.shortCode,
            phoneNumber = phoneNumber,
            callbackUrl = MpesaConfig.callbackUrl,
            accountReference = normalizedReference,
            transactionDesc = description.take(45)
        )

        return@withContext runCatching {
            api.stkPush("Bearer $token", request)
        }
    }

    private suspend fun fetchAccessToken(): Result<String> = withContext(Dispatchers.IO) {
        if (!MpesaConfig.isConfigured) {
            return@withContext Result.failure(IllegalStateException("M-Pesa credentials are missing."))
        }

        val credentials = "${MpesaConfig.consumerKey}:${MpesaConfig.consumerSecret}"
        val authHeader = "Basic " + Base64.encodeToString(credentials.toByteArray(), Base64.NO_WRAP)

        return@withContext runCatching {
            val response = api.fetchAccessToken(authHeader)
            response.accessToken ?: throw IllegalStateException("Failed to fetch M-Pesa access token.")
        }
    }

    private fun currentTimestamp(): String {
        val formatter = SimpleDateFormat("yyyyMMddHHmmss", Locale.US)
        return formatter.format(Date())
    }

    private fun encodePassword(timestamp: String): String {
        val raw = MpesaConfig.shortCode + MpesaConfig.passkey + timestamp
        return Base64.encodeToString(raw.toByteArray(), Base64.NO_WRAP)
    }
}

