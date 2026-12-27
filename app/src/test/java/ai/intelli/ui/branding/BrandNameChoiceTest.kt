package ai.intelli.ui.branding

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BrandNameChoiceTest {
    private val day = 24L * 60 * 60 * 1000
    private val now = 10_000_000_000L

    @Test
    fun parsesChoiceIdsSafely() {
        assertEquals(BrandNameChoice.Choice.INTELLI, BrandNameChoice.Choice.fromId("intelli"))
        assertEquals(BrandNameChoice.Choice.ANTITOX_CODE, BrandNameChoice.Choice.fromId(" AntiTox_Code "))
        assertNull(BrandNameChoice.Choice.fromId(null))
        assertNull(BrandNameChoice.Choice.fromId("unknown"))
    }

    @Test
    fun returnsEffectiveDisplayName() {
        assertEquals("Intelli AI", BrandNameChoice.effectiveDisplayName(null))
        assertEquals("Intelli AI", BrandNameChoice.effectiveDisplayName(BrandNameChoice.Choice.INTELLI))
        assertEquals("AntiTox Code", BrandNameChoice.effectiveDisplayName(BrandNameChoice.Choice.ANTITOX_CODE))
    }

    @Test
    fun hidesWhenFlagOffOrAlreadyVotedOrBusy() {
        assertFalse(BrandNameChoice.shouldShowPrompt(now, null, 0L, flagEnabled = false, isIdle = true))
        assertFalse(BrandNameChoice.shouldShowPrompt(now, null, 0L, flagEnabled = true, isIdle = false))
        assertFalse(BrandNameChoice.shouldShowPrompt(now, BrandNameChoice.Choice.INTELLI, 0L, flagEnabled = true, isIdle = true))
        assertFalse(BrandNameChoice.shouldShowPrompt(now, BrandNameChoice.Choice.ANTITOX_CODE, 0L, flagEnabled = true, isIdle = true))
    }

    @Test
    fun respectsSevenDayCooldownAfterDismiss() {
        val dismissedAt = now - 6 * day
        assertFalse(BrandNameChoice.shouldShowPrompt(now, null, dismissedAt, flagEnabled = true, isIdle = true))
        assertFalse(BrandNameChoice.shouldShowPrompt(now, null, now - 7 * day + 1, flagEnabled = true, isIdle = true))
        assertTrue(BrandNameChoice.shouldShowPrompt(now, null, now - 7 * day, flagEnabled = true, isIdle = true))
    }

    @Test
    fun showsWhenFlagEnabledIdleAndNotVoted() {
        assertTrue(BrandNameChoice.shouldShowPrompt(now, null, 0L, flagEnabled = true, isIdle = true))
    }
}
