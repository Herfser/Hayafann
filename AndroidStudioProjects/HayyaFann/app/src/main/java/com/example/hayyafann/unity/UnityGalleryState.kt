package com.example.hayyafann.unity

import com.example.hayyafann.models.ArtPiece

/**
 * Keeps a cached copy of the gallery payload sent to Unity so that callbacks
 * originating from the 3D scene can be handled entirely on the Android side.
 */
object UnityGalleryState {
    data class Payload(
        val role: String,
        val userId: String?,
        val art: List<ArtPiece>,
        val jsonPayload: String
    )

    @Volatile
    private var lastPayload: Payload? = null

    fun store(role: String, userId: String?, artPieces: List<ArtPiece>, jsonPayload: String) {
        lastPayload = Payload(role, userId, artPieces, jsonPayload)
    }

    fun getArtPiece(artId: String): ArtPiece? = lastPayload?.art?.firstOrNull { it.artId == artId }

    fun getRole(): String? = lastPayload?.role

    fun getUserId(): String? = lastPayload?.userId

    fun getJsonPayload(): String? = lastPayload?.jsonPayload

    fun clear() {
        lastPayload = null
    }
}

