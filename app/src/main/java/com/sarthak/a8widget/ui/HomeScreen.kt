package com.sarthak.a8widget.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.sarthak.a8widget.ProfilePrefs
import com.sarthak.a8widget.ScheduleData
import com.sarthak.a8widget.ScheduleEntry
import com.sarthak.a8widget.WidgetMode
import com.sarthak.a8widget.WidgetState
import com.sarthak.a8widget.WidgetStateResolver
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.max
import kotlin.math.roundToInt

private val WEEK_DAYS = listOf(
    DayOfWeek.MONDAY,
    DayOfWeek.TUESDAY,
    DayOfWeek.WEDNESDAY,
    DayOfWeek.THURSDAY,
    DayOfWeek.FRIDAY,
    DayOfWeek.SATURDAY
)

private val DAY_SHORT = mapOf(
    DayOfWeek.MONDAY to "MON",
    DayOfWeek.TUESDAY to "TUE",
    DayOfWeek.WEDNESDAY to "WED",
    DayOfWeek.THURSDAY to "THU",
    DayOfWeek.FRIDAY to "FRI",
    DayOfWeek.SATURDAY to "SAT"
)

private enum class HomeTab(val label: String) {
    TODAY("Today"),
    WEEK("Week"),
    SETTINGS("Settings")
}

@Composable
fun HomeScreen(
    profileId: String,
    profileLabel: String,
    data: ScheduleData,
    onSelectProfile: (String) -> Unit,
    onAddWidget: () -> Unit,
    onBatterySettings: () -> Unit,
    onRefreshWidget: () -> Unit,
    onSaveGridImage: () -> Unit
) {
    var tab by remember { mutableStateOf(HomeTab.TODAY) }
    var now by remember { mutableStateOf(LocalDateTime.now()) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1_000L)
            now = LocalDateTime.now()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(A8Colors.Background)
    ) {
        Box(modifier = Modifier.weight(1f)) {
            when (tab) {
                HomeTab.TODAY -> TodayTab(profileLabel = profileLabel, data = data, now = now)
                HomeTab.WEEK -> WeekTab(
                    data = data,
                    now = now,
                    onSaveGridImage = onSaveGridImage
                )
                HomeTab.SETTINGS -> SettingsTab(
                    profileId = profileId,
                    onSelectProfile = onSelectProfile,
                    onAddWidget = onAddWidget,
                    onBatterySettings = onBatterySettings,
                    onRefreshWidget = onRefreshWidget
                )
            }
        }

        // Minimal dark bottom navigation bar
        HorizontalDivider(thickness = 1.dp, color = A8Colors.Divider)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(A8Colors.Background)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            HomeTab.entries.forEach { item ->
                val selected = item == tab
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (selected) A8Colors.TextPrimary else Color.Transparent)
                        .clickable { tab = item }
                        .padding(horizontal = 22.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = item.label,
                        fontFamily = SpaceGroteskFont,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 13.5.sp,
                        color = if (selected) A8Colors.Background else A8Colors.TextSecondary
                    )
                }
            }
        }
    }
}

/* ========================= TODAY TAB ========================= */

@Composable
private fun TodayTab(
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
                        text = "A8 GRID · ${profileLabel.uppercase()}",
                        fontFamily = DotoFont,
                        fontSize = 11.5.sp,
                        letterSpacing = 1.4.sp,
                        color = A8Colors.TextSecondary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = today.dayOfWeek.name,
                        fontFamily = DotoFont,
                        fontSize = 28.sp,
                        color = A8Colors.TextPrimary
                    )
                    Text(
                        text = today.format(DateTimeFormatter.ofPattern("d MMM yyyy")),
                        fontFamily = SpaceGroteskFont,
                        fontSize = 13.sp,
                        color = A8Colors.TextSecondary
                    )
                }
                Text(
                    text = now.format(DateTimeFormatter.ofPattern("h:mm")),
                    fontFamily = DotoFont,
                    fontSize = 28.sp,
                    color = A8Colors.TextPrimary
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
                    color = A8Colors.TextSecondary
                )
                Text(
                    text = "$classCount class${if (classCount == 1) "" else "es"}",
                    fontFamily = SpaceGroteskFont,
                    fontSize = 12.5.sp,
                    color = A8Colors.TextSecondary
                )
            }
        }

        if (entries.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(A8Colors.Card)
                        .padding(vertical = 32.dp, horizontal = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No classes today",
                        fontFamily = InstrumentSerifFont,
                        fontSize = 26.sp,
                        color = A8Colors.TextPrimary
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
            .background(A8Colors.Card)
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
                        .background(A8Colors.AccentRed)
                )
                Spacer(Modifier.width(7.dp))
            }
            Text(
                text = state.header,
                fontFamily = DotoFont,
                fontSize = 12.sp,
                letterSpacing = 1.4.sp,
                color = A8Colors.TextSecondary,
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
                    color = A8Colors.TextSecondary
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        Text(
            text = state.subject,
            fontFamily = InstrumentSerifFont,
            fontSize = 32.sp,
            color = A8Colors.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = state.details,
            fontFamily = SpaceGroteskFont,
            fontSize = 13.5.sp,
            color = A8Colors.TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(Modifier.height(14.dp))
        HorizontalDivider(thickness = 1.dp, color = A8Colors.Divider)
        Spacer(Modifier.height(11.dp))
        Text(
            text = state.bottomLine,
            fontFamily = SpaceGroteskFont,
            fontWeight = FontWeight.Medium,
            fontSize = 12.5.sp,
            color = A8Colors.TextSecondary,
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
            .background(A8Colors.CardSubtle)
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
                    isNow -> A8Colors.AccentRed
                    inClass -> A8Colors.TextPrimary
                    else -> A8Colors.Divider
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
                    color = A8Colors.TextMuted
                )
            }
        }
    }
}

@Composable
private fun DotGapDivider(label: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("· · ·", fontFamily = SpaceGroteskFont, fontSize = 11.sp, color = A8Colors.TextMuted)
        Text(
            text = label,
            fontFamily = SpaceGroteskFont,
            fontSize = 11.5.sp,
            color = A8Colors.TextMuted
        )
        Text("· · ·", fontFamily = SpaceGroteskFont, fontSize = 11.sp, color = A8Colors.TextMuted)
    }
}

@Composable
private fun DayEntryCard(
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
        !entry.isClass -> A8Colors.CardSubtle
        else -> A8Colors.Card
    }
    val alpha = if (isPast && !isLive) 0.52f else 1f
    val borderColor = if (isLive) A8Colors.AccentRed.copy(alpha = 0.7f) else Color.Transparent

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
                color = if (isLive) A8Colors.TextPrimary else A8Colors.TextSecondary.copy(alpha = alpha)
            )
            Text(
                text = WidgetStateResolver.formatTime(end),
                fontFamily = SpaceGroteskFont,
                fontSize = 12.sp,
                color = A8Colors.TextMuted.copy(alpha = alpha)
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
                                .background(A8Colors.AccentRed)
                        )
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(
                        text = info.short,
                        fontFamily = InstrumentSerifFont,
                        fontSize = 24.sp,
                        color = A8Colors.TextPrimary.copy(alpha = alpha),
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
                    color = A8Colors.TextSecondary.copy(alpha = alpha),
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
                        color = A8Colors.TextPrimary
                    )
                }
            }

            if (dur > 1) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .border(1.dp, A8Colors.Divider, CircleShape)
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${dur}H",
                        fontFamily = SpaceGroteskFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = A8Colors.TextSecondary
                    )
                }
            }
        } else {
            Text(
                text = (entry.label ?: "Break").uppercase(),
                fontFamily = DotoFont,
                fontSize = 12.sp,
                letterSpacing = 1.4.sp,
                color = A8Colors.TextMuted
            )
        }
    }
}

/* ========================= WEEK TAB ========================= */

