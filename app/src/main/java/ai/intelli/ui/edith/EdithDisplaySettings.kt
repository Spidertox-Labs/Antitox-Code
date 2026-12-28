package ai.intelli.ui.edith

import ai.intelli.data.edith.EdithController.Phase
import ai.intelli.data.edith.EdithPreferences as P
import ai.intelli.i18n.L
import ai.intelli.ui.settings.SettingsSection
import ai.intelli.ui.settings.LocalSettingsPresented
import ai.intelli.ui.settings.LocalSettingsReady
import ai.intelli.ui.settings.homeValue
import ai.intelli.ui.settings.components.*
import ai.intelli.ui.settings.search.SearchableSetting
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ai.intelli.data.edith.EdithAvatar
import ai.intelli.ui.components.AppDropdownMenu
import ai.intelli.ui.components.rememberFilePickerLauncher
import ai.intelli.ui.settings.search.searchDependency
import ai.intelli.ui.settings.search.searchableSetting
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/** A listening frame and, on the display pages, the separate resting orb. No real capture or actions. */
@Composable
internal fun ScreenPreview(sendHint: String? = null, pauseFraction: Float? = null) {
    val fullscreen = P.orbStyle.state.homeValue() == "fullscreen"
    val style = if (fullscreen) L.edith.settings.fullScreen else L.edith.settings.floatingCard
    val status = P.showActivity.state.homeValue()
    // FullScreenEdith keeps the transcript visible in quiet mode even while listening.
    val transcript = P.showTranscript.state.homeValue() || (fullscreen && P.quietMode.state.homeValue())
    val size = if (sendHint == null) P.orbSize.state.homeValue() else null
    val idle = when (size) {
        null -> null
        "tiny" -> L.edith.settings.tiny
        "normal" -> L.edith.settings.normal
        "hidden" -> L.edith.settings.hidden
        else -> L.edith.settings.small
    }
    val description = listOfNotNull(
        if (status) L.edith.overlay.listening else null,
        if (transcript) L.settings.assistants.speech else null,
        sendHint, idle?.let { "${L.edith.settings.orbWhileIdle} · $it" }
    ).joinToString(" · ")
    SettingsPreview(description, label = "${L.settings.alpha.preview} · $style") {
        val phase = Phase.LISTENING
        val accent = accentOf(phase)
        val bounds = if (fullscreen) Modifier.clip(RoundedCornerShape(12.dp))
            else Modifier.widthIn(max = 340.dp)
        Column(bounds.align(Alignment.CenterHorizontally).fillMaxWidth()
            .edithConversationSurface(fullscreen, accent).padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = if (fullscreen) Alignment.CenterHorizontally else Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(6.dp)) {
            EdithRibbons(phase, Modifier.fillMaxWidth().height(if (fullscreen) 64.dp else 44.dp),
                amplitude = { .62f }, position = { 1.3f })
            if (status) Row(verticalAlignment = Alignment.CenterVertically) {
                PulseDot(accent, working = false)
                Spacer(Modifier.width(9.dp))
                Text(L.edith.overlay.listening, color = Color.White, fontWeight = FontWeight.SemiBold,
                    fontSize = if (fullscreen) 17.sp else 14.sp)
            }
            if (transcript) Text(L.settings.assistants.speech,
                color = Color.White.copy(alpha = if (fullscreen) 1f else .85f),
                fontSize = if (fullscreen) 19.sp else 12.5.sp,
                fontStyle = if (fullscreen) FontStyle.Normal else FontStyle.Italic,
                textAlign = if (fullscreen) TextAlign.Center else TextAlign.Start)
            if (pauseFraction != null) EdithSendTrack(pauseFraction)
            if (sendHint != null) Text(sendHint, color = Color.White.copy(alpha = .78f),
                style = MaterialTheme.typography.bodySmall)
        }
        if (size != null) Box(Modifier.fillMaxWidth().heightIn(min = 54.dp), contentAlignment = Alignment.CenterStart) {
            SettingsActions(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                Text(L.edith.settings.orbWhileIdle, Modifier.padding(end = 12.dp), style = MaterialTheme.typography.bodyMedium)
                Box(Modifier.widthIn(min = 54.dp), contentAlignment = Alignment.Center) {
                    if (size == "hidden") Text(L.edith.settings.hidden, style = MaterialTheme.typography.labelLarge)
                    else IdleOrb(idleOrbSize(size), 0, false)
                }
            }
        }
    }
}

