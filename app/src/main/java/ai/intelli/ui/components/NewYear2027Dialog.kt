package ai.intelli.ui.components

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import ai.intelli.BuildConfig
import ai.intelli.telemetry.IntelliTelemetry
import java.util.Calendar
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/** Pure gating rules for the one-time 2027 greeting popup (easy to unit test without Android). */
internal object NewYear2027Policy {
    const val PREFS_NAME = "antitox_seasonal_prefs"
    const val KEY_SEEN = "ny2027_popup_seen"
    const val FLAG_KEY = "new_year_2027_popup"

    fun yearOf(epochMs: Long): Int {
        val cal = Calendar.getInstance()
        cal.timeInMillis = epochMs
        return cal.get(Calendar.YEAR)
    }

    /** Shown once during calendar year 2027 unless remotely disabled via PostHog kill-switch. */
    fun shouldShow(seen: Boolean, nowYear: Int, flagEnabled: Boolean = true): Boolean =
        !seen && nowYear == 2027 && flagEnabled

    /** Fresh 2027 downloads (or users still on first-launch setup) receive the special download greeting. */
    fun isNew2027Download(firstInstallYear: Int, isSetupDone: Boolean): Boolean =
        !isSetupDone || firstInstallYear >= 2027
}

private data class ConfettiPiece(
    val startX: Float,
    val startY: Float,
    val vx: Float,
    val vy: Float,
    val gravity: Float,
    val sizeDp: Float,
    val rotation: Float,
    val spin: Float,
    val color: Color,
    val isCircle: Boolean
)

/**
 * Shows the one-time Happy New Year 2027 celebration popup:
 * - Returning users see it once on their first 2027 launch, then never again.
 * - New users downloading the app in 2027 see a tailored welcome greeting immediately on open, once.
 */
@Composable
fun NewYear2027Host(
    isSetupDone: Boolean,
    isBlocked: Boolean
) {
    val context = LocalContext.current
    val prefs = remember(context) {
        context.applicationContext.getSharedPreferences(NewYear2027Policy.PREFS_NAME, Context.MODE_PRIVATE)
    }

    var visible by remember { mutableStateOf(false) }
    var isNewInstall by remember { mutableStateOf(false) }
    var checked by remember { mutableStateOf(false) }

    LaunchedEffect(isBlocked) {
        if (checked || isBlocked) return@LaunchedEffect
        val seen = prefs.getBoolean(NewYear2027Policy.KEY_SEEN, false)
        val nowYear = NewYear2027Policy.yearOf(System.currentTimeMillis())
        val flagEnabled = IntelliTelemetry.isFeatureEnabled(NewYear2027Policy.FLAG_KEY, defaultValue = true)
        if (NewYear2027Policy.shouldShow(seen = seen, nowYear = nowYear, flagEnabled = flagEnabled)) {
            val installMs = readFirstInstallTimeMs(context)
            val installYear = NewYear2027Policy.yearOf(installMs)
            isNewInstall = NewYear2027Policy.isNew2027Download(installYear, isSetupDone)
            visible = true
            IntelliTelemetry.capture(
                "ny2027_popup_shown",
                mapOf("is_new_download" to isNewInstall)
            )
        }
        checked = true
    }

    if (!visible) return

    val dismiss = {
        prefs.edit().putBoolean(NewYear2027Policy.KEY_SEEN, true).apply()
        visible = false
        IntelliTelemetry.capture(
            "ny2027_popup_dismissed",
            mapOf("is_new_download" to isNewInstall)
        )
    }

    NewYear2027Dialog(
        isNewDownload = isNewInstall,
        onDismiss = dismiss
    )
}

