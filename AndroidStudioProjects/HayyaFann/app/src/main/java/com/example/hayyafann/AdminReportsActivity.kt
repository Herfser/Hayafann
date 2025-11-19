package com.example.hayyafann

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.hayyafann.utils.FirebaseManager
import com.google.firebase.firestore.FirebaseFirestore

class AdminReportsActivity : AppCompatActivity() {
    private lateinit var txtTotalUsers: TextView
    private lateinit var txtTotalArt: TextView
    private lateinit var txtTotalSales: TextView
    private lateinit var txtTotalRevenue: TextView
    private val firestore: FirebaseFirestore = FirebaseManager.firestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_home)

        txtTotalUsers = findViewById(R.id.txtTitle)
        loadReports()
    }

    private fun loadReports() {
        // Total users
        firestore.collection("users").get()
            .addOnSuccessListener { snapshot ->
                txtTotalUsers.text = "Total Users: ${snapshot.size()}"
            }

        // Total art pieces
        firestore.collection("art_pieces").get()
            .addOnSuccessListener { snapshot ->
                // Could add more stats here
            }

        // Total sales and revenue
        firestore.collection("payments")
            .whereEqualTo("status", "completed")
            .get()
            .addOnSuccessListener { snapshot ->
                var totalRevenue = 0.0
                snapshot.documents.forEach { doc ->
                    val amount = doc.getDouble("amount") ?: 0.0
                    totalRevenue += amount
                }
                // Could display this
            }
    }
}

