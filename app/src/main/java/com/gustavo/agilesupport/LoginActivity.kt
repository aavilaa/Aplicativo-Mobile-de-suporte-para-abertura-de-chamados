package com.gustavo.agilesupport

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.gustavo.agilesupport.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inicialização do View Binding
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        // --- AJUSTE PARA TESTE DE LAYOUT/LOGIN ---
        // Comentei o bloco abaixo para que a tela de login SEMPRE seja exibida,
        // mesmo com um usuário já logado.
        // Lembre-se de DESCOMENTAR este bloco (remover /* e */) para
        // restaurar o comportamento de redirecionamento automático em produção.
        /*
        // Verifica se o usuário já está logado
        if (auth.currentUser != null) {
            handleLoginSuccess(auth.currentUser)
            return
        }
        */
        // ------------------------------------------

        // Conexão do link de cadastro ao ID correto (link_cadastro)
        binding.linkCadastro.setOnClickListener {
            navigateToRegister()
        }

        // Conecta o listener do botão de Login
        binding.loginButton.setOnClickListener {
            attemptLogin()
        }

        // Listener para o Esqueci a Senha
        binding.forgotPasswordText.setOnClickListener {
            Toast.makeText(this, "Funcionalidade 'Esqueceu a Senha' em desenvolvimento.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun navigateToRegister() {
        startActivity(Intent(this, RegisterActivity::class.java))
    }

    private fun attemptLogin() {
        val email = binding.emailInput.text.toString().trim()
        val password = binding.passwordInput.text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Preencha email e senha.", Toast.LENGTH_SHORT).show()
            return
        }

        // Desabilita o botão para evitar cliques múltiplos
        binding.loginButton.isEnabled = false

        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                // Reabilita o botão após a conclusão da tarefa
                binding.loginButton.isEnabled = true

                if (task.isSuccessful) {
                    val user = auth.currentUser

                    if (user != null && user.isEmailVerified) {
                        Log.d("LOGIN", "Usuário logado e e-mail verificado.")
                        Toast.makeText(this, "Login efetuado com sucesso!", Toast.LENGTH_SHORT).show()
                        handleLoginSuccess(user)
                    } else if (user != null) {
                        // Se o login foi bem-sucedido, mas o e-mail não foi verificado
                        Log.d("LOGIN", "Usuário logado, mas e-mail não verificado.")
                        Toast.makeText(this, "Verifique seu e-mail para ativar a conta e tentar o login novamente.", Toast.LENGTH_LONG).show()
                        auth.signOut() // Garante que a sessão não verificada seja encerrada
                    }
                } else {
                    Log.e("LOGIN", "Falha no login: ${task.exception?.message}")
                    Toast.makeText(this, "Credenciais inválidas. Tente novamente.", Toast.LENGTH_LONG).show()
                }
            }
    }

    private fun handleLoginSuccess(user: FirebaseUser?) {
        // Cria a Intent para a MainActivity
        val intent = Intent(this, MainActivity::class.java)

        // Flags para limpar a pilha de atividades, impedindo o retorno à tela de Login
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)
        finish() // Termina a LoginActivity
    }
}