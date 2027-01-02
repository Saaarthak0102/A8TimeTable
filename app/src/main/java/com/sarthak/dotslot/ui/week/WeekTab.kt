package com.sarthak.dotslot.ui.week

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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarthak.dotslot.data.ScheduleData
import com.sarthak.dotslot.ui.onboarding.PrimaryPillButton
import com.sarthak.dotslot.ui.theme.DotSlotColors
import com.sarthak.dotslot.ui.theme.DotoFont
import com.sarthak.dotslot.ui.theme.InstrumentSerifFont
import com.sarthak.dotslot.ui.theme.SpaceGroteskFont
import com.sarthak.dotslot.ui.today.DayEntryCard
import com.sarthak.dotslot.ui.today.DotGapDivider
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDateTime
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

@Composable
fun WeekTab(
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
                color = DotSlotColors.TextPrimary
            )
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(DotSlotColors.Card)
                    .padding(4.dp)
            ) {
                listOf(false to "Day", true to "Grid").forEach { (isGrid, label) ->
                    val selected = showGrid == isGrid
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (selected) DotSlotColors.TextPrimary else Color.Transparent)
                            .clickable { showGrid = isGrid }
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = label,
                            fontFamily = SpaceGroteskFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (selected) DotSlotColors.Background else DotSlotColors.TextSecondary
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
                            .background(if (selected) DotSlotColors.TextPrimary else DotSlotColors.Card)
                            .clickable { scope.launch { pagerState.animateScrollToPage(idx) } }
                            .padding(vertical = 9.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = DAY_SHORT[day].orEmpty(),
                            fontFamily = SpaceGroteskFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = if (selected) DotSlotColors.Background else DotSlotColors.TextSecondary
                        )
                        if (isToday) {
                            Spacer(Modifier.height(2.dp))
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .clip(CircleShape)
                                    .background(DotSlotColors.AccentRed)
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
                        color = if (isNow) DotSlotColors.AccentRed else DotSlotColors.TextMuted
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
                        .background(if (isToday) DotSlotColors.TextPrimary else DotSlotColors.Card),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = DAY_SHORT[day].orEmpty(),
                        fontFamily = DotoFont,
                        fontSize = 11.5.sp,
                        color = if (isToday) DotSlotColors.Background else DotSlotColors.TextSecondary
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
                                    match != null && match.isClass -> DotSlotColors.Card
                                    match != null -> DotSlotColors.CardSubtle
                                    else -> Color(0xFF0A0A0D)
                                }
                            )
                            .border(
                                width = if (isCurrentSlot) 1.dp else 0.dp,
                                color = if (isCurrentSlot) DotSlotColors.AccentRed else Color.Transparent,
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
                                    color = DotSlotColors.TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = room,
                                    fontFamily = SpaceGroteskFont,
                                    fontSize = 10.sp,
                                    color = DotSlotColors.TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        } else if (match != null) {
                            Text(
                                text = (match.label ?: "").uppercase(),
                                fontFamily = DotoFont,
                                fontSize = 9.sp,
                                color = DotSlotColors.TextMuted,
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
            .background(DotSlotColors.Card)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "SUBJECT KEY",
            fontFamily = DotoFont,
            fontSize = 11.5.sp,
            letterSpacing = 1.4.sp,
            color = DotSlotColors.TextSecondary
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
                    color = DotSlotColors.TextPrimary,
                    modifier = Modifier.width(102.dp)
                )
                Text(
                    text = "${info.full} (${info.code})",
                    fontFamily = SpaceGroteskFont,
                    fontSize = 12.sp,
                    color = DotSlotColors.TextSecondary,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
