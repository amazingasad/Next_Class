package com.example.nextclass.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.border
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nextclass.R
import com.example.nextclass.domain.model.Course
import com.example.nextclass.domain.model.CourseCodes
import com.example.nextclass.domain.model.FocusSession
import com.example.nextclass.domain.model.StudyEntry
import com.example.nextclass.domain.model.StudyStats
import com.example.nextclass.domain.model.TimeFormat
import com.example.nextclass.ui.components.CourseMark
import com.example.nextclass.ui.components.Hairline
import com.example.nextclass.ui.components.MicroLabel
import com.example.nextclass.ui.components.PillSpacing
import com.example.nextclass.ui.components.PrimaryButton
import com.example.nextclass.ui.components.SecondaryButton
import com.example.nextclass.ui.components.SelectPill
import com.example.nextclass.ui.theme.NcText
import com.example.nextclass.ui.theme.NcTheme
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.util.Locale

private val DURATIONS = listOf(25, 45, 60, 90)
private val Digits = FontFamily.Monospace

@Composable
fun FocusScreen(
    courses: List<Course>,
    focus: FocusSession?,
    studyLog: List<StudyEntry>,
    today: LocalDate,
    onBack: () -> Unit,
    onStart: (String, String, Int) -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onFinish: () -> Unit,
    onDiscard: () -> Unit,
) {
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(focus?.running) {
        while (focus?.running == true) {
            nowMs = System.currentTimeMillis()
            delay(250)
        }
        nowMs = System.currentTimeMillis()
    }
    val left = focus?.leftSec(nowMs) ?: 0
    LaunchedEffect(focus, left <= 0) {
        if (focus != null && focus.running && left <= 0) onFinish()
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 8.dp, end = 20.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
            Text(
                text = "Study timer",
                style = NcText.Headline,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (focus == null) {
                IdlePicker(courses = courses, onStart = onStart)
            } else {
                Running(
                    focus = focus,
                    left = left,
                    onPause = onPause,
                    onResume = onResume,
                    onFinish = onFinish,
                    onDiscard = onDiscard,
                )
            }
            Hairline()
            StudyTotals(studyLog = studyLog, today = today)
        }
    }
}

@Composable
private fun TickRuler(fraction: Float, modifier: Modifier = Modifier) {
    val live = NcTheme.extras.live
    val ink = MaterialTheme.colorScheme.onSurface
    Canvas(
        modifier
            .fillMaxWidth()
            .height(48.dp),
    ) {
        val count = 61
        val step = size.width / (count - 1)
        val filled = fraction.coerceIn(0f, 1f) * (count - 1)
        for (i in 0 until count) {
            val major = i % 5 == 0
            val tickHeight = if (major) size.height else size.height * 0.5f
            val x = i * step
            val done = i <= filled
            val color = when {
                done -> live
                major -> ink.copy(alpha = 0.5f)
                else -> ink.copy(alpha = 0.25f)
            }
            drawLine(
                color = color,
                start = Offset(x, size.height),
                end = Offset(x, size.height - tickHeight),
                strokeWidth = (if (major) 2.dp else 1.dp).toPx(),
                cap = StrokeCap.Butt,
            )
        }
    }
}

@Composable
private fun StepButton(label: String, enabled: Boolean, onClick: () -> Unit) {
    val line = NcTheme.extras.hairline
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(6.dp))
            .border(1.dp, line, RoundedCornerShape(6.dp))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = NcText.Title.copy(fontSize = 22.sp),
            color = if (enabled) MaterialTheme.colorScheme.onSurface else NcTheme.extras.muted.copy(alpha = 0.4f),
        )
    }
}

