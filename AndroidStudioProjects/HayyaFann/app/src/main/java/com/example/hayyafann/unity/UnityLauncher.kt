package com.example.hayyafann.unity

import android.app.Activity
import android.content.Intent
import android.widget.Toast
import com.example.hayyafann.utils.FirebaseManager
import com.example.hayyafann.utils.UnityBridge
import com.example.hayyafann.models.ArtPiece
import com.unity3d.player.UnityPlayerActivity

/**
 * Responsible for launching the UnityPlayerActivity with the correct payload.
 */
object UnityLauncher {

    fun launchGallery(activity: Activity, role: String, artPieces: List<ArtPiece>) {
        if (artPieces.isEmpty()) {
            Toast.makeText(activity, "No art available for the 3D gallery yet.", Toast.LENGTH_SHORT).show()
            return
        }

        val userId = FirebaseManager.getCurrentUserId()
        val payload = UnityBridge.buildGalleryPayload(artPieces, role, userId)

        UnityGalleryState.store(role, userId, artPieces, payload)

        val intent = Intent(activity, UnityPlayerActivity::class.java).apply {
            putExtra(UnityBridge.EXTRA_GALLERY_PAYLOAD, payload)
        }
        activity.startActivity(intent)
    }
}

