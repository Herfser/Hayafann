package com.example.hayyafann.utils

import com.example.hayyafann.models.ArtPiece
import org.json.JSONArray
import org.json.JSONObject

object UnityBridge {
    const val EXTRA_GALLERY_PAYLOAD = "GALLERY_JSON"

    fun artPiecesToJson(artPieces: List<ArtPiece>): String =
        JSONArray(artPieces.map { it.toJson(includeAvailability = false) }).toString()

    fun artPieceToExtras(artPiece: ArtPiece): Map<String, String> {
        return mapOf(
            "artId" to artPiece.artId,
            "title" to artPiece.title,
            "artistName" to artPiece.artistName,
            "description" to artPiece.description,
            "price" to artPiece.price.toString(),
            "imageUrl" to artPiece.imageUrl,
            "unityObjectId" to artPiece.unityObjectId
        )
    }

    fun buildGalleryPayload(
        artPieces: List<ArtPiece>,
        role: String,
        userId: String?
    ): String {
        val jsonObject = JSONObject().apply {
            put("role", role)
            if (userId != null) {
                put("userId", userId)
            }
            put("art", JSONArray(artPieces.map { it.toJson(includeAvailability = true) }))
        }
        return jsonObject.toString()
    }

    private fun ArtPiece.toJson(includeAvailability: Boolean): JSONObject = JSONObject().apply {
        put("artId", artId)
        put("artistId", artistId)
        put("artistName", artistName)
        put("title", title)
        put("description", description)
        put("price", price)
        put("imageUrl", imageUrl)
        put("unityObjectId", unityObjectId.ifEmpty { artId })
        if (includeAvailability) {
            put("isAvailable", isAvailable)
        }
    }
}