@Composable
internal fun ConversationDisplay() {
    ScreenPreview()
    SettingsCardRow {
        SearchableSetting(SettingsSection.EDITH_CONVERSATION, L.edith.settings.keepTheScreenOn, hint = L.edith.settings.whileItsActiveWhileEdithListens, keywords = "awake display wake lock", edith = "edith_keep_screen_on") {
            SettingsChoice(L.edith.settings.keepTheScreenOn, P.keepScreenOn.state.collectAsState().value,
                listOf("always" to L.edith.settings.whileEdithIsOn, "active" to L.edith.settings.whileItsActive, "off" to L.common.never), P.keepScreenOn::set)
        }
        EdithHint(L.edith.settings.whileItsActiveWhileEdithListens)
        SettingsRule()
        SearchableSetting(SettingsSection.EDITH_CONVERSATION, L.settings.assistants.display, edith = "edith_orb_style") {
            SettingsChoice(L.settings.assistants.display, P.orbStyle.state.collectAsState().value,
                listOf("floating" to L.edith.settings.floatingCard, "fullscreen" to L.edith.settings.fullScreen), P.orbStyle::set)
        }
        SettingsRule()
        SearchableSetting(SettingsSection.EDITH_CONVERSATION, L.edith.settings.orbWhileIdle, hint = L.edith.settings.dragTheOrbAnywhereItRests, keywords = "size bubble hide tiny", edith = "edith_idle_orb") {
            SettingsChoice(L.edith.settings.orbWhileIdle, P.orbSize.state.collectAsState().value,
                listOf("tiny" to L.edith.settings.tiny, "small" to L.edith.settings.small, "normal" to L.edith.settings.normal, "hidden" to L.edith.settings.hidden), P.orbSize::set)
        }
        EdithHint(L.edith.settings.dragTheOrbAnywhereItRests)
    }
    SettingsCardRow {
        SearchableSetting(SettingsSection.EDITH_CONVERSATION, L.edith.settings.vibrateWhenListeningStarts, keywords = "haptic buzz", edith = "edith_haptics") {
            SettingsSwitch(L.edith.settings.vibrateWhenListeningStarts, P.haptics.state.collectAsState().value, P.haptics::set)
        }
        SettingsRule()
        SearchableSetting(SettingsSection.EDITH_CONVERSATION, L.edith.settings.showWhatEdithIsDoing, hint = L.edith.settings.aSlimStatusLineCheckingThe, keywords = "activity status line", edith = "edith_show_activity") {
            SettingsSwitch(L.edith.settings.showWhatEdithIsDoing, P.showActivity.state.collectAsState().value, P.showActivity::set, hint = L.edith.settings.aSlimStatusLineCheckingThe)
        }
        SettingsRule()
        SearchableSetting(SettingsSection.EDITH_CONVERSATION, L.edith.settings.showWhatEdithHeardAndSaid, keywords = "transcript captions subtitles", edith = "edith_show_transcript") {
            SettingsSwitch(L.edith.settings.showWhatEdithHeardAndSaid, P.showTranscript.state.collectAsState().value, P.showTranscript::set)
        }
    }
}

