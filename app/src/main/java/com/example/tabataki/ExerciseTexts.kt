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

    // Library names with at least two words in all languages, longest first, to recognize them inside other names.
    // Hip circles are left out: the library shows them on all fours, a plan usually means the standing version.
    val phrases: List<Pair<String, String>> = exercises.values
        .flatMap { texts -> texts.map { (key, text) -> words(text.name) to key } }
        .filter { (phrase, key) -> key in library && key != "Hip Circles" && phrase.trim().contains(' ') }
        .distinct().sortedByDescending { it.first.length }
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

    fun phrases() = loaded?.phrases.orEmpty()

    private fun text(lang: Language, key: String?) = key?.let { loaded?.exercises?.get(lang)?.get(it) }

    // The instruction of a boxing combination names every action in order and ends in the guard.
    private fun instruction(lang: Language, key: String?): String {
        val steps = key?.split(STEP).orEmpty()
        val all = if (steps.any { it in boxingMovements }) steps + "guard" else steps
        return all.mapNotNull { text(lang, it)?.description }.joinToString(" ")
    }

    // Only names from the library are translated, other names in a plan stay as written. That includes the name of
    // a self-made exercise that equals a library name in some language.
    fun name(lang: Language, name: String, exercises: List<Exercise> = emptyList()): String =
        if (exercises.filter { it.name.normalized() == name.normalized() }.let { own -> own.isNotEmpty() && own.all { it.isCustom } }) name
        else key(name)?.takeIf { it in loaded?.library.orEmpty() }?.let { text(lang, it) }?.name ?: name

    // Name to store in a plan. The shown name is only a translation, so an unchanged field keeps the stored one.
    fun planName(lang: Language, input: String, stored: String?, exercises: List<Exercise>): String =
        if (stored != null && input == name(lang, stored, exercises)) stored else input

    // Short instruction for a routine. A description from the user's own library wins if exactly one exercise has
    // this name. Otherwise, or without a stored exercise, the text of the matching movement is shown.
    fun guide(lang: Language, name: String, exercises: List<Exercise> = emptyList()): String {
        val key = key(name)
        val named = exercises.filter { it.name.normalized() == name.normalized() }
            .ifEmpty { exercises.filter { key != null && !it.isCustom && key(it.name) == key } }
        return named.singleOrNull()?.let { localized(lang, it).description.trim().ifEmpty { null } }
            ?: instruction(lang, key ?: movementKey(name))
    }

    fun term(lang: Language, term: String): String {
        val terms = loaded?.terms?.get(lang) ?: return term
        return terms[term] ?: term.split(", ").joinToString(", ") { terms[it] ?: it }
    }

    // Self-made exercises stay in the user's own words. Only the name of a built-in category is translated.
    fun localized(lang: Language, exercise: Exercise): Exercise {
        val shown = exercise.copy(category = term(lang, exercise.category))
        val original = loaded?.library?.get(key(exercise.name))
        if (exercise.isCustom || original == null) return shown
        return shown.copy(
            name = name(lang, exercise.name),
            description = if (exercise.description == original.description)
                text(lang, original.name)?.description ?: exercise.description else exercise.description,
            focus = if (exercise.focus == original.focus) term(lang, exercise.focus) else exercise.focus
        )
    }

    // Fields that were not edited keep their stored text, so they still follow the app language.
    // The category in input is already the stored value, see category().
    fun edited(lang: Language, stored: Exercise, input: Exercise): Exercise {
        val shown = localized(lang, stored)
        return stored.copy(
            name = if (input.name == shown.name) stored.name else input.name,
            category = input.category,
            description = if (input.description == shown.description) stored.description else input.description,
            focus = if (input.focus == shown.focus) stored.focus else input.focus
        )
    }

    // Stored value for a category that was typed in. Categories already in use win over translated built-in names.
    fun category(lang: Language, input: String, existing: List<String>): String {
        fun plain(text: String) = text.trim().uppercase().replace('İ', 'I')
        val builtIn = loaded?.library?.values?.map { it.category }?.distinct().orEmpty()
        return existing.firstOrNull { plain(it) == plain(input) }
            ?: (existing + builtIn).firstOrNull { plain(term(lang, it)) == plain(input) }
            ?: input.trim().uppercase()
    }

    fun matches(lang: Language, exercise: Exercise, query: String): Boolean {
        val words = query.trim()
        val shown = localized(lang, exercise)
        return listOf(shown.name, shown.focus, exercise.name, exercise.focus).any { it.contains(words, ignoreCase = true) }
    }
}
