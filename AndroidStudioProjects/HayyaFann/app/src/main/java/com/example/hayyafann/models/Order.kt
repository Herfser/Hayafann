package com.example.hayyafann.models

data class Order(
    val orderId: String = "",
    val buyerId: String = "",
    val artistId: String = "",
    val artId: String = "",
    val artTitle: String = "",
    val amount: Double = 0.0,
    val status: String = "pending", // pending, paid, cancelled
    val createdAt: Long = System.currentTimeMillis(),
    val receiptUrl: String = ""
)