@Composable
internal fun OutsideApp() {
    val context = LocalContext.current
    val floating by P.floating.state.collectAsState()
    var canDraw by remember { mutableStateOf(android.provider.Settings.canDrawOverlays(context)) }
    val owner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    if (LocalSettingsReady.current) DisposableEffect(owner) {
        val obs = androidx.lifecycle.LifecycleEventObserver { _, e ->
            if (e == androidx.lifecycle.Lifecycle.Event.ON_RESUME) canDraw = android.provider.Settings.canDrawOverlays(context)
        }
        owner.lifecycle.addObserver(obs)
        onDispose { owner.lifecycle.removeObserver(obs) }
    }
    searchDependency(canDraw, "edith.settings.floatOverOtherApps", L.edith.settings.floatOverOtherApps) {
        it == "common.allow"
    }
    val openOverlaySettings = {
        runCatching {
            context.startActivity(
                android.content.Intent(android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION, android.net.Uri.parse("package:${context.packageName}"))
                    .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
        Unit
    }
    SettingsCardRow {
        SearchableSetting(
            SettingsSection.EDITH_OUTSIDE, L.edith.settings.floatOverOtherApps, hint = L.edith.settings.outsideIntelliTheOrbFloatsOver,
            keywords = "overlay draw orb bubble"
        ) {
            SettingsSwitch(
                L.edith.settings.floatOverOtherApps,
                floating, onChange = { on ->
                    P.floating.set(on)
                    if (on) P.floatingHidden.set(false)
                    if (on && !canDraw) openOverlaySettings()
                }, hint = L.edith.settings.outsideIntelliTheOrbFloatsOver
            )
        }
        EdithHint(if (canDraw) L.common.allowed else L.edith.settings.needsDisplayOverOtherAppsFor)
        if (!canDraw) EdithInset {
            TextButton(onClick = openOverlaySettings, modifier = Modifier.searchableSetting(
                SettingsSection.EDITH_OUTSIDE, L.common.allow, keywords = "overlay permission")) { Text(L.common.allow) }
        }
    }
}

@Composable
internal fun EdithAvatarSection() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val on = P.avatarEnabled.state.homeValue()
    val fill = P.avatarScale.state.homeValue().coerceIn(.6f, 1f)
    val version = EdithAvatar.version.homeValue()
    val presented = LocalSettingsPresented.current
    val ready = LocalSettingsReady.current
    // survives the activity being recreated while the system picker is open
    var pickFor by rememberSaveable { mutableStateOf<EdithAvatar.Slot?>(null) }
    var crop by remember { mutableStateOf<Pair<EdithAvatar.Slot, android.graphics.Bitmap>?>(null) }
    var removing by remember { mutableStateOf<EdithAvatar.Slot?>(null) }
    var menuFor by remember { mutableStateOf<EdithAvatar.Slot?>(null) }
    var busy by remember { mutableStateOf(false) }
    // Enabled avatars are already decoded by the shared owner. Only the disabled
    // gallery needs its own snapshot, and import can replace several files in a row.
    var saved by remember(version) { mutableStateOf<EdithAvatar.Images?>(null) }
    val previews = if (on) EdithAvatar.shown.homeValue() ?: saved else saved
    if (!on && ready && !busy && saved == null) LaunchedEffect(version) {
        if (!P.avatarEnabled.value) saved = EdithAvatar.Images(EdithAvatar.loadAll())
    }
    val loaded = ready && (on || previews != null)
    fun toast(text: String) = Toast.makeText(context, text, Toast.LENGTH_SHORT).show()

    val picker = rememberFilePickerLauncher(ActivityResultContracts.GetContent()) { uri ->
        val slot = pickFor
        pickFor = null
        if (uri == null || slot == null) return@rememberFilePickerLauncher
        busy = true
        scope.launch {
            val bmp = EdithAvatar.decodeSource(context, uri)
            busy = false
            if (bmp == null) toast(L.edith.settings.avatarCouldNotRead) else crop = slot to bmp
        }
    }
    val folderPicker = rememberFilePickerLauncher(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri == null) return@rememberFilePickerLauncher
        busy = true
        scope.launch {
            val n = EdithAvatar.importFolder(context, uri)
            busy = false
            if (n > 0) {
                if (!P.avatarEnabled.value) P.avatarEnabled.set(true)
                toast(L.edith.settings.avatarImported(n))
            } else {
                toast(L.edith.settings.avatarNoneFound)
            }
        }
    }
    fun pick(slot: EdithAvatar.Slot) {
        pickFor = slot
        try { picker.launch("image/*") } catch (_: Throwable) { pickFor = null; toast(L.edith.settings.avatarNoPicker) }
    }
    fun label(slot: EdithAvatar.Slot) = when (slot) {
        EdithAvatar.Slot.IDLE -> L.edith.settings.avatarIdle
        EdithAvatar.Slot.LISTENING -> L.edith.settings.avatarListening
        EdithAvatar.Slot.THINKING -> L.edith.settings.avatarThinking
        EdithAvatar.Slot.SPEAKING -> L.edith.settings.avatarSpeaking
        EdithAvatar.Slot.ATTENTION -> L.edith.settings.avatarAttention
        EdithAvatar.Slot.BANNER -> L.edith.settings.avatarBanner
    }

    SettingsCardRow {
        SearchableSetting(
            SettingsSection.EDITH_AVATAR, L.edith.settings.customAvatar, hint = L.edith.settings.customAvatarHint,
            keywords = "picture image photo face orb"
        ) {
            SettingsSwitch(L.edith.settings.customAvatar, on, { enabled ->
                if (!enabled) saved = previews
                P.avatarEnabled.set(enabled)
            }, hint = L.edith.settings.customAvatarHint, enabled = !busy)
        }
        BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
            val width = maxOf(80.dp, 72.dp * LocalDensity.current.fontScale)
            val columns = when {
                maxWidth >= width * 6 -> 6
                maxWidth >= width * 3 -> 3
                maxWidth >= width * 2 -> 2
                else -> 1
            }
            Column {
                EdithAvatar.Slot.entries.chunked(columns).forEach { slots ->
                    Row(Modifier.fillMaxWidth()) {
                        slots.forEach { slot ->
                            val assigned = previews?.has(slot) == true
                            Box(Modifier.weight(1f).then(avatarTarget(slot))) {
                                AvatarChoice(slot, label(slot), previews?.get(slot), assigned, on, fill,
                                    enabled = loaded && !busy, horizontal = columns == 1) {
                                    if (assigned) menuFor = slot else pick(slot)
                                }
                                AppDropdownMenu(expanded = presented && assigned && menuFor == slot, onDismissRequest = { menuFor = null }) {
                                    DropdownMenuItem(text = { Text(L.common.change) }, onClick = { menuFor = null; pick(slot) })
                                    DropdownMenuItem(text = { Text(L.edith.settings.avatarAdjust) }, onClick = {
                                        menuFor = null
                                        busy = true
                                        scope.launch {
                                            val src = EdithAvatar.loadSource(slot)
                                            busy = false
                                            if (src == null) toast(L.edith.settings.avatarCouldNotRead) else crop = slot to src
                                        }
                                    })
                                    DropdownMenuItem(text = { Text(L.common.remove) }, onClick = {
                                        menuFor = null
                                        removing = slot
                                    })
                                }
                            }
                        }
                    }
                }
            }
        }
        EdithHint(L.edith.settings.avatarSlotsHint)
        if (on && loaded && previews?.has(EdithAvatar.Slot.IDLE) != true) EdithHint(L.edith.settings.avatarNoIdleHint)
        searchDependency(!on || (loaded && previews?.isEmpty != false), "edith.settings.customAvatar", L.edith.settings.customAvatar) {
            it == "edith.settings.avatarSize"
        }
        if (on && previews?.isEmpty == false) EdithInset {
            SearchableSetting(SettingsSection.EDITH_AVATAR, L.edith.settings.avatarSize, keywords = "avatar scale") {
                SettingsSlider(L.edith.settings.avatarSize, fill, 0.6f..1f, 0,
                    format = { L.settings.shell.percent((it * 100).roundToInt()) },
                    adjustment = .01f, onChange = P.avatarScale::set)
            }
        }
        TextButton(modifier = Modifier.padding(horizontal = 8.dp).searchableSetting(
            SettingsSection.EDITH_AVATAR, L.edith.settings.avatarImportFolder, hint = L.edith.settings.avatarImportFolderHint,
            keywords = "avatar pictures images"
        ), enabled = !busy, onClick = {
            try { folderPicker.launch(null) } catch (_: Throwable) { toast(L.edith.settings.avatarNoPicker) }
        }) { Text(L.edith.settings.avatarImportFolder) }
        EdithHint(L.edith.settings.avatarImportFolderHint)
    }

    if (!presented) return
    removing?.let { slot ->
        AlertDialog(onDismissRequest = { removing = null }, title = { Text(label(slot)) },
            text = { Text(L.settings.assistants.removePicture, Modifier.verticalScroll(rememberScrollState())) },
            confirmButton = { TextButton(onClick = {
                removing = null
                busy = true
                scope.launch { try { EdithAvatar.remove(slot) } finally { busy = false } }
            }) { Text(L.common.remove) } },
            dismissButton = { TextButton(onClick = { removing = null }) { Text(L.common.cancel) } })
    }
    crop?.let { (slot, bmp) ->
        AvatarCropDialog(bmp, onDismiss = { crop = null }) { source, round ->
            crop = null
            busy = true
            scope.launch {
                try {
                    if (EdithAvatar.save(slot, source, round)) {
                        if (!P.avatarEnabled.value) P.avatarEnabled.set(true)
                    } else toast(L.edith.settings.avatarCouldNotSave)
                } finally {
                    busy = false
                }
            }
        }
    }
}

