package com.example.hayyafann.models

data class Chat(
    val chatId: String = "",
    val buyerId: String = "",
    val artistId: String = "",
    val lastMessage: String = "",
    val lastMessageTime: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis()
)

