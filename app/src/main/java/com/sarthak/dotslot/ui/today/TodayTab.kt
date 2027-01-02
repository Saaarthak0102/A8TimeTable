package com.sarthak.dotslot.ui.today

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarthak.dotslot.data.ScheduleData
import com.sarthak.dotslot.data.ScheduleEntry
import com.sarthak.dotslot.domain.WidgetMode
import com.sarthak.dotslot.domain.WidgetState
import com.sarthak.dotslot.domain.WidgetStateResolver
import com.sarthak.dotslot.ui.theme.DotSlotColors
import com.sarthak.dotslot.ui.theme.DotoFont
import com.sarthak.dotslot.ui.theme.InstrumentSerifFont
import com.sarthak.dotslot.ui.theme.SpaceGroteskFont
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

@Composable
fun TodayTab(
    profileLabel: String,
    data: ScheduleData,
    now: LocalDateTime
) {
    val state = remember(data, now.minute, now.hour, now.toLocalDate()) {
        WidgetStateResolver.resolve(data, now)
    }
    val today = now.toLocalDate()
    val entries = data.allEntriesFor(today.dayOfWeek)
    var expandedIdx by remember(today) { mutableStateOf<Int?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header: day + clock
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "DOTSLOT · ${profileLabel.uppercase()}",
                        fontFamily = DotoFont,
                        fontSize = 11.5.sp,
                        letterSpacing = 1.4.sp,
                        color = DotSlotColors.TextSecondary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = today.dayOfWeek.name,
                        fontFamily = DotoFont,
                        fontSize = 28.sp,
                        color = DotSlotColors.TextPrimary
                    )
                    Text(
                        text = today.format(DateTimeFormatter.ofPattern("d MMM yyyy")),
                        fontFamily = SpaceGroteskFont,
                        fontSize = 13.sp,
                        color = DotSlotColors.TextSecondary
                    )
                }
                Text(
                    text = now.format(DateTimeFormatter.ofPattern("h:mm")),
                    fontFamily = DotoFont,
                    fontSize = 28.sp,
                    color = DotSlotColors.TextPrimary
                )
            }
        }

        // Dotted 8 AM - 5 PM progress strip
        item {
            DottedProgressStrip(now = now, classes = data.classesFor(today.dayOfWeek), date = today)
        }

        // Live / Upcoming Hero Card (matches widget style)
        item {
            HeroStatusCard(state = state, now = now)
        }

        // Today list header
        item {
            val classCount = entries.count { it.isClass }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "TODAY",
                    fontFamily = DotoFont,
                    fontSize = 12.sp,
                    letterSpacing = 1.6.sp,
                    color = DotSlotColors.TextSecondary
                )
                Text(
                    text = "$classCount class${if (classCount == 1) "" else "es"}",
                    fontFamily = SpaceGroteskFont,
                    fontSize = 12.5.sp,
                    color = DotSlotColors.TextSecondary
                )
            }
        }

        if (entries.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(DotSlotColors.Card)
                        .padding(vertical = 32.dp, horizontal = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No classes today",
                        fontFamily = InstrumentSerifFont,
                        fontSize = 26.sp,
                        color = DotSlotColors.TextPrimary
                    )
                }
            }
        } else {
            entries.forEachIndexed { idx, entry ->
                if (idx > 0) {
                    val prev = entries[idx - 1]
                    val gap = entry.start - prev.end
                    if (gap >= 1.0) {
                        item(key = "gap_$idx") {
                            val hrs = if (gap % 1.0 == 0.0) {
                                val h = gap.toInt()
                                "$h hr${if (h > 1) "s" else ""}"
                            } else {
                                "${(gap * 60).roundToInt()} min"
                            }
                            DotGapDivider(label = "$hrs free")
                        }
                    }
                }
                item(key = "entry_${idx}_${entry.start}") {
                    DayEntryCard(
                        data = data,
                        entry = entry,
                        date = today,
                        now = now,
                        isExpanded = expandedIdx == idx,
                        onClick = {
                            if (entry.isClass) {
                                expandedIdx = if (expandedIdx == idx) null else idx
                            }
                        }
                    )
                }
            }
        }

        item { Spacer(Modifier.height(10.dp)) }
    }
}