@Composable
private fun IdlePicker(courses: List<Course>, onStart: (String, String, Int) -> Unit) {
    var pickedKey by rememberSaveable { mutableStateOf("") }
    var minutes by rememberSaveable { mutableStateOf(45) }
    val picked = courses.firstOrNull { it.key == pickedKey } ?: courses.firstOrNull()

    if (courses.isEmpty()) {
        Text(
            text = "Import a routine first, then your courses appear here.",
            style = NcText.Body,
            color = MaterialTheme.colorScheme.onSurface,
        )
        return
    }

    MicroLabel("Length")
    Row(verticalAlignment = Alignment.CenterVertically) {
        StepButton(label = "\u2212", enabled = minutes > 5, onClick = { minutes = (minutes - 5).coerceAtLeast(5) })
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = minutes.toString(),
                style = NcText.Display.copy(
                    fontFamily = Digits,
                    fontSize = 84.sp,
                    lineHeight = 88.sp,
                    letterSpacing = (-3).sp,
                    fontWeight = FontWeight.Medium,
                    fontFeatureSettings = "tnum",
                ),
                color = MaterialTheme.colorScheme.onSurface,
            )
            MicroLabel("minutes")
        }
        StepButton(label = "+", enabled = minutes < 180, onClick = { minutes = (minutes + 5).coerceAtMost(180) })
    }
    TickRuler(fraction = minutes / 180f)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = PillSpacing) {
        DURATIONS.forEach { option ->
            SelectPill(
                label = "$option",
                selected = minutes == option,
                onClick = { minutes = option },
                modifier = Modifier.weight(1f),
            )
        }
    }

    Spacer(Modifier.height(4.dp))
    MicroLabel("Course")
    Column {
        courses.forEachIndexed { index, course ->
            val selected = picked?.key == course.key
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { pickedKey = course.key }
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .width(3.dp)
                        .height(28.dp)
                        .background(if (selected) NcTheme.extras.live else Color.Transparent),
                )
                Spacer(Modifier.width(12.dp))
                CourseMark(key = course.key)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = CourseCodes.pretty(course.code),
                        style = NcText.Title.copy(fontFamily = Digits, fontSize = 15.sp),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (course.title.isNotBlank()) {
                        Text(
                            text = course.title,
                            style = NcText.Body,
                            color = NcTheme.extras.muted,
                            maxLines = 1,
                        )
                    }
                }
            }
            if (index < courses.lastIndex) Hairline()
        }
    }
    Spacer(Modifier.height(4.dp))
    PrimaryButton(
        text = "Start $minutes minutes",
        enabled = picked != null,
        onClick = { picked?.let { onStart(it.key, CourseCodes.pretty(it.code), minutes) } },
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun Running(
    focus: FocusSession,
    left: Int,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onFinish: () -> Unit,
    onDiscard: () -> Unit,
) {
    val fraction = if (focus.totalSec == 0) 0f else 1f - left.toFloat() / focus.totalSec
    val doneMin = ((focus.totalSec - left) / 60).coerceAtLeast(0)
    Row(verticalAlignment = Alignment.CenterVertically) {
        CourseMark(key = focus.courseKey)
        Spacer(Modifier.width(10.dp))
        MicroLabel(
            text = focus.courseCode + if (focus.running) "" else "  Paused",
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
    Spacer(Modifier.height(12.dp))
    Text(
        text = clockText(left),
        style = NcText.Display.copy(
            fontFamily = Digits,
            fontSize = 88.sp,
            lineHeight = 92.sp,
            letterSpacing = (-4).sp,
            fontWeight = FontWeight.Medium,
            fontFeatureSettings = "tnum",
        ),
        color = if (focus.running) NcTheme.extras.liveText else MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        softWrap = false,
    )
    TickRuler(fraction = fraction)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
            text = "$doneMin of ${focus.totalSec / 60} min",
            style = NcText.Time,
            color = NcTheme.extras.muted,
        )
        Text(
            text = if (focus.running) "Running" else "Paused",
            style = NcText.Time,
            color = if (focus.running) NcTheme.extras.liveText else NcTheme.extras.muted,
        )
    }
    Spacer(Modifier.height(8.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = PillSpacing) {
        SecondaryButton(
            text = if (focus.running) "Pause" else "Resume",
            onClick = if (focus.running) onPause else onResume,
            modifier = Modifier.weight(1f),
        )
        PrimaryButton(
            text = "Finish",
            onClick = onFinish,
            modifier = Modifier.weight(1f),
        )
    }
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onDiscard)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        MicroLabel("Discard without saving")
    }
}

