package com.example.tabataki

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool
import android.media.ToneGenerator
import android.os.SystemClock

// Boxing bell: one strike opens the work phase, three strikes end it.
class Bell(context: Context) {
    private val tones = runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 100) }.getOrNull()
    private val pool = runCatching {
        SoundPool.Builder().setMaxStreams(1).setAudioAttributes(
            AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
        ).build()
    }.getOrNull()
    private val work = load(context, R.raw.bell_work)
    private val rest = load(context, R.raw.bell_rest)

    private fun load(context: Context, sound: Int) = runCatching { pool?.load(context, sound, 1) }.getOrNull() ?: 0

    private var rungAt = Long.MIN_VALUE / 2

    // True for a moment after a strike, also when the timer is paused and resumed quickly.
    val ringing get() = SystemClock.elapsedRealtime() - rungAt < 1500

    fun countdown() {
        tones?.startTone(ToneGenerator.TONE_PROP_BEEP, 200)
    }

    fun startWork() = ring(work, ToneGenerator.TONE_PROP_PROMPT, 500)
    fun endWork() = ring(rest, ToneGenerator.TONE_PROP_ACK, 800)

    private fun ring(sound: Int, spare: Int, length: Int) {
        rungAt = SystemClock.elapsedRealtime()
        // play() returns 0 while the bell cannot be played. The old tone then still marks the change.
        if ((pool?.play(sound, 1f, 1f, 1, 0, 1f) ?: 0) == 0) tones?.startTone(spare, length)
    }

    fun close() {
        pool?.release()
        tones?.release()
    }
}
