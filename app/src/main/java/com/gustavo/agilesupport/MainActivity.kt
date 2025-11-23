package com.gustavo.agilesupport

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth // 🛑 Importação NECESSÁRIA para Logout

// Certifique-se de que todas as Activities estão importadas/existentes.
// Você precisará delas para o código funcionar:
// import com.gustavo.agilesupport.AgileChatActivity
// import com.gustavo.agilesupport.DetailActivity
// import com.gustavo.agilesupport.CallHistoryActivity
// import com.gustavo.agilesupport.SuggestionActivity


class MainActivity : AppCompatActivity() {

    // 🛑 Inicialização do Firebase Auth para gerenciar o logout
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Inicializa o Auth
        auth = FirebaseAuth.getInstance()

        setupClickListeners()
    }

    private fun setupClickListeners() {

        // --- AÇÕES ---

        // Ação para realizar o Logout e retornar à LoginActivity
        val handleLogout = View.OnClickListener {
            logoutAndNavigateToLogin()
        }

        // Ação para fechar o aplicativo (mantida se for o objetivo final)
        // Se o iv_profile for usado para LOGOUT, este closeApp pode ser desnecessário
        // val closeApp = View.OnClickListener {
        //     finishAffinity()
        // }

        // Ação para navegar para a tela de Detalhe (Novo Chamado)
        val navigateToDetail = View.OnClickListener {
            startActivity(Intent(this, DetailActivity::class.java))
        }

        // Ação para navegar para a tela de Histórico (CallHistoryActivity)
        val navigateToCallHistory = View.OnClickListener {
            startActivity(Intent(this, CallHistoryActivity::class.java))
        }

        // Ação para navegar para a tela de Sugestão
        val navigateToSuggestion = View.OnClickListener {
            startActivity(Intent(this, SuggestionActivity::class.java))
        }

        // Ação para navegar para a tela de Chat (AgileChatActivity)
        val navigateToAgileChat = View.OnClickListener {
            startActivity(Intent(this, AgileChatActivity::class.java))
        }

        // --- CONEXÃO DOS LISTENERS ---

        // Ícone de Perfil/Saída (iv_profile) -> AGORA FAZ LOGOUT
        findViewById<View>(R.id.iv_profile)?.setOnClickListener(handleLogout)

        // Chips (Redirecionam para Sugestão)
        findViewById<Button>(R.id.btn_describe_problem)?.setOnClickListener(navigateToSuggestion)
        findViewById<Button>(R.id.btn_chip_computer)?.setOnClickListener(navigateToSuggestion)
        findViewById<Button>(R.id.btn_chip_software)?.setOnClickListener(navigateToSuggestion)
        findViewById<Button>(R.id.btn_chip_printer)?.setOnClickListener(navigateToSuggestion)
        findViewById<Button>(R.id.btn_chip_contact)?.setOnClickListener(navigateToSuggestion)

        // Botão "Abrir Novo Chamado"
        findViewById<Button>(R.id.btn_new_call)?.setOnClickListener(navigateToDetail)

        // Itens de Chamado na Home -> Vão para a lista de histórico completa
        findViewById<View>(R.id.call_1245)?.setOnClickListener(navigateToCallHistory)
        findViewById<View>(R.id.call_1220)?.setOnClickListener(navigateToCallHistory)

        // FERRAMENTAS
        findViewById<View>(R.id.tool_1)?.setOnClickListener(navigateToAgileChat)
    }


    private fun logoutAndNavigateToLogin() {

        auth.signOut()


        val intent = Intent(this, LoginActivity::class.java)


        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK


        startActivity(intent)


        finish()
    }
}