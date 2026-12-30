package com.example.tabataki

import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONTokener
import java.io.Reader

data class Backup(
    val days: List<WorkoutDay>,
    val exercises: List<Exercise> = emptyList(),
    val history: List<Session> = emptyList()
)

fun Reader.readBackup(): String {
    val result = StringBuilder()
    val buffer = CharArray(8192)
    while (true) {
        val n = read(buffer)
        if (n < 0) return result.toString()
        require(result.length + n <= 8_388_608)
        result.append(buffer, 0, n)
    }
}

private fun JSONObject.string(key: String) = (get(key) as String)
private fun JSONObject.label(key: String) = string(key).also { require(it.isNotBlank()) }
private fun JSONObject.number(key: String, min: Int = 0) =
    (get(key) as Int).also { require(it >= min) }

private fun <T> JSONArray.objects(parse: (JSONObject) -> T) =
    List(length()) { parse(getJSONObject(it)) }

private fun JSONObject.array(key: String) = if (has(key)) getJSONArray(key) else JSONArray()

fun decodeBackup(text: String): Backup {
    val reader = JSONTokener(text.trim().removePrefix("\uFEFF"))
    val root = when (val input = reader.nextValue()) {
        is JSONArray -> JSONObject().put("days", input)
        is JSONObject -> input
        else -> error("Invalid backup")
    }
    require(reader.nextClean() == 0.toChar())
    require(root.has("days") || root.has("custom_exercises") || root.has("history"))
    val days = root.array("days").objects { day ->
        val routines = day.getJSONArray("routines").objects { item ->
            Routine(item.label("id"), item.string("name"), item.number("work", 1),
                item.number("rest"), item.number("rounds", 1))
        }
        require(routines.distinctBy { it.id }.size == routines.size)
        WorkoutDay(day.label("id"), day.label("name"), routines.toMutableList())
    }
    val exercises = root.array("custom_exercises").objects {
        Exercise(name = it.label("name"), category = it.string("category"),
            description = it.string("description"), focus = it.string("focus"), isCustom = true)
    }
    val sessions = root.array("history").objects {
        Session(it.label("id"), it.string("dayId"), it.label("name"),
            it.getLong("finished").also { time -> require(time > 0) },
            it.number("seconds", 1), it.number("meters"), it.number("gpsSeconds"),
            if (it.isNull("reps")) null else it.number("reps"))
    }
    return Backup(days, exercises, sessions)
}

private fun <T> List<T>.arrayOfObjects(build: JSONObject.(T) -> Unit): JSONArray =
    JSONArray().also { array -> forEach { array.put(JSONObject().apply { build(it) }) } }

fun encodeDays(days: List<WorkoutDay>) = days.arrayOfObjects { day ->
    put("id", day.id)
    put("name", day.name)
    put("routines", day.routines.arrayOfObjects {
        put("id", it.id)
        put("name", it.name)
        put("work", it.work)
        put("rest", it.rest)
        put("rounds", it.rounds)
    })
}

fun Backup.encode(): String = JSONObject().apply {
    put("days", encodeDays(days))
    put("custom_exercises", exercises.arrayOfObjects {
        put("name", it.name)
        put("category", it.category)
        put("description", it.description)
        put("focus", it.focus)
    })
    put("history", history.arrayOfObjects {
        put("id", it.id)
        put("dayId", it.dayId)
        put("name", it.name)
        put("finished", it.finished)
        put("seconds", it.seconds)
        put("meters", it.meters)
        put("gpsSeconds", it.gpsSeconds)
        put("reps", it.reps)
    })
}.toString()

fun Backup.additions(existing: List<WorkoutDay>, catalog: List<Exercise>): Backup {
    val ids = existing.mapTo(mutableSetOf()) { it.id }
    fun Exercise.key() = category.trim().lowercase() to name.trim().lowercase()
    val keys = catalog.mapTo(mutableSetOf()) { it.key() }
    return copy(days = days.filter { ids.add(it.id) }, exercises = exercises.filter { keys.add(it.key()) })
}

// Only the old SharedPreferences array used the permissive 1.0.15 format.
// Keep the original text untouched and generate stable keys even before a first save.
internal fun decodeLegacyDays(text: String, unnamed: String): List<WorkoutDay> {
    fun JSONArray.withKeys(): List<Pair<String, JSONObject>> {
        val entries = objects { it }
        val reserved = entries.mapTo(mutableSetOf()) { it.optString("id") }
        val seen = mutableSetOf<String>()
        return entries.mapIndexed { index, item ->
            val old = item.optString("id")
            val id = if (old.isNotBlank() && seen.add(old)) old else {
                var replacement = "legacy-$index"
                while (!reserved.add(replacement)) replacement += "-"
                replacement
            }
            id to item
        }
    }

    return JSONArray(text).withKeys().map { (id, day) ->
        val routines = day.array("routines").withKeys().map { (key, item) ->
            Routine(key, item.optString("name").ifBlank { unnamed },
                item.getInt("work").coerceAtLeast(1),
                item.getInt("rest").coerceAtLeast(0),
                item.getInt("rounds").coerceAtLeast(1))
        }
        WorkoutDay(id, day.optString("name").ifBlank { unnamed }, routines.toMutableList())
    }
}
