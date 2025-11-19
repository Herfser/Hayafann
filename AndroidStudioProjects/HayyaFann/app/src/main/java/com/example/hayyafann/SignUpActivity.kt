package com.example.hayyafann

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.hayyafann.models.User
import com.example.hayyafann.utils.FirebaseManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class SignUpActivity : AppCompatActivity() {
    private lateinit var emailEditText: EditText
    private lateinit var usernameEditText: EditText
    private lateinit var passwordEditText: EditText
    private lateinit var roleSpinner: Spinner
    private val auth: FirebaseAuth = FirebaseManager.auth
    private val firestore: FirebaseFirestore = FirebaseManager.firestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sign_up)

        // Setup the spinner that holds role options
        roleSpinner = findViewById<Spinner>(R.id.roleSpinner)
        val roleAdapter = ArrayAdapter.createFromResource(
            this,
            R.array.role_options,
            android.R.layout.simple_spinner_item
        )
        roleAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        roleSpinner.adapter = roleAdapter

        // Setup "Login" text to navigate back to MainActivity
        val loginText = findViewById<TextView>(R.id.loginText)
        loginText.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }

        // Setup form field references
        val signUpButton = findViewById<Button>(R.id.signUpButton)
        emailEditText = findViewById<EditText>(R.id.Email)
        usernameEditText = findViewById<EditText>(R.id.username)
        passwordEditText = findViewById<EditText>(R.id.password)

        // Set up click listener for Sign Up button
        signUpButton.setOnClickListener {
            val email = emailEditText.text.toString().trim()
            val username = usernameEditText.text.toString().trim()
            val password = passwordEditText.text.toString().trim()
            val selectedRole = roleSpinner.selectedItem.toString()

            // Input validation for empty fields
            if (email.isEmpty() || username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Email validation
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                emailEditText.error = "Enter a valid email (e.g., name@domain.com)"
                emailEditText.requestFocus()
                return@setOnClickListener
            }

            // Name validation (relaxed: allow more characters)
            if (username.length < 3) {
                usernameEditText.error = "Name must be at least 3 characters"
                usernameEditText.requestFocus()
                return@setOnClickListener
            }

            // Password length validation
            if (password.length < 8) {
                passwordEditText.error = "Password must be at least 8 characters"
                passwordEditText.requestFocus()
                return@setOnClickListener
            }

            // Password complexity validation
            if (!password.matches(Regex("^(?=.*[A-Za-z])(?=.*\\d)(?=.*[^A-Za-z0-9]).+$"))) {
                passwordEditText.error = "Include letters, numbers, and a symbol"
                passwordEditText.requestFocus()
                return@setOnClickListener
            }

            // Role selection validation
            if (selectedRole == "Select Role" || selectedRole.isEmpty()) {
                Toast.makeText(this, "Please select a valid role", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Disable button during signup
            signUpButton.isEnabled = false

            // Create Firebase Auth user
            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this) { task ->
                    if (task.isSuccessful) {
                        val userId = auth.currentUser?.uid
                        if (userId != null) {
                            // Create user profile in Firestore
                            val user = User(
                                userId = userId,
                                email = email,
                                name = username,
                                role = selectedRole,
                                createdAt = System.currentTimeMillis()
                            )

                            firestore.collection("users").document(userId)
                                .set(user)
                                .addOnSuccessListener {
                                    // Navigate to appropriate home based on role
                                    val intent = when (selectedRole) {
                                        "Artist" -> Intent(this, ArtistHomeActivity::class.java)
                                        "Admin" -> Intent(this, AdminHomeActivity::class.java)
                                        else -> Intent(this, BuyerHomeActivity::class.java)
                                    }
                                    startActivity(intent)
                                    finish()
                                }
                                .addOnFailureListener { e ->
                                    Toast.makeText(this, "Failed to create profile: ${e.message}", Toast.LENGTH_SHORT).show()
                                    signUpButton.isEnabled = true
                                }
                        }
                    } else {
                        val exception = task.exception
                        val errorMessage = when {
                            exception?.message?.contains("CONFIGURATION_NOT_FOUND") == true -> {
                                "Firebase Authentication not configured. Please enable Email/Password authentication in Firebase Console."
                            }
                            exception?.message?.contains("EMAIL_EXISTS") == true -> {
                                "This email is already registered. Please use a different email or log in."
                            }
                            exception?.message?.contains("WEAK_PASSWORD") == true -> {
                                "Password is too weak. Please use a stronger password."
                            }
                            exception?.message?.contains("INVALID_EMAIL") == true -> {
                                "Invalid email address. Please enter a valid email."
                            }
                            else -> exception?.message ?: "Sign up failed. Please try again."
                        }
                        Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
                        signUpButton.isEnabled = true
                    }
                }
        }
    }
}