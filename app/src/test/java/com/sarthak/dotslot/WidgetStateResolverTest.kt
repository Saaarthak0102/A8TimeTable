package com.sarthak.dotslot

import com.sarthak.dotslot.data.ProfilePrefs
import com.sarthak.dotslot.data.ScheduleData
import com.sarthak.dotslot.data.ScheduleParser
import com.sarthak.dotslot.domain.WidgetMode
import com.sarthak.dotslot.domain.WidgetStateResolver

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
    private lateinit var rootData: ScheduleData
    private lateinit var sarthakData: ScheduleData
    private lateinit var pratyakshData: ScheduleData

    @Before
    fun setUp() {
        val path = System.getProperty("scheduleJsonPath")
            ?: listOf("data/schedule.json", "../data/schedule.json", "../../data/schedule.json")
                .firstOrNull { File(it).exists() }
            ?: error("Could not locate data/schedule.json for unit tests")
        rootData = ScheduleParser.parse(File(path).readText(Charsets.UTF_8))
        sarthakData = rootData.resolveProfile(ProfilePrefs.PROFILE_SARTHAK)
        pratyakshData = rootData.resolveProfile(ProfilePrefs.PROFILE_PRATYAKSH)
    }

    @Test
    fun bothProfilesHaveValidSubjectsAndNoOverlaps() {
        assertTrue("Expected sarthak profile", rootData.profiles.containsKey("sarthak"))
        assertTrue("Expected pratyaksh profile", rootData.profiles.containsKey("pratyaksh"))

        listOf("sarthak" to sarthakData, "pratyaksh" to pratyakshData).forEach { (id, profile) ->
            assertTrue("$id SUBJECTS should not be empty", profile.subjects.isNotEmpty())
            profile.schedule.forEach { (day, entries) ->
                val classes = entries.filter { it.isClass }.sortedBy { it.start }
                classes.forEach { entry ->
                    val key = entry.subj
                    assertNotNull("Missing subj on $day for $id", key)
                    assertTrue(
                        "Subject '$key' on $day missing from $id SUBJECTS",
                        profile.subjects.containsKey(key)
                    )
                }
                for (i in 1 until classes.size) {
                    val prev = classes[i - 1]
                    val curr = classes[i]
                    assertTrue(
                        "Overlap for $id on $day: ${prev.subj} (${prev.start}-${prev.end}) vs ${curr.subj} (${curr.start}-${curr.end})",
                        prev.end <= curr.start
                    )
                }
            }
        }
    }

    /* ================= SARTHAK ================= */

    @Test
    fun sarthak_mon0900_upcomingTodayHssNextVlsi() {
        val state = WidgetStateResolver.resolve(sarthakData, LocalDateTime.of(2027, 1, 4, 9, 0))
        assertEquals(WidgetMode.UPCOMING, state.mode)
        assertEquals("UPCOMING · TODAY", state.header)
        assertFalse(state.showLiveDot)
        assertEquals("Soft Skills", state.subjectShort)
        assertTrue(state.details.contains("starts 10:00"))
        assertEquals("NEXT  1:00  VLSI · FF2", state.bottomLine)
        assertNotNull(state.countdownTarget)
    }

    @Test
    fun sarthak_mon1149_liveHssNextVlsi() {
        val state = WidgetStateResolver.resolve(sarthakData, LocalDateTime.of(2027, 1, 4, 11, 49))
        assertEquals(WidgetMode.LIVE, state.mode)
        assertEquals("LIVE", state.header)
        assertTrue(state.showLiveDot)
        assertEquals("Soft Skills", state.subjectShort)
        assertTrue(state.details.contains("till 11:50"))
        assertEquals("NEXT  1:00  VLSI · FF2", state.bottomLine)
    }

    @Test
    fun sarthak_mon1150_upcomingTodayVlsiFreeTill1NextAwt() {
        val state = WidgetStateResolver.resolve(sarthakData, LocalDateTime.of(2027, 1, 4, 11, 50))
        assertEquals(WidgetMode.UPCOMING, state.mode)
        assertEquals("UPCOMING · TODAY", state.header)
        assertFalse(state.showLiveDot)
        assertEquals("VLSI", state.subjectShort)
        assertTrue(state.details.contains("free till 1:00"))
        assertEquals("NEXT  2:00  AWT · FF2", state.bottomLine)
        assertEquals(LocalDateTime.of(2027, 1, 4, 12, 50), state.nextTransition)
    }

    @Test
    fun sarthak_mon1230_insidePitstopShowsFreeNotBreak() {
        val state = WidgetStateResolver.resolve(sarthakData, LocalDateTime.of(2027, 1, 4, 12, 30))
        assertEquals(WidgetMode.UPCOMING, state.mode)
        assertEquals("UPCOMING · TODAY", state.header)
        assertEquals("VLSI", state.subjectShort)
        assertTrue(state.details.contains("free till 1:00"))
        assertFalse(state.subject.contains("Pitstop", ignoreCase = true))
        assertEquals("NEXT  2:00  AWT · FF2", state.bottomLine)
    }

    @Test
    fun sarthak_mon1259_upcomingTodayVlsiStarts1() {
        val state = WidgetStateResolver.resolve(sarthakData, LocalDateTime.of(2027, 1, 4, 12, 59))
        assertEquals(WidgetMode.UPCOMING, state.mode)
        assertEquals("UPCOMING · TODAY", state.header)
        assertEquals("VLSI", state.subjectShort)
        assertTrue(state.details.contains("starts 1:00"))
        assertEquals("NEXT  2:00  AWT · FF2", state.bottomLine)
    }

    @Test
    fun sarthak_mon1500_liveIotLabEndOfDay() {
        val state = WidgetStateResolver.resolve(sarthakData, LocalDateTime.of(2027, 1, 4, 15, 0))
        assertEquals(WidgetMode.LIVE, state.mode)
        assertEquals("LIVE", state.header)
        assertTrue(state.showLiveDot)
        assertEquals("IoT Lab", state.subjectShort)
        assertTrue(state.details.contains("till 4:50"))
        assertEquals("NEXT  End of day", state.bottomLine)
    }

    @Test
    fun sarthak_mon1650_upcomingTuesdaySceNextDlm() {
        val state = WidgetStateResolver.resolve(sarthakData, LocalDateTime.of(2027, 1, 4, 16, 50))
        assertEquals(WidgetMode.UPCOMING, state.mode)
        assertEquals("UPCOMING · TUESDAY", state.header)
        assertNull(state.countdownTarget)
        assertEquals("SCE", state.subjectShort)
        assertTrue(state.details.contains("starts 8:00"))
        assertEquals("NEXT  9:00  DLM · CR401", state.bottomLine)
    }

    @Test
    fun sarthak_wed1450_upcomingTodayVlsiEndOfDay() {
        val state = WidgetStateResolver.resolve(sarthakData, LocalDateTime.of(2027, 1, 6, 14, 50))
        assertEquals(WidgetMode.UPCOMING, state.mode)
        assertEquals("UPCOMING · TODAY", state.header)
        assertEquals("VLSI", state.subjectShort)
        assertTrue(state.details.contains("starts 3:00"))
        assertEquals("NEXT  End of day", state.bottomLine)
    }

    @Test
    fun sarthak_wed1500_liveVlsiEndOfDay() {
        val state = WidgetStateResolver.resolve(sarthakData, LocalDateTime.of(2027, 1, 6, 15, 0))
        assertEquals(WidgetMode.LIVE, state.mode)
        assertEquals("LIVE", state.header)
        assertTrue(state.showLiveDot)
        assertEquals("VLSI", state.subjectShort)
        assertTrue(state.details.contains("till 3:50"))
        assertEquals("NEXT  End of day", state.bottomLine)
    }

    @Test
    fun sarthak_wed1550_upcomingThursdayPvNextDlm() {
        val state = WidgetStateResolver.resolve(sarthakData, LocalDateTime.of(2027, 1, 6, 15, 50))
        assertEquals(WidgetMode.UPCOMING, state.mode)
        assertEquals("UPCOMING · THURSDAY", state.header)
        assertNull(state.countdownTarget)
        assertEquals("Photovoltaic", state.subjectShort)
        assertTrue(state.details.contains("starts 8:00"))
        assertEquals("NEXT  9:00  DLM · CR526", state.bottomLine)
    }

    @Test
    fun sarthak_thu0000_upcomingTodayPv() {
        val state = WidgetStateResolver.resolve(sarthakData, LocalDateTime.of(2027, 1, 7, 0, 0))
        assertEquals(WidgetMode.UPCOMING, state.mode)
        assertEquals("UPCOMING · TODAY", state.header)
        assertNotNull(state.countdownTarget)
        assertEquals("Photovoltaic", state.subjectShort)
        assertTrue(state.details.contains("starts 8:00"))
        assertEquals("NEXT  9:00  DLM · CR526", state.bottomLine)
    }

    @Test
    fun sarthak_sat1150_upcomingMondayHssNextVlsi() {
        val state = WidgetStateResolver.resolve(sarthakData, LocalDateTime.of(2027, 1, 9, 11, 50))
        assertEquals(WidgetMode.UPCOMING, state.mode)
        assertEquals("UPCOMING · MONDAY", state.header)
        assertNull(state.countdownTarget)
        assertEquals("Soft Skills", state.subjectShort)
        assertTrue(state.details.contains("starts 10:00"))
        assertEquals("NEXT  1:00  VLSI · FF2", state.bottomLine)
    }

    @Test
    fun sarthak_sunAnyTime_upcomingMondayHssNextVlsi() {
        val state = WidgetStateResolver.resolve(sarthakData, LocalDateTime.of(2027, 1, 10, 14, 0))
        assertEquals(WidgetMode.UPCOMING, state.mode)
        assertEquals("UPCOMING · MONDAY", state.header)
        assertNull(state.countdownTarget)
        assertEquals("Soft Skills", state.subjectShort)
        assertTrue(state.details.contains("starts 10:00"))
        assertEquals("NEXT  1:00  VLSI · FF2", state.bottomLine)
    }

    /* ================= PRATYAKSH ================= */

    @Test
    fun pratyaksh_tue0700_upcomingTodayNws() {
        val state = WidgetStateResolver.resolve(pratyakshData, LocalDateTime.of(2027, 1, 5, 7, 0))
        assertEquals(WidgetMode.UPCOMING, state.mode)
        assertEquals("UPCOMING · TODAY", state.header)
        assertEquals("Network Sec", state.subjectShort)
        assertTrue(state.details.contains("starts 8:00"))
        assertEquals("NEXT  9:00  DLM · CR401", state.bottomLine)
    }

    @Test
    fun pratyaksh_tue1400_liveAgenticAiEndOfDay() {
        val state = WidgetStateResolver.resolve(pratyakshData, LocalDateTime.of(2027, 1, 5, 14, 0))
        assertEquals(WidgetMode.LIVE, state.mode)
        assertEquals("LIVE", state.header)
        assertTrue(state.showLiveDot)
        assertEquals("Agentic AI", state.subjectShort)
        assertTrue(state.details.contains("till 2:50"))
        assertEquals("NEXT  End of day", state.bottomLine)
    }

    @Test
    fun pratyaksh_wed0700_upcomingTodayCyberSecNextNws() {
        val state = WidgetStateResolver.resolve(pratyakshData, LocalDateTime.of(2027, 1, 6, 7, 0))
        assertEquals(WidgetMode.UPCOMING, state.mode)
        assertEquals("UPCOMING · TODAY", state.header)
        assertEquals("Cyber Sec", state.subjectShort)
        assertTrue(state.details.contains("starts 8:00"))
        assertEquals("NEXT  9:00  Network Sec · CS1", state.bottomLine)
    }

    @Test
    fun pratyaksh_sat1100_liveAgenticAiNextCyberSec() {
        val state = WidgetStateResolver.resolve(pratyakshData, LocalDateTime.of(2027, 1, 9, 11, 0))
        assertEquals(WidgetMode.LIVE, state.mode)
        assertEquals("LIVE", state.header)
        assertEquals("Agentic AI", state.subjectShort)
        assertTrue(state.details.contains("till 11:50"))
        assertEquals("NEXT  12:00  Cyber Sec · G2", state.bottomLine)
    }

    @Test
    fun pratyaksh_sat1200_liveCyberSecEndOfDay() {
        val state = WidgetStateResolver.resolve(pratyakshData, LocalDateTime.of(2027, 1, 9, 12, 0))
        assertEquals(WidgetMode.LIVE, state.mode)
        assertEquals("LIVE", state.header)
        assertEquals("Cyber Sec", state.subjectShort)
        assertTrue(state.details.contains("till 12:50"))
        assertEquals("NEXT  End of day", state.bottomLine)
    }

    @Test
    fun pratyaksh_sat1250_upcomingMondayHss() {
        val state = WidgetStateResolver.resolve(pratyakshData, LocalDateTime.of(2027, 1, 9, 12, 50))
        assertEquals(WidgetMode.UPCOMING, state.mode)
        assertEquals("UPCOMING · MONDAY", state.header)
        assertNull(state.countdownTarget)
        assertEquals("Soft Skills", state.subjectShort)
        assertTrue(state.details.contains("starts 10:00"))
    }
}
