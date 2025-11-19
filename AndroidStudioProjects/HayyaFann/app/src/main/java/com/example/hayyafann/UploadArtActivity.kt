package com.example.hayyafann

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import coil.load
import com.example.hayyafann.models.ArtPiece
import com.example.hayyafann.utils.FirebaseManager
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import java.util.UUID

class UploadArtActivity : AppCompatActivity() {
    private lateinit var imgArt: ImageView
    private lateinit var btnPickImage: Button
    private lateinit var edtTitle: EditText
    private lateinit var edtDescription: EditText
    private lateinit var edtPrice: EditText
    private lateinit var btnUpload: Button
    
    private val firestore: FirebaseFirestore = FirebaseManager.firestore
    private val storage: FirebaseStorage = FirebaseStorage.getInstance()
    private val userId = FirebaseManager.getCurrentUserId()
    private var selectedImageUri: Uri? = null
    private var isEditMode = false
    private var artId: String? = null

    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                selectedImageUri = uri
                imgArt.load(uri)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_upload_art)

        imgArt = findViewById(R.id.imgArt)
        btnPickImage = findViewById(R.id.btnPickImage)
        edtTitle = findViewById(R.id.edtTitle)
        edtDescription = findViewById(R.id.edtDescription)
        edtPrice = findViewById(R.id.edtPrice)
        btnUpload = findViewById(R.id.btnUpload)

        // Check if editing
        artId = intent.getStringExtra("artId")
        if (artId != null) {
            isEditMode = true
            btnUpload.text = "Update Art"
            loadArtData()
        }

        btnPickImage.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            imagePickerLauncher.launch(intent)
        }

        btnUpload.setOnClickListener {
            if (isEditMode) {
                updateArt()
            } else {
                uploadArt()
            }
        }
    }

    private fun loadArtData() {
        artId?.let { id ->
            firestore.collection("art_pieces").document(id)
                .get()
                .addOnSuccessListener { doc ->
                    if (doc.exists()) {
                        val artPiece = doc.toObject(ArtPiece::class.java)
                        artPiece?.let {
                            edtTitle.setText(it.title)
                            edtDescription.setText(it.description)
                            edtPrice.setText(it.price.toString())
                            if (it.imageUrl.isNotEmpty()) {
                                imgArt.load(Uri.parse(it.imageUrl))
                            }
                        }
                    }
                }
        }
    }

    private fun uploadArt() {
        val title = edtTitle.text.toString().trim()
        val description = edtDescription.text.toString().trim()
        val priceText = edtPrice.text.toString().trim()

        if (title.isEmpty() || description.isEmpty() || priceText.isEmpty() || selectedImageUri == null) {
            Toast.makeText(this, "Please fill all fields and select an image", Toast.LENGTH_SHORT).show()
            return
        }

        val price = priceText.toDoubleOrNull() ?: 0.0
        if (price <= 0) {
            Toast.makeText(this, "Please enter a valid price", Toast.LENGTH_SHORT).show()
            return
        }

        btnUpload.isEnabled = false

        // Get artist name
        userId?.let { uid ->
            firestore.collection("users").document(uid)
                .get()
                .addOnSuccessListener { userDoc ->
                    val artistName = userDoc.getString("name") ?: "Unknown"
                    
                    // Upload image
                    val imageRef = storage.reference.child("art_pieces/${UUID.randomUUID()}.jpg")
                    selectedImageUri?.let { uri ->
                        imageRef.putFile(uri)
                            .addOnSuccessListener {
                                imageRef.downloadUrl.addOnSuccessListener { downloadUrl ->
                                    // Save art piece
                                    val artPiece = ArtPiece(
                                        artId = UUID.randomUUID().toString(),
                                        artistId = uid,
                                        artistName = artistName,
                                        title = title,
                                        description = description,
                                        price = price,
                                        imageUrl = downloadUrl.toString(),
                                        isAvailable = true,
                                        createdAt = System.currentTimeMillis()
                                    )

                                    firestore.collection("art_pieces").document(artPiece.artId)
                                        .set(artPiece)
                                        .addOnSuccessListener {
                                            Toast.makeText(this, "Art uploaded successfully", Toast.LENGTH_SHORT).show()
                                            finish()
                                        }
                                        .addOnFailureListener {
                                            Toast.makeText(this, "Failed to upload art", Toast.LENGTH_SHORT).show()
                                            btnUpload.isEnabled = true
                                        }
                                }
                            }
                            .addOnFailureListener {
                                Toast.makeText(this, "Failed to upload image", Toast.LENGTH_SHORT).show()
                                btnUpload.isEnabled = true
                            }
                    }
                }
        }
    }

    private fun updateArt() {
        val title = edtTitle.text.toString().trim()
        val description = edtDescription.text.toString().trim()
        val priceText = edtPrice.text.toString().trim()

        if (title.isEmpty() || description.isEmpty() || priceText.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        val price = priceText.toDoubleOrNull() ?: 0.0
        if (price <= 0) {
            Toast.makeText(this, "Please enter a valid price", Toast.LENGTH_SHORT).show()
            return
        }

        btnUpload.isEnabled = false
        artId?.let { id ->
            val updates = hashMapOf<String, Any>(
                "title" to title,
                "description" to description,
                "price" to price
            )

            // If new image selected, upload it
            if (selectedImageUri != null) {
                val imageRef = storage.reference.child("art_pieces/${UUID.randomUUID()}.jpg")
                imageRef.putFile(selectedImageUri!!)
                    .addOnSuccessListener {
                        imageRef.downloadUrl.addOnSuccessListener { downloadUrl ->
                            updates["imageUrl"] = downloadUrl.toString()
                            updateArtPiece(id, updates)
                        }
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "Failed to upload image", Toast.LENGTH_SHORT).show()
                        btnUpload.isEnabled = true
                    }
            } else {
                updateArtPiece(id, updates)
            }
        }
    }

    private fun updateArtPiece(artId: String, updates: HashMap<String, Any>) {
        firestore.collection("art_pieces").document(artId)
            .update(updates)
            .addOnSuccessListener {
                Toast.makeText(this, "Art updated successfully", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to update art", Toast.LENGTH_SHORT).show()
                btnUpload.isEnabled = true
            }
    }
}

