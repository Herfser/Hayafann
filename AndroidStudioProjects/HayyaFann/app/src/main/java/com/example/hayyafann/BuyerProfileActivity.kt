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
import com.example.hayyafann.models.User
import com.example.hayyafann.utils.FirebaseManager
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import java.util.UUID

class BuyerProfileActivity : AppCompatActivity() {
    private lateinit var imgAvatar: ImageView
    private lateinit var btnPickPhoto: ImageView
    private lateinit var edtUsername: EditText
    private lateinit var edtEmail: EditText
    private lateinit var edtPassword: EditText
    private lateinit var edtConfirm: EditText
    private lateinit var btnSave: Button
    
    private val firestore: FirebaseFirestore = FirebaseManager.firestore
    private val storage: FirebaseStorage = FirebaseStorage.getInstance()
    private var selectedImageUri: Uri? = null
    private var currentUser: User? = null

    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                selectedImageUri = uri
                imgAvatar.load(uri)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_buyer_profile)

        imgAvatar = findViewById(R.id.imgAvatar)
        btnPickPhoto = findViewById(R.id.btnPickPhoto)
        edtUsername = findViewById(R.id.edtUsername)
        edtEmail = findViewById(R.id.edtEmail)
        edtPassword = findViewById(R.id.edtPassword)
        edtConfirm = findViewById(R.id.edtConfirm)
        btnSave = findViewById(R.id.btnSave)

        loadUserData()

        btnPickPhoto.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            imagePickerLauncher.launch(intent)
        }

        btnSave.setOnClickListener {
            saveProfile()
        }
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
                            edtUsername.setText(user.name)
                            edtEmail.setText(user.email)
                            if (user.avatarUrl.isNotEmpty()) {
                                imgAvatar.load(Uri.parse(user.avatarUrl))
                            }
                        }
                    }
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Failed to load profile", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun saveProfile() {
        val userId = FirebaseManager.getCurrentUserId() ?: return
        val name = edtUsername.text.toString().trim()
        val email = edtEmail.text.toString().trim()
        val password = edtPassword.text.toString().trim()
        val confirmPassword = edtConfirm.text.toString().trim()

        if (name.isEmpty() || email.isEmpty()) {
            Toast.makeText(this, "Name and email are required", Toast.LENGTH_SHORT).show()
            return
        }

        if (password.isNotEmpty() && password != confirmPassword) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
            return
        }

        btnSave.isEnabled = false

        // If image is selected, upload it first
        if (selectedImageUri != null) {
            uploadAvatar(userId) { avatarUrl ->
                updateProfile(userId, name, email, password, avatarUrl)
            }
        } else {
            // Use existing avatar URL or empty
            val avatarUrl = currentUser?.avatarUrl ?: ""
            updateProfile(userId, name, email, password, avatarUrl)
        }
    }

    private fun uploadAvatar(userId: String, onComplete: (String) -> Unit) {
        val imageRef = storage.reference.child("avatars/${userId}/${UUID.randomUUID()}.jpg")
        selectedImageUri?.let { uri ->
            imageRef.putFile(uri)
                .addOnSuccessListener {
                    imageRef.downloadUrl.addOnSuccessListener { downloadUrl ->
                        onComplete(downloadUrl.toString())
                    }
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Failed to upload image", Toast.LENGTH_SHORT).show()
                    btnSave.isEnabled = true
                }
        } ?: onComplete("")
    }

    private fun updateProfile(userId: String, name: String, email: String, password: String, avatarUrl: String) {
        val updates = hashMapOf<String, Any>(
            "name" to name,
            "email" to email,
            "avatarUrl" to avatarUrl
        )

        firestore.collection("users").document(userId)
            .update(updates)
            .addOnSuccessListener {
                // Update password if provided
                if (password.isNotEmpty()) {
                    FirebaseManager.auth.currentUser?.updatePassword(password)
                        ?.addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                Toast.makeText(this, "Profile updated successfully", Toast.LENGTH_SHORT).show()
                                setResult(Activity.RESULT_OK)
                                finish()
                            } else {
                                Toast.makeText(this, "Profile updated but password update failed", Toast.LENGTH_SHORT).show()
                                setResult(Activity.RESULT_OK)
                                finish()
                            }
                        }
                } else {
                    Toast.makeText(this, "Profile updated successfully", Toast.LENGTH_SHORT).show()
                    setResult(Activity.RESULT_OK)
                    finish()
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to update profile", Toast.LENGTH_SHORT).show()
                btnSave.isEnabled = true
            }
    }
}