package com.gustavo.agilesupport

import android.os.Bundle
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.LinearLayoutManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class AgileChatActivity : AppCompatActivity() {

    private var chatInput: EditText? = null
    private var sendButton: ImageButton? = null
    private var chatRecyclerView: RecyclerView? = null


    private val messageList = mutableListOf<Message>()
    private lateinit var chatAdapter: ChatAdapter


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tool)

        val backButton = findViewById<ImageView>(R.id.iv_back_menu)
        chatInput = findViewById(R.id.et_chat_input)
        sendButton = findViewById(R.id.btn_send_chat)
        chatRecyclerView = findViewById(R.id.rv_chat_messages)


        chatAdapter = ChatAdapter(messageList)
        chatRecyclerView?.apply {
            layoutManager = LinearLayoutManager(this@AgileChatActivity)
            adapter = chatAdapter
        }


        chatAdapter.addMessage(Message("Olá! Sou a AgileIA. Como posso ajudar você a diagnosticar ou resolver seu problema?", Sender.AGENT))


        backButton?.setOnClickListener { finish() }
        sendButton?.setOnClickListener { handleSendMessage() }
    }


    private fun handleSendMessage() {
        chatInput?.let { input ->
            val messageText = input.text.toString().trim()

            if (messageText.isNotBlank()) {

                chatAdapter.addMessage(Message(messageText, Sender.USER))


                input.text.clear()
                chatRecyclerView?.scrollToPosition(chatAdapter.itemCount - 1)


                simulateAiResponse(messageText)
            } else {
                Toast.makeText(this, "A mensagem não pode estar vazia.", Toast.LENGTH_SHORT).show()
            }
        }
    }


    private fun simulateAiResponse(userMessage: String) {

        CoroutineScope(Dispatchers.Main).launch {
            delay(1000)

            val response = when {
                userMessage.contains("problema", ignoreCase = true) -> "Qual é o problema específico que você está enfrentando?"
                userMessage.contains("computador", ignoreCase = true) -> "Reiniciar o computador resolve 90% dos problemas. Tentou isso?"
                else -> "Entendi. Vou procurar a melhor solução de diagnóstico para você."
            }


            chatAdapter.addMessage(Message(response, Sender.AGENT))
            chatRecyclerView?.scrollToPosition(chatAdapter.itemCount - 1)
        }
    }
}