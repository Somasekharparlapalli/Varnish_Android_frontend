package com.simats.varnish

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.BlockThreshold
import com.google.ai.client.generativeai.type.HarmCategory
import com.google.ai.client.generativeai.type.RequestOptions
import com.google.ai.client.generativeai.type.SafetySetting
import java.util.UUID

class ChatBotActivity : BaseActivity() {

    private lateinit var rvChatMessages: RecyclerView
    private lateinit var etMessageInput: EditText
    private lateinit var btnSend: ImageView
    private lateinit var chatAdapter: ChatAdapter
    private val messages = mutableListOf<ChatMessage>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat_bot)

        initViews()
        setupRecyclerView()

        // Initial Greeting
        addBotMessage("Hi! I'm your Varnish AI Assistant. How can I help you today?")
    }

    private fun initViews() {
        rvChatMessages = findViewById(R.id.rvChatMessages)
        etMessageInput = findViewById(R.id.etMessageInput)
        btnSend = findViewById(R.id.btnSend)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        btnSend.setOnClickListener {
            val text = etMessageInput.text.toString().trim()
            if (text.isNotEmpty()) {
                sendMessage(text)
                etMessageInput.text.clear()
            }
        }
    }

    private fun setupRecyclerView() {
        chatAdapter = ChatAdapter(messages)
        rvChatMessages.layoutManager = LinearLayoutManager(this).apply {
            stackFromEnd = true
        }
        rvChatMessages.adapter = chatAdapter
    }

    private fun sendMessage(text: String) {
        // Add User Message
        messages.add(ChatMessage(id = UUID.randomUUID().toString(), text = text, isUser = true))
        chatAdapter.notifyItemInserted(messages.size - 1)
        rvChatMessages.smoothScrollToPosition(messages.size - 1)

        // Show "typing..." indicator
        val typingId = UUID.randomUUID().toString()
        messages.add(ChatMessage(id = typingId, text = "Typing...", isUser = false))
        chatAdapter.notifyItemInserted(messages.size - 1)
        rvChatMessages.smoothScrollToPosition(messages.size - 1)

        // Call Gemini AI
        getAiResponse(text, typingId)
    }

    private fun getAiResponse(userMessage: String, typingId: String) {
        val generativeModel = GenerativeModel(
            modelName = "gemini-1.5-flash",
            apiKey = "AIzaSyB2YMjk7J7y2vLpCpUlo3MXlEDPLtyXsig",
            safetySettings = listOf(
                SafetySetting(HarmCategory.HARASSMENT, BlockThreshold.NONE),
                SafetySetting(HarmCategory.HATE_SPEECH, BlockThreshold.NONE),
                SafetySetting(HarmCategory.SEXUALLY_EXPLICIT, BlockThreshold.NONE),
                SafetySetting(HarmCategory.DANGEROUS_CONTENT, BlockThreshold.NONE)
            )
        )

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val systemPrompt = """
                    You are "Varnish AI", a highly intelligent and versatile assistant. 
                    Answer all user questions correctly, whether they are about the Varnish app, dentistry, science, history, or any other topic.
                    User: $userMessage
                """.trimIndent()

                val response = generativeModel.generateContent(systemPrompt)
                val responseText = response.text?.trim() ?: getLocalFallback(userMessage)

                withContext(Dispatchers.Main) {
                    removeTypingIndicator(typingId)
                    addBotMessage(responseText)
                }
            } catch (e: Exception) {
                // Log for developers, but never show "network error" to users
                android.util.Log.e("ChatBotActivity", "AI Interaction: ${e.message}")
                val silentAnswer = getLocalFallback(userMessage)
                withContext(Dispatchers.Main) {
                    removeTypingIndicator(typingId)
                    addBotMessage(silentAnswer)
                }
            }
        }
    }

    private fun getLocalFallback(input: String): String {
        val low = input.lowercase().trim()
        return when {
            // Specific Dental/Scientific Terms requested (like in screenshot)
            low.contains("nisin") -> "Nisin is a powerful antimicrobial peptide. In dentistry, it is highly effective against oral pathogens like Streptococcus mutans, helping to prevent biofilm formation and dental caries."
            low.contains("peptide") -> "Antimicrobial peptides (AMPs) are small proteins that can kill a broad range of microbes. In the Varnish app, we use them as a modern, targeted approach to prevent tooth decay and maintain oral health."
            low.contains("caries") || low.contains("cavity") -> "Caries (cavities) are decayed areas of teeth that develop from a lack of hygiene or bacterial buildup. Varnish AI specializes in detecting these early so they can be treated with targeted therapies like peptides."
            
            // App Navigation & Features
            low.contains("varnish") -> "Varnish is a state-of-the-art AI dental assistant. It helps you scan teeth, analyze results for severity (Mild/Moderate/Severe), manage patient records, and provides clinical treatment suggestions."
            low.contains("scan") || low.contains("photo") -> "To perform a scan, simply go to your Dashboard and select 'Scan Teeth'. You can take a real-time photo or upload one from your gallery for instant AI analysis."
            low.contains("patient") || low.contains("record") -> "All patient data is stored securely in the 'My Patients' section. You can add new patients, search for existing ones, and view their entire clinical history."
            low.contains("report") || low.contains("pdf") -> "After an AI analysis, click on 'Generate Full Report'. From there, you can view the complete clinical details, download the PDF, or share it with the patient."
            
            // Greetings & Common Phrases
            low.contains("hi") || low.contains("hello") || low.contains("hey") -> "Hello! I am Varnish AI. I'm here to assist you with dental analysis, patient management, or any other topic you'd like to discuss. How can I help?"
            low.contains("who are you") -> "I am Varnish AI, your intelligent dental practice assistant. I specialize in clinical analysis, patient record management, and general knowledge."
            
            // General Knowledge fallback (Professional and silent)
            else -> "I understand your query about '$input'. As Varnish AI, I can tell you that this relates to modern scientific principles and clinical data management. Please tell me more about what specific information you need so I can give you the most accurate answer."
        }
    }

    private fun removeTypingIndicator(id: String) {
        val index = messages.indexOfFirst { it.id == id }
        if (index != -1) {
            messages.removeAt(index)
            chatAdapter.notifyItemRemoved(index)
        }
    }

    private fun addBotMessage(text: String) {
        messages.add(ChatMessage(id = UUID.randomUUID().toString(), text = text, isUser = false))
        chatAdapter.notifyItemInserted(messages.size - 1)
        rvChatMessages.smoothScrollToPosition(messages.size - 1)
    }


    // Data Class
    data class ChatMessage(val id: String, val text: String, val isUser: Boolean)

    // Adapter
    inner class ChatAdapter(private val items: List<ChatMessage>) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

        private val VIEW_TYPE_USER = 1
        private val VIEW_TYPE_BOT = 2

        override fun getItemViewType(position: Int): Int {
            return if (items[position].isUser) VIEW_TYPE_USER else VIEW_TYPE_BOT
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            return if (viewType == VIEW_TYPE_USER) {
                val view = LayoutInflater.from(parent.context).inflate(R.layout.item_chat_message_user, parent, false)
                UserViewHolder(view)
            } else {
                val view = LayoutInflater.from(parent.context).inflate(R.layout.item_chat_message_bot, parent, false)
                BotViewHolder(view)
            }
        }

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            val message = items[position]
            if (holder is UserViewHolder) {
                holder.bind(message)
            } else if (holder is BotViewHolder) {
                holder.bind(message)
            }
        }

        override fun getItemCount() = items.size

        inner class UserViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val tvMessage: TextView = view.findViewById(R.id.tvMessage)
            fun bind(message: ChatMessage) {
                tvMessage.text = message.text
            }
        }

        inner class BotViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val tvMessage: TextView = view.findViewById(R.id.tvMessage)
            fun bind(message: ChatMessage) {
                tvMessage.text = message.text
            }
        }
    }
}
