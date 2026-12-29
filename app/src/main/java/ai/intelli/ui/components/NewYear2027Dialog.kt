package ai.intelli.ui.components

import android.animation.ValueAnimator
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.launch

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
    val swayPhase: Float,
    val color: Color,
    val shapeKind: Int
)

private data class StarDot(
    val xFrac: Float,
    val yFrac: Float,
    val radiusDp: Float,
    val phase: Double,
    val color: Color,
    val sparkle: Boolean
)

private fun areAnimationsEnabled(context: Context): Boolean = runCatching {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        ValueAnimator.areAnimatorsEnabled()
    } else {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        ) > 0f
    }
}.getOrDefault(true)

private fun slotProgress(master: Float, start: Float, span: Float): Float {
    val raw = ((master - start) / span).coerceIn(0f, 1f)
    return FastOutSlowInEasing.transform(raw)
}

private fun Modifier.staggeredReveal(progress: Float, offsetPx: Float): Modifier =
    this.graphicsLayer {
        this.alpha = progress
        this.translationY = (1f - progress) * offsetPx
    }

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
    val context = LocalContext.current
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val animationsEnabled = remember(context) { areAnimationsEnabled(context) }

    val scale = remember { Animatable(if (animationsEnabled) 0.9f else 1f) }
    val alpha = remember { Animatable(if (animationsEnabled) 0f else 1f) }
    val reveal = remember { Animatable(if (animationsEnabled) 0f else 1f) }
    val confettiProgress = remember { Animatable(if (animationsEnabled) 0f else 1f) }
    var confettiKey by remember { mutableIntStateOf(0) }
    var isDismissing by remember { mutableStateOf(false) }

    val ambientPhase: Float
    val shimmerPhase: Float
    if (animationsEnabled) {
        val infinite = rememberInfiniteTransition(label = "ny2027_ambient")
        ambientPhase = infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 4800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "ny2027_stars"
        ).value
        shimmerPhase = infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3200, delayMillis = 500, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "ny2027_shimmer"
        ).value
    } else {
        ambientPhase = 0f
        shimmerPhase = -1f
    }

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
        List(72) { i ->
            val burst = i % 3
            val startX = when (burst) {
                0 -> 0.16f + rng.nextFloat() * 0.18f
                1 -> 0.66f + rng.nextFloat() * 0.18f
                else -> 0.34f + rng.nextFloat() * 0.32f
            }
            val startY = if (burst == 2) 0.38f else 0.44f
            val baseAngle = when (burst) {
                0 -> -Math.PI * 0.42
                1 -> -Math.PI * 0.58
                else -> -Math.PI / 2.0
            }
            val angle = baseAngle + (rng.nextDouble() - 0.5) * 1.15
            val speed = 0.44f + rng.nextFloat() * 0.68f
            ConfettiPiece(
                startX = startX,
                startY = startY,
                vx = (cos(angle) * speed).toFloat(),
                vy = (sin(angle) * speed - 0.18f).toFloat(),
                gravity = 0.82f + rng.nextFloat() * 0.36f,
                sizeDp = 4f + rng.nextFloat() * 5.2f,
                rotation = rng.nextFloat() * 360f,
                spin = (rng.nextFloat() - 0.5f) * 620f,
                swayPhase = rng.nextFloat() * (2f * PI.toFloat()),
                color = confettiColors[i % confettiColors.size],
                shapeKind = i % 3
            )
        }
    }
    val stars = remember {
        val rng = Random(202701)
        val tints = listOf(Color(0xFFEDE9FE), Color(0xFFC4B5FD), Color(0xFFB6FF3B), Color(0xFF7DD3FC))
        List(22) { i ->
            val isSparkle = i < 4
            StarDot(
                xFrac = 0.06f + rng.nextFloat() * 0.88f,
                yFrac = 0.06f + rng.nextFloat() * 0.82f,
                radiusDp = if (isSparkle) 2.2f + rng.nextFloat() * 1.2f else 0.9f + rng.nextFloat() * 1.2f,
                phase = rng.nextDouble() * 2.0 * PI,
                color = tints[i % tints.size],
                sparkle = isSparkle
            )
        }
    }

    LaunchedEffect(Unit) {
        if (animationsEnabled) {
            launch {
                scale.animateTo(1f, spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow))
            }
            launch {
                alpha.animateTo(1f, tween(240, easing = FastOutSlowInEasing))
            }
            launch {
                reveal.animateTo(1f, tween(durationMillis = 660, easing = LinearEasing))
            }
        } else {
            scale.snapTo(1f)
            alpha.snapTo(1f)
            reveal.snapTo(1f)
        }
    }
    LaunchedEffect(confettiKey) {
        if (animationsEnabled) {
            confettiProgress.snapTo(0f)
            confettiProgress.animateTo(1f, tween(durationMillis = 2300, easing = LinearEasing))
        } else {
            confettiProgress.snapTo(1f)
        }
    }

    val triggerDismiss: () -> Unit = {
        if (!isDismissing) {
            isDismissing = true
            if (!animationsEnabled) {
                onDismiss()
            } else {
                scope.launch {
                    val alphaJob = launch {
                        alpha.animateTo(0f, tween(170, easing = FastOutSlowInEasing))
                    }
                    val scaleJob = launch {
                        scale.animateTo(0.94f, tween(170, easing = FastOutSlowInEasing))
                    }
                    alphaJob.join()
                    scaleJob.join()
                    onDismiss()
                }
            }
        }
    }

    val revealOffsetPx = with(density) { 14.dp.toPx() }
    val heroSweepPx = with(density) { 210.dp.toPx() }
    val ctaSweepPx = with(density) { 320.dp.toPx() }
    val glowPulse = if (animationsEnabled) {
        0.85f + 0.15f * sin(ambientPhase * 2.0 * PI).toFloat()
    } else {
        1f
    }
    val ctaInteraction = remember { MutableInteractionSource() }
    val ctaPressed by ctaInteraction.collectIsPressedAsState()
    val ctaScale by animateFloatAsState(
        targetValue = if (ctaPressed && animationsEnabled) 0.968f else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMedium),
        label = "ny2027_cta_scale"
    )

    Dialog(
        onDismissRequest = triggerDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF06040C).copy(alpha = 0.76f * alpha.value))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = triggerDismiss
                ),
            contentAlignment = Alignment.Center
        ) {
            // Celebratory confetti burst around the card
            if (confettiProgress.value < 0.999f) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val t = confettiProgress.value
                    val fadeIn = (t / 0.08f).coerceIn(0f, 1f)
                    val fadeOut = (1f - ((t - 0.52f) / 0.48f).coerceIn(0f, 1f)).coerceIn(0f, 1f)
                    val pieceAlpha = fadeIn * fadeOut * alpha.value
                    pieces.forEach { p ->
                        val sway = sin(t * 9f + p.swayPhase) * 0.022f
                        val px = size.width * (p.startX + p.vx * t * 0.92f + sway)
                        val py = size.height * (p.startY + p.vy * t + 0.5f * p.gravity * t * t)
                        val s = p.sizeDp.dp.toPx()
                        if (py < size.height + s * 2) {
                            rotate(degrees = p.rotation + p.spin * t, pivot = Offset(px, py)) {
                                when (p.shapeKind) {
                                    1 -> drawCircle(
                                        color = p.color.copy(alpha = pieceAlpha * 0.95f),
                                        radius = s * 0.42f,
                                        center = Offset(px, py)
                                    )
                                    2 -> drawRect(
                                        color = p.color.copy(alpha = pieceAlpha * 0.95f),
                                        topLeft = Offset(px - s * 0.65f, py - s * 0.22f),
                                        size = Size(s * 1.3f, s * 0.44f)
                                    )
                                    else -> drawRect(
                                        color = p.color.copy(alpha = pieceAlpha * 0.95f),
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
                    .padding(horizontal = 22.dp, vertical = 18.dp)
                    .widthIn(max = 368.dp)
                    .fillMaxWidth()
                    .graphicsLayer {
                        this.alpha = alpha.value
                        scaleX = scale.value
                        scaleY = scale.value
                    }
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF1A1330), Color(0xFF0E0B1A), Color(0xFF0A0812))
                        )
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0x73B6FF3B), Color(0x557C3AED), Color(0x337C3AED))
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

                // Ambient breathing glow behind 2027
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 8.dp)
                        .size(width = 240.dp, height = 128.dp)
                        .graphicsLayer { this.alpha = glowPulse }
                        .background(
                            Brush.radialGradient(
                                colors = listOf(Color(0x34B6FF3B), Color(0x2B7C3AED), Color.Transparent)
                            )
                        )
                )

                // Subtle twinkling starfield across the card background
                Canvas(modifier = Modifier.matchParentSize()) {
                    stars.forEach { star ->
                        val pulse = if (animationsEnabled) {
                            0.24f + 0.76f * ((sin(ambientPhase * 2.0 * PI + star.phase).toFloat() + 1f) * 0.5f)
                        } else {
                            0.42f
                        }
                        val cx = size.width * star.xFrac
                        val cy = size.height * star.yFrac
                        val r = star.radiusDp.dp.toPx()
                        if (star.sparkle) {
                            val arm = r * 2.3f
                            val lineAlpha = pulse * 0.65f
                            drawLine(
                                color = star.color.copy(alpha = lineAlpha),
                                start = Offset(cx - arm, cy),
                                end = Offset(cx + arm, cy),
                                strokeWidth = 1.1.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                color = star.color.copy(alpha = lineAlpha),
                                start = Offset(cx, cy - arm),
                                end = Offset(cx, cy + arm),
                                strokeWidth = 1.1.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                            drawCircle(
                                color = Color.White.copy(alpha = pulse * 0.85f),
                                radius = r * 0.55f,
                                center = Offset(cx, cy)
                            )
                        } else {
                            drawCircle(
                                color = star.color.copy(alpha = pulse * 0.55f),
                                radius = r,
                                center = Offset(cx, cy)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(start = 22.dp, end = 22.dp, top = 34.dp, bottom = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Eyebrow pill
                    Row(
                        modifier = Modifier
                            .staggeredReveal(slotProgress(reveal.value, 0.00f, 0.36f), revealOffsetPx)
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
                                .graphicsLayer {
                                    this.alpha = if (animationsEnabled) {
                                        0.55f + 0.45f * ((sin(ambientPhase * 4.0 * PI).toFloat() + 1f) * 0.5f)
                                    } else {
                                        1f
                                    }
                                }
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

                    // Hero 2027 with metallic shimmer sweep overlay
                    Box(
                        modifier = Modifier.staggeredReveal(slotProgress(reveal.value, 0.08f, 0.42f), revealOffsetPx),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "2027",
                            style = TextStyle(
                                fontSize = 60.sp,
                                lineHeight = 62.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = (-2.5).sp,
                                brush = Brush.linearGradient(
                                    colors = listOf(Color.White, Color(0xFFC4B5FD), Color(0xFFB6FF3B))
                                )
                            )
                        )
                        if (shimmerPhase >= 0f) {
                            val centerPx = (-0.5f + shimmerPhase * 2.0f) * heroSweepPx
                            val bandPx = heroSweepPx * 0.34f
                            Text(
                                text = "2027",
                                modifier = Modifier.clearAndSetSemantics {},
                                style = TextStyle(
                                    fontSize = 60.sp,
                                    lineHeight = 62.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = (-2.5).sp,
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color.White.copy(alpha = 0.78f),
                                            Color(0xFFB6FF3B).copy(alpha = 0.52f),
                                            Color.Transparent
                                        ),
                                        start = Offset(centerPx - bandPx, 0f),
                                        end = Offset(centerPx + bandPx, bandPx * 0.65f)
                                    )
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = if (isNewDownload) "Welcome to Antitox Code!" else "Happy New Year!",
                        modifier = Modifier.staggeredReveal(slotProgress(reveal.value, 0.18f, 0.38f), revealOffsetPx),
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
                        modifier = Modifier.staggeredReveal(slotProgress(reveal.value, 0.28f, 0.38f), revealOffsetPx),
                        color = Color(0xFFA49DC4),
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    FlowRow(
                        modifier = Modifier.staggeredReveal(slotProgress(reveal.value, 0.38f, 0.38f), revealOffsetPx),
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        NyChip("✦ Antitox Code", Color(0x18B6FF3B), Color(0x47B6FF3B), Color(0xFFB6FF3B))
                        NyChip("Edith Voice", Color(0x0DFFFFFF), Color(0x1FFFFFFF), Color(0xFFDDD6FE))
                        NyChip("VS Code Live", Color(0x1A38BDF8), Color(0x4D38BDF8), Color(0xFF7DD3FC))
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Primary Venom CTA with sheen and press feedback
                    Box(
                        modifier = Modifier
                            .staggeredReveal(slotProgress(reveal.value, 0.48f, 0.38f), revealOffsetPx)
                            .fillMaxWidth()
                            .graphicsLayer {
                                scaleX = ctaScale
                                scaleY = ctaScale
                            }
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0xFFB6FF3B), Color(0xFF84F56B))
                                )
                            )
                            .clickable(
                                interactionSource = ctaInteraction,
                                indication = null,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    triggerDismiss()
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (shimmerPhase >= 0f) {
                            Canvas(modifier = Modifier.matchParentSize()) {
                                val x = (-0.35f + shimmerPhase * 1.7f) * ctaSweepPx
                                val w = ctaSweepPx * 0.22f
                                drawRect(
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color.White.copy(alpha = 0.36f),
                                            Color.Transparent
                                        ),
                                        start = Offset(x - w, 0f),
                                        end = Offset(x + w, size.height)
                                    )
                                )
                            }
                        }
                        Text(
                            text = if (isNewDownload) "Let's Start Building" else "Let's Build in 2027",
                            modifier = Modifier.padding(vertical = 13.dp, horizontal = 16.dp),
                            color = Color(0xFF0A0810),
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    FlowRow(
                        modifier = Modifier.staggeredReveal(slotProgress(reveal.value, 0.56f, 0.40f), revealOffsetPx),
                        horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = if (isNewDownload) "Shown once · Happy coding in 2027"
                            else "Shown once · Will not appear again",
                            modifier = Modifier.padding(vertical = 2.dp),
                            color = Color(0xFF7D759E),
                            fontSize = 10.5.sp,
                            textAlign = TextAlign.Center
                        )
                        if (animationsEnabled) {
                            Text(
                                text = "·",
                                modifier = Modifier.padding(vertical = 2.dp),
                                color = Color(0xFF7D759E),
                                fontSize = 10.5.sp
                            )
                            Text(
                                text = "✦ Replay sparkle",
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        confettiKey++
                                    }
                                    .padding(horizontal = 4.dp, vertical = 2.dp),
                                color = Color(0xFFB6FF3B).copy(alpha = 0.88f),
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // Close × button (drawn above scroll content so it stays pinned and reachable)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 6.dp, end = 6.dp)
                        .size(40.dp)
                        .clip(CircleShape)
                        .semantics { contentDescription = "Close" }
                        .clickable(onClick = triggerDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Color(0x14FFFFFF))
                            .border(1.dp, Color(0x24FFFFFF), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "×",
                            color = Color(0xFFA49DC4),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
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
