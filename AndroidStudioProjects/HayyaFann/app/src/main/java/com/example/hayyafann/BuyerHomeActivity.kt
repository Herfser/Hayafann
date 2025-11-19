package com.example.hayyafann

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import coil.load
import com.example.hayyafann.models.ArtPiece
import com.example.hayyafann.models.User
import com.example.hayyafann.unity.UnityLauncher
import com.example.hayyafann.utils.FirebaseManager
import com.google.android.material.button.MaterialButton
import com.google.firebase.firestore.FirebaseFirestore

class BuyerHomeActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_NAME = "name"
        const val EXTRA_ROLE = "role"
        const val EXTRA_AVATAR_URI = "avatar_uri"
    }

    private lateinit var imgAvatar: ImageView
    private lateinit var txtHello: TextView
    private lateinit var txtRole: TextView
    private lateinit var btnEdit: MaterialButton
    private lateinit var btnOrders: MaterialButton
    private lateinit var btnEnter3D: android.widget.Button
    private val firestore: FirebaseFirestore = FirebaseManager.firestore
    private var currentUser: User? = null

    private val editProfile =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
            if (res.resultCode == Activity.RESULT_OK) {
                // Reload user data after profile edit
                loadUserData()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_buyer_home)

        imgAvatar   = findViewById(R.id.imgAvatar)
        txtHello    = findViewById(R.id.txtHello)
        txtRole     = findViewById(R.id.txtRole)
        btnEdit     = findViewById(R.id.btnEdit)
        btnOrders   = findViewById(R.id.btnOrders)
        btnEnter3D = findViewById(R.id.btnEnter3D)

        // Load user data from Firestore
        loadUserData()

        // Edit -> open Profile screen
        btnEdit.setOnClickListener {
            val intent = Intent(this, BuyerProfileActivity::class.java)
            editProfile.launch(intent)
        }

        // Orders
        btnOrders.setOnClickListener {
            startActivity(Intent(this, BuyerOrdersActivity::class.java))
        }

        btnEnter3D.setOnClickListener { openUnityGallery() }
    }

    private fun loadUserData() {
        val userId = FirebaseManager.getCurrentUserId()
        if (userId != null) {
            firestore.collection("users").document(userId)
                .get()
                .addOnSuccessListener { document ->
                    if (document.exists()) {
                        currentUser = document.toObject(User::class.java)
                        currentUser?.let { user ->
                            txtHello.text = "Hello, ${user.name}!"
                            txtRole.text = user.role
                            if (user.avatarUrl.isNotEmpty()) {
                                imgAvatar.load(Uri.parse(user.avatarUrl))
                            }
                        }
                    }
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Failed to load user data", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun openUnityGallery() {
        val originalText = btnEnter3D.text
        btnEnter3D.isEnabled = false
        btnEnter3D.text = "Loading..."

        firestore.collection("art_pieces")
            .whereEqualTo("isAvailable", true)
            .get()
            .addOnSuccessListener { snapshot ->
                val artPieces = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(ArtPiece::class.java)?.copy(artId = doc.id)
                }
                UnityLauncher.launchGallery(this, "Buyer", artPieces)
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to load gallery data. Opening list view instead.", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, BuyerGalleryActivity::class.java))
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
