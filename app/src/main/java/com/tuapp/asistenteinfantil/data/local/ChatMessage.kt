package com.tuapp.asistenteinfantil.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val text: String,
    val fromChild: Boolean,
    val createdAt: Long = System.currentTimeMillis()
)
