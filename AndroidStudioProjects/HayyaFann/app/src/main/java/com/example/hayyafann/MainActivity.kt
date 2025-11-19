package com.example.hayyafann

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.hayyafann.utils.FirebaseManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : AppCompatActivity() {
    private lateinit var emailEditText: EditText
    private lateinit var passwordEditText: EditText
    private val auth: FirebaseAuth = FirebaseManager.auth
    private val firestore: FirebaseFirestore = FirebaseManager.firestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Get references to email and password fields
        emailEditText = findViewById<EditText>(R.id.username) // Layout uses username but we'll treat it as email
        passwordEditText = findViewById<EditText>(R.id.password)

        // Navigate to the Sign Up page when "Sign Up" text is clicked
        val signUpText = findViewById<TextView>(R.id.signUpText)
        signUpText.setOnClickListener {
            val intent = Intent(this, SignUpActivity::class.java)
            startActivity(intent)
        }

        // Handle login button click
        val loginButton = findViewById<Button>(R.id.loginButton)
        loginButton.setOnClickListener {
            val email = emailEditText.text.toString().trim()
            val password = passwordEditText.text.toString().trim()

            // Input validation for empty fields
            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Email validation
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                emailEditText.error = "Enter a valid email address"
                emailEditText.requestFocus()
                return@setOnClickListener
            }

            // Password length validation
            if (password.length < 8) {
                passwordEditText.error = "Password must be at least 8 characters"
                passwordEditText.requestFocus()
                return@setOnClickListener
            }

            // Show loading (you can add a progress bar later)
            loginButton.isEnabled = false

            // Firebase Auth login
            auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this) { task ->
                    loginButton.isEnabled = true
                    if (task.isSuccessful) {
                        // Get user role from Firestore and route accordingly
                        val userId = auth.currentUser?.uid
                        if (userId != null) {
                            firestore.collection("users").document(userId)
                                .get()
                                .addOnSuccessListener { document ->
                                    if (document.exists()) {
                                        val role = document.getString("role") ?: "Buyer"
                                        navigateToHome(role)
                                    } else {
                                        Toast.makeText(this, "User profile not found", Toast.LENGTH_SHORT).show()
                                    }
                                }
                                .addOnFailureListener {
                                    Toast.makeText(this, "Failed to load user profile", Toast.LENGTH_SHORT).show()
                                }
                        }
                    } else {
                        val exception = task.exception
                        val errorMessage = when {
                            exception?.message?.contains("CONFIGURATION_NOT_FOUND") == true -> {
                                "Firebase Authentication not configured. Please enable Email/Password authentication in Firebase Console."
                            }
                            exception?.message?.contains("INVALID_LOGIN_CREDENTIALS") == true -> {
                                "Invalid email or password. Please check your credentials."
                            }
                            exception?.message?.contains("USER_NOT_FOUND") == true -> {
                                "No account found with this email. Please sign up first."
                            }
                            exception?.message?.contains("WRONG_PASSWORD") == true -> {
                                "Incorrect password. Please try again."
                            }
                            else -> exception?.message ?: "Login failed. Please try again."
                        }
                        Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
                    }
                }
        }
    }

    private fun navigateToHome(role: String) {
        val intent = when (role) {
            "Artist" -> Intent(this, ArtistHomeActivity::class.java)
            "Admin" -> Intent(this, AdminHomeActivity::class.java)
            else -> Intent(this, BuyerHomeActivity::class.java)
        }
        startActivity(intent)
        finish()
    }
}
