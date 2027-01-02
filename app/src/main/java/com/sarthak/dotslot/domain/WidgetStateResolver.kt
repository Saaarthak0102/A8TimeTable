package com.sarthak.dotslot.domain

import com.sarthak.dotslot.data.ScheduleData
import com.sarthak.dotslot.data.ScheduleEntry
import com.sarthak.dotslot.data.SubjectInfo

import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter

enum class WidgetMode {
    LIVE,
    UPCOMING,
    EMPTY
}

data class WidgetState(
    val mode: WidgetMode,
    val header: String,
    val showLiveDot: Boolean,
    val subject: String,
    val subjectShort: String,
    val details: String,
    val bottomLine: String,
    val countdownTarget: LocalDateTime?,
    val countdownFormat: String?,
    val nextTransition: LocalDateTime
)

object WidgetStateResolver {
    private val TIME_FMT: DateTimeFormatter = DateTimeFormatter.ofPattern("h:mm")
    private const val FREE_GAP_THRESHOLD_MINUTES = 10L
    private const val MAX_FULL_SUBJECT_CHARS = 26
    private const val END_OF_DAY_LINE = "NEXT  End of day"

    /**
     * Pure state resolver: given schedule data and current local time, returns the
     * exact widget display state and the next LocalDateTime where the state changes.
     */
    fun resolve(data: ScheduleData, now: LocalDateTime): WidgetState {
        val today = now.toLocalDate()
        val tomorrowMidnight = today.plusDays(1).atStartOfDay()
        val todayClasses = data.classesFor(today.dayOfWeek)

        // 1. Currently inside a class?
        val current = todayClasses.firstOrNull { entry ->
            val start = entry.startDateTime(today)
            val end = entry.effectiveEndDateTime(today)
            !now.isBefore(start) && now.isBefore(end)
        }
        if (current != null) {
            val end = current.effectiveEndDateTime(today)
            val nextToday = todayClasses.firstOrNull { it.startDateTime(today).isAfter(now) }
            val info = data.subjectOrFallback(current.subj.orEmpty())
            val details = formatDetails(current, "till ${formatTime(end)}")
            val bottom = formatBottomLine(data, nextToday, today)
            return WidgetState(
                mode = WidgetMode.LIVE,
                header = "LIVE",
                showLiveDot = true,
                subject = pickSubjectTitle(info),
                subjectShort = info.short,
                details = details,
                bottomLine = bottom,
                countdownTarget = end,
                countdownFormat = "%s left",
                nextTransition = end
            )
        }

        // 2. Upcoming class later today?
        val nextToday = todayClasses.firstOrNull { it.startDateTime(today).isAfter(now) }
        if (nextToday != null) {
            val start = nextToday.startDateTime(today)
            val afterNext = todayClasses.firstOrNull { it.startDateTime(today).isAfter(start) }
            val prevClass = todayClasses.lastOrNull { !it.effectiveEndDateTime(today).isAfter(now) }
            val info = data.subjectOrFallback(nextToday.subj.orEmpty())
            val minutesUntil = Duration.between(now, start).toMinutes()

            val isFreeGap = prevClass != null && minutesUntil > FREE_GAP_THRESHOLD_MINUTES
            val timeSuffix = if (isFreeGap) {
                "free till ${formatTime(start)}"
            } else {
                "starts ${formatTime(start)}"
            }
            val nextTransition = if (isFreeGap) {
                start.minusMinutes(FREE_GAP_THRESHOLD_MINUTES)
            } else {
                start
            }

            return WidgetState(
                mode = WidgetMode.UPCOMING,
                header = "UPCOMING · TODAY",
                showLiveDot = false,
                subject = pickSubjectTitle(info),
                subjectShort = info.short,
                details = formatDetails(nextToday, timeSuffix),
                bottomLine = formatBottomLine(data, afterNext, today),
                countdownTarget = start,
                countdownFormat = "in %s",
                nextTransition = nextTransition
            )
        }

        // 3. After the last class today, Sunday, or empty day -> next college day
        for (offset in 1..7) {
            val futureDate = today.plusDays(offset.toLong())
            val futureClasses = data.classesFor(futureDate.dayOfWeek)
            if (futureClasses.isNotEmpty()) {
                val first = futureClasses[0]
                val second = futureClasses.getOrNull(1)
                val info = data.subjectOrFallback(first.subj.orEmpty())
                val start = first.startDateTime(futureDate)
                return WidgetState(
                    mode = WidgetMode.UPCOMING,
                    header = "UPCOMING · ${futureDate.dayOfWeek.name}",
                    showLiveDot = false,
                    subject = pickSubjectTitle(info),
                    subjectShort = info.short,
                    details = formatDetails(first, "starts ${formatTime(start)}"),
                    bottomLine = formatBottomLine(data, second, futureDate),
                    countdownTarget = null,
                    countdownFormat = null,
                    nextTransition = tomorrowMidnight
                )
            }
        }

        // 4. Completely empty schedule fallback
        return WidgetState(
            mode = WidgetMode.EMPTY,
            header = "UPCOMING",
            showLiveDot = false,
            subject = "No classes scheduled",
            subjectShort = "No classes",
            details = "Check schedule.json",
            bottomLine = END_OF_DAY_LINE,
            countdownTarget = null,
            countdownFormat = null,
            nextTransition = tomorrowMidnight
        )
    }

    private fun pickSubjectTitle(info: SubjectInfo): String =
        if (info.full.length <= MAX_FULL_SUBJECT_CHARS) info.full else info.short

    private fun formatDetails(entry: ScheduleEntry, timePart: String): String {
        val (room, faculty) = entry.roomAndFaculty()
        return listOf(room, faculty, entry.typeLabel, timePart)
            .filter { it.isNotBlank() }
            .joinToString(" · ")
    }

    private fun formatBottomLine(
        data: ScheduleData,
        next: ScheduleEntry?,
        date: LocalDate
    ): String {
        if (next == null) return END_OF_DAY_LINE
        val info = data.subjectOrFallback(next.subj.orEmpty())
        val (room, _) = next.roomAndFaculty()
        val roomPart = if (room.isNotBlank()) " · $room" else ""
        return "NEXT  ${formatTime(next.startDateTime(date))}  ${info.short}$roomPart"
    }

    fun formatTime(dt: LocalDateTime): String = dt.toLocalTime().format(TIME_FMT)
    fun formatTime(t: LocalTime): String = t.format(TIME_FMT)
}
