package com.example.hayyafann.models

data class Payment(
    val paymentId: String = "",
    val orderId: String = "",
    val buyerId: String = "",
    val artistId: String = "",
    val amount: Double = 0.0,
    val status: String = "pending", // pending, stk_push_sent, completed, failed
    val mpesaReference: String = "",
    val phoneNumber: String = "",
    val checkoutRequestId: String = "",
    val merchantRequestId: String = "",
    val responseDescription: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

