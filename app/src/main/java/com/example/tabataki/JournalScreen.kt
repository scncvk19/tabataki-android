package com.example.tabataki

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.text.DateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

private fun duration(seconds: Int) = String.format(Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60)

fun distance(meters: Float, lang: Language) =
    String.format(Locale.getDefault(), "%.2f ", meters / 1000) + lang.text("unit_km")

@Composable
fun PlanShortcut(state: TabataState) {
    val days by state.plans.daysFlow.collectAsState()
    val history by state.journal.observe().collectAsState(initial = null)
    val lang = state.appLang
    val ready by state.plans.ready.collectAsState()
    val open = rememberPlanImport(state.plans, lang) {
        if (state.currentState == TimerState.IDLE || state.currentState == TimerState.DONE) {
            state.applyPlaylist(it)
        }
    }
    if (days.isEmpty() && ready) {
        OutlinedButton(onClick = { open.launch("application/json") }) {
            Text(lang.text("open_plan"))
        }
        return
    }
    val plan = remember(days, history) { history?.let { progress(days, it) } } ?: return
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(lang.text("plan") + "   ${plan.count} / ${plan.total}",
                style = MaterialTheme.typography.titleMedium)
            LinearProgressIndicator(progress = { plan.count.toFloat() / plan.total }, modifier = Modifier.fillMaxWidth())
            val next = plan.next
            when {
                next == null -> Text(lang.text("plan_done"))
                state.dayId == next.id -> Text(next.name)
                else -> Button(onClick = { state.applyPlaylist(next) }) {
                    Text(lang.text("continue_with") + next.name)
                }
            }
        }
    }
}

@Composable
fun CoachControls(state: TabataState) {
    val lang = state.appLang
    val context = LocalContext.current
    var denied by remember { mutableStateOf(false) }
    val request = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        state.gps = context.preciseLocation()
        denied = !state.gps
    }
    Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
        Checkbox(state.speech, state::changeSpeech)
        Text(lang.text("voice"))
        Spacer(Modifier.weight(1f))
        Checkbox(state.gps, { enabled ->
            denied = false
            if (enabled && !context.preciseLocation()) {
                request.launch(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION))
            } else state.gps = enabled
        })
        Text(lang.text("gps_run"))
    }
    if (denied) Text(lang.text("gps_denied"))
    if (state.speech && state.coach.unavailable) Text(lang.text("voice_unavailable"))
    if (state.saveFailed) Text(lang.text("history_not_saved"))
}

private fun trend(values: List<Int>, format: (Int) -> String): String =
    values.take(5).reversed().joinToString(" → ") { format(it) }

@Composable
fun JournalScreen(state: TabataState) {
    val history by state.journal.observe().collectAsState(initial = emptyList())
    val lang = state.appLang
    val perKm = lang.text("unit_min") + "/" + lang.text("unit_km")
    val scope = rememberCoroutineScope()
    var edit by remember { mutableStateOf<Session?>(null) }
    var remove by remember { mutableStateOf<Session?>(null) }
    var error by remember { mutableStateOf(false) }
    val date = remember { DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT) }
    fun change(action: suspend () -> Unit) {
        scope.launch { error = runCatching { action() }.isFailure }
    }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text(lang.text("progress"), style = MaterialTheme.typography.headlineMedium)
            Text(lang.text("sessions") + history.size +
                "  ·  ${history.sumOf { it.seconds.toLong() } / 60} " + lang.text("unit_min"))
            val runs = history.filter { it.pace != null }
            val reps = history.mapNotNull { it.reps }
            if (runs.isNotEmpty()) {
                Text(lang.text("latest_runs"), color = MaterialTheme.colorScheme.primary)
                Text(trend(runs.map { it.meters }) { distance(it.toFloat(), lang) })
                Text(trend(runs.mapNotNull { it.pace }, ::duration) + " $perKm")
            }
            if (reps.isNotEmpty()) {
                Text(lang.text("first_set"), color = MaterialTheme.colorScheme.primary)
                Text(trend(reps) { it.toString() })
            }
            if (history.isEmpty()) Text(lang.text("history_empty"))
            if (error) Text(lang.text("save_failed"))
        }
        items(history, key = { it.id }) { session ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text(date.format(Date(session.finished)), style = MaterialTheme.typography.labelLarge)
                    Text(session.name, style = MaterialTheme.typography.titleLarge)
                    Text(duration(session.seconds) + " " + lang.text("unit_min"))
                    if (session.gpsSeconds > 0) Text(if (session.meters == 0)
                        lang.text("no_distance")
                        else distance(session.meters.toFloat(), lang) + " · " + duration(session.gpsSeconds) +
                            " ${lang.text("unit_min")}" + (session.pace?.let { " · ${duration(it)} $perKm" } ?: ""))
                    Row {
                        TextButton(onClick = { edit = session }) {
                            Text(lang.text("squats") + "  " + (session.reps?.toString() ?: "+"))
                        }
                        TextButton(onClick = { remove = session }) { Text(lang.text("delete")) }
                    }
                }
            }
        }
    }
    edit?.let { session ->
        var value by remember(session.id) { mutableStateOf(session.reps?.toString().orEmpty()) }
        AlertDialog(onDismissRequest = { edit = null },
            title = { Text(lang.text("first_set")) },
            text = { OutlinedTextField(value, { value = it.filter(Char::isDigit).take(4) },
                singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)) },
            confirmButton = { TextButton(onClick = {
                change { state.journal.recordReps(session.id, value.toIntOrNull()) }
                edit = null
            }) { Text(AppStrings.get(lang, "save")) } })
    }
    remove?.let { session ->
        AlertDialog(onDismissRequest = { remove = null },
            title = { Text(lang.text("delete_entry")) },
            text = { Text(session.name + "\n" + lang.text("delete_entry_text")) },
            dismissButton = { TextButton(onClick = { remove = null }) { Text(AppStrings.get(lang, "cancel")) } },
            confirmButton = { TextButton(onClick = {
                change { state.journal.remove(session.id) }
                remove = null
            }) { Text(lang.text("delete")) } })
    }
}
