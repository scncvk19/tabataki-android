package com.example.tabataki

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.*
import java.util.Locale

class Coach(context: Context) {
    private var engine: TextToSpeech? = null
    private var pending: Triple<Language, String, Boolean>? = null
    private var ready = false
    var unavailable by mutableStateOf(false)
        private set

    init {
        try {
            engine = TextToSpeech(context) { result ->
                Handler(Looper.getMainLooper()).post {
                    ready = result == TextToSpeech.SUCCESS
                    unavailable = !ready
                    pending?.let { say(it.first, it.second, it.third) }
                }
            }
        } catch (_: RuntimeException) {
            unavailable = true
        }
    }

    // The voice starts after the first strikes of the bell have faded.
    fun say(language: Language, text: String, afterBell: Boolean = false) {
        pending = Triple(language, text, afterBell)
        if (!ready) return
        unavailable = runCatching {
            val tts = engine ?: return
            val locale = Locale.forLanguageTag(language.name.lowercase())
            val voice = tts.voices.orEmpty().filter {
                !it.isNetworkConnectionRequired && it.locale.language == locale.language &&
                    "notInstalled" !in it.features.orEmpty()
            }.maxByOrNull { it.quality }
            tts.stop()
            if (afterBell) tts.playSilentUtterance(1000, TextToSpeech.QUEUE_FLUSH, "bell")
            voice == null || tts.setVoice(voice) != TextToSpeech.SUCCESS ||
                tts.speak(text.replace("·", ", ").replace("L/R", language.text("say_sides")).take(300),
                    TextToSpeech.QUEUE_ADD, null, "exercise") == TextToSpeech.ERROR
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
