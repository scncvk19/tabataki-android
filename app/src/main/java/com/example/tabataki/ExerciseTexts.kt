package com.example.tabataki

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

internal data class ExerciseText(val name: String, val description: String)

internal class ExerciseCatalogTexts(
    // The untouched English library, needed to tell library texts from edited ones.
    val library: Map<String, Exercise>,
    val exercises: Map<Language, Map<String, ExerciseText>>,
    val terms: Map<Language, Map<String, String>>
) {
    val keys: Map<String, String> = buildMap {
        library.keys.forEach { put(it.normalized(), it) }
        exercises.values.forEach { texts -> texts.forEach { (key, text) -> putIfAbsent(text.name.normalized(), key) } }
    }
}

private fun String.normalized() = trim().lowercase()

internal fun readCatalogTexts(open: (String) -> String): ExerciseCatalogTexts {
    val library = JSONArray(open("exercises.json")).let { list ->
        List(list.length()) { list.getJSONObject(it) }.map {
            Exercise(name = it.getString("name"), category = it.getString("category"),
                description = it.getString("description"), focus = it.getString("focus"))
        }
    }.associateBy { it.name }
    val files = Language.entries.associateWith { JSONObject(open("exercises_${it.name.lowercase()}.json")) }
    return ExerciseCatalogTexts(
        library = library,
        exercises = files.mapValues { (language, file) ->
            val own = file.getJSONObject("exercises").let { texts ->
                texts.keys().asSequence().associateWith { key ->
                    texts.getJSONArray(key).let { ExerciseText(it.getString(0), it.getString(1)) }
                }
            }
            if (language == Language.EN) library.mapValues { ExerciseText(it.key, it.value.description) } + own else own
        },
        terms = files.mapValues { (_, file) ->
            file.optJSONObject("terms")?.let { terms ->
                terms.keys().asSequence().associateWith(terms::getString)
            }.orEmpty()
        }
    )
}

// Translates library exercises only when they are shown. Stored exercises, plans and backups stay as they are,
// and everything the user has written or changed is displayed unchanged.
internal object ExerciseTexts {
    var loaded by mutableStateOf<ExerciseCatalogTexts?>(null)

    suspend fun load(context: Context) {
        if (loaded != null) return
        try {
            loaded = withContext(Dispatchers.IO) {
                readCatalogTexts { file -> context.assets.open(file).bufferedReader().use { it.readText() } }
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            // The English originals remain usable.
            android.util.Log.w("Tabataki", "Exercise translations unavailable", e)
        }
    }

    fun key(name: String): String? = loaded?.keys?.get(name.normalized())

    private fun text(lang: Language, key: String?) = key?.let { loaded?.exercises?.get(lang)?.get(it) }

    fun name(lang: Language, name: String): String = text(lang, key(name))?.name ?: name

    // Short instruction for a routine: from its own library entry or from the matching movement.
    fun guide(lang: Language, name: String): String =
        text(lang, key(name) ?: movementKey(name))?.description.orEmpty()

    fun term(lang: Language, term: String): String {
        val terms = loaded?.terms?.get(lang) ?: return term
        return terms[term] ?: term.split(", ").joinToString(", ") { terms[it] ?: it }
    }

    fun localized(lang: Language, exercise: Exercise): Exercise {
        val original = loaded?.library?.get(key(exercise.name)) ?: return exercise.copy(
            category = term(lang, exercise.category), focus = term(lang, exercise.focus))
        return exercise.copy(
            name = name(lang, exercise.name),
            category = term(lang, exercise.category),
            description = if (exercise.description == original.description)
                text(lang, original.name)?.description ?: exercise.description else exercise.description,
            focus = term(lang, exercise.focus)
        )
    }

    // Fields that were not edited keep their stored text, so they still follow the app language.
    fun edited(lang: Language, stored: Exercise, input: Exercise): Exercise {
        val shown = localized(lang, stored)
        return stored.copy(
            name = if (input.name == shown.name) stored.name else input.name,
            category = category(lang, input.category),
            description = if (input.description == shown.description) stored.description else input.description,
            focus = if (input.focus == shown.focus) stored.focus else input.focus
        )
    }

    // Maps a displayed category back to the stored one and keeps new categories.
    fun category(lang: Language, input: String): String {
        fun plain(text: String) = text.trim().uppercase().replace('İ', 'I')
        val categories = loaded?.library?.values?.map { it.category }?.distinct().orEmpty()
        return categories.firstOrNull { plain(term(lang, it)) == plain(input) } ?: input.trim().uppercase()
    }

    fun matches(lang: Language, exercise: Exercise, query: String): Boolean {
        val words = query.trim()
        val shown = localized(lang, exercise)
        return listOf(shown.name, shown.focus, exercise.name, exercise.focus).any { it.contains(words, ignoreCase = true) }
    }
}
