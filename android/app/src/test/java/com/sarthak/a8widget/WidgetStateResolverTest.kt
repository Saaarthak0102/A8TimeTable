package com.sarthak.a8widget

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import java.time.DayOfWeek
import java.time.LocalDateTime

class WidgetStateResolverTest {
    private lateinit var data: ScheduleData

    @Before
    fun setUp() {
        val path = System.getProperty("scheduleJsonPath")
            ?: listOf("../schedule.json", "../../schedule.json", "schedule.json")
                .firstOrNull { File(it).exists() }
            ?: error("Could not locate root schedule.json for unit tests")
        data = ScheduleParser.parse(File(path).readText(Charsets.UTF_8))
    }

    @Test
    fun scheduleJsonValidatesAllSubjectsExist() {
        assertTrue("SUBJECTS should not be empty", data.subjects.isNotEmpty())
        assertTrue("SCHEDULE should not be empty", data.schedule.isNotEmpty())
        data.schedule.forEach { (day, entries) ->
            entries.forEach { entry ->
                if (entry.isClass) {
                    val key = entry.subj
                    assertNotNull("Missing subj on $day", key)
                    assertTrue(
                        "Subject '$key' on $day missing from SUBJECTS",
                        data.subjects.containsKey(key)
                    )
                }
            }
        }
    }

    @Test
    fun mon0900_beforeFirstClass() {
        val state = WidgetStateResolver.resolve(data, LocalDateTime.of(2027, 1, 4, 9, 0))
        assertEquals(WidgetMode.TODAY, state.mode)
        assertEquals("TODAY", state.header)
        assertFalse(state.showLiveDot)
        assertEquals("Soft Skills", state.subject)
        assertTrue(state.details.contains("starts 10:00"))
        assertEquals("NEXT  1:00  VLSI · FF2", state.bottomLine)
        assertNotNull(state.countdownTarget)
    }

    @Test
    fun mon1149_liveLastMinute() {
        val state = WidgetStateResolver.resolve(data, LocalDateTime.of(2027, 1, 4, 11, 49))
        assertEquals(WidgetMode.LIVE, state.mode)
        assertEquals("LIVE", state.header)
        assertTrue(state.showLiveDot)
        assertEquals("Soft Skills", state.subject)
        assertTrue(state.details.contains("till 11:50"))
        assertEquals("NEXT  1:00  VLSI · FF2", state.bottomLine)
    }

    @Test
    fun mon1150_freeAfterHssBeforePitstop() {
        val state = WidgetStateResolver.resolve(data, LocalDateTime.of(2027, 1, 4, 11, 50))
        assertEquals(WidgetMode.FREE, state.mode)
        assertEquals("FREE", state.header)
        assertFalse(state.showLiveDot)
        assertEquals("Digital CMOS VLSI Design", state.subject)
        assertTrue(state.details.contains("free till 1:00"))
        assertEquals("NEXT  2:00  AWT · FF2", state.bottomLine)
        assertEquals(LocalDateTime.of(2027, 1, 4, 12, 50), state.nextTransition)
    }

    @Test
    fun mon1230_insidePitstopShowsFreeNotBreak() {
        val state = WidgetStateResolver.resolve(data, LocalDateTime.of(2027, 1, 4, 12, 30))
        assertEquals(WidgetMode.FREE, state.mode)
        assertEquals("FREE", state.header)
        assertEquals("Digital CMOS VLSI Design", state.subject)
        assertFalse(state.subject.contains("Pitstop", ignoreCase = true))
        assertEquals("NEXT  2:00  AWT · FF2", state.bottomLine)
    }

    @Test
    fun mon1259_upNextOneMinuteBefore() {
        val state = WidgetStateResolver.resolve(data, LocalDateTime.of(2027, 1, 4, 12, 59))
        assertEquals(WidgetMode.UP_NEXT, state.mode)
        assertEquals("UP NEXT", state.header)
        assertEquals("Digital CMOS VLSI Design", state.subject)
        assertTrue(state.details.contains("starts 1:00"))
        assertEquals("NEXT  2:00  AWT · FF2", state.bottomLine)
    }

    @Test
    fun mon1300_liveVlsi() {
        val state = WidgetStateResolver.resolve(data, LocalDateTime.of(2027, 1, 4, 13, 0))
        assertEquals(WidgetMode.LIVE, state.mode)
        assertEquals("Digital CMOS VLSI Design", state.subject)
        assertTrue(state.details.contains("till 1:50"))
        assertEquals("NEXT  2:00  AWT · FF2", state.bottomLine)
    }

    @Test
    fun mon1350_upNextTenMinuteGap() {
        val state = WidgetStateResolver.resolve(data, LocalDateTime.of(2027, 1, 4, 13, 50))
        assertEquals(WidgetMode.UP_NEXT, state.mode)
        assertEquals("UP NEXT", state.header)
        assertEquals("AWT", state.subjectShort)
        assertTrue(state.details.contains("starts 2:00"))
        assertEquals("NEXT  3:00  IoT Lab · IOT Lab", state.bottomLine)
    }

    @Test
    fun mon1650_afterLastClassShowsTomorrow() {
        val state = WidgetStateResolver.resolve(data, LocalDateTime.of(2027, 1, 4, 16, 50))
        assertEquals(WidgetMode.FUTURE_DAY, state.mode)
        assertEquals("TOMORROW", state.header)
        assertNull(state.countdownTarget)
        assertEquals("SCE", state.subjectShort)
        assertEquals("NEXT  9:00  DLM · CR401", state.bottomLine)
    }

    @Test
    fun tue1130_freeLastClassToday() {
        val state = WidgetStateResolver.resolve(data, LocalDateTime.of(2027, 1, 5, 11, 30))
        assertEquals(WidgetMode.FREE, state.mode)
        assertEquals("FREE", state.header)
        assertEquals("GenAI", state.subjectShort)
        assertEquals("Last class today", state.bottomLine)
    }

    @Test
    fun fri1030_freeBeforeIot() {
        val state = WidgetStateResolver.resolve(data, LocalDateTime.of(2027, 1, 8, 10, 30))
        assertEquals(WidgetMode.FREE, state.mode)
        assertEquals("FREE", state.header)
        assertEquals("IoT", state.subjectShort)
        assertEquals("NEXT  1:00  VLSI Lab · VDA", state.bottomLine)
    }

    @Test
    fun sat1150_afterLastClassShowsMonday() {
        val state = WidgetStateResolver.resolve(data, LocalDateTime.of(2027, 1, 9, 11, 50))
        assertEquals(WidgetMode.FUTURE_DAY, state.mode)
        assertEquals(DayOfWeek.MONDAY.name, state.header)
        assertNull(state.countdownTarget)
        assertEquals("Soft Skills", state.subjectShort)
        assertEquals("NEXT  1:00  VLSI · FF2", state.bottomLine)
    }

    @Test
    fun sunAnyTime_showsMonday() {
        val state = WidgetStateResolver.resolve(data, LocalDateTime.of(2027, 1, 10, 14, 0))
        assertEquals(WidgetMode.FUTURE_DAY, state.mode)
        assertEquals("TOMORROW", state.header)
        assertNull(state.countdownTarget)
        assertEquals("Soft Skills", state.subjectShort)
        assertEquals("NEXT  1:00  VLSI · FF2", state.bottomLine)
    }
}
