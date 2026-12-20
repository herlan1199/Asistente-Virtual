package com.tuapp.asistenteinfantil.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatDao {
    @Query("SELECT * FROM chat_messages ORDER BY createdAt ASC, id ASC") fun observeAll(): Flow<List<ChatMessage>>
    @Insert suspend fun insert(message: ChatMessage)
    @Query("DELETE FROM chat_messages") suspend fun clear()
    @Query("SELECT COUNT(*) FROM chat_messages WHERE createdAt >= :start") suspend fun countSince(start: Long): Int
}
