package com.example.tabataki

import android.content.Context
import androidx.room.withTransaction
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class Routine(val id: String, var name: String, var work: Int, var rest: Int, var rounds: Int)
data class WorkoutDay(val id: String, var name: String, val routines: MutableList<Routine>)

class RoutineRepository(context: Context, private val scope: CoroutineScope) {
    private val db = TabatakiDatabase.getDatabase(context)
    private val dao = db.trainingDao()
    private val lock = Mutex()
    private val days = MutableStateFlow<List<WorkoutDay>>(emptyList())
    val daysFlow: StateFlow<List<WorkoutDay>> = days
    val ready = MutableStateFlow(false)
    val failed = MutableStateFlow(false)

    init {
        scope.launch {
            try {
                days.value = withContext(Dispatchers.IO) {
                    val stored = dao.plan() ?: context.getSharedPreferences("tabataki_routines", Context.MODE_PRIVATE)
                        .getString("workout_days_json", "[]") ?: "[]"
                    decodeBackup(stored).days.distinctBy { it.id }
                }
                ready.value = true
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                failed.value = true
            }
        }
    }

    fun getDays() = days.value.toMutableList()

    fun saveDays(updated: List<WorkoutDay>) {
        if (!ready.value) return
        val snapshot = updated.toList()
        days.value = snapshot
        scope.launch {
            lock.withLock {
                try {
                    withContext(Dispatchers.IO) { dao.save(Plan(json = encodeDays(snapshot).toString())) }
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

    suspend fun importFromJson(json: String): Int {
        check(ready.value)
        ready.value = false
        try {
            return lock.withLock {
                check(!failed.value)
                val (merged, count) = withContext(Dispatchers.IO) {
                    val backup = decodeBackup(json)
                    db.withTransaction {
                        val catalog = db.exerciseDao()
                        val extra = backup.additions(days.value, catalog.snapshot())
                        val result = days.value + extra.days
                        dao.save(Plan(json = encodeDays(result).toString()))
                        catalog.insertExercises(extra.exercises)
                        val inserted = dao.add(extra.history).count { it != -1L }
                        result to (extra.days.size + extra.exercises.size + inserted)
                    }
                }
                days.value = merged
                count
            }
        } finally {
            ready.value = !failed.value
        }
    }
}
