package com.example.tabataki

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.*
import java.util.Locale

class Coach(context: Context) {
    private var engine: TextToSpeech? = null
    private var pending: Pair<Language, String>? = null
    private var ready = false
    var unavailable by mutableStateOf(false)
        private set

    init {
        try {
            engine = TextToSpeech(context) { result ->
                Handler(Looper.getMainLooper()).post {
                    ready = result == TextToSpeech.SUCCESS
                    unavailable = !ready
                    pending?.let { say(it.first, it.second) }
                }
            }
        } catch (_: RuntimeException) {
            unavailable = true
        }
    }

    fun say(language: Language, text: String) {
        pending = language to text
        if (!ready) return
        unavailable = runCatching {
            val tts = engine ?: return
            val locale = Locale.forLanguageTag(language.name.lowercase())
            val voice = tts.voices.orEmpty().filter {
                !it.isNetworkConnectionRequired && it.locale.language == locale.language &&
                    "notInstalled" !in it.features.orEmpty()
            }.maxByOrNull { it.quality }
            voice == null || tts.setVoice(voice) != TextToSpeech.SUCCESS ||
                tts.speak(text.replace("·", ", ").replace("L/R", if (language == Language.DE)
                    "links und rechts" else "left and right").take(300),
                    TextToSpeech.QUEUE_FLUSH, null, "exercise") == TextToSpeech.ERROR
        }.getOrDefault(true)
    }

    fun silence() {
        pending = null
        engine?.stop()
    }

    fun close() {
        silence()
        engine?.shutdown()
        engine = null
    }
}
