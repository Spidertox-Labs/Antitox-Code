package ai.intelli.ui.edith

import ai.intelli.data.edith.EdithPreferences as P
import ai.intelli.i18n.L
import ai.intelli.ui.settings.SettingsSection
import ai.intelli.ui.settings.components.*
import ai.intelli.ui.settings.search.SearchableSetting
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ai.intelli.ui.settings.home.DirectoryLinks
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import ai.intelli.ui.settings.search.searchDependency
import kotlin.math.roundToInt

@Composable
internal fun PausePreview() {
    val auto by P.autoSend.state.collectAsState()
    val answers by P.answerSend.state.collectAsState()
    val silence by P.silenceMs.state.collectAsState()
    val mode by P.sendMode.state.collectAsState()
    val ms = silence.coerceIn(600, 4000)
    val duration = L.queue.seconds("%.1f".format(ms / 1000f))
    val pause = if (mode == "pause") L.settings.assistants.fixedExample(duration) else L.settings.assistants.smartExample(duration)
    val hint = when {
        auto -> pause
        answers == "auto" -> "${L.edith.settings.manualSend} · ${L.edith.settings.answersToEdithQuestions} · $pause"
        else -> L.edith.settings.manualSend
    }
    ScreenPreview(hint, pauseFraction = if (auto || answers == "auto") ms / 4000f else null)
}

@Composable
internal fun WhenToSend() {
    PausePreview()
    val auto by P.autoSend.state.collectAsState()
    searchDependency(!auto, "edith.settings.sendAutomaticallyWhenIPause", L.edith.settings.sendAutomaticallyWhenIPause) {
        it == "settings.assistants.pauseType"
    }
    SettingsCardRow {
        SearchableSetting(SettingsSection.EDITH_SEND, L.edith.settings.sendAutomaticallyWhenIPause, hint = L.edith.settings.offNothingIsSentWhileYou, keywords = "auto send silence", edith = "edith_auto_send") {
            SettingsSwitch(L.edith.settings.sendAutomaticallyWhenIPause, auto, P.autoSend::set, hint = L.edith.settings.offNothingIsSentWhileYou)
        }
        if (auto) {
            val fixed = P.sendMode.state.collectAsState().value == "pause"
            SettingsRule()
            SearchableSetting(SettingsSection.EDITH_SEND, L.settings.assistants.pauseType, edith = "edith_auto_send_style") {
                SettingsChoice(L.settings.assistants.pauseType, if (fixed) "pause" else "smart",
                    listOf("smart" to L.edith.settings.smartPause, "pause" to L.edith.settings.fixedPause), P.sendMode::set)
            }
            EdithHint(if (fixed) L.edith.settings.sentAfterAFixedPauseA else L.edith.settings.edithWaitsLongerWhenYouSound)
        }
        SettingsRule()
        SearchableSetting(SettingsSection.EDITH_SEND, L.edith.settings.pauseBeforeSending, keywords = "silence delay seconds", edith = "edith_pause_seconds") {
            EdithInset {
                SettingsSlider(L.edith.settings.pauseBeforeSending, P.silenceMs.state.collectAsState().value.toFloat(), 600f..4000f, 0,
                    format = { L.queue.seconds("%.1f".format(it / 1000f)) }, adjustment = 100f, onChange = { P.silenceMs.set(it.roundToInt()) })
            }
        }
        SettingsRule()
        val answers by P.answerSend.state.collectAsState()
        SearchableSetting(SettingsSection.EDITH_SEND, L.edith.settings.answersToEdithQuestions, keywords = "reply send pause", edith = "edith_answer_send") {
            SettingsChoice(L.edith.settings.answersToEdithQuestions, answers,
                listOf("same" to L.edith.settings.likeEverythingElse, "auto" to L.edith.settings.sendOnPause), P.answerSend::set)
        }
        EdithHint(if (answers == "auto") L.edith.settings.whenEdithJustAskedYouSomething else L.edith.settings.answersAreSentExactlyLikeEverything)
    }
    SendPhrases()
}

