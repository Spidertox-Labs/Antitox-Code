package ai.intelli.ui.branding

import ai.intelli.BuildConfig
import ai.intelli.telemetry.IntelliTelemetry
import ai.intelli.ui.onboarding.StartupGate
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * PostHog-controlled brand-name preference & vote ("Intelli AI" vs "AntiTox Code").
 *
 * - Remote gate: PostHog feature flag [FLAG_KEY] (default `false`), so rollout % and ON/OFF are controlled
 *   from the PostHog dashboard without shipping a new APK.
 * - Choice is stored locally in SharedPreferences and reported anonymously via [EVENT_NAME].
 * - Users can also switch anytime from Settings -> About -> App name preference.
 * - Package ID (`ai.intelli`) and Android launcher component stay untouched so updates, shortcuts, and data stay safe.
 */
object BrandNameChoice {
    const val FLAG_KEY = "rebrand_name_poll"
    const val EVENT_NAME = "brand_name_vote"

    internal const val IDLE_DWELL_MS = 12_000L
    internal const val DISMISS_COOLDOWN_MS = 7L * 24 * 60 * 60 * 1000

    private const val PREFS_NAME = "brand_name_choice"
    private const val KEY_CHOICE = "choice"
    private const val KEY_DISMISSED_AT = "dismissed_at"

    enum class Choice(val id: String, val label: String, val subtitle: String) {
        INTELLI("intelli", "Intelli AI", "Keep the classic name you already know"),
        ANTITOX_CODE("antitox_code", "AntiTox Code", "Switch to the new SpiderTox Labs brand");

        companion object {
            fun fromId(raw: String?): Choice? =
                entries.firstOrNull { it.id == raw?.trim()?.lowercase() }
        }
    }

    private val _selected = MutableStateFlow<Choice?>(null)
    val selected: StateFlow<Choice?> = _selected.asStateFlow()

    @Volatile
    private var loaded = false

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun init(context: Context) {
        if (loaded) return
        synchronized(this) {
            if (loaded) return
            _selected.value = Choice.fromId(prefs(context).getString(KEY_CHOICE, null))
            loaded = true
        }
    }

    fun effectiveDisplayName(choice: Choice?): String = choice?.label ?: Choice.INTELLI.label

    internal fun shouldShowPrompt(
        nowMs: Long,
        savedChoice: Choice?,
        dismissedAtMs: Long,
        flagEnabled: Boolean,
        isIdle: Boolean
    ): Boolean {
        if (!flagEnabled || !isIdle) return false
        if (savedChoice != null) return false
        if (dismissedAtMs > 0L && nowMs - dismissedAtMs < DISMISS_COOLDOWN_MS) return false
        return true
    }

    fun canShowNow(context: Context, isIdle: Boolean, flagEnabled: Boolean, nowMs: Long = System.currentTimeMillis()): Boolean {
        init(context)
        val dismissedAt = prefs(context).getLong(KEY_DISMISSED_AT, 0L)
        return shouldShowPrompt(
            nowMs = nowMs,
            savedChoice = _selected.value,
            dismissedAtMs = dismissedAt,
            flagEnabled = flagEnabled,
            isIdle = isIdle
        )
    }

    fun saveChoice(context: Context, choice: Choice, source: String) {
        init(context)
        val changed = _selected.value != choice
        prefs(context).edit()
            .putString(KEY_CHOICE, choice.id)
            .putLong(KEY_DISMISSED_AT, 0L)
            .apply()
        _selected.value = choice
        if (changed || source == "prompt") {
            IntelliTelemetry.capture(
                EVENT_NAME,
                mapOf(
                    "choice" to choice.id,
                    "source" to source,
                    "app_version" to BuildConfig.VERSION_NAME
                )
            )
        }
    }

    fun markDismissed(context: Context, nowMs: Long = System.currentTimeMillis()) {
        init(context)
        prefs(context).edit().putLong(KEY_DISMISSED_AT, nowMs).apply()
    }
}

/** Idle-only startup host gated by the PostHog [BrandNameChoice.FLAG_KEY] feature flag. */
@Composable
fun BrandNameChoiceHost(
    isIdle: Boolean,
    isSetupDone: Boolean
) {
    val context = LocalContext.current
    val startupQuiet by StartupGate.quiet.collectAsState()
    var showDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        BrandNameChoice.init(context)
    }

    LaunchedEffect(isIdle, isSetupDone, startupQuiet) {
        if (!isSetupDone || !startupQuiet || !isIdle) return@LaunchedEffect
        delay(BrandNameChoice.IDLE_DWELL_MS)
        val flagOn = IntelliTelemetry.isFeatureEnabled(BrandNameChoice.FLAG_KEY, defaultValue = false)
        if (BrandNameChoice.canShowNow(context, isIdle = true, flagEnabled = flagOn)) {
            showDialog = true
        }
    }

    if (!showDialog) return

    BrandNameChoiceDialog(
        source = "prompt",
        onDismiss = {
            BrandNameChoice.markDismissed(context)
            showDialog = false
        },
        onSaved = { showDialog = false }
    )
}

/** Reusable dialog letting the user pick between "Intelli AI" and "AntiTox Code" anytime. */
@Composable
fun BrandNameChoiceDialog(
    source: String,
    onDismiss: () -> Unit,
    onSaved: (BrandNameChoice.Choice) -> Unit = { onDismiss() }
) {
    val context = LocalContext.current
    val current by BrandNameChoice.selected.collectAsState()
    var picked by remember(current) { mutableStateOf(current ?: BrandNameChoice.Choice.ANTITOX_CODE) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Outlined.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Choose Your App Name",
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Same app · Same package ai.intelli",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Intelli AI is now also known as AntiTox Code by SpiderTox Labs. Choose whichever name you prefer — your chats, logins, and updates stay safe.",
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                BrandNameChoice.Choice.entries.forEach { option ->
                    val isSelected = picked == option
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { picked = option }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = if (isSelected) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = option.label,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = option.subtitle,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    BrandNameChoice.saveChoice(context, picked, source)
                    Toast.makeText(context, "Saved: ${picked.label}", Toast.LENGTH_SHORT).show()
                    onSaved(picked)
                }
            ) {
                Text("Save choice")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Later")
            }
        }
    )
}
