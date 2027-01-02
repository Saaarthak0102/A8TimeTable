package com.sarthak.a8widget

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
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
    fun mon0900_upcomingTodayHssNextVlsi() {
        val state = WidgetStateResolver.resolve(data, LocalDateTime.of(2027, 1, 4, 9, 0))
        assertEquals(WidgetMode.UPCOMING, state.mode)
        assertEquals("UPCOMING · TODAY", state.header)
        assertFalse(state.showLiveDot)
        assertEquals("Soft Skills", state.subjectShort)
        assertTrue(state.details.contains("starts 10:00"))
        assertEquals("NEXT  1:00  VLSI · FF2", state.bottomLine)
        assertNotNull(state.countdownTarget)
    }

    @Test
    fun mon1149_liveHssNextVlsi() {
        val state = WidgetStateResolver.resolve(data, LocalDateTime.of(2027, 1, 4, 11, 49))
        assertEquals(WidgetMode.LIVE, state.mode)
        assertEquals("LIVE", state.header)
        assertTrue(state.showLiveDot)
        assertEquals("Soft Skills", state.subjectShort)
        assertTrue(state.details.contains("till 11:50"))
        assertEquals("NEXT  1:00  VLSI · FF2", state.bottomLine)
    }

    @Test
    fun mon1150_upcomingTodayVlsiFreeTill1NextAwt() {
        val state = WidgetStateResolver.resolve(data, LocalDateTime.of(2027, 1, 4, 11, 50))
        assertEquals(WidgetMode.UPCOMING, state.mode)
        assertEquals("UPCOMING · TODAY", state.header)
        assertFalse(state.showLiveDot)
        assertEquals("VLSI", state.subjectShort)
        assertTrue(state.details.contains("free till 1:00"))
        assertEquals("NEXT  2:00  AWT · FF2", state.bottomLine)
        assertEquals(LocalDateTime.of(2027, 1, 4, 12, 50), state.nextTransition)
    }

    @Test
    fun mon1230_insidePitstopShowsFreeNotBreak() {
        val state = WidgetStateResolver.resolve(data, LocalDateTime.of(2027, 1, 4, 12, 30))
        assertEquals(WidgetMode.UPCOMING, state.mode)
        assertEquals("UPCOMING · TODAY", state.header)
        assertEquals("VLSI", state.subjectShort)
        assertTrue(state.details.contains("free till 1:00"))
        assertFalse(state.subject.contains("Pitstop", ignoreCase = true))
        assertEquals("NEXT  2:00  AWT · FF2", state.bottomLine)
    }

    @Test
    fun mon1259_upcomingTodayVlsiStarts1() {
        val state = WidgetStateResolver.resolve(data, LocalDateTime.of(2027, 1, 4, 12, 59))
        assertEquals(WidgetMode.UPCOMING, state.mode)
        assertEquals("UPCOMING · TODAY", state.header)
        assertEquals("VLSI", state.subjectShort)
        assertTrue(state.details.contains("starts 1:00"))
        assertEquals("NEXT  2:00  AWT · FF2", state.bottomLine)
    }

    @Test
    fun mon1500_liveIotLabEndOfDay() {
        val state = WidgetStateResolver.resolve(data, LocalDateTime.of(2027, 1, 4, 15, 0))
        assertEquals(WidgetMode.LIVE, state.mode)
        assertEquals("LIVE", state.header)
        assertTrue(state.showLiveDot)
        assertEquals("IoT Lab", state.subjectShort)
        assertTrue(state.details.contains("till 4:50"))
        assertEquals("NEXT  End of day", state.bottomLine)
    }

    @Test
    fun mon1650_upcomingTuesdaySceNextDlm() {
        val state = WidgetStateResolver.resolve(data, LocalDateTime.of(2027, 1, 4, 16, 50))
        assertEquals(WidgetMode.UPCOMING, state.mode)
        assertEquals("UPCOMING · TUESDAY", state.header)
        assertNull(state.countdownTarget)
        assertEquals("SCE", state.subjectShort)
        assertTrue(state.details.contains("starts 8:00"))
        assertEquals("NEXT  9:00  DLM · CR401", state.bottomLine)
    }

    @Test
    fun wed1450_upcomingTodayVlsiEndOfDay() {
        val state = WidgetStateResolver.resolve(data, LocalDateTime.of(2027, 1, 6, 14, 50))
        assertEquals(WidgetMode.UPCOMING, state.mode)
        assertEquals("UPCOMING · TODAY", state.header)
        assertEquals("VLSI", state.subjectShort)
        assertTrue(state.details.contains("starts 3:00"))
        assertEquals("NEXT  End of day", state.bottomLine)
    }

    @Test
    fun wed1500_liveVlsiEndOfDay() {
        val state = WidgetStateResolver.resolve(data, LocalDateTime.of(2027, 1, 6, 15, 0))
        assertEquals(WidgetMode.LIVE, state.mode)
        assertEquals("LIVE", state.header)
        assertTrue(state.showLiveDot)
        assertEquals("VLSI", state.subjectShort)
        assertTrue(state.details.contains("till 3:50"))
        assertEquals("NEXT  End of day", state.bottomLine)
    }

    @Test
    fun wed1550_upcomingThursdayPvNextDlm() {
        val state = WidgetStateResolver.resolve(data, LocalDateTime.of(2027, 1, 6, 15, 50))
        assertEquals(WidgetMode.UPCOMING, state.mode)
        assertEquals("UPCOMING · THURSDAY", state.header)
        assertNull(state.countdownTarget)
        assertEquals("Photovoltaic", state.subjectShort)
        assertTrue(state.details.contains("starts 8:00"))
        assertEquals("NEXT  9:00  DLM · CR526", state.bottomLine)
    }

    @Test
    fun thu0000_upcomingTodayPv() {
        val state = WidgetStateResolver.resolve(data, LocalDateTime.of(2027, 1, 7, 0, 0))
        assertEquals(WidgetMode.UPCOMING, state.mode)
        assertEquals("UPCOMING · TODAY", state.header)
        assertNotNull(state.countdownTarget)
        assertEquals("Photovoltaic", state.subjectShort)
        assertTrue(state.details.contains("starts 8:00"))
        assertEquals("NEXT  9:00  DLM · CR526", state.bottomLine)
    }

    @Test
    fun sat1150_upcomingMondayHssNextVlsi() {
        val state = WidgetStateResolver.resolve(data, LocalDateTime.of(2027, 1, 9, 11, 50))
        assertEquals(WidgetMode.UPCOMING, state.mode)
        assertEquals("UPCOMING · MONDAY", state.header)
        assertNull(state.countdownTarget)
        assertEquals("Soft Skills", state.subjectShort)
        assertTrue(state.details.contains("starts 10:00"))
        assertEquals("NEXT  1:00  VLSI · FF2", state.bottomLine)
    }

    @Test
    fun sunAnyTime_upcomingMondayHssNextVlsi() {
        val state = WidgetStateResolver.resolve(data, LocalDateTime.of(2027, 1, 10, 14, 0))
        assertEquals(WidgetMode.UPCOMING, state.mode)
        assertEquals("UPCOMING · MONDAY", state.header)
        assertNull(state.countdownTarget)
        assertEquals("Soft Skills", state.subjectShort)
        assertTrue(state.details.contains("starts 10:00"))
        assertEquals("NEXT  1:00  VLSI · FF2", state.bottomLine)
    }
}
