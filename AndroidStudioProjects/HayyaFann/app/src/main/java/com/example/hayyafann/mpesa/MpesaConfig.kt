package com.example.hayyafann.mpesa

import com.example.hayyafann.BuildConfig
import java.util.Locale

object MpesaConfig {
    private val environment = BuildConfig.MPESA_ENVIRONMENT.lowercase(Locale.US)

    val baseUrl: String =
        if (environment == "production") "https://api.safaricom.co.ke/"
        else "https://sandbox.safaricom.co.ke/"

    val consumerKey: String = BuildConfig.MPESA_CONSUMER_KEY
    val consumerSecret: String = BuildConfig.MPESA_CONSUMER_SECRET
    val passkey: String = BuildConfig.MPESA_PASSKEY
    val shortCode: String = BuildConfig.MPESA_SHORTCODE
    val callbackUrl: String = BuildConfig.MPESA_CALLBACK_URL

    val isConfigured: Boolean
        get() = consumerKey.isNotBlank() &&
            consumerSecret.isNotBlank() &&
            passkey.isNotBlank() &&
            shortCode.isNotBlank() &&
            callbackUrl.isNotBlank()
}

