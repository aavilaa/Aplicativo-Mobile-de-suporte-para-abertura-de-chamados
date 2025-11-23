package com.gustavo.agilesupport

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class CallHistoryActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_call_history)

        // **CORREÇÃO AQUI**: Conexão do botão voltar (ID: iv_back_history)
        findViewById<ImageView>(R.id.iv_back_history)?.setOnClickListener {
            finish()
        }

        // Lógica dos itens (Mantida)
        findViewById<TextView>(R.id.call_item_1245)?.setOnClickListener {
            showCallDetails(
                callNumber = "1245",
                status = "Aguardando retorno do usuário",
                category = "Rede e Infraestrutura",
                priority = "Alta"
            )
        }

        findViewById<TextView>(R.id.call_item_1220)?.setOnClickListener {
            showCallDetails(
                callNumber = "1220",
                status = "Resolvido",
                category = "Periféricos e Hardware",
                priority = "Média"
            )
        }

        findViewById<TextView>(R.id.call_item_new)?.setOnClickListener {
            startActivity(Intent(this, DetailActivity::class.java))
        }
    }

    private fun showCallDetails(callNumber: String, status: String, category: String, priority: String) {
        // ... (Lógica para simular descrição)
        val description = if (callNumber == "1245") {
            "Problema de acesso à rede, falha de login no servidor. O cliente está aguardando o envio de credenciais para teste."
        } else {
            "Impressora sem comunicação. Solução aplicada: Driver reinstalado e porta atualizada. Confirmação de funcionamento pendente."
        }

        val intent = Intent(this, DetailActivity::class.java)

        intent.putExtra("CHAMADO_NUMERO", callNumber)
        intent.putExtra("CHAMADO_STATUS", status)
        intent.putExtra("CHAMADO_DESCRICAO", description)
        intent.putExtra("CHAMADO_CATEGORIA", category)
        intent.putExtra("CHAMADO_PRIORIDADE", priority)

        startActivity(intent)
    }
}