package com.tuapp.asistenteinfantil.domain

data class ChatMessage(val id: Long = 0, val text: String, val fromChild: Boolean, val timestamp: Long = System.currentTimeMillis())
data class AssistantState(val messages: List<ChatMessage> = emptyList(), val listening: Boolean = false, val busy: Boolean = false, val error: String? = null, val microphoneEnabled: Boolean = true, val demoMode: Boolean = true)
