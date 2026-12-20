package com.tuapp.asistenteinfantil.data

import com.tuapp.asistenteinfantil.data.local.ChatDao
import com.tuapp.asistenteinfantil.data.local.ChatMessage
import com.tuapp.asistenteinfantil.parent.KeyVault
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** El texto del historial se cifra antes de entrar en Room. */
class ChatRepository(private val dao: ChatDao) {
    val messages: Flow<List<ChatMessage>> = dao.observeAll().map { rows ->
        rows.map { row -> row.copy(text = KeyVault.decrypt(row.text).ifBlank { row.text }) }
    }
    suspend fun add(text: String, fromChild: Boolean) = dao.insert(ChatMessage(text = KeyVault.encrypt(text), fromChild = fromChild))
    suspend fun clear() = dao.clear()
}
