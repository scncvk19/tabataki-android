package com.example.tabataki

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.platform.LocalView
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

@Composable
fun TabataMainScreen(tabataState: TabataState) {
    val state = tabataState.currentState

    val view = LocalView.current
    DisposableEffect(view, state, tabataState.isPaused) {
        val old = view.keepScreenOn
        view.keepScreenOn = !tabataState.isPaused && state != TimerState.IDLE && state != TimerState.DONE
        onDispose { view.keepScreenOn = old }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        when (state) {
            TimerState.IDLE, TimerState.DONE -> SettingsScreen(tabataState)
            else -> ActiveTimerScreen(tabataState)
        }
    }
}

@Composable
fun SettingsScreen(tabataState: TabataState) {
    val lang = tabataState.appLang
    fun str(key: String) = AppStrings.get(lang, key)

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(str("lang"), color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.width(8.dp))
            var langExpanded by remember { mutableStateOf(false) }
            Box {
                Button(
                    onClick = { langExpanded = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                ) { Text(lang.name + " ▼") }
                DropdownMenu(
                    expanded = langExpanded,
                    onDismissRequest = { langExpanded = false },
                    modifier = Modifier.background(MaterialTheme.colorScheme.surface)
                ) {
                    Language.entries.forEach { language ->
                        DropdownMenuItem(
                            text = { Text(language.name, color = MaterialTheme.colorScheme.onSurface) },
                            onClick = {
                                tabataState.setLanguage(language)
                                langExpanded = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(str("timer"), fontSize = 36.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
        if (tabataState.currentState == TimerState.DONE) {
            Text(lang.text("done"))
        }
        PlanShortcut(tabataState)
        CoachControls(tabataState)
        Button(
            onClick = { tabataState.startTimer() },
            modifier = Modifier.fillMaxWidth().height(62.dp),
            enabled = tabataState.isManualMode || tabataState.activePlaylist.isNotEmpty()
        ) { Text(str("start"), fontSize = 26.sp, fontWeight = FontWeight.Bold) }
        Spacer(Modifier.height(12.dp))

        if (tabataState.isManualMode) {
            TimeNumberSelector(str("work"), tabataState.manualWorkTime, lang) { tabataState.manualWorkTime = it }
            Spacer(modifier = Modifier.height(16.dp))
            TimeNumberSelector(str("rest"), tabataState.manualRestTime, lang) { tabataState.manualRestTime = it }
            Spacer(modifier = Modifier.height(16.dp))
            NumberSelector(str("rounds"), tabataState.manualTotalRounds) { tabataState.manualTotalRounds = it }
        } else {
            Card(
                modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(tabataState.activeDayName.ifBlank { " " }, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("${str("total_ex")} ${tabataState.activePlaylist.size}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                    LazyColumn {
                        itemsIndexed(tabataState.activePlaylist) { index, routine ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("${index + 1}. ${ExerciseTexts.name(lang, routine.name, tabataState.exercises)}", fontSize = 16.sp, fontWeight = FontWeight.Medium)
                                Text("${routine.work} ${str("unit_s")} / ${routine.rest} ${str("unit_s")}", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        if (!tabataState.isManualMode) {
            OutlinedButton(
                onClick = { tabataState.setManualMode() },
                modifier = Modifier.fillMaxWidth(0.8f).height(48.dp)
            ) { Text(str("switch_manual")) }
            Spacer(modifier = Modifier.height(12.dp))
        }

        val context = LocalContext.current
        OutlinedButton(
            onClick = {
                runCatching {
                    context.startActivity(
                        Intent.createChooser(
                            Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/scncvk19/tabataki-android/issues")),
                            str("feedback")
                        )
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(0.8f).height(48.dp)
        ) { Text(str("feedback")) }


    }
}

@Composable
fun ActiveTimerScreen(tabataState: TabataState) {
    val lang = tabataState.appLang
    fun str(key: String) = AppStrings.get(lang, key)
    val state = tabataState.currentState

    val (bgColor, textColor, label) = when (state) {
        TimerState.PREPARE -> Triple(Color(0xFFC3B091), Color(0xFF1E2019), str("prepare"))
        TimerState.WORK -> Triple(Color(0xFF4A5D23), Color.White, str("work_phase"))
        TimerState.REST -> Triple(Color(0xFF704214), Color.White, str("rest_phase"))
        else -> Triple(MaterialTheme.colorScheme.background, MaterialTheme.colorScheme.onBackground, " ")
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxWidth().weight(1.8f).background(bgColor).verticalScroll(rememberScrollState()).padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(tabataState.displayName.ifEmpty { " " }, fontSize = 25.sp, color = textColor, fontWeight = FontWeight.Black)
            Spacer(modifier = Modifier.height(16.dp))
            Text("${str("round")} ${tabataState.currentRound} / ${tabataState.currentTotalRounds}", fontSize = 24.sp, color = textColor, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            Text(if (tabataState.isPaused) str("pause") else label, fontSize = 34.sp, color = textColor, fontWeight = FontWeight.Black)
            Text(
                text = String.format(Locale.US, "%02d:%02d", tabataState.timeLeft / 60, tabataState.timeLeft % 60),
                fontSize = 72.sp,
                color = textColor,
                fontWeight = FontWeight.Light
            )
            if (tabataState.backgroundFailed) {
                Text(lang.text("keep_open"), color = textColor)
            }
            tabataState.run?.let { run ->
                Text(when {
                    run.unavailable -> lang.text("gps_unavailable")
                    run.measuring && run.meters == 0f -> lang.text("gps_waiting")
                    else -> distance(run.meters, lang)
                }, color = textColor)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Button(onClick = { tabataState.togglePause() }) {
                    Text(if (tabataState.isPaused) str("resume") else str("pause"), fontSize = 20.sp)
                }
                Button(onClick = { tabataState.stopTimer() }) {
                    Text(str("stop"), fontSize = 20.sp)
                }
            }
        }

        if (!tabataState.isManualMode) {
            Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(12.dp)) {
                val index = tabataState.currentRoutineIndex
                val list = tabataState.activePlaylist
                Text("${index + 1} / ${list.size}   " + (list.getOrNull(index + 1)?.let {
                    lang.text("next") + ExerciseTexts.name(lang, it.name, tabataState.exercises)
                } ?: lang.text("last_exercise")), color = MaterialTheme.colorScheme.primary)
                val guide = ExerciseTexts.guide(lang, tabataState.currentRoutineName, tabataState.exercises)
                MovementGuide(tabataState.currentRoutineName, guide)
                Text(guide)
            }
        }
    }
}

@Composable
fun NumberSelector(label: String, value: Int, onValueChange: (Int) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                FilledIconButton(onClick = { if (value > 1) onValueChange(value - 1) }) { Text("-") }
                var textValue by remember(value) { mutableStateOf(value.toString()) }
                BasicTextField(
                    value = textValue,
                    onValueChange = { raw ->
                        val filtered = raw.filter(Char::isDigit).take(3)
                        textValue = filtered
                        filtered.toIntOrNull()?.let { onValueChange(it.coerceAtLeast(1)) }
                    },
                    textStyle = TextStyle(fontSize = 32.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.width(IntrinsicSize.Min).defaultMinSize(minWidth = 56.dp)
                )
                FilledIconButton(onClick = { onValueChange(value + 1) }) { Text("+") }
            }
        }
    }
}

@Composable
fun TimeNumberSelector(label: String, totalSeconds: Int, lang: Language, onValueChange: (Int) -> Unit) {
    var useMinutes by remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf(false) }
    val displayValue = if (useMinutes) totalSeconds / 60 else totalSeconds

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.width(8.dp))
                Box {
                    TextButton(onClick = { expanded = true }) {
                        Text(if (useMinutes) AppStrings.get(lang, "in_min") else AppStrings.get(lang, "in_sec"))
                    }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        DropdownMenuItem(text = { Text(AppStrings.get(lang, "sec")) }, onClick = { useMinutes = false; expanded = false })
                        DropdownMenuItem(text = { Text(AppStrings.get(lang, "min")) }, onClick = {
                            useMinutes = true
                            if (totalSeconds < 60) onValueChange(60)
                            expanded = false
                        })
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                FilledIconButton(onClick = {
                    val step = if (useMinutes) 60 else 1
                    onValueChange((totalSeconds - step).coerceAtLeast(step))
                }) { Text("-") }

                var textValue by remember(displayValue) { mutableStateOf(displayValue.toString()) }
                BasicTextField(
                    value = textValue,
                    onValueChange = { raw ->
                        val filtered = raw.filter(Char::isDigit).take(4)
                        textValue = filtered
                        filtered.toIntOrNull()?.let { parsed ->
                            onValueChange(if (useMinutes) parsed.coerceAtLeast(1) * 60 else parsed.coerceAtLeast(1))
                        }
                    },
                    textStyle = TextStyle(fontSize = 32.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.width(IntrinsicSize.Min).defaultMinSize(minWidth = 56.dp)
                )

                FilledIconButton(onClick = { onValueChange(totalSeconds + if (useMinutes) 60 else 1) }) { Text("+") }
            }
        }
    }
}
