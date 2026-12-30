package com.example.tabataki

import android.content.Context
import androidx.room.withTransaction
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class Routine(val id: String, var name: String, var work: Int, var rest: Int, var rounds: Int)
data class WorkoutDay(val id: String, var name: String, val routines: MutableList<Routine>)

data class ImportResult(val added: Int, val next: WorkoutDay?)

class RoutineRepository(context: Context, private val scope: CoroutineScope) {
    private val db = TabatakiDatabase.getDatabase(context)
    private val dao = db.trainingDao()
    private val lock = Mutex()
    private val days = MutableStateFlow<List<WorkoutDay>>(emptyList())
    val daysFlow: StateFlow<List<WorkoutDay>> = days
    val ready = MutableStateFlow(false)
    val failed = MutableStateFlow(false)

    private val legacy = context.getSharedPreferences("tabataki_routines", Context.MODE_PRIVATE)

    private fun legacyText() = legacy.getString("workout_days_json", null)

    suspend fun exportRawPlan(): String = lock.withLock {
        withContext(Dispatchers.IO) { checkNotNull(dao.plan() ?: legacyText()) }
    }

    init {
        scope.launch {
            try {
                days.value = withContext(Dispatchers.IO) {
                    val stored = dao.plan()
                    if (stored != null) {
                        decodeBackup(stored).days
                    } else {
                        val unnamed = if (java.util.Locale.getDefault().language == "de") "Unbenannt" else "Unnamed"
                        decodeLegacyDays(legacyText() ?: "[]", unnamed)
                    }
                }
                ready.value = true
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                failed.value = true
            }
        }
    }

    // A single SQLite TEXT cell must fit in the Android cursor window.
    private fun planForStorage(snapshot: List<WorkoutDay>): Plan {
        val json = encodeDays(snapshot).toString()
        require(json.toByteArray().size <= 1_500_000)
        return Plan(json = json)
    }

    fun getDays() = days.value.toMutableList()

    fun saveDays(updated: List<WorkoutDay>) {
        if (!ready.value) return
        val snapshot = updated.toList()
        days.value = snapshot
        scope.launch {
            lock.withLock {
                try {
                    withContext(Dispatchers.IO) { dao.save(planForStorage(snapshot)) }
                } catch (e: Exception) {
                    if (e is CancellationException) throw e
                    failed.value = true
                    ready.value = false
                }
            }
        }
    }

    suspend fun exportToJson() = lock.withLock {
        withContext(Dispatchers.IO) {
            db.withTransaction {
                Backup(days.value, db.exerciseDao().snapshot().filter { it.isCustom },
                    dao.sessions()).encode()
            }
        }
    }

    suspend fun importFromJson(json: String): ImportResult {
        check(ready.value)
        ready.value = false
        try {
            return lock.withLock {
                check(!failed.value)
                val backup = withContext(Dispatchers.IO) { decodeBackup(json) }
                // A tab switch must not leave the in-memory plan stale after commit.
                withContext(NonCancellable) {
                    val (merged, summary) = db.withTransaction {
                        val catalog = db.exerciseDao()
                        val extra = backup.additions(days.value, catalog.snapshot())
                        val result = days.value + extra.days
                        dao.save(planForStorage(result))
                        catalog.insertExercises(extra.exercises)
                        val inserted = dao.add(extra.history).count { it != -1L }
                        val next = progress(result, dao.sessions())?.next
                        result to ImportResult(extra.days.size + extra.exercises.size + inserted, next)
                    }
                    days.value = merged
                    summary
                }
            }
        } finally {
            ready.value = !failed.value
        }
    }
}