@Composable
private fun WeekTab(
    data: ScheduleData,
    now: LocalDateTime,
    onSaveGridImage: () -> Unit
) {
    var showGrid by remember { mutableStateOf(false) }
    val todayDay = now.dayOfWeek
    val initialPage = WEEK_DAYS.indexOf(todayDay).takeIf { it >= 0 } ?: 0
    val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { WEEK_DAYS.size })
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 22.dp)
    ) {
        // Header + Day/Grid pill toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "WEEK",
                fontFamily = DotoFont,
                fontSize = 28.sp,
                color = A8Colors.TextPrimary
            )
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(A8Colors.Card)
                    .padding(4.dp)
            ) {
                listOf(false to "Day", true to "Grid").forEach { (isGrid, label) ->
                    val selected = showGrid == isGrid
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (selected) A8Colors.TextPrimary else Color.Transparent)
                            .clickable { showGrid = isGrid }
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = label,
                            fontFamily = SpaceGroteskFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (selected) A8Colors.Background else A8Colors.TextSecondary
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        if (!showGrid) {
            // Day selector pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                WEEK_DAYS.forEachIndexed { idx, day ->
                    val selected = pagerState.currentPage == idx
                    val isToday = day == todayDay
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .background(if (selected) A8Colors.TextPrimary else A8Colors.Card)
                            .clickable { scope.launch { pagerState.animateScrollToPage(idx) } }
                            .padding(vertical = 9.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = DAY_SHORT[day].orEmpty(),
                            fontFamily = SpaceGroteskFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = if (selected) A8Colors.Background else A8Colors.TextSecondary
                        )
                        if (isToday) {
                            Spacer(Modifier.height(2.dp))
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .clip(CircleShape)
                                    .background(A8Colors.AccentRed)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f)
            ) { page ->
                val day = WEEK_DAYS[page]
                val entries = data.allEntriesFor(day)
                val targetDate = if (day == todayDay) now.toLocalDate() else now.toLocalDate()
                var expandedIdx by remember(day) { mutableStateOf<Int?>(null) }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    entries.forEachIndexed { idx, entry ->
                        if (idx > 0) {
                            val gap = entry.start - entries[idx - 1].end
                            if (gap >= 1.0) {
                                item(key = "wgap_$idx") {
                                    val hrs = gap.roundToInt()
                                    DotGapDivider(label = "$hrs hr${if (hrs > 1) "s" else ""} free")
                                }
                            }
                        }
                        item(key = "wentry_${day}_$idx") {
                            DayEntryCard(
                                data = data,
                                entry = entry,
                                date = targetDate,
                                now = if (day == todayDay) now else null,
                                isExpanded = expandedIdx == idx,
                                onClick = {
                                    if (entry.isClass) {
                                        expandedIdx = if (expandedIdx == idx) null else idx
                                    }
                                }
                            )
                        }
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        } else {
            // Full week grid + Save as image
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
            ) {
                FullWeekGridTable(data = data, now = now)
                Spacer(Modifier.height(16.dp))
                PrimaryPillButton(text = "Save as image", onClick = onSaveGridImage)
                Spacer(Modifier.height(16.dp))
                SubjectKeyCard(data = data)
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun FullWeekGridTable(
    data: ScheduleData,
    now: LocalDateTime
) {
    val slots = (8..16).toList()
    val todayDay = now.dayOfWeek
    val currentHour = now.hour
    val colWidth = 96.dp
    val timeWidth = 54.dp
    val rowHeight = 62.dp
    val gap = 4.dp

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
    ) {
        // Time column
        Column(modifier = Modifier.width(timeWidth)) {
            Box(modifier = Modifier.height(34.dp))
            slots.forEach { h ->
                val isNow = h == currentHour
                Box(
                    modifier = Modifier
                        .height(rowHeight)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${if (h % 12 == 0) 12 else h % 12}:00",
                        fontFamily = SpaceGroteskFont,
                        fontWeight = if (isNow) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 11.sp,
                        color = if (isNow) A8Colors.AccentRed else A8Colors.TextMuted
                    )
                }
                Spacer(Modifier.height(gap))
            }
        }

        Spacer(Modifier.width(gap))

        // Day columns (2-hour blocks span two rows cleanly)
        WEEK_DAYS.forEach { day ->
            val isToday = day == todayDay
            val dayEntries = data.allEntriesFor(day)
            Column(modifier = Modifier.width(colWidth)) {
                Box(
                    modifier = Modifier
                        .height(34.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isToday) A8Colors.TextPrimary else A8Colors.Card),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = DAY_SHORT[day].orEmpty(),
                        fontFamily = DotoFont,
                        fontSize = 11.5.sp,
                        color = if (isToday) A8Colors.Background else A8Colors.TextSecondary
                    )
                }
                Spacer(Modifier.height(gap))

                var idx = 0
                while (idx < slots.size) {
                    val slot = slots[idx]
                    val match = dayEntries.firstOrNull { it.start.toInt() == slot }
                    val span = if (match != null) max(1, (match.end - match.start).roundToInt()) else 1
                    val cellHeight = rowHeight * span + gap * (span - 1)
                    val isCurrentSlot = isToday && currentHour in slot until (slot + span)

                    Box(
                        modifier = Modifier
                            .height(cellHeight)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                when {
                                    match != null && match.isClass -> A8Colors.Card
                                    match != null -> A8Colors.CardSubtle
                                    else -> Color(0xFF0A0A0D)
                                }
                            )
                            .border(
                                width = if (isCurrentSlot) 1.dp else 0.dp,
                                color = if (isCurrentSlot) A8Colors.AccentRed else Color.Transparent,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .padding(7.dp)
                    ) {
                        if (match != null && match.isClass) {
                            val info = data.subjectOrFallback(match.subj.orEmpty())
                            val (room, _) = match.roomAndFaculty()
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = info.short,
                                    fontFamily = InstrumentSerifFont,
                                    fontSize = 17.sp,
                                    color = A8Colors.TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = room,
                                    fontFamily = SpaceGroteskFont,
                                    fontSize = 10.sp,
                                    color = A8Colors.TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        } else if (match != null) {
                            Text(
                                text = (match.label ?: "").uppercase(),
                                fontFamily = DotoFont,
                                fontSize = 9.sp,
                                color = A8Colors.TextMuted,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                    }
                    Spacer(Modifier.height(gap))
                    idx += span
                }
            }
            Spacer(Modifier.width(gap))
        }
    }
}

@Composable
private fun SubjectKeyCard(data: ScheduleData) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(A8Colors.Card)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "SUBJECT KEY",
            fontFamily = DotoFont,
            fontSize = 11.5.sp,
            letterSpacing = 1.4.sp,
            color = A8Colors.TextSecondary
        )
        data.subjects.values.forEach { info ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = info.short,
                    fontFamily = SpaceGroteskFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    color = A8Colors.TextPrimary,
                    modifier = Modifier.width(102.dp)
                )
                Text(
                    text = "${info.full} (${info.code})",
                    fontFamily = SpaceGroteskFont,
                    fontSize = 12.sp,
                    color = A8Colors.TextSecondary,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/* ========================= SETTINGS TAB ========================= */

@Composable
private fun SettingsTab(
    profileId: String,
    onSelectProfile: (String) -> Unit,
    onAddWidget: () -> Unit,
    onBatterySettings: () -> Unit,
    onRefreshWidget: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "SETTINGS",
            fontFamily = DotoFont,
            fontSize = 28.sp,
            color = A8Colors.TextPrimary
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(A8Colors.Card)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "PROFILE",
                fontFamily = DotoFont,
                fontSize = 11.5.sp,
                letterSpacing = 1.4.sp,
                color = A8Colors.TextSecondary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf(
                    ProfilePrefs.PROFILE_SARTHAK to "Sarthak",
                    ProfilePrefs.PROFILE_PRATYAKSH to "Pratyaksh"
                ).forEach { (id, label) ->
                    val selected = id == profileId
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(CircleShape)
                            .background(if (selected) A8Colors.TextPrimary else A8Colors.CardSubtle)
                            .border(
                                width = if (selected) 0.dp else 1.dp,
                                color = A8Colors.Divider,
                                shape = CircleShape
                            )
                            .clickable { onSelectProfile(id) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontFamily = SpaceGroteskFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = if (selected) A8Colors.Background else A8Colors.TextPrimary
                        )
                    }
                }
            }
        }

        PrimaryPillButton(text = "Add widget", onClick = onAddWidget)
        SecondaryPillButton(text = "Battery settings", onClick = onBatterySettings)
        SecondaryPillButton(text = "Refresh widget", onClick = onRefreshWidget)

        Spacer(Modifier.height(6.dp))
        Text(
            text = "Switching profile updates the app, home-screen widget, and exact alarms immediately.",
            fontFamily = SpaceGroteskFont,
            fontSize = 12.5.sp,
            color = A8Colors.TextSecondary,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
    }
}
