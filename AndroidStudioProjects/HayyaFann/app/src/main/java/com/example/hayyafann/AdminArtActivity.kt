package com.example.hayyafann

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.hayyafann.models.ArtPiece
import com.example.hayyafann.utils.FirebaseManager
import com.google.firebase.firestore.FirebaseFirestore

class AdminArtActivity : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView
    private val firestore: FirebaseFirestore = FirebaseManager.firestore
    private val artPiecesList = mutableListOf<ArtPiece>()
    private lateinit var adapter: ArtPiecesAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_buyer_gallery)

        recyclerView = findViewById(R.id.recyclerViewGallery)

        adapter = ArtPiecesAdapter(artPiecesList) { artPiece ->
            // Remove art piece
            firestore.collection("art_pieces").document(artPiece.artId)
                .update("isAvailable", false)
        }
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        loadArtPieces()
    }

    private fun loadArtPieces() {
        firestore.collection("art_pieces")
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

    inner class ArtPiecesAdapter(
        private val artPieces: List<ArtPiece>,
        private val onRemove: (ArtPiece) -> Unit
    ) : RecyclerView.Adapter<ArtPiecesAdapter.ArtPieceViewHolder>() {

        inner class ArtPieceViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val txtTitle = itemView.findViewById<android.widget.TextView>(R.id.txtTitle)
            val txtArtist = itemView.findViewById<android.widget.TextView>(R.id.txtArtist)
            val txtPrice = itemView.findViewById<android.widget.TextView>(R.id.txtPrice)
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
            holder.itemView.setOnLongClickListener {
                onRemove(artPiece)
                true
            }
        }

        override fun getItemCount(): Int = artPieces.size
    }
}

