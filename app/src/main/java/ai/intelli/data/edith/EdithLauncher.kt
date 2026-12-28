package ai.intelli.data.edith

import android.content.Context
import android.content.Intent
import android.os.SystemClock
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import ai.intelli.MainActivity
import ai.intelli.R
import ai.intelli.data.voice.AgyVoiceCall
import ai.intelli.data.voice.VoiceCallLauncher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import ai.intelli.i18n.L

internal enum class EdithTalkRoute { CALL_ACTIVE, OPEN_APP, SETTINGS, LISTEN_IN_APP, TALK_OUTSIDE }

/** A restored pet can be running before MainActivity has loaded the Edith preferences. */
internal fun edithTalkRoute(
    callActive: Boolean, attached: Boolean, voiceEnabled: Boolean, hasMic: Boolean, inApp: Boolean
): EdithTalkRoute = when {
    callActive -> EdithTalkRoute.CALL_ACTIVE
    !attached -> EdithTalkRoute.OPEN_APP
    !voiceEnabled -> EdithTalkRoute.SETTINGS
    // In the app, startListening supplies the actionable microphone permission notice.
    inApp -> EdithTalkRoute.LISTEN_IN_APP
    !hasMic -> EdithTalkRoute.OPEN_APP
    else -> EdithTalkRoute.TALK_OUTSIDE
}

/**
 * Talking to Edith from the Quick Settings tile, app shortcut, floating orb or pet. [talkOutside] starts
 * the microphone service while [EdithTalkActivity] or an overlay is visible. The service stops again
 * once Edith has been idle a while, unless hands-free is on. When Edith then wants
 * to show something in the app (a chat, the IDE, settings), Antitox Code comes to the front.
 */
object EdithLauncher {
    private const val TAG = "EdithLauncher"
    /** The tile's and the shortcut's intent action for [EdithTalkActivity]. */
    const val ACTION_TALK = "ai.intelli.edith.LAUNCH_TALK"
    private const val SHORTCUT_ID = "edith_talk"
    /** Idle this long after a talk from outside, the microphone service stops again (hands-free off). */
    private const val SERVICE_IDLE_MS = 10_000L
    /** How long after Edith was used from outside a request to show something in the app still brings it forward. */
    private const val RECENT_USE_MS = 120_000L
    /** While Edith is still busy with something asked from outside, this long. */
    private const val BUSY_USE_MS = 15 * 60_000L

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var observing = false
    /** A talk from outside started the microphone service (hands-free was off): it stops it again when Edith is idle. */
    private var startedService = false
    @Volatile private var lastUse = 0L

    /** Edith was used from outside the app just now (a tap, a long-press, a notice). */
    fun noteUse() {
        lastUse = SystemClock.elapsedRealtime()
    }

    /** Starts following Edith (once; after [EdithController.attach]). Main thread. */
    fun attach(context: Context) {
        if (observing || !EdithController.isAttached) return
        val a = context.applicationContext
        observing = true

        // the microphone service a talk from outside started stops again once Edith has been idle a while
        scope.launch {
            EdithController.phase.collectLatest { p ->
                if (p != EdithController.Phase.IDLE && p != EdithController.Phase.OFF) return@collectLatest
                delay(SERVICE_IDLE_MS)
                if (startedService && !EdithPreferences.handsFree.value && !EdithController.panelOpen.value) {
                    startedService = false
                    EdithService.stop()
                }
            }
        }

        // Edith wants to show something in the app (a chat, the IDE, settings): bring Intelli to the front
        scope.launch {
            combine(EdithController.settingsRequest, EdithController.vm.requestedViewMode) { s, m -> s != null || m != null }
                .collect { wanted -> if (wanted && usedFromOutside()) openApp(a) }
        }

        // "Edith" in the long-press menu of the app icon while Edith (with its voice) is on
        scope.launch {
            combine(EdithPreferences.enabled.state, EdithPreferences.voiceAssistant.state) { e, v -> e && v }
                .distinctUntilChanged()
                .collect { on ->
                    runCatching {
                        if (on) ShortcutManagerCompat.pushDynamicShortcut(a, shortcut(a))
                        else ShortcutManagerCompat.removeDynamicShortcuts(a, listOf(SHORTCUT_ID))
                    }.onFailure { Log.w(TAG, "shortcut: ${it.message}") }
                }
        }
    }

    private fun usedFromOutside(): Boolean {
        if (VoiceCallLauncher.appVisible.value || lastUse == 0L) return false
        val since = SystemClock.elapsedRealtime() - lastUse
        val p = EdithController.phase.value
        val busy = p == EdithController.Phase.LISTENING || p == EdithController.Phase.THINKING || p == EdithController.Phase.SPEAKING
        return since < RECENT_USE_MS || (busy && since < BUSY_USE_MS) ||
            EdithController.panelOpen.value || EdithController.quickSettingsOpen.value
    }

    /** [inApp] resumes a signed talk request once MainActivity is in front. Recheck after that handoff. */
    fun launch(context: Context, inApp: Boolean = false) {
        if (!readyForService(context, inApp)) return
        attach(context)
        talkOutside(context.applicationContext)
    }

