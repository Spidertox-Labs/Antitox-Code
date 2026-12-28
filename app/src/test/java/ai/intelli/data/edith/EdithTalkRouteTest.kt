package ai.intelli.data.edith

import org.junit.Assert.assertEquals
import org.junit.Test

class EdithTalkRouteTest {
    private fun route(
        callActive: Boolean = false,
        attached: Boolean = true,
        voiceEnabled: Boolean = true,
        hasMic: Boolean = true,
        inApp: Boolean = false
    ) = edithTalkRoute(callActive, attached, voiceEnabled, hasMic, inApp)

    @Test fun restoredPetWaitsForPreferencesBeforeDecidingWhetherToOpenSettings() {
        assertEquals(EdithTalkRoute.OPEN_APP, route(attached = false, voiceEnabled = false, hasMic = false))
        assertEquals(EdithTalkRoute.SETTINGS, route(inApp = true, voiceEnabled = false, hasMic = false))
        assertEquals(EdithTalkRoute.LISTEN_IN_APP, route(inApp = true))
    }

    @Test fun disabledVoiceGoesToSetupBeforeAskingForTheMicrophone() {
        assertEquals(EdithTalkRoute.SETTINGS, route(voiceEnabled = false))
        assertEquals(EdithTalkRoute.SETTINGS, route(voiceEnabled = false, hasMic = false))
    }

    @Test fun missingPermissionHandsOffOnceToTheInAppPermissionNotice() {
        assertEquals(EdithTalkRoute.OPEN_APP, route(hasMic = false))
        assertEquals(EdithTalkRoute.LISTEN_IN_APP, route(inApp = true, hasMic = false))
    }

    @Test fun aCallBlocksBothTheInitialTapAndDelayedDelivery() {
        assertEquals(EdithTalkRoute.TALK_OUTSIDE, route())
        assertEquals(EdithTalkRoute.CALL_ACTIVE, route(callActive = true))
        assertEquals(EdithTalkRoute.CALL_ACTIVE, route(callActive = true, attached = false))
        assertEquals(EdithTalkRoute.CALL_ACTIVE, route(callActive = true, inApp = true))
    }
}
