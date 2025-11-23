package com.gustavo.agilesupport

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import java.util.UUID

// Define o modelo de dados para salvar no Firestore
data class Chamado(
    // ID gerado pelo Firestore (pode ser opcional)
    @DocumentId
    val id: String = "",

    // CAMPOS OBRIGATÓRIOS (para regras de segurança e inicialização)
    val usuarioId: String = "", // UID do usuário que criou o chamado (OBRIGATÓRIO)
    val titulo: String = "", // Adicionado para cumprir a regra de validação
    val descricao: String = "", // Requisito do formulário
    val status: String = "aberto", // Requisito da regra: deve ser 'aberto' na criação
    val dataAbertura: Timestamp = Timestamp.now(),

    // CAMPOS DE FORMULÁRIO
    val categoria: String = "",
    val prioridade: String = "",

    // Campos adicionais
    val numero: String = UUID.randomUUID().toString().substring(0, 8), // Simulação de número
    val tecnicoId: String? = null
)
