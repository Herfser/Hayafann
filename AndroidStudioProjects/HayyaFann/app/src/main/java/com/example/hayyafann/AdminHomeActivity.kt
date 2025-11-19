package com.example.hayyafann

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.hayyafann.utils.FirebaseManager
import com.google.firebase.firestore.FirebaseFirestore

class AdminHomeActivity : AppCompatActivity() {
    private lateinit var btnUsers: Button
    private lateinit var btnArt: Button
    private lateinit var btnReports: Button
    private val firestore: FirebaseFirestore = FirebaseManager.firestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_home)

        btnUsers = findViewById(R.id.btnUsers)
        btnArt = findViewById(R.id.btnArt)
        btnReports = findViewById(R.id.btnReports)

        btnUsers.setOnClickListener {
            startActivity(Intent(this, AdminUsersActivity::class.java))
        }

        btnArt.setOnClickListener {
            startActivity(Intent(this, AdminArtActivity::class.java))
        }

        btnReports.setOnClickListener {
            startActivity(Intent(this, AdminReportsActivity::class.java))
        }
    }
}