@Composable
private fun HeroStatusCard(
    state: WidgetState,
    now: LocalDateTime
) {
    val countdown = state.countdownTarget?.let { target ->
        if (target.isAfter(now)) {
            val sec = Duration.between(now, target).seconds.coerceAtLeast(0)
            val h = sec / 3600
            val m = (sec % 3600) / 60
            val s = sec % 60
            val fmt = if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%d:%02d".format(m, s)
            if (state.mode == WidgetMode.LIVE) "$fmt left" else "in $fmt"
        } else null
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(DotSlotColors.Card)
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (state.showLiveDot) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(DotSlotColors.AccentRed)
                )
                Spacer(Modifier.width(7.dp))
            }
            Text(
                text = state.header,
                fontFamily = DotoFont,
                fontSize = 12.sp,
                letterSpacing = 1.4.sp,
                color = DotSlotColors.TextSecondary,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (countdown != null) {
                Text(
                    text = countdown,
                    fontFamily = SpaceGroteskFont,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.5.sp,
                    color = DotSlotColors.TextSecondary
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        Text(
            text = state.subject,
            fontFamily = InstrumentSerifFont,
            fontSize = 32.sp,
            color = DotSlotColors.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = state.details,
            fontFamily = SpaceGroteskFont,
            fontSize = 13.5.sp,
            color = DotSlotColors.TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(Modifier.height(14.dp))
        HorizontalDivider(thickness = 1.dp, color = DotSlotColors.Divider)
        Spacer(Modifier.height(11.dp))
        Text(
            text = state.bottomLine,
            fontFamily = SpaceGroteskFont,
            fontWeight = FontWeight.Medium,
            fontSize = 12.5.sp,
            color = DotSlotColors.TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DottedProgressStrip(
    now: LocalDateTime,
    classes: List<ScheduleEntry>,
    date: LocalDate
) {
    val startHour = 8f
    val endHour = 17f
    val totalDots = 28
    val nowH = now.hour + now.minute / 60f
    val currentDot = (((nowH - startHour) / (endHour - startHour)) * (totalDots - 1))
        .roundToInt()
        .coerceIn(-1, totalDots)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(DotSlotColors.CardSubtle)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(16.dp)
        ) {
            val step = size.width / (totalDots - 1)
            for (i in 0 until totalDots) {
                val h = startHour + (i.toFloat() / (totalDots - 1)) * (endHour - startHour)
                val inClass = classes.any {
                    val s = it.start.toFloat()
                    val e = it.end.toFloat() - 10f / 60f
                    h >= s && h < e
                }
                val isNow = i == currentDot && nowH in startHour..endHour
                val color = when {
                    isNow -> DotSlotColors.AccentRed
                    inClass -> DotSlotColors.TextPrimary
                    else -> DotSlotColors.Divider
                }
                val radius = if (isNow) 5.5.dp.toPx() else if (inClass) 3.5.dp.toPx() else 2.2.dp.toPx()
                drawCircle(
                    color = color,
                    radius = radius,
                    center = Offset(i * step, size.height / 2f)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            listOf("8AM", "11AM", "2PM", "5PM").forEach { mark ->
                Text(
                    text = mark,
                    fontFamily = SpaceGroteskFont,
                    fontSize = 10.sp,
                    color = DotSlotColors.TextMuted
                )
            }
        }
    }
}

@Composable
fun DotGapDivider(label: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("· · ·", fontFamily = SpaceGroteskFont, fontSize = 11.sp, color = DotSlotColors.TextMuted)
        Text(
            text = label,
            fontFamily = SpaceGroteskFont,
            fontSize = 11.5.sp,
            color = DotSlotColors.TextMuted
        )
        Text("· · ·", fontFamily = SpaceGroteskFont, fontSize = 11.sp, color = DotSlotColors.TextMuted)
    }
}

@Composable
fun DayEntryCard(
    data: ScheduleData,
    entry: ScheduleEntry,
    date: LocalDate,
    now: LocalDateTime?,
    isExpanded: Boolean,
    onClick: () -> Unit
) {
    val start = entry.startDateTime(date)
    val end = entry.effectiveEndDateTime(date)
    val isLive = now != null && !now.isBefore(start) && now.isBefore(end) && entry.isClass
    val isPast = now != null && !now.isBefore(end)

    val bg = when {
        !entry.isClass -> DotSlotColors.CardSubtle
        else -> DotSlotColors.Card
    }
    val alpha = if (isPast && !isLive) 0.52f else 1f
    val borderColor = if (isLive) DotSlotColors.AccentRed.copy(alpha = 0.7f) else Color.Transparent

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(bg)
            .border(if (isLive) 1.dp else 0.dp, borderColor, RoundedCornerShape(22.dp))
            .clickable(enabled = entry.isClass, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = if (entry.isClass) 14.dp else 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.width(60.dp)) {
            Text(
                text = WidgetStateResolver.formatTime(start),
                fontFamily = SpaceGroteskFont,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = if (isLive) DotSlotColors.TextPrimary else DotSlotColors.TextSecondary.copy(alpha = alpha)
            )
            Text(
                text = WidgetStateResolver.formatTime(end),
                fontFamily = SpaceGroteskFont,
                fontSize = 12.sp,
                color = DotSlotColors.TextMuted.copy(alpha = alpha)
            )
        }

        if (entry.isClass) {
            val info = data.subjectOrFallback(entry.subj.orEmpty())
            val (room, faculty) = entry.roomAndFaculty()
            val dur = (entry.end - entry.start).roundToInt()

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isLive) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(DotSlotColors.AccentRed)
                        )
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(
                        text = info.short,
                        fontFamily = InstrumentSerifFont,
                        fontSize = 24.sp,
                        color = DotSlotColors.TextPrimary.copy(alpha = alpha),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = listOf(room, faculty, entry.typeLabel)
                        .filter { it.isNotBlank() }
                        .joinToString(" · "),
                    fontFamily = SpaceGroteskFont,
                    fontSize = 12.5.sp,
                    color = DotSlotColors.TextSecondary.copy(alpha = alpha),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (isExpanded) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${info.full} · ${info.code}",
                        fontFamily = SpaceGroteskFont,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.5.sp,
                        color = DotSlotColors.TextPrimary
                    )
                }
            }

            if (dur > 1) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .border(1.dp, DotSlotColors.Divider, CircleShape)
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${dur}H",
                        fontFamily = SpaceGroteskFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = DotSlotColors.TextSecondary
                    )
                }
            }
        } else {
            Text(
                text = (entry.label ?: "Break").uppercase(),
                fontFamily = DotoFont,
                fontSize = 12.sp,
                letterSpacing = 1.4.sp,
                color = DotSlotColors.TextMuted
            )
        }
    }
}
