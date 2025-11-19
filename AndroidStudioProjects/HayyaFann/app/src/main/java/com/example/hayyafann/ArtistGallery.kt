package com.example.hayyafann

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.hayyafann.models.ArtPiece
import com.example.hayyafann.utils.FirebaseManager
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.firestore.FirebaseFirestore

class ArtistGallery : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var fabUpload: FloatingActionButton
    private val firestore: FirebaseFirestore = FirebaseManager.firestore
    private val userId = FirebaseManager.getCurrentUserId()
    private val artPiecesList = mutableListOf<ArtPiece>()
    private lateinit var adapter: ArtPiecesAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_artist_gallery)

        recyclerView = findViewById(R.id.recyclerViewGallery)
        fabUpload = findViewById(R.id.fabUpload)

        adapter = ArtPiecesAdapter(artPiecesList) { artPiece ->
            // Edit art piece
            val intent = Intent(this, UploadArtActivity::class.java).apply {
                putExtra("artId", artPiece.artId)
                putExtra("title", artPiece.title)
                putExtra("description", artPiece.description)
                putExtra("price", artPiece.price)
                putExtra("imageUrl", artPiece.imageUrl)
            }
            startActivity(intent)
        }
        recyclerView.layoutManager = GridLayoutManager(this, 2)
        recyclerView.adapter = adapter

        fabUpload.setOnClickListener {
            startActivity(Intent(this, UploadArtActivity::class.java))
        }

        loadArtPieces()
    }

    override fun onResume() {
        super.onResume()
        loadArtPieces()
    }

    private fun loadArtPieces() {
        userId?.let { uid ->
            firestore.collection("art_pieces")
                .whereEqualTo("artistId", uid)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) return@addSnapshotListener

                    artPiecesList.clear()
                    snapshot?.documents?.forEach { doc ->
                        val artPiece = doc.toObject(ArtPiece::class.java)
                        artPiece?.let { artPiecesList.add(it.copy(artId = doc.id)) }
                    }
                    adapter.notifyDataSetChanged()
                }
        }
    }

    inner class ArtPiecesAdapter(
        private val artPieces: List<ArtPiece>,
        private val onItemClick: (ArtPiece) -> Unit
    ) : RecyclerView.Adapter<ArtPiecesAdapter.ArtPieceViewHolder>() {

        inner class ArtPieceViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val imgArt: ImageView = itemView.findViewById(R.id.imgArt)
            val txtTitle: TextView = itemView.findViewById(R.id.txtTitle)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ArtPieceViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_art_piece_small, parent, false)
            return ArtPieceViewHolder(view)
        }

        override fun onBindViewHolder(holder: ArtPieceViewHolder, position: Int) {
            val artPiece = artPieces[position]
            holder.txtTitle.text = artPiece.title
            if (artPiece.imageUrl.isNotEmpty()) {
                holder.imgArt.load(Uri.parse(artPiece.imageUrl))
            }
            holder.itemView.setOnClickListener {
                onItemClick(artPiece)
            }
        }

        override fun getItemCount(): Int = artPieces.size
    }
}