@Composable
private fun StudyTotals(studyLog: List<StudyEntry>, today: LocalDate) {
    val weekStart = today.minusDays(6).toString()
    val week = studyLog.filter { it.date >= weekStart }
    val todayMinutes = studyLog.filter { it.date == today.toString() }.sumOf { it.minutes }
    val weekMinutes = StudyStats.total(week)
    val perCourse = StudyStats.perCourse(week)
    val top = perCourse.firstOrNull()?.second ?: 1
    val days = (6 downTo 0).map { today.minusDays(it.toLong()) }
    val perDay = days.map { day -> studyLog.filter { it.date == day.toString() }.sumOf { it.minutes } }
    val maxDay = (perDay.maxOrNull() ?: 0).coerceAtLeast(1)
    val live = NcTheme.extras.live
    val ink = MaterialTheme.colorScheme.onSurface

    MicroLabel("Logged")
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(32.dp)) {
        Column {
            Text(
                text = TimeFormat.duration(todayMinutes),
                style = NcText.Headline.copy(fontFamily = Digits, fontSize = 24.sp, fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurface,
            )
            MicroLabel("Today")
        }
        Column {
            Text(
                text = TimeFormat.duration(weekMinutes),
                style = NcText.Headline.copy(fontFamily = Digits, fontSize = 24.sp, fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurface,
            )
            MicroLabel("Last 7 days")
        }
    }

    Canvas(
        Modifier
            .fillMaxWidth()
            .height(72.dp),
    ) {
        val slot = size.width / days.size
        val barWidth = slot * 0.34f
        perDay.forEachIndexed { index, minutes ->
            val h = if (minutes == 0) 2.dp.toPx() else (size.height * minutes / maxDay).coerceAtLeast(3.dp.toPx())
            val x = slot * index + slot / 2f
            drawLine(
                color = if (index == days.lastIndex) live else ink.copy(alpha = if (minutes == 0) 0.2f else 0.75f),
                start = Offset(x, size.height),
                end = Offset(x, size.height - h),
                strokeWidth = barWidth,
                cap = StrokeCap.Butt,
            )
        }
    }
    Row(Modifier.fillMaxWidth()) {
        days.forEach { day ->
            Text(
                text = day.dayOfWeek.getDisplayName(java.time.format.TextStyle.NARROW, Locale.US),
                style = NcText.Micro,
                color = NcTheme.extras.muted,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier.weight(1f),
            )
        }
    }

    if (perCourse.isEmpty()) {
        Text(
            text = "Nothing logged yet. Finished sessions show up here by course.",
            style = NcText.Body,
            color = NcTheme.extras.muted,
        )
    }
    perCourse.forEach { (code, minutes) ->
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(code, style = NcText.Title.copy(fontFamily = Digits, fontSize = 14.sp), color = MaterialTheme.colorScheme.onSurface)
                Text(
                    text = TimeFormat.duration(minutes),
                    style = NcText.Time,
                    color = NcTheme.extras.muted,
                )
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(NcTheme.extras.hairline),
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(minutes.toFloat() / top)
                        .height(2.dp)
                        .background(MaterialTheme.colorScheme.onSurface),
                )
            }
        }
    }
}

private fun clockText(totalSec: Int): String {
    val h = totalSec / 3600
    val m = (totalSec % 3600) / 60
    val s = totalSec % 60
    return if (h > 0) String.format(Locale.US, "%d:%02d:%02d", h, m, s)
    else String.format(Locale.US, "%02d:%02d", m, s)
}
