package com.example.hayyafann.mpesa

import com.squareup.moshi.Json

data class MpesaTokenResponse(
    @Json(name = "access_token") val accessToken: String?,
    @Json(name = "expires_in") val expiresIn: String?
)

data class MpesaStkPushRequest(
    @Json(name = "BusinessShortCode") val businessShortCode: String,
    @Json(name = "Password") val password: String,
    @Json(name = "Timestamp") val timestamp: String,
    @Json(name = "TransactionType") val transactionType: String = "CustomerPayBillOnline",
    @Json(name = "Amount") val amount: Int,
    @Json(name = "PartyA") val partyA: String,
    @Json(name = "PartyB") val partyB: String,
    @Json(name = "PhoneNumber") val phoneNumber: String,
    @Json(name = "CallBackURL") val callbackUrl: String,
    @Json(name = "AccountReference") val accountReference: String,
    @Json(name = "TransactionDesc") val transactionDesc: String
)

data class MpesaStkPushResponse(
    @Json(name = "MerchantRequestID") val merchantRequestId: String?,
    @Json(name = "CheckoutRequestID") val checkoutRequestId: String?,
    @Json(name = "ResponseCode") val responseCode: String?,
    @Json(name = "ResponseDescription") val responseDescription: String?,
    @Json(name = "CustomerMessage") val customerMessage: String?
) {
    fun isAccepted(): Boolean = responseCode == "0"
}

