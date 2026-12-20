package com.tuapp.asistenteinfantil.data.ai

interface AiProvider { suspend fun answer(question: String, history: List<Pair<String, String>> = emptyList()): String; val isDemo: Boolean }
