package com.example.hayyafann.unity

import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import com.example.hayyafann.BuyerGalleryActivity
import com.example.hayyafann.ChatActivity
import com.unity3d.player.UnityPlayer

/**
 * Called from Unity (via AndroidJavaClass) to delegate actions back to Android.
 */
object UnityEventHandler {
    private val mainHandler = Handler(Looper.getMainLooper())

    @JvmStatic
    fun onArtBuyRequested(artId: String) {
        val art = UnityGalleryState.getArtPiece(artId)
        if (art == null) {
            showToast("Artwork no longer available.")
            return
        }

        runOnMainThread {
            val activity = UnityPlayer.currentActivity ?: return@runOnMainThread
            val intent = Intent(activity, BuyerGalleryActivity::class.java).apply {
                putExtra(BuyerGalleryActivity.EXTRA_FOCUS_ART_ID, artId)
                putExtra(BuyerGalleryActivity.EXTRA_FOCUS_ACTION, BuyerGalleryActivity.ACTION_BUY)
                putExtra(BuyerGalleryActivity.EXTRA_FROM_UNITY, true)
            }
            activity.startActivity(intent)
            activity.finish()
        }
    }

    @JvmStatic
    fun onChatWithArtistRequested(artId: String) {
        val art = UnityGalleryState.getArtPiece(artId)
        if (art == null) {
            showToast("Artist not found.")
            return
        }

        runOnMainThread {
            val activity = UnityPlayer.currentActivity ?: return@runOnMainThread
            val intent = Intent(activity, ChatActivity::class.java).apply {
                putExtra("artistId", art.artistId)
                putExtra("artistName", art.artistName)
                putExtra("artId", art.artId)
            }
            activity.startActivity(intent)
            activity.finish()
        }
    }

    private fun showToast(message: String) {
        runOnMainThread {
            UnityPlayer.currentActivity?.let { Toast.makeText(it, message, Toast.LENGTH_SHORT).show() }
        }
    }

    private fun runOnMainThread(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            block()
        } else {
            mainHandler.post { block() }
        }
    }
}

