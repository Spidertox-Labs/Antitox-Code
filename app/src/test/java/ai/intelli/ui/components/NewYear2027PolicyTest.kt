package ai.intelli.ui.components

import java.util.Calendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NewYear2027PolicyTest {
    private fun epoch(year: Int, monthZeroBased: Int, day: Int): Long =
        Calendar.getInstance().apply {
            clear()
            set(year, monthZeroBased, day, 12, 0, 0)
        }.timeInMillis

    @Test fun yearOfMatchesCalendarYear() {
        assertEquals(2026, NewYear2027Policy.yearOf(epoch(2026, Calendar.DECEMBER, 29)))
        assertEquals(2027, NewYear2027Policy.yearOf(epoch(2027, Calendar.JANUARY, 1)))
        assertEquals(2028, NewYear2027Policy.yearOf(epoch(2028, Calendar.JANUARY, 1)))
    }

    @Test fun shouldShowOnlyOnceDuring2027WhenEnabled() {
        assertFalse(NewYear2027Policy.shouldShow(seen = false, nowYear = 2026, flagEnabled = true))
        assertTrue(NewYear2027Policy.shouldShow(seen = false, nowYear = 2027, flagEnabled = true))
        assertFalse(NewYear2027Policy.shouldShow(seen = true, nowYear = 2027, flagEnabled = true))
        assertFalse(NewYear2027Policy.shouldShow(seen = false, nowYear = 2027, flagEnabled = false))
        assertFalse(NewYear2027Policy.shouldShow(seen = false, nowYear = 2028, flagEnabled = true))
    }

    @Test fun distinguishesFresh2027DownloadsFromReturningUsers() {
        assertTrue(NewYear2027Policy.isNew2027Download(firstInstallYear = 2027, isSetupDone = true))
        assertTrue(NewYear2027Policy.isNew2027Download(firstInstallYear = 2026, isSetupDone = false))
        assertFalse(NewYear2027Policy.isNew2027Download(firstInstallYear = 2026, isSetupDone = true))
    }
}