    /** A call can start while Android is bringing up the one-shot microphone service. */
    internal fun acceptServiceTalk(context: Context): Boolean {
        if (readyForService(context, inApp = false)) return true
        startedService = false
        return false
    }

    /** Handle setup and foreground requests here. Only a ready background talk needs the service. */
    private fun readyForService(context: Context, inApp: Boolean): Boolean {
        val attached = EdithController.isAttached
        if (inApp && !attached) return false
        if (attached && !EdithController.userPresent()) {
            Toast.makeText(context, L.homescreen.scriptControls.unlockThePhoneFirst, Toast.LENGTH_LONG).show()
            return false
        }
        val route = edithTalkRoute(
            callActive = AgyVoiceCall.state.value.active,
            attached = attached,
            voiceEnabled = EdithPreferences.enabled.value && EdithPreferences.voiceAssistant.value,
            hasMic = attached && EdithController.hasMic(),
            inApp = inApp
        )
        when (route) {
            EdithTalkRoute.CALL_ACTIVE ->
                Toast.makeText(context, L.edith.launcher.callActive, Toast.LENGTH_LONG).show()
            EdithTalkRoute.OPEN_APP ->
                openApp(context, Intent().putExtra(EdithTileService.EXTRA_TALK, true))
            EdithTalkRoute.SETTINGS -> {
                EdithController.vm.requestSettingsSection("EDITH")
                if (!inApp) openApp(context)
            }
            EdithTalkRoute.LISTEN_IN_APP -> EdithController.startListening()
            EdithTalkRoute.TALK_OUTSIDE -> return true
        }
        return false
    }

    private fun talkOutside(a: Context) {
        noteUse()
        if (EdithService.isRunning) {
            EdithController.onMicPressed()
            return
        }
        val started = runCatching { EdithService.talk(a) }
        if (started.isFailure) {
            Log.w(TAG, "talk: ${started.exceptionOrNull()?.message}")
            reportTalkFailure(L.edith.launcher.microphoneRefused)
            return
        }
        startedService = true
        // the service says nothing when Android refuses it: check that it came up
        scope.launch {
            delay(2500)
            if (startedService && !EdithService.isRunning) {
                startedService = false
                reportTalkFailure(L.edith.launcher.microphoneRefused)
            }
        }
    }

    /** A pet or shortcut works even when the user has turned off the floating Edith notices. */
    internal fun reportTalkFailure(message: String) {
        EdithController.showProblem(message)
        scope.launch {
            if (VoiceCallLauncher.appVisible.value) return@launch
            val context = EdithController.app
            val floating = EdithPreferences.floating.value && !EdithPreferences.floatingHidden.value &&
                !AgyVoiceCall.state.value.active && runCatching { Settings.canDrawOverlays(context) }.getOrDefault(false)
            if (!floating) Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        }
    }

    fun openApp(context: Context, extras: Intent? = null) {
        EdithController.panelOpen.value = false
        EdithController.quickSettingsOpen.value = false
        val intent = Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        extras?.extras?.let { intent.putExtras(it) }
        runCatching {
            if (intent.getBooleanExtra(EdithTileService.EXTRA_TALK, false)) {
                ai.intelli.data.security.AppIntentKey.sign(context, intent, ai.intelli.data.security.AppIntentKey.EDITH_TALK)
            }
            context.startActivity(intent)
        }.onFailure {
            Log.w(TAG, "open app: ${it.message}")
            Toast.makeText(context, L.edith.launcher.openFailed, Toast.LENGTH_LONG).show()
        }
    }

    private fun shortcut(context: Context): ShortcutInfoCompat =
        ShortcutInfoCompat.Builder(context, SHORTCUT_ID)
            .setShortLabel("Edith")
            .setLongLabel(L.edith.launcher.talkToEdith)
            .setIcon(ai.intelli.data.homescreen.ShortcutIcons.icon(context, SHORTCUT_ID) ?: IconCompat.createWithResource(context, R.drawable.ic_shortcut_edith))
            .setIntent(Intent(context, EdithTalkActivity::class.java).setAction(ACTION_TALK))
            .build()

    /** Asks the launcher to put the Edith shortcut on the home screen. False when it can't. */
    fun pinShortcut(context: Context): Boolean = runCatching {
        val info = shortcut(context)
        // already there (added again with another icon): launchers often ignore a second request, so update it too
        if (ShortcutManagerCompat.getShortcuts(context, ShortcutManagerCompat.FLAG_MATCH_PINNED).any { it.id == SHORTCUT_ID }) {
            ShortcutManagerCompat.updateShortcuts(context, listOf(info))
        }
        ShortcutManagerCompat.isRequestPinShortcutSupported(context) &&
            ShortcutManagerCompat.requestPinShortcut(context, info, null)
    }.getOrDefault(false)

    /** "Add to home screen": the icon dialog first, then [pinShortcut]; [onFail] when the launcher can't add it. */
    fun askPin(context: Context, onFail: (Context) -> Unit) {
        ai.intelli.data.homescreen.ShortcutIconPicker.ask(
            context,
            ai.intelli.data.homescreen.ShortcutIconPicker.Request(
                SHORTCUT_ID, "Edith", { IconCompat.createWithResource(it, R.drawable.ic_shortcut_edith) }
            ) { c -> if (!pinShortcut(c)) onFail(c) }
        )
    }
}
