package com.example.hayyafann

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import coil.load
import com.example.hayyafann.models.ArtPiece
import com.example.hayyafann.models.User
import com.example.hayyafann.unity.UnityLauncher
import com.example.hayyafann.utils.FirebaseManager
import com.google.firebase.firestore.FirebaseFirestore

class ArtistHomeActivity : AppCompatActivity() {
    private lateinit var imgAvatar: ImageView
    private lateinit var txtHello: TextView
    private lateinit var txtRole: TextView
    private lateinit var txtArtCount: TextView
    private lateinit var txtSalesCount: TextView
    private lateinit var txtRevenue: TextView
    private lateinit var btnEdit: Button
    private lateinit var btnSales: Button
    private lateinit var btnGallery: Button
    private lateinit var btnUpload: Button
    private lateinit var btnEnter3D: Button
    
    private val firestore: FirebaseFirestore = FirebaseManager.firestore
    private val userId = FirebaseManager.getCurrentUserId()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_artist_home)

        imgAvatar = findViewById(R.id.imgAvatar)
        txtHello = findViewById(R.id.txtHello)
        txtRole = findViewById(R.id.txtRole)
        txtArtCount = findViewById(R.id.txtArtCount)
        txtSalesCount = findViewById(R.id.txtSalesCount)
        txtRevenue = findViewById(R.id.txtRevenue)
        btnEdit = findViewById(R.id.btnEdit)
        btnSales = findViewById(R.id.btnSales)
        btnGallery = findViewById(R.id.btnGallery)
        btnUpload = findViewById(R.id.btnUploadArt)
        btnEnter3D = findViewById(R.id.btnEnter3D)

        loadUserData()
        loadStats()

        btnEdit.setOnClickListener {
            startActivity(Intent(this, ArtistProfileActivity::class.java))
        }

        btnSales.setOnClickListener {
            startActivity(Intent(this, ArtistSalesActivity::class.java))
        }

        btnGallery.setOnClickListener {
            startActivity(Intent(this, ArtistGallery::class.java))
        }

        btnUpload.setOnClickListener {
            startActivity(Intent(this, UploadArtActivity::class.java))
        }

        btnEnter3D.setOnClickListener { openUnityGallery() }
    }

    private fun loadUserData() {
        userId?.let { uid ->
            firestore.collection("users").document(uid)
                .get()
                .addOnSuccessListener { document ->
                    if (document.exists()) {
                        val user = document.toObject(User::class.java)
                        user?.let {
                            txtHello.text = "Hello, ${it.name}!"
                            txtRole.text = it.role
                            if (it.avatarUrl.isNotEmpty()) {
                                imgAvatar.load(Uri.parse(it.avatarUrl))
                            }
                        }
                    }
                }
        }
    }

    private fun loadStats() {
        userId?.let { uid ->
            // Count art pieces
            firestore.collection("art_pieces")
                .whereEqualTo("artistId", uid)
                .get()
                .addOnSuccessListener { snapshot ->
                    txtArtCount.text = snapshot.size().toString()
                }

            // Count sales and calculate revenue
            firestore.collection("payments")
                .whereEqualTo("artistId", uid)
                .whereEqualTo("status", "completed")
                .get()
                .addOnSuccessListener { snapshot ->
                    txtSalesCount.text = snapshot.size().toString()
                    var totalRevenue = 0.0
                    snapshot.documents.forEach { doc ->
                        val amount = doc.getDouble("amount") ?: 0.0
                        totalRevenue += amount
                    }
                    txtRevenue.text = "KES ${String.format("%.0f", totalRevenue)}"
                }
        }
    }

    private fun openUnityGallery() {
        val uid = userId
        if (uid == null) {
            Toast.makeText(this, "You need to be logged in to view the gallery.", Toast.LENGTH_SHORT).show()
            return
        }

        val originalText = btnEnter3D.text
        btnEnter3D.isEnabled = false
        btnEnter3D.text = "Loading..."

        firestore.collection("art_pieces")
            .whereEqualTo("artistId", uid)
            .get()
            .addOnSuccessListener { snapshot ->
                val artPieces = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(ArtPiece::class.java)?.copy(artId = doc.id)
                }
                UnityLauncher.launchGallery(this, "Artist", artPieces)
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to load your art. Opening list view.", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, ArtistGallery::class.java))
            }
            .addOnCompleteListener {
                btnEnter3D.isEnabled = true
                btnEnter3D.text = originalText
            }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.buyer_home_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_logout -> {
                logout()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun logout() {
        FirebaseManager.auth.signOut()
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