@Composable
internal fun FollowUp() {
    val listenAfter by P.listenAfter.state.collectAsState()
    searchDependency(listenAfter == "never", "edith.settings.afterEdithSpeaksListenForYour",
        L.edith.settings.afterEdithSpeaksListenForYour) { it == "edith.settings.waitForAReply" }
    SettingsCardRow {
        SearchableSetting(SettingsSection.EDITH_FOLLOW_UP, L.edith.settings.afterEdithSpeaksListenForYour, keywords = "follow up microphone reply", edith = "edith_listen_after") {
            SettingsChoice(L.edith.settings.afterEdithSpeaksListenForYour, listenAfter,
                listOf("auto" to L.edith.settings.whenItExpectsAnAnswer, "always" to L.common.always, "never" to L.common.never), P.listenAfter::set)
        }
        EdithHint(when (listenAfter) {
            "always" -> L.edith.settings.theMicrophoneOpensAfterEveryAnswer
            "never" -> L.edith.settings.theMicrophoneOnlyOpensWhenYou
            else -> L.edith.settings.edithDecidesAfterDoneWantMe
        })
        if (listenAfter != "never") {
            SettingsRule()
            SearchableSetting(SettingsSection.EDITH_FOLLOW_UP, L.edith.settings.waitForAReply, hint = L.edith.settings.ifYouSayNothingAtAll, keywords = "follow up seconds timeout", edith = "edith_follow_up_seconds") {
                EdithInset {
                    SettingsSlider(L.edith.settings.waitForAReply, P.followUpSeconds.state.collectAsState().value.toFloat(), 2f..30f, 0,
                        format = { L.queue.seconds(it.roundToInt()) }, adjustment = 1f, onChange = { P.followUpSeconds.set(it.roundToInt()) })
                }
            }
        }
        SettingsRule()
        SearchableSetting(SettingsSection.EDITH_FOLLOW_UP, L.edith.settings.longestSingleMessage, keywords = "max capture length seconds", edith = "edith_max_listen_seconds") {
            EdithInset {
                SettingsSlider(L.edith.settings.longestSingleMessage, P.maxListenSeconds.state.collectAsState().value.toFloat(), 15f..300f, 0,
                    format = { L.queue.seconds(it.roundToInt()) }, adjustment = 1f, onChange = { P.maxListenSeconds.set(it.roundToInt()) })
            }
        }
    }
    SettingsCardRow {
        val sideTalk by P.sideTalk.state.collectAsState()
        SearchableSetting(SettingsSection.EDITH_FOLLOW_UP, L.edith.settings.talkingToOtherPeopleNearby, keywords = "side talk ignore conversation", edith = "edith_side_talk") {
            SettingsChoice(L.edith.settings.talkingToOtherPeopleNearby, sideTalk,
                listOf("off" to L.common.off, "smart" to L.edith.settings.smart, "strict" to L.edith.settings.strict), P.sideTalk::set)
        }
        EdithHint(when (sideTalk) {
            "off" -> L.edith.settings.everythingHeardIsForEdith
            "strict" -> L.edith.settings.duringFollowUpListeningEdithOnly
            else -> L.edith.settings.duringFollowUpListeningEdithIgnores
        })
        SettingsRule()
        SearchableSetting(SettingsSection.EDITH_FOLLOW_UP, L.edith.settings.tonesWhenTheMicrophoneOpensAnd, keywords = "sound beep earcons", edith = "edith_earcons") {
            SettingsSwitch(L.edith.settings.tonesWhenTheMicrophoneOpensAnd, P.earcons.state.collectAsState().value, P.earcons::set)
        }
    }
}

@Composable
internal fun Interruptions(open: (SettingsSection) -> Unit) {
    SettingsCardRow {
        val busy by P.busyBehavior.state.collectAsState()
        SearchableSetting(SettingsSection.EDITH_INTERRUPTIONS, L.edith.settings.speakingWhileEdithIsStillWorking, keywords = "interrupt queue busy", edith = "edith_busy_behavior") {
            SettingsChoice(L.edith.settings.speakingWhileEdithIsStillWorking, busy,
                listOf("queue" to L.edith.settings.waitForIt, "interrupt" to L.edith.settings.alwaysInterrupt, "smart" to L.edith.settings.myInterruptPhrases), P.busyBehavior::set)
        }
        if (busy == "smart") EdithHint(L.edith.settings.onlyAMessageThatStartsWith)
    }
    DirectoryLinks(SettingsSection.EDITH_SHORTCUTS to Icons.Outlined.KeyboardVoice, open = open)
}

@Composable
internal fun Recognition() {
    SettingsCardRow {
        SearchableSetting(SettingsSection.EDITH_RECOGNITION, L.edith.settings.speechRecognition, hint = L.edith.settings.thisDeviceUsesAndroidsRecognizerAnd, keywords = "stt transcription dictation") {
            SettingsChoice(L.edith.settings.speechRecognition, P.sttEngine.state.collectAsState().value,
                listOf("auto" to L.edith.settings.sameAsAgent, "claude" to L.common.claude, "agy" to L.common.antigravity, "android" to L.edith.settings.thisDevice), P.sttEngine::set)
        }
        EdithHint(L.edith.settings.thisDeviceUsesAndroidsRecognizerAnd)
        SettingsRule()
        SearchableSetting(SettingsSection.EDITH_RECOGNITION, L.edith.settings.languageEGEnHiEs, keywords = "speech recognition locale") {
            EdithInset {
                SettingsField(L.edith.settings.languageEGEnHiEs, P.sttLanguage.state.collectAsState().value, Modifier.fillMaxWidth(),
                    secret = false, changed = P.sttLanguage::set)
            }
        }
    }
}
