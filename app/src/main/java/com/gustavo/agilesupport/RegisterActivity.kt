package com.gustavo.agilesupport

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.gustavo.agilesupport.databinding.ActivityRegisterBinding

// Modelo de Dados (Necessário para o Firestore)
data class Usuario(
    var nomeCompleto: String = "",
    var nivelAcesso: String = "cliente",
    var dataRegistro: Timestamp = Timestamp.now(),
    var telefone: String? = null
)

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        binding.btnCadastrar.setOnClickListener {
            cadastrarUsuario()
        }

        // Listener para voltar à tela de Login
        binding.tvVoltarLogin.setOnClickListener {
            abrirLoginActivity()
        }
    }

    private fun abrirLoginActivity() {
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
        finish()
    }

    private fun cadastrarUsuario() {
        val nome = binding.etNomeCompleto.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val senha = binding.etSenha.text.toString().trim()

        // 1. Validação de campos
        if (nome.isEmpty() || email.isEmpty() || senha.isEmpty()) {
            Toast.makeText(this, "Preencha todos os campos.", Toast.LENGTH_SHORT).show()
            return
        }

        if (senha.length < 6) {
            Toast.makeText(this, "A senha deve ter pelo menos 6 caracteres.", Toast.LENGTH_SHORT).show()
            return
        }

        toggleLoading(true)

        // 2. CRIAÇÃO DO USUÁRIO NO FIREBASE AUTH
        auth.createUserWithEmailAndPassword(email, senha)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    val firebaseUser = auth.currentUser
                    if (firebaseUser != null) {
                        // 3. ENVIO DO E-MAIL DE VERIFICAÇÃO
                        firebaseUser.sendEmailVerification()
                            .addOnCompleteListener { emailTask ->
                                if (emailTask.isSuccessful) {
                                    // 4. CRIAÇÃO DO DOCUMENTO DE PERFIL NO FIRESTORE
                                    criarPerfilFirestore(firebaseUser.uid, nome)
                                } else {
                                    Log.e("Registro", "Erro ao enviar e-mail de verificação: ${emailTask.exception?.message}")
                                    firebaseUser.delete()
                                    Toast.makeText(this, "Erro ao enviar e-mail de verificação. Tente novamente.", Toast.LENGTH_LONG).show()
                                    toggleLoading(false)
                                }
                            }
                    } else {
                        Log.e("Registro", "Usuário do Firebase é null após o sucesso do registro.")
                        Toast.makeText(this, "Erro interno no servidor. Tente novamente.", Toast.LENGTH_LONG).show()
                        toggleLoading(false)
                    }
                } else {
                    // 5. Falha na criação do Auth
                    Log.e("Registro", "Falha na criação: ${task.exception?.message}")

                    val errorMessage = task.exception?.message ?: "Erro desconhecido no cadastro."

                    val friendlyMessage = when {
                        errorMessage.contains("already in use") -> "Este e-mail já está em uso por outra conta."
                        errorMessage.contains("badly formatted") -> "O formato do e-mail é inválido."
                        errorMessage.contains("weak password") -> "A senha é muito fraca. Escolha uma com pelo menos 6 caracteres."
                        else -> "Falha no Cadastro. Tente novamente."
                    }

                    Toast.makeText(this, friendlyMessage, Toast.LENGTH_LONG).show()
                    toggleLoading(false)
                }
            }
    }

    private fun criarPerfilFirestore(uid: String, nome: String) {
        val novoUsuario = Usuario(
            nomeCompleto = nome,
            nivelAcesso = "cliente",
            dataRegistro = Timestamp.now()
        )

        db.collection("usuarios").document(uid).set(novoUsuario)
            .addOnSuccessListener {
                Toast.makeText(this, "Cadastro realizado! Verifique seu e-mail para ativar a conta.", Toast.LENGTH_LONG).show()
                abrirLoginActivity()
                toggleLoading(false)
            }
            .addOnFailureListener { e ->
                Log.e("FIRESTORE_CRITICAL", "Erro ao salvar perfil no Firestore:", e)
                auth.currentUser?.delete() // Deleta o usuário do Auth se o perfil falhar
                Toast.makeText(this, "Erro crítico ao salvar perfil. Tente novamente.", Toast.LENGTH_LONG).show()
                toggleLoading(false)
            }
    }

    // Função que estava faltando
    private fun toggleLoading(show: Boolean) {
        // Assume que você tem um ProgressBar com o ID 'progressBar' no seu XML de Registro
        // e um botão de cadastro com o ID 'btn_cadastrar'
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
        binding.btnCadastrar.isEnabled = !show
    }
}