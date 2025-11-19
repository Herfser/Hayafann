package com.example.hayyafann.models

data class ArtPiece(
    val artId: String = "",
    val artistId: String = "",
    val artistName: String = "",
    val title: String = "",
    val description: String = "",
    val price: Double = 0.0,
    val imageUrl: String = "",
    val unityObjectId: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val isAvailable: Boolean = true
)