private fun avatarTarget(slot: EdithAvatar.Slot): Modifier = when (slot) {
    EdithAvatar.Slot.IDLE -> Modifier.searchableSetting(SettingsSection.EDITH_AVATAR, L.edith.settings.avatarIdle)
    EdithAvatar.Slot.LISTENING -> Modifier.searchableSetting(SettingsSection.EDITH_AVATAR, L.edith.settings.avatarListening)
    EdithAvatar.Slot.THINKING -> Modifier.searchableSetting(SettingsSection.EDITH_AVATAR, L.edith.settings.avatarThinking)
    EdithAvatar.Slot.SPEAKING -> Modifier.searchableSetting(SettingsSection.EDITH_AVATAR, L.edith.settings.avatarSpeaking)
    EdithAvatar.Slot.ATTENTION -> Modifier.searchableSetting(SettingsSection.EDITH_AVATAR, L.edith.settings.avatarAttention)
    EdithAvatar.Slot.BANNER -> Modifier.searchableSetting(SettingsSection.EDITH_AVATAR, L.edith.settings.avatarBanner)
}

@Composable
private fun AvatarChoice(
    slot: EdithAvatar.Slot, label: String, image: ImageBitmap?, assigned: Boolean, on: Boolean,
    fill: Float, enabled: Boolean, horizontal: Boolean, click: () -> Unit
) {
    val size = 52.dp
    val choice = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).settingsFocusRing()
        .clickable(enabled, role = Role.Button, onClickLabel = if (assigned) L.common.edit else L.common.add, onClick = click)
        .padding(4.dp)
    val artwork: @Composable () -> Unit = {
        if (!on) {
            Box(Modifier.size(size).clip(CircleShape).border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
                contentAlignment = Alignment.Center) {
                if (image != null && assigned) androidx.compose.foundation.Image(image, null, Modifier.fillMaxSize())
                else Icon(Icons.Outlined.Add, null)
            }
        } else Box(Modifier.size(size)) {
            // The enabled grid doubles as the size preview. Empty slots show their actual fallback.
            Box(Modifier.fillMaxSize().alpha(if (assigned) 1f else .65f)) {
                when (slot) {
                    EdithAvatar.Slot.IDLE -> IdleOrb(size, 0, false)
                    EdithAvatar.Slot.ATTENTION -> IdleOrb(size, 0, true)
                    EdithAvatar.Slot.BANNER -> EdithBotBadge(size)
                    else -> {
                        val phase = when (slot) {
                            EdithAvatar.Slot.SPEAKING -> Phase.SPEAKING
                            EdithAvatar.Slot.LISTENING -> Phase.LISTENING
                            else -> Phase.THINKING
                        }
                        Canvas(Modifier.fillMaxSize()) { drawActiveOrb(phase, image, fill, smooth = .35f) }
                    }
                }
            }
            if (!assigned) Icon(Icons.Outlined.Add, null, Modifier.align(Alignment.BottomEnd)
                .size(18.dp).background(settingsCardColor(), CircleShape))
        }
    }
    if (horizontal) Row(choice, verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        artwork()
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
    } else Column(choice, horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)) {
        artwork()
        Text(label, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
