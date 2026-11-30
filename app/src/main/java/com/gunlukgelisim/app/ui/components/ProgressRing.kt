package com.gunlukgelisim.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun ProgressRing(
    completed: Int,
    total: Int,
    modifier: Modifier = Modifier,
    size: Dp = 132.dp,
    strokeWidth: Dp = 12.dp,
    animationsEnabled: Boolean = true,
    resetKey: Any = Unit
) {
    val reduceMotion = rememberReduceMotion()
    val skipAnimation = reduceMotion || !animationsEnabled
    val targetProgress = if (total > 0) (completed.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
    val targetPercentage = (targetProgress * 100f).roundToInt()
    val allCompleted = total > 0 && completed >= total

    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = if (skipAnimation) {
            tween(durationMillis = 0)
        } else {
            tween(durationMillis = 420, easing = FastOutSlowInEasing)
        },
        label = "progress_ring"
    )
    val animatedPercentage by animateIntAsState(
        targetValue = targetPercentage,
        animationSpec = if (skipAnimation) {
            tween(durationMillis = 0)
        } else {
            tween(durationMillis = 420, easing = FastOutSlowInEasing)
        },
        label = "progress_percentage"
    )

    val displayProgress = if (skipAnimation) targetProgress else animatedProgress
    val displayPercentage = if (skipAnimation) targetPercentage else animatedPercentage

    // %100'e geçişte tek seferlik nabız (1 -> 1.06 -> 1) ve vurgu renginde genişleyip solan ince halka
    var wasAllCompleted by remember(resetKey) { mutableStateOf(allCompleted) }
    val pulseScale = remember(resetKey) { Animatable(1f) }
    val flashProgress = remember(resetKey) { Animatable(0f) }

    LaunchedEffect(allCompleted, resetKey, skipAnimation) {
        if (allCompleted && !wasAllCompleted && !skipAnimation) {
            val scaleJob = launch {
                pulseScale.snapTo(1f)
                pulseScale.animateTo(1.06f, tween(170, easing = FastOutSlowInEasing))
                pulseScale.animateTo(1f, tween(210, easing = FastOutSlowInEasing))
            }
            val flashJob = launch {
                flashProgress.snapTo(0f)
                flashProgress.animateTo(1f, tween(420, easing = FastOutSlowInEasing))
                flashProgress.snapTo(0f)
            }
            scaleJob.join()
            flashJob.join()
        } else {
            pulseScale.snapTo(1f)
            flashProgress.snapTo(0f)
        }
        wasAllCompleted = allCompleted
    }

    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val progressColor = MaterialTheme.colorScheme.primary

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = pulseScale.value
                scaleY = pulseScale.value
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            val topLeft = Offset(inset, inset)

            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            if (displayProgress > 0f) {
                drawArc(
                    color = progressColor,
                    startAngle = -90f,
                    sweepAngle = displayProgress * 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }

            val flash = flashProgress.value
            if (flash > 0f && flash < 1f) {
                val baseRadius = (this.size.minDimension - strokePx) / 2f
                val expandPx = 10.dp.toPx() * flash
                val flashAlpha = (1f - flash) * 0.65f
                drawCircle(
                    color = progressColor.copy(alpha = flashAlpha),
                    radius = baseRadius + expandPx,
                    center = center,
                    style = Stroke(width = 2.dp.toPx())
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "%$displayPercentage",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "$completed / $total görev",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
