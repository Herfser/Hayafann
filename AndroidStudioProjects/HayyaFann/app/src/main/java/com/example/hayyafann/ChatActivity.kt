package com.example.hayyafann

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.widget.Button
import com.example.hayyafann.models.Chat
import com.example.hayyafann.models.Message
import com.example.hayyafann.utils.FirebaseManager
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import java.text.SimpleDateFormat
import java.util.Locale

class ChatActivity : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var edtMessage: EditText
    private lateinit var btnSend: Button
    private val firestore: FirebaseFirestore = FirebaseManager.firestore
    private val userId = FirebaseManager.getCurrentUserId()
    private var artistId: String? = null
    private var chatId: String? = null
    private val messagesList = mutableListOf<Message>()
    private lateinit var adapter: MessagesAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat)

        artistId = intent.getStringExtra("artistId")
        val artistName = intent.getStringExtra("artistName") ?: "Artist"
        title = "Chat with $artistName"

        recyclerView = findViewById(R.id.recyclerViewMessages)
        edtMessage = findViewById(R.id.edtMessage)
        btnSend = findViewById(R.id.btnSend)

        adapter = MessagesAdapter(messagesList, userId ?: "")
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        userId?.let { uid ->
            artistId?.let { aid ->
                // Find or create chat
                findOrCreateChat(uid, aid) { chat ->
                    chatId = chat.chatId
                    loadMessages()
                }
            }
        }

        btnSend.setOnClickListener {
            sendMessage()
        }
    }

    private fun findOrCreateChat(buyerId: String, artistId: String, onComplete: (Chat) -> Unit) {
        // Try to find existing chat
        firestore.collection("chats")
            .whereEqualTo("buyerId", buyerId)
            .whereEqualTo("artistId", artistId)
            .limit(1)
            .get()
            .addOnSuccessListener { snapshot ->
                if (!snapshot.isEmpty) {
                    val chat = snapshot.documents[0].toObject(Chat::class.java)
                    chat?.let { onComplete(it.copy(chatId = snapshot.documents[0].id)) }
                } else {
                    // Create new chat
                    val chat = Chat(
                        chatId = "",
                        buyerId = buyerId,
                        artistId = artistId,
                        createdAt = System.currentTimeMillis()
                    )
                    val newChatRef = firestore.collection("chats").document()
                    newChatRef.set(chat)
                    onComplete(chat.copy(chatId = newChatRef.id))
                }
            }
    }

    private fun loadMessages() {
        chatId?.let { cid ->
            firestore.collection("chats").document(cid)
                .collection("messages")
                .orderBy("timestamp", Query.Direction.ASCENDING)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) return@addSnapshotListener

                    messagesList.clear()
                    snapshot?.documents?.forEach { doc ->
                        val message = doc.toObject(Message::class.java)
                        message?.let { messagesList.add(it.copy(messageId = doc.id)) }
                    }
                    adapter.notifyDataSetChanged()
                    recyclerView.scrollToPosition(messagesList.size - 1)
                }
        }
    }

    private fun sendMessage() {
        val text = edtMessage.text.toString().trim()
        if (text.isEmpty() || chatId == null || userId == null) return

        val message = Message(
            messageId = "",
            senderId = userId,
            text = text,
            timestamp = System.currentTimeMillis()
        )

        chatId?.let { cid ->
            firestore.collection("chats").document(cid)
                .collection("messages")
                .add(message)
                .addOnSuccessListener {
                    // Update last message
                    firestore.collection("chats").document(cid)
                        .update("lastMessage", text, "lastMessageTime", System.currentTimeMillis())
                    edtMessage.setText("")
                }
        }
    }

    inner class MessagesAdapter(
        private val messages: List<Message>,
        private val currentUserId: String
    ) : RecyclerView.Adapter<MessagesAdapter.MessageViewHolder>() {

        inner class MessageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val txtMessage: TextView = itemView.findViewById(R.id.txtMessage)
            val txtTime: TextView = itemView.findViewById(R.id.txtTime)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MessageViewHolder {
            val layout = if (viewType == 0) {
                R.layout.item_message_sent
            } else {
                R.layout.item_message_received
            }
            val view = LayoutInflater.from(parent.context).inflate(layout, parent, false)
            return MessageViewHolder(view)
        }

        override fun onBindViewHolder(holder: MessageViewHolder, position: Int) {
            val message = messages[position]
            holder.txtMessage.text = message.text
            
            val dateFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
            holder.txtTime.text = dateFormat.format(message.timestamp)
        }

        override fun getItemViewType(position: Int): Int {
            return if (messages[position].senderId == currentUserId) 0 else 1
        }

        override fun getItemCount(): Int = messages.size
    }
}

