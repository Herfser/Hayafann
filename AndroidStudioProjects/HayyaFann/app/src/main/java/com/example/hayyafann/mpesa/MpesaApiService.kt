package com.example.hayyafann.mpesa

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

interface MpesaApiService {
    @GET("oauth/v1/generate")
    suspend fun fetchAccessToken(
        @Header("Authorization") authorization: String,
        @Query("grant_type") grantType: String = "client_credentials"
    ): MpesaTokenResponse

    @POST("mpesa/stkpush/v1/processrequest")
    suspend fun stkPush(
        @Header("Authorization") bearer: String,
        @Body request: MpesaStkPushRequest
    ): MpesaStkPushResponse
}

