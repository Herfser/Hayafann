package com.example.hayyafann

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.hayyafann.models.Order
import com.example.hayyafann.utils.FirebaseManager
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import java.text.SimpleDateFormat
import java.util.Locale

class BuyerOrdersActivity : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var txtEmpty: TextView
    private val firestore: FirebaseFirestore = FirebaseManager.firestore
    private val ordersList = mutableListOf<Order>()
    private lateinit var adapter: OrdersAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_buyer_orders)

        recyclerView = findViewById(R.id.recyclerViewOrders)
        txtEmpty = findViewById(R.id.txtEmpty)

        adapter = OrdersAdapter(ordersList)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        loadOrders()
    }

    private fun loadOrders() {
        val userId = FirebaseManager.getCurrentUserId() ?: return

        firestore.collection("orders")
            .whereEqualTo("buyerId", userId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    return@addSnapshotListener
                }

                ordersList.clear()
                snapshot?.documents?.forEach { doc ->
                    val order = doc.toObject(Order::class.java)
                    order?.let { ordersList.add(it.copy(orderId = doc.id)) }
                }

                adapter.notifyDataSetChanged()
                txtEmpty.visibility = if (ordersList.isEmpty()) View.VISIBLE else View.GONE
            }
    }

    inner class OrdersAdapter(private val orders: List<Order>) :
        RecyclerView.Adapter<OrdersAdapter.OrderViewHolder>() {

        inner class OrderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val txtArtTitle: TextView = itemView.findViewById(R.id.txtArtTitle)
            val txtArtist: TextView = itemView.findViewById(R.id.txtArtist)
            val txtAmount: TextView = itemView.findViewById(R.id.txtAmount)
            val txtStatus: TextView = itemView.findViewById(R.id.txtStatus)
            val txtDate: TextView = itemView.findViewById(R.id.txtDate)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_order, parent, false)
            return OrderViewHolder(view)
        }

        override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
            val order = orders[position]
            holder.txtArtTitle.text = order.artTitle
            holder.txtAmount.text = "KES ${String.format("%.2f", order.amount)}"
            holder.txtStatus.text = order.status.capitalize()
            
            // Set status color
            val statusColor = when (order.status.lowercase()) {
                "paid" -> 0xFF4CAF50.toInt()
                "pending" -> 0xFFFF9800.toInt()
                "cancelled" -> 0xFFF44336.toInt()
                else -> 0xFF999999.toInt()
            }
            holder.txtStatus.setTextColor(statusColor)

            // Format date
            val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
            holder.txtDate.text = dateFormat.format(order.createdAt)

            // Load artist name
            firestore.collection("users").document(order.artistId)
                .get()
                .addOnSuccessListener { doc ->
                    val artistName = doc.getString("name") ?: "Unknown Artist"
                    holder.txtArtist.text = "By $artistName"
                }
        }

        override fun getItemCount(): Int = orders.size
    }
}
