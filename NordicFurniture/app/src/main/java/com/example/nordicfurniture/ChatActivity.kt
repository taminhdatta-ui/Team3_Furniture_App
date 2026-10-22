package com.example.nordicfurniture

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.nordicfurniture.adapter.ChatAdapter
import com.example.nordicfurniture.adapter.ChatMessage
import com.example.nordicfurniture.adapter.ChatType
import com.example.nordicfurniture.util.UiUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ChatActivity : AppCompatActivity() {

    private val messages = mutableListOf<ChatMessage>()
    private lateinit var adapter: ChatAdapter
    private lateinit var rvMessages: RecyclerView
    private lateinit var etMessage: EditText
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat)
        UiUtils.setupEdgeToEdge(this, findViewById<View>(R.id.main))

        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<View>(R.id.btnCall).setOnClickListener {
            startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:0123456789")))
        }

        // Hội thoại ban đầu giống ảnh
        messages.addAll(
            listOf(
                ChatMessage(type = ChatType.DATE, text = "Today, 10:30 AM"),
                ChatMessage(type = ChatType.IN, text = "Hello! Welcome to Nordic Furniture Store. How can I help you today?"),
                ChatMessage(type = ChatType.OUT, text = "Hi, I’d like to know more about the Modern Sofa."),
                ChatMessage(type = ChatType.IN, text = "Of course! The sofa is available in several colors, and we offer home delivery."),
                ChatMessage(type = ChatType.PRODUCT, productName = "Modern Sofa", productPrice = 549.0),
                ChatMessage(type = ChatType.OUT, text = "Can I see the gray version?", time = "10:33 AM · Read", read = true),
                ChatMessage(type = ChatType.IN, text = "Yes, the gray version is available. I can help you place an order whenever you’re ready.", time = "10:34 AM")
            )
        )

        rvMessages = findViewById(R.id.rvMessages)
        etMessage = findViewById(R.id.etMessage)

        adapter = ChatAdapter(messages)
        rvMessages.layoutManager = LinearLayoutManager(this)
        rvMessages.adapter = adapter
        rvMessages.scrollToPosition(messages.size - 1)

        findViewById<View>(R.id.btnSend).setOnClickListener { sendMessage() }
        etMessage.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendMessage()
                true
            } else {
                false
            }
        }
    }

    private fun nowTime(): String =
        SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())

    private fun addMessage(m: ChatMessage) {
        messages.add(m)
        adapter.notifyItemInserted(messages.size - 1)
        rvMessages.scrollToPosition(messages.size - 1)
    }

    private fun sendMessage() {
        val text = etMessage.text.toString().trim()
        if (text.isEmpty()) return

        addMessage(ChatMessage(type = ChatType.OUT, text = text, time = nowTime()))
        etMessage.setText("")

        // Chủ cửa hàng tự trả lời sau 1,2 giây
        handler.postDelayed({
            addMessage(
                ChatMessage(
                    type = ChatType.IN,
                    text = "Thanks for your message! I’ll get back to you in a moment.",
                    time = nowTime()
                )
            )
        }, 1200)
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}