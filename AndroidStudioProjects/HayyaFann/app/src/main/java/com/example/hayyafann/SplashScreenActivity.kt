package com.example.hayyafann

import androidx.appcompat.app.AppCompatActivity
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import com.example.hayyafann.utils.FirebaseManager
import com.google.firebase.firestore.FirebaseFirestore

class SplashScreenActivity: AppCompatActivity() {
    private val auth = FirebaseManager.auth
    private val firestore: FirebaseFirestore = FirebaseManager.firestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash_screen)

        // Check if user is already logged in
        Handler(Looper.getMainLooper()).postDelayed({
            val currentUser = auth.currentUser
            if (currentUser != null) {
                // User is logged in, fetch role and navigate to appropriate home
                firestore.collection("users").document(currentUser.uid)
                    .get()
                    .addOnSuccessListener { document ->
                        if (document.exists()) {
                            val role = document.getString("role") ?: "Buyer"
                            val intent = when (role) {
                                "Artist" -> Intent(this, ArtistHomeActivity::class.java)
                                "Admin" -> Intent(this, AdminHomeActivity::class.java)
                                else -> Intent(this, BuyerHomeActivity::class.java)
                            }
                            startActivity(intent)
                            finish()
                        } else {
                            // Profile not found, go to login
                            startActivity(Intent(this, MainActivity::class.java))
                            finish()
                        }
                    }
                    .addOnFailureListener {
                        // Error fetching profile, go to login
                        startActivity(Intent(this, MainActivity::class.java))
                        finish()
                    }
            } else {
                // User not logged in, go to login
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            }
        }, 2000)
    }
}