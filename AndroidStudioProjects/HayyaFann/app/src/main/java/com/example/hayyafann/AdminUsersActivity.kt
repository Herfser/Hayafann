package com.example.hayyafann

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.hayyafann.models.User
import com.example.hayyafann.utils.FirebaseManager
import com.google.firebase.firestore.FirebaseFirestore

class AdminUsersActivity : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView
    private val firestore: FirebaseFirestore = FirebaseManager.firestore
    private val usersList = mutableListOf<User>()
    private lateinit var adapter: UsersAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_buyer_orders)

        recyclerView = findViewById(R.id.recyclerViewOrders)

        adapter = UsersAdapter(usersList) { user ->
            // Toggle active status
            firestore.collection("users").document(user.userId)
                .update("isActive", !user.isActive)
        }
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        loadUsers()
    }

    private fun loadUsers() {
        firestore.collection("users")
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener

                usersList.clear()
                snapshot?.documents?.forEach { doc ->
                    val user = doc.toObject(User::class.java)
                    user?.let { usersList.add(it.copy(userId = doc.id)) }
                }
                adapter.notifyDataSetChanged()
            }
    }

    inner class UsersAdapter(
        private val users: List<User>,
        private val onToggleActive: (User) -> Unit
    ) : RecyclerView.Adapter<UsersAdapter.UserViewHolder>() {

        inner class UserViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val txtName: TextView = itemView.findViewById(R.id.txtArtTitle)
            val txtEmail: TextView = itemView.findViewById(R.id.txtArtist)
            val txtRole: TextView = itemView.findViewById(R.id.txtAmount)
            val txtStatus: TextView = itemView.findViewById(R.id.txtStatus)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_order, parent, false)
            return UserViewHolder(view)
        }

        override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
            val user = users[position]
            holder.txtName.text = user.name
            holder.txtEmail.text = user.email
            holder.txtRole.text = user.role
            holder.txtStatus.text = if (user.isActive) "Active" else "Inactive"
            holder.itemView.setOnClickListener {
                onToggleActive(user)
            }
        }

        override fun getItemCount(): Int = users.size
    }
}

