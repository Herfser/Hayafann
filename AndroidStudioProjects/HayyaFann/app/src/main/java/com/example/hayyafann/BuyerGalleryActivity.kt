package com.example.hayyafann

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.hayyafann.models.ArtPiece
import com.example.hayyafann.utils.FirebaseManager
import com.example.hayyafann.utils.PurchaseCoordinator
import com.google.firebase.firestore.FirebaseFirestore

class BuyerGalleryActivity : AppCompatActivity() {
    companion object {
        const val EXTRA_FROM_UNITY = "from_unity"
        const val EXTRA_FOCUS_ART_ID = "focus_art_id"
        const val EXTRA_FOCUS_ACTION = "focus_action"
        const val ACTION_BUY = "buy"
        const val ACTION_DETAIL = "detail"
    }

    private lateinit var recyclerView: RecyclerView
    private lateinit var txtEmpty: TextView
    private val firestore: FirebaseFirestore = FirebaseManager.firestore
    private val artPiecesList = mutableListOf<ArtPiece>()
    private lateinit var adapter: ArtPiecesAdapter
    private var pendingFocusArtId: String? = null
    private var pendingFocusAction: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_buyer_gallery)

        recyclerView = findViewById(R.id.recyclerViewGallery)
        txtEmpty = findViewById(R.id.txtEmpty)

        adapter = ArtPiecesAdapter(artPiecesList) { artPiece, action ->
            when (action) {
                "buy" -> showBuyDialog(artPiece)
                "contact" -> showContactDialog(artPiece)
                "detail" -> showDetailDialog(artPiece)
            }
        }
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        pendingFocusArtId = intent.getStringExtra(EXTRA_FOCUS_ART_ID)
        pendingFocusAction = intent.getStringExtra(EXTRA_FOCUS_ACTION)

        loadArtPieces()
    }

    private fun loadArtPieces() {
        firestore.collection("art_pieces")
            .whereEqualTo("isAvailable", true)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    return@addSnapshotListener
                }

                artPiecesList.clear()
                snapshot?.documents?.forEach { doc ->
                    val artPiece = doc.toObject(ArtPiece::class.java)
                    artPiece?.let { artPiecesList.add(it.copy(artId = doc.id)) }
                }

                adapter.notifyDataSetChanged()
                txtEmpty.visibility = if (artPiecesList.isEmpty()) View.VISIBLE else View.GONE
                handlePendingFocus()
            }
    }

    private fun showBuyDialog(artPiece: ArtPiece) {
        PurchaseCoordinator.startPurchaseFlow(this, artPiece)
    }

    private fun showContactDialog(artPiece: ArtPiece) {
        val options = arrayOf("Email Artist", "Chat with Artist")
        AlertDialog.Builder(this)
            .setTitle("Contact Artist")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> contactViaEmail(artPiece)
                    1 -> startChat(artPiece)
                }
            }
            .show()
    }

    private fun handlePendingFocus() {
        val focusId = pendingFocusArtId ?: return
        val artPiece = artPiecesList.firstOrNull { it.artId == focusId } ?: return
        when (pendingFocusAction) {
            ACTION_BUY -> showBuyDialog(artPiece)
            ACTION_DETAIL, null -> showDetailDialog(artPiece)
        }
        pendingFocusArtId = null
        pendingFocusAction = null
    }

    private fun contactViaEmail(artPiece: ArtPiece) {
        firestore.collection("users").document(artPiece.artistId)
            .get()
            .addOnSuccessListener { doc ->
                val artistEmail = doc.getString("email") ?: ""
                if (artistEmail.isNotEmpty()) {
                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                        data = Uri.parse("mailto:")
                        putExtra(Intent.EXTRA_EMAIL, arrayOf(artistEmail))
                        putExtra(Intent.EXTRA_SUBJECT, "Inquiry about ${artPiece.title}")
                        putExtra(Intent.EXTRA_TEXT, "Hello,\n\nI'm interested in purchasing: ${artPiece.title}\n\nBest regards")
                    }
                    if (intent.resolveActivity(packageManager) != null) {
                        startActivity(intent)
                    } else {
                        Toast.makeText(this, "No email app found", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this, "Artist email not available", Toast.LENGTH_SHORT).show()
                }
            }
    }

    private fun startChat(artPiece: ArtPiece) {
        val intent = Intent(this, ChatActivity::class.java).apply {
            putExtra("artistId", artPiece.artistId)
            putExtra("artistName", artPiece.artistName)
        }
        startActivity(intent)
    }

    private fun showDetailDialog(artPiece: ArtPiece) {
        AlertDialog.Builder(this)
            .setTitle(artPiece.title)
            .setMessage("Artist: ${artPiece.artistName}\n\n${artPiece.description}\n\nPrice: KES ${String.format("%.2f", artPiece.price)}")
            .setPositiveButton("OK", null)
            .show()
    }

    inner class ArtPiecesAdapter(
        private val artPieces: List<ArtPiece>,
        private val onItemClick: (ArtPiece, String) -> Unit
    ) : RecyclerView.Adapter<ArtPiecesAdapter.ArtPieceViewHolder>() {

        inner class ArtPieceViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val imgArt: ImageView = itemView.findViewById(R.id.imgArt)
            val txtTitle: TextView = itemView.findViewById(R.id.txtTitle)
            val txtArtist: TextView = itemView.findViewById(R.id.txtArtist)
            val txtPrice: TextView = itemView.findViewById(R.id.txtPrice)
            val btnBuy: Button = itemView.findViewById(R.id.btnBuy)
            val btnContact: Button = itemView.findViewById(R.id.btnContact)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ArtPieceViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_art_piece, parent, false)
            return ArtPieceViewHolder(view)
        }

        override fun onBindViewHolder(holder: ArtPieceViewHolder, position: Int) {
            val artPiece = artPieces[position]
            holder.txtTitle.text = artPiece.title
            holder.txtArtist.text = "By ${artPiece.artistName}"
            holder.txtPrice.text = "KES ${String.format("%.2f", artPiece.price)}"
            
            if (artPiece.imageUrl.isNotEmpty()) {
                holder.imgArt.load(Uri.parse(artPiece.imageUrl))
            }

            holder.itemView.setOnClickListener {
                onItemClick(artPiece, "detail")
            }

            holder.btnBuy.setOnClickListener {
                onItemClick(artPiece, "buy")
            }

            holder.btnContact.setOnClickListener {
                onItemClick(artPiece, "contact")
            }
        }

        override fun getItemCount(): Int = artPieces.size
    }
}
