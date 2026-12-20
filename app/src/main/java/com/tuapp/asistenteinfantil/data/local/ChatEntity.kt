package com.tuapp.asistenteinfantil.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.tuapp.asistenteinfantil.domain.ChatMessage

@Entity(tableName = "messages")
data class ChatEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val text: String, val fromChild: Boolean, val timestamp: Long) {
    fun toDomain() = ChatMessage(id, text, fromChild, timestamp)
}
