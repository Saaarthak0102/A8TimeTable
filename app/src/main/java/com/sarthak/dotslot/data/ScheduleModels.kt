package com.sarthak.dotslot.data

import org.json.JSONObject
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import kotlin.math.roundToLong

data class SubjectInfo(
    val short: String,
    val full: String,
    val code: String
)

data class ScheduleEntry(
    val start: Double,
    val end: Double,
    val type: String,
    val kind: String,
    val subj: String? = null,
    val venue: String? = null,
    val label: String? = null
) {
    val isClass: Boolean get() = kind == "class"

    fun startDateTime(date: LocalDate): LocalDateTime = date.atTime(decimalHoursToLocalTime(start))

    /**
     * Effective end time: classes end 10 minutes before their slot end (50-min periods);
     * breaks end at their stated slot end.
     */
    fun effectiveEndDateTime(date: LocalDate): LocalDateTime {
        val rawEndSeconds = (end * 3600.0).roundToLong()
        val endSeconds = if (isClass) rawEndSeconds - 600L else rawEndSeconds
        return date.atTime(LocalTime.ofSecondOfDay(endSeconds.coerceIn(0L, 86_399L)))
    }

    val typeLabel: String
        get() = when (type) {
            "L" -> "Lecture"
            "T" -> "Tutorial"
            "P" -> "Lab"
            else -> type
        }

    /** Split venue "FF2 | APN" into ("FF2", "APN"). */
    fun roomAndFaculty(): Pair<String, String> {
        val raw = venue?.trim().orEmpty()
        if (raw.isEmpty()) return "" to ""
        val parts = raw.split("|", limit = 2).map { it.trim() }
        return if (parts.size == 2) parts[0] to parts[1] else parts[0] to ""
    }
}

data class ProfileAddEntry(
    val day: DayOfWeek,
    val entry: ScheduleEntry
)

data class ProfileSpec(
    val id: String,
    val label: String,
    val remove: Set<String>,
    val add: List<ProfileAddEntry>
)

data class ScheduleData(
    val subjects: Map<String, SubjectInfo>,
    val schedule: Map<DayOfWeek, List<ScheduleEntry>>,
    val profiles: Map<String, ProfileSpec> = emptyMap()
) {
    fun subjectOrFallback(key: String): SubjectInfo =
        subjects[key] ?: SubjectInfo(short = key, full = key, code = "")

    fun classesFor(day: DayOfWeek): List<ScheduleEntry> =
        schedule[day].orEmpty()
            .filter { it.isClass }
            .sortedBy { it.start }

    fun allEntriesFor(day: DayOfWeek): List<ScheduleEntry> =
        schedule[day].orEmpty().sortedBy { it.start }

    /**
     * Resolve a profile as: base SCHEDULE minus `remove` subjects plus `add` entries,
     * sorted by start time. Also filters `subjects` to only keys used by that profile.
     */
    fun resolveProfile(profileId: String): ScheduleData {
        val spec = profiles[profileId] ?: return filterUsedSubjects(this)
        val merged = mutableMapOf<DayOfWeek, MutableList<ScheduleEntry>>()
        schedule.forEach { (day, entries) ->
            val kept = entries.filter { !it.isClass || it.subj !in spec.remove }.toMutableList()
            merged[day] = kept
        }
        spec.add.forEach { item ->
            merged.getOrPut(item.day) { mutableListOf() }.add(item.entry)
        }
        val sorted = merged.mapValues { (_, list) -> list.sortedBy { it.start } }
        return filterUsedSubjects(ScheduleData(subjects = subjects, schedule = sorted, profiles = profiles))
    }

    private fun filterUsedSubjects(data: ScheduleData): ScheduleData {
        val used = data.schedule.values.flatten()
            .filter { it.isClass }
            .mapNotNull { it.subj }
            .toSet()
        val filtered = data.subjects.filterKeys { it in used }
        return data.copy(subjects = filtered)
    }
}

private fun decimalHoursToLocalTime(hours: Double): LocalTime {
    val seconds = (hours * 3600.0).roundToLong().coerceIn(0L, 86_399L)
    return LocalTime.ofSecondOfDay(seconds)
}

object ScheduleParser {
    private val DAY_KEYS = mapOf(
        "Mon" to DayOfWeek.MONDAY,
        "Tue" to DayOfWeek.TUESDAY,
        "Wed" to DayOfWeek.WEDNESDAY,
        "Thu" to DayOfWeek.THURSDAY,
        "Fri" to DayOfWeek.FRIDAY,
        "Sat" to DayOfWeek.SATURDAY,
        "Sun" to DayOfWeek.SUNDAY
    )

    fun parse(jsonText: String): ScheduleData {
        val root = JSONObject(jsonText)
        val subjectsObj = root.getJSONObject("SUBJECTS")
        val subjects = mutableMapOf<String, SubjectInfo>()
        val subjKeys = subjectsObj.keys()
        while (subjKeys.hasNext()) {
            val key = subjKeys.next()
            val obj = subjectsObj.getJSONObject(key)
            subjects[key] = SubjectInfo(
                short = obj.optString("short").ifBlank { key },
                full = obj.getString("full"),
                code = obj.optString("code", "")
            )
        }

        val schedObj = root.getJSONObject("SCHEDULE")
        val schedule = mutableMapOf<DayOfWeek, List<ScheduleEntry>>()
        val dayKeys = schedObj.keys()
        while (dayKeys.hasNext()) {
            val dayStr = dayKeys.next()
            val day = DAY_KEYS[dayStr] ?: continue
            val arr = schedObj.getJSONArray(dayStr)
            val list = mutableListOf<ScheduleEntry>()
            for (i in 0 until arr.length()) {
                list.add(parseEntry(arr.getJSONObject(i)))
            }
            schedule[day] = list.sortedBy { it.start }
        }

        val profiles = mutableMapOf<String, ProfileSpec>()
        val profilesObj = root.optJSONObject("PROFILES")
        if (profilesObj != null) {
            val pKeys = profilesObj.keys()
            while (pKeys.hasNext()) {
                val id = pKeys.next()
                val pObj = profilesObj.getJSONObject(id)
                val label = pObj.optString("label").ifBlank { id.replaceFirstChar { it.uppercase() } }
                val removeSet = mutableSetOf<String>()
                val removeArr = pObj.optJSONArray("remove")
                if (removeArr != null) {
                    for (i in 0 until removeArr.length()) {
                        removeSet.add(removeArr.getString(i))
                    }
                }
                val addList = mutableListOf<ProfileAddEntry>()
                val addArr = pObj.optJSONArray("add")
                if (addArr != null) {
                    for (i in 0 until addArr.length()) {
                        val eObj = addArr.getJSONObject(i)
                        val day = DAY_KEYS[eObj.getString("day")] ?: continue
                        addList.add(ProfileAddEntry(day = day, entry = parseEntry(eObj)))
                    }
                }
                profiles[id] = ProfileSpec(id = id, label = label, remove = removeSet, add = addList)
            }
        }

        return ScheduleData(subjects = subjects, schedule = schedule, profiles = profiles)
    }

    private fun parseEntry(e: JSONObject): ScheduleEntry = ScheduleEntry(
        start = e.getDouble("start"),
        end = e.getDouble("end"),
        type = e.optString("type", ""),
        kind = e.optString("kind", ""),
        subj = if (e.has("subj") && !e.isNull("subj")) e.getString("subj") else null,
        venue = if (e.has("venue") && !e.isNull("venue")) e.getString("venue") else null,
        label = if (e.has("label") && !e.isNull("label")) e.getString("label") else null
    )
}
