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

class ArtistSalesActivity : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView
    private val firestore: FirebaseFirestore = FirebaseManager.firestore
    private val userId = FirebaseManager.getCurrentUserId()
    private val salesList = mutableListOf<Order>()
    private lateinit var adapter: SalesAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_artist_sales)

        recyclerView = findViewById(R.id.recyclerViewSales)

        adapter = SalesAdapter(salesList)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        loadSales()
    }

    private fun loadSales() {
        userId?.let { uid ->
            firestore.collection("orders")
                .whereEqualTo("artistId", uid)
                .whereEqualTo("status", "paid")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) return@addSnapshotListener

                    salesList.clear()
                    snapshot?.documents?.forEach { doc ->
                        val order = doc.toObject(Order::class.java)
                        order?.let { salesList.add(it.copy(orderId = doc.id)) }
                    }
                    adapter.notifyDataSetChanged()
                }
        }
    }

    inner class SalesAdapter(private val sales: List<Order>) :
        RecyclerView.Adapter<SalesAdapter.SaleViewHolder>() {

        inner class SaleViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val txtArtTitle: TextView = itemView.findViewById(R.id.txtArtTitle)
            val txtArtist: TextView = itemView.findViewById(R.id.txtArtist)
            val txtAmount: TextView = itemView.findViewById(R.id.txtAmount)
            val txtDate: TextView = itemView.findViewById(R.id.txtDate)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SaleViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_order, parent, false)
            return SaleViewHolder(view)
        }

        override fun onBindViewHolder(holder: SaleViewHolder, position: Int) {
            val order = sales[position]
            holder.txtArtTitle.text = order.artTitle
            holder.txtAmount.text = "KES ${String.format("%.2f", order.amount)}"
            
            val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
            holder.txtDate.text = dateFormat.format(order.createdAt)

            // Load buyer name
            firestore.collection("users").document(order.buyerId)
                .get()
                .addOnSuccessListener { doc ->
                    val buyerName = doc.getString("name") ?: "Unknown Buyer"
                    holder.txtArtist.text = "Sold to $buyerName"
                }
        }

        override fun getItemCount(): Int = sales.size
    }
}

