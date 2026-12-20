package com.tuapp.asistenteinfantil.data

import com.tuapp.asistenteinfantil.data.local.ChatDao
import com.tuapp.asistenteinfantil.data.local.ChatEntity
import com.tuapp.asistenteinfantil.domain.ChatMessage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ChatRepository(private val dao: ChatDao) {
    val messages: Flow<List<ChatMessage>> = dao.observeAll().map { list -> list.map { it.toDomain() } }
    suspend fun add(text: String, child: Boolean) = dao.insert(ChatEntity(text = text, fromChild = child, timestamp = System.currentTimeMillis()))
    suspend fun clear() = dao.clear()
    suspend fun countToday(): Int { val c = java.util.Calendar.getInstance(); c.set(java.util.Calendar.HOUR_OF_DAY,0); c.set(java.util.Calendar.MINUTE,0); c.set(java.util.Calendar.SECOND,0); c.set(java.util.Calendar.MILLISECOND,0); return dao.countSince(c.timeInMillis) }
}