private fun readFirstInstallTimeMs(context: Context): Long = runCatching {
    val pm = context.packageManager
    val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        pm.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(0))
    } else {
        @Suppress("DEPRECATION")
        pm.getPackageInfo(context.packageName, 0)
    }
    info.firstInstallTime
}.getOrDefault(System.currentTimeMillis())

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NewYear2027Dialog(
    isNewDownload: Boolean,
    onDismiss: () -> Unit
) {
    val scale = remember { Animatable(0.9f) }
    val alpha = remember { Animatable(0f) }
    val confettiProgress = remember { Animatable(0f) }

    val confettiColors = remember {
        listOf(
            Color(0xFFB6FF3B),
            Color(0xFFA855F7),
            Color(0xFF7C3AED),
            Color(0xFF38BDF8),
            Color(0xFFFDE047),
            Color(0xFFF5F3FF)
        )
    }
    val pieces = remember {
        val rng = Random(2027)
        List(58) { i ->
            val angle = -Math.PI / 2.0 + (rng.nextDouble() - 0.5) * 1.5
            val speed = 0.42f + rng.nextFloat() * 0.65f
            ConfettiPiece(
                startX = 0.2f + rng.nextFloat() * 0.6f,
                startY = 0.42f,
                vx = (cos(angle) * speed).toFloat(),
                vy = (sin(angle) * speed - 0.14f).toFloat(),
                gravity = 0.85f + rng.nextFloat() * 0.35f,
                sizeDp = 4f + rng.nextFloat() * 5f,
                rotation = rng.nextFloat() * 360f,
                spin = (rng.nextFloat() - 0.5f) * 540f,
                color = confettiColors[i % confettiColors.size],
                isCircle = i % 3 == 1
            )
        }
    }

    LaunchedEffect(Unit) {
        scale.animateTo(1f, spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMediumLow))
    }
    LaunchedEffect(Unit) {
        alpha.animateTo(1f, tween(220, easing = FastOutSlowInEasing))
    }
    LaunchedEffect(Unit) {
        confettiProgress.animateTo(1f, tween(durationMillis = 2200, easing = LinearEasing))
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xB806040C))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                ),
            contentAlignment = Alignment.Center
        ) {
            // Subtle confetti burst behind/around the card
            if (confettiProgress.value < 0.999f) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val t = confettiProgress.value
                    val fade = (1f - t).coerceIn(0f, 1f)
                    pieces.forEach { p ->
                        val px = size.width * (p.startX + p.vx * t * 0.9f)
                        val py = size.height * (p.startY + p.vy * t + 0.5f * p.gravity * t * t)
                        val s = p.sizeDp.dp.toPx()
                        if (py < size.height + s * 2) {
                            rotate(degrees = p.rotation + p.spin * t, pivot = Offset(px, py)) {
                                if (p.isCircle) {
                                    drawCircle(
                                        color = p.color.copy(alpha = fade * 0.95f),
                                        radius = s * 0.42f,
                                        center = Offset(px, py)
                                    )
                                } else {
                                    drawRect(
                                        color = p.color.copy(alpha = fade * 0.95f),
                                        topLeft = Offset(px - s / 2f, py - s * 0.3f),
                                        size = Size(s, s * 0.6f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Card container
            Box(
                modifier = Modifier
                    .padding(horizontal = 22.dp)
                    .widthIn(max = 360.dp)
                    .fillMaxWidth()
                    .scale(scale.value)
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF1A1330), Color(0xFF0E0B1A), Color(0xFF0A0812))
                        )
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0x66B6FF3B), Color(0x557C3AED), Color(0x337C3AED))
                        ),
                        shape = RoundedCornerShape(26.dp)
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
            ) {
                // Top gradient rim
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xFF7C3AED), Color(0xFFC084FC), Color(0xFFB6FF3B))
                            )
                        )
                        .align(Alignment.TopCenter)
                )

                // Ambient glow behind 2027
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 6.dp)
                        .size(width = 220.dp, height = 110.dp)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(Color(0x30B6FF3B), Color(0x287C3AED), Color.Transparent)
                            )
                        )
                )

                // Close × button
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 12.dp, end = 12.dp)
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(Color(0x14FFFFFF))
                        .border(1.dp, Color(0x24FFFFFF), CircleShape)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "×",
                        color = Color(0xFFA49DC4),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 22.dp, end = 22.dp, top = 26.dp, bottom = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Eyebrow pill
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color(0x387C3AED))
                            .border(1.dp, Color(0x59A78BFA), RoundedCornerShape(999.dp))
                            .padding(horizontal = 11.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFB6FF3B))
                        )
                        Text(
                            text = if (isNewDownload) "SPIDERTOX LABS · WELCOME 2027"
                            else "SPIDERTOX LABS · v${BuildConfig.VERSION_NAME}",
                            color = Color(0xFFDDD6FE),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.9.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Hero 2027
                    Text(
                        text = "2027",
                        style = TextStyle(
                            fontSize = 58.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-2).sp,
                            brush = Brush.linearGradient(
                                colors = listOf(Color.White, Color(0xFFC4B5FD), Color(0xFFB6FF3B))
                            )
                        )
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = if (isNewDownload) "Welcome to Antitox Code!" else "Happy New Year!",
                        color = Color.White,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = if (isNewDownload) {
                            "Thanks for downloading Antitox Code in 2027. Wishing you an awesome year of coding and shipping right from your phone & VS Code."
                        } else {
                            "Thank you for building with us in 2026. Intelli AI is now Antitox Code — same app, same data, bigger year ahead on Android & VS Code."
                        },
                        color = Color(0xFFA49DC4),
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        NyChip("✦ Antitox Code", Color(0x18B6FF3B), Color(0x47B6FF3B), Color(0xFFB6FF3B))
                        NyChip("Edith Voice", Color(0x0DFFFFFF), Color(0x1FFFFFFF), Color(0xFFDDD6FE))
                        NyChip("VS Code Live", Color(0x1A38BDF8), Color(0x4D38BDF8), Color(0xFF7DD3FC))
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Primary Venom CTA
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0xFFB6FF3B), Color(0xFF84F56B))
                                )
                            )
                            .clickable(onClick = onDismiss)
                            .padding(vertical = 13.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isNewDownload) "Let's Start Building" else "Let's Build in 2027",
                            color = Color(0xFF0A0810),
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = if (isNewDownload) "Shown once · Happy coding in 2027"
                        else "Shown once · Will not appear again",
                        color = Color(0xFF7D759E),
                        fontSize = 10.5.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun NyChip(
    label: String,
    bg: Color,
    border: Color,
    fg: Color
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(9.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(9.dp))
            .padding(horizontal = 9.dp, vertical = 5.dp)
    ) {
        Text(
            text = label,
            color = fg,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
