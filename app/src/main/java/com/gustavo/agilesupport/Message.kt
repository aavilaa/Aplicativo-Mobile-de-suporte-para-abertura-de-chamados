package com.gustavo.agilesupport


object Sender {
    const val USER = 0
    const val AGENT = 1
}

data class Message(
    val text: String,
    val sender: Int,
    val timestamp: Long = System.currentTimeMillis()
)