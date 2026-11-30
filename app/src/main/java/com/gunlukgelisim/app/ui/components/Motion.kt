package com.gunlukgelisim.app.ui.components

import android.os.Build
import android.provider.Settings
import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Paparazzi önizleme/test ortamı veya sistem "Animasyonları azalt" ayarı
 * (ANIMATOR_DURATION_SCALE == 0) aktifse true döner.
 */
@Composable
fun rememberReduceMotion(): Boolean {
    val context = LocalContext.current
    val isInspection = LocalInspectionMode.current
    return remember(context, isInspection) {
        if (isInspection) {
            true
        } else {
            runCatching {
                Settings.Global.getFloat(
                    context.contentResolver,
                    Settings.Global.ANIMATOR_DURATION_SCALE,
                    1f
                ) == 0f
            }.getOrDefault(false)
        }
    }
}

@Composable
fun rememberConfirmHaptic(): () -> Unit {
    val view = LocalView.current
    val isInspection = LocalInspectionMode.current
    return remember(view, isInspection) {
        {
            if (!isInspection) {
                val constant = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    HapticFeedbackConstants.CONFIRM
                } else {
                    HapticFeedbackConstants.CONTEXT_CLICK
                }
                view.performHapticFeedback(constant)
            }
        }
    }
}

@Stable
class ListEntranceState(initialFinished: Boolean) {
    val timeline = Animatable(if (initialFinished) 1f else 0f)

    fun itemProgress(index: Int): Float {
        if (index >= MAX_STAGGER_ITEMS) return 1f
        val t = timeline.value
        if (t >= 1f) return 1f
        val start = (index * STAGGER_DELAY_MS).toFloat() / TOTAL_DURATION_MS.toFloat()
        val end = (index * STAGGER_DELAY_MS + ITEM_DURATION_MS).toFloat() / TOTAL_DURATION_MS.toFloat()
        val raw = ((t - start) / (end - start)).coerceIn(0f, 1f)
        return FastOutSlowInEasing.transform(raw)
    }

    companion object {
        const val MAX_STAGGER_ITEMS = 8
        const val STAGGER_DELAY_MS = 40
        const val ITEM_DURATION_MS = 240
        const val TOTAL_DURATION_MS = (MAX_STAGGER_ITEMS - 1) * STAGGER_DELAY_MS + ITEM_DURATION_MS
    }
}

@Composable
fun rememberListEntrance(
    reduceMotion: Boolean = rememberReduceMotion()
): ListEntranceState {
    val state = remember { ListEntranceState(initialFinished = reduceMotion) }
    LaunchedEffect(Unit) {
        if (reduceMotion) {
            state.timeline.snapTo(1f)
        } else if (state.timeline.value < 1f) {
            state.timeline.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = ListEntranceState.TOTAL_DURATION_MS,
                    easing = LinearEasing
                )
            )
        }
    }
    return state
}

fun Modifier.listEntranceItem(
    state: ListEntranceState,
    index: Int
): Modifier = this.graphicsLayer {
    val p = state.itemProgress(index)
    alpha = p
    translationY = (1f - p) * 16.dp.toPx()
}

fun Modifier.animateListItem(
    scope: LazyItemScope,
    reduceMotion: Boolean
): Modifier =
    if (reduceMotion) {
        this
    } else {
        with(scope) {
            this@animateListItem.animateItem(
                fadeInSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
                placementSpec = spring(
                    dampingRatio = 0.86f,
                    stiffness = Spring.StiffnessMediumLow
                ),
                fadeOutSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing)
            )
        }
    }

@Composable
fun AnimatedStreakFlame(
    streak: Int,
    tint: Color,
    modifier: Modifier = Modifier,
    iconSize: Dp = 16.dp,
    reduceMotion: Boolean = rememberReduceMotion()
) {
    var previousStreak by remember { mutableIntStateOf(streak) }
    val scale = remember { Animatable(1f) }
    val rotation = remember { Animatable(0f) }

    LaunchedEffect(streak, reduceMotion) {
        if (streak > previousStreak && !reduceMotion) {
            val scaleJob = launch {
                scale.animateTo(1.2f, tween(130, easing = FastOutSlowInEasing))
                scale.animateTo(
                    1f,
                    spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium)
                )
            }
            val wiggleJob = launch {
                rotation.animateTo(-8f, tween(65))
                rotation.animateTo(8f, tween(80))
                rotation.animateTo(-5f, tween(70))
                rotation.animateTo(5f, tween(65))
                rotation.animateTo(0f, tween(60))
            }
            scaleJob.join()
            wiggleJob.join()
        } else if (reduceMotion) {
            scale.snapTo(1f)
            rotation.snapTo(0f)
        }
        previousStreak = streak
    }

    Icon(
        imageVector = Icons.Rounded.LocalFireDepartment,
        contentDescription = null,
        tint = tint,
        modifier = modifier
            .size(iconSize)
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
                rotationZ = rotation.value
            }
    )
}

@Composable
fun AnimatedStreakNumber(
    streak: Int,
    suffix: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    fontWeight: FontWeight? = null,
    reduceMotion: Boolean = rememberReduceMotion()
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        AnimatedContent(
            targetState = streak,
            transitionSpec = {
                if (reduceMotion) {
                    EnterTransition.None togetherWith ExitTransition.None
                } else if (targetState >= initialState) {
                    (slideInVertically(tween(220, easing = FastOutSlowInEasing)) { it } +
                        fadeIn(tween(200))) togetherWith
                        (slideOutVertically(tween(180, easing = FastOutSlowInEasing)) { -it } +
                            fadeOut(tween(150)))
                } else {
                    (slideInVertically(tween(220, easing = FastOutSlowInEasing)) { -it } +
                        fadeIn(tween(200))) togetherWith
                        (slideOutVertically(tween(180, easing = FastOutSlowInEasing)) { it } +
                            fadeOut(tween(150)))
                }
            },
            label = "streak_number"
        ) { value ->
            Text(
                text = value.toString(),
                style = style,
                fontWeight = fontWeight,
                color = color
            )
        }
        if (suffix.isNotEmpty()) {
            Text(
                text = suffix,
                style = style,
                fontWeight = fontWeight,
                color = color
            )
        }
    }
}

private data class ConfettiParticle(
    val startXFraction: Float,
    val startYOffsetPx: Float,
    val vxDpPerSec: Float,
    val vyDpPerSec: Float,
    val gravityDpPerSecSq: Float,
    val sizeDp: Float,
    val aspectRatio: Float,
    val isCircle: Boolean,
    val colorIndex: Int,
    val initialAngle: Float,
    val angularVelocityDegPerSec: Float,
    val wobblePhase: Float
)

@Composable
fun ConfettiOverlay(
    colors: List<Color>,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = remember(colors) { colors.ifEmpty { listOf(Color(0xFF6EE7B7)) } }
    val particles = remember {
        val rnd = Random(System.nanoTime())
        List(50) {
            ConfettiParticle(
                startXFraction = rnd.nextFloat(),
                startYOffsetPx = -rnd.nextFloat() * 120f,
                vxDpPerSec = (rnd.nextFloat() - 0.5f) * 110f,
                vyDpPerSec = 140f + rnd.nextFloat() * 240f,
                gravityDpPerSecSq = 560f + rnd.nextFloat() * 340f,
                sizeDp = 5f + rnd.nextFloat() * 4.5f,
                aspectRatio = 0.55f + rnd.nextFloat() * 0.45f,
                isCircle = rnd.nextBoolean(),
                colorIndex = rnd.nextInt(palette.size),
                initialAngle = rnd.nextFloat() * 360f,
                angularVelocityDegPerSec = (rnd.nextFloat() - 0.5f) * 520f,
                wobblePhase = rnd.nextFloat() * (2f * PI.toFloat())
            )
        }
    }

    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1200, easing = LinearEasing)
        )
        onFinished()
    }

    Canvas(modifier = modifier) {
        val p = progress.value
        val tSec = p * 1.2f
        val fadeAlpha = if (p < 0.72f) 1f else ((1f - p) / 0.28f).coerceIn(0f, 1f)
        if (fadeAlpha <= 0f) return@Canvas

        particles.forEach { pt ->
            val wobbleX = sin(tSec * 5f + pt.wobblePhase) * 10.dp.toPx()
            val x = pt.startXFraction * size.width + pt.vxDpPerSec.dp.toPx() * tSec + wobbleX
            val y = pt.startYOffsetPx +
                pt.vyDpPerSec.dp.toPx() * tSec +
                0.5f * pt.gravityDpPerSecSq.dp.toPx() * tSec * tSec

            if (y < -24f || y > size.height + 24f) return@forEach

            val color = palette[pt.colorIndex % palette.size].copy(alpha = fadeAlpha * 0.92f)
            val baseSize = pt.sizeDp.dp.toPx()
            val angle = pt.initialAngle + pt.angularVelocityDegPerSec * tSec

            if (pt.isCircle) {
                drawCircle(
                    color = color,
                    radius = baseSize * 0.45f,
                    center = Offset(x, y)
                )
            } else {
                val w = baseSize
                val h = baseSize * pt.aspectRatio
                rotate(degrees = angle, pivot = Offset(x, y)) {
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(x - w / 2f, y - h / 2f),
                        size = Size(w, h),
                        cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx())
                    )
                }
            }
        }
    }
}
