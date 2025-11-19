package com.example.hayyafann.models

data class User(
    val userId: String = "",
    val email: String = "",
    val name: String = "",
    val role: String = "", // Buyer, Artist, Admin
    val avatarUrl: String = "",
    val bio: String = "",
    val phone: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val isActive: Boolean = true
)

