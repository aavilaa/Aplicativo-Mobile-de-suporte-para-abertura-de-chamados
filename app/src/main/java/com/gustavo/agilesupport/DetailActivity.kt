package com.gustavo.agilesupport

import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.MenuItem
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

// Removidas importações JSON (Gson, File, FileReader, etc.)

class DetailActivity : AppCompatActivity() {

    // Simulação de dados selecionados
    private var selectedCategory: String? = null
    private var selectedPriority: String? = null
    private var tituloChamado: String? = null // Necessário para a regra de segurança

    // Referências de UI para atualização
    private lateinit var backButton: ImageView
    private lateinit var categoryField: TextView
    private lateinit var priorityField: TextView
    private lateinit var descriptionEditText: EditText
    private lateinit var actionButton: Button

    // 🌟 1. Inicialização do Firebase e Auth 🌟
    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        // 🌟 1. Inicialização dos serviços Firebase 🌟
        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        // Inicialização de Views
        backButton = findViewById(R.id.iv_back_detail)
        val titleTextView = findViewById<TextView>(R.id.tv_detail_title)
        val statusTextView = findViewById<TextView>(R.id.tv_call_status)
        actionButton = findViewById(R.id.btn_action)

        categoryField = findViewById(R.id.tv_category_field)
        priorityField = findViewById(R.id.tv_priority_field)
        descriptionEditText = findViewById(R.id.et_call_description) // Inicialização no onCreate

        val callNumber = intent.getStringExtra("CHAMADO_NUMERO")
        val chamadoId = intent.getStringExtra("CHAMADO_ID") // Usaremos o ID do Firestore

        if (chamadoId != null) {
            // Lógica para VISUALIZAR chamado existente (MOCK - precisaria de busca no Firestore real)
            // Por enquanto, apenas usa os dados passados para visualização
            val status = intent.getStringExtra("CHAMADO_STATUS") ?: "Status Desconhecido"
            val description = intent.getStringExtra("CHAMADO_DESCRICAO") ?: "Nenhuma descrição fornecida."
            val priority = intent.getStringExtra("CHAMADO_PRIORIDADE") ?: "Baixa"

            titleTextView.text = "CHAMADO #${callNumber}"
            statusTextView.text = "STATUS: ${status.uppercase()}"
            statusTextView.visibility = View.VISIBLE

            categoryField.text = intent.getStringExtra("CHAMADO_CATEGORIA") ?: "Não classificada"
            priorityField.text = priority
            applyPriorityColor(priority, priorityField)
            descriptionEditText.setText(description)
            descriptionEditText.isEnabled = false

            categoryField.setOnClickListener(null)
            priorityField.setOnClickListener(null)

            actionButton.text = "FECHAR DETALHES"
            actionButton.setOnClickListener { finish() }

        } else {
            // Lógica para CRIAR NOVO chamado
            titleTextView.text = "ABRIR NOVO CHAMADO"
            statusTextView.visibility = View.GONE
            descriptionEditText.isEnabled = true

            // 🌟 Simulando título para a regra de segurança. Em um app real, teria um campo de título. 🌟
            // Usamos a categoria como título de fallback.
            tituloChamado = "Novo Chamado: ${selectedCategory ?: "Indefinido"}"

            categoryField.setOnClickListener { showCategorySelection(categoryField) }
            priorityField.setOnClickListener { showPrioritySelection(priorityField) }

            actionButton.text = "CRIAR CHAMADO"
            actionButton.setOnClickListener {
                // Passa o texto atualizado, pois o selectedCategory/Priority pode mudar
                createNewCall(descriptionEditText.text.toString())
            }
        }

        backButton.setOnClickListener {
            finish()
        }
    }


    private fun showCategorySelection(view: View) {
        val popup = PopupMenu(this, view)
        popup.menuInflater.inflate(R.menu.menu_category, popup.menu)

        popup.setOnMenuItemClickListener { item: MenuItem ->
            selectedCategory = item.title.toString()
            categoryField.text = selectedCategory
            tituloChamado = "Novo Chamado: $selectedCategory" // Atualiza o título
            Toast.makeText(this, "Categoria: $selectedCategory", Toast.LENGTH_SHORT).show()
            true
        }
        popup.show()
    }

    private fun showPrioritySelection(view: View) {
        val popup = PopupMenu(this, view)
        popup.menuInflater.inflate(R.menu.menu_priority, popup.menu)

        popup.setOnMenuItemClickListener { item: MenuItem ->
            val priority = item.title.toString()
            selectedPriority = priority
            priorityField.text = priority
            applyPriorityColor(priority, priorityField)
            Toast.makeText(this, "Prioridade: $priority", Toast.LENGTH_SHORT).show()
            true
        }
        popup.show()
    }


    private fun applyPriorityColor(priority: String, field: TextView) {
        val colorCode = when (priority) {
            "Crítica" -> "#D32F2F"
            "Alta" -> "#FF9800"
            "Média" -> "#333333"
            else -> "#4CAF50"
        }

        // Use ContextCompat.getColor para cores definidas em resources
        if (priority == "Média") {
            field.setTextColor(ContextCompat.getColor(this, android.R.color.darker_gray))
        } else {
            field.setTextColor(Color.parseColor(colorCode))
        }
    }

    // 🌟 2. Função de Criação de Chamado para o FIREBASE 🌟
    private fun createNewCall(description: String) {
        val userId = auth.currentUser?.uid

        // 🚨 2.1. Checagem de autenticação e campos 🚨
        if (userId == null) {
            Toast.makeText(this, "Erro: Usuário não autenticado. Faça login novamente.", Toast.LENGTH_LONG).show()
            return
        }

        if (description.isBlank() || selectedCategory == null || selectedPriority == null) {
            Toast.makeText(this, "Por favor, preencha a descrição, categoria e prioridade.", Toast.LENGTH_LONG).show()
            return
        }

        // Atende à regra de segurança (usuarioId, status='aberto', titulo/descricao is string)
        val novoChamado = Chamado(
            usuarioId = userId,
            titulo = tituloChamado ?: "Chamado Sem Título",
            descricao = description,
            categoria = selectedCategory!!,
            prioridade = selectedPriority!!,
            status = "aberto", // Garante o status inicial correto
            dataAbertura = Timestamp.now()
        )

        actionButton.isEnabled = false // Desativa o botão enquanto salva

        // 🌟 2.2. SALVAMENTO NO FIRESTORE 🌟
        db.collection("chamados")
            .add(novoChamado)
            .addOnSuccessListener {
                Log.d("FIRESTORE_CHAMADO", "Chamado salvo com sucesso! ID: ${it.id}")
                Toast.makeText(this, "Chamado #${novoChamado.numero} criado com sucesso!", Toast.LENGTH_LONG).show()
                finish()
            }
            .addOnFailureListener { e ->
                // 🚨 2.3. LOG CRÍTICO para diagnosticar a falha na regra de segurança
                Log.e("FIRESTORE_CHAMADO", "Falha crítica ao salvar chamado. Erro: ${e.message}", e)
                Toast.makeText(this, "Erro ao criar chamado. Verifique seu login e tente novamente.", Toast.LENGTH_LONG).show()
                actionButton.isEnabled = true
            }
    }

    // --- Removidos os métodos JSON: salvarChamadosEmJson ---
}
