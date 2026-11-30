package com.gunlukgelisim.app.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.gunlukgelisim.app.ui.components.drawGelisiyorumLogo
import com.gunlukgelisim.app.ui.theme.BackgroundGrafit
import com.gunlukgelisim.app.ui.theme.OnBackgroundGrafit
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.sin

internal const val INTRO_TOTAL_DURATION_MS = 1550
private const val BRAND_TITLE = "Gelişiyorum"
private const val LETTER_STAGGER_MS = 25f
private const val LETTER_START_MS = 620f
private const val LETTER_DURATION_MS = 180f

private data class IntroParticleSpec(
    val angleDeg: Float,
    val distanceFactor: Float,
    val radiusDp: Float,
    val delayMs: Float
)

private val INTRO_PARTICLES: List<IntroParticleSpec> = listOf(
    IntroParticleSpec(angleDeg = -84f, distanceFactor = 0.46f, radiusDp = 3.2f, delayMs = 0f),
    IntroParticleSpec(angleDeg = -52f, distanceFactor = 0.56f, radiusDp = 2.6f, delayMs = 30f),
    IntroParticleSpec(angleDeg = -22f, distanceFactor = 0.44f, radiusDp = 3.6f, delayMs = 15f),
    IntroParticleSpec(angleDeg = 10f, distanceFactor = 0.54f, radiusDp = 2.5f, delayMs = 45f),
    IntroParticleSpec(angleDeg = 38f, distanceFactor = 0.48f, radiusDp = 3.1f, delayMs = 20f),
    IntroParticleSpec(angleDeg = 68f, distanceFactor = 0.58f, radiusDp = 2.4f, delayMs = 50f),
    IntroParticleSpec(angleDeg = 102f, distanceFactor = 0.45f, radiusDp = 3.4f, delayMs = 10f),
    IntroParticleSpec(angleDeg = 134f, distanceFactor = 0.55f, radiusDp = 2.7f, delayMs = 35f),
    IntroParticleSpec(angleDeg = 166f, distanceFactor = 0.47f, radiusDp = 3.3f, delayMs = 25f),
    IntroParticleSpec(angleDeg = 198f, distanceFactor = 0.57f, radiusDp = 2.5f, delayMs = 40f),
    IntroParticleSpec(angleDeg = 228f, distanceFactor = 0.46f, radiusDp = 3.0f, delayMs = 18f),
    IntroParticleSpec(angleDeg = 256f, distanceFactor = 0.52f, radiusDp = 2.8f, delayMs = 28f)
)

private class InvertedCircleRevealShape(
    private val holeFraction: Float
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        if (holeFraction <= 0.001f) {
            return Outline.Rectangle(Rect(Offset.Zero, size))
        }
        val maxRadius = hypot(size.width / 2f, size.height / 2f) * 1.05f
        val holeRadius = maxRadius * holeFraction.coerceIn(0f, 1f)
        val path = Path().apply {
            fillType = PathFillType.EvenOdd
            addRect(Rect(Offset.Zero, size))
            addOval(
                Rect(
                    center = Offset(size.width / 2f, size.height / 2f),
                    radius = holeRadius
                )
            )
        }
        return Outline.Generic(path)
    }
}

private fun springRise(t: Float): Float {
    val clamped = t.coerceIn(0f, 1f)
    if (clamped <= 0f) return 0f
    if (clamped >= 1f) return 1f
    val raw = 1f - exp(-4.2f * clamped) * cos(1.75f * PI.toFloat() * clamped)
    val endVal = 1f - exp(-4.2f) * cos(1.75f * PI.toFloat())
    return raw / endVal
}

@Composable
fun IntroOverlay(
    accentColor: Color,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    logoSize: Dp = 288.dp,
    fixedProgress: Float? = null
) {
    val animProgress = remember(fixedProgress) {
        Animatable(fixedProgress?.coerceIn(0f, 1f) ?: 0f)
    }

    LaunchedEffect(fixedProgress) {
        if (fixedProgress != null) {
            animProgress.snapTo(fixedProgress.coerceIn(0f, 1f))
        } else {
            animProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = INTRO_TOTAL_DURATION_MS,
                    easing = LinearEasing
                )
            )
            onFinished()
        }
    }

    val progress = fixedProgress?.coerceIn(0f, 1f) ?: animProgress.value
    val ms = progress * INTRO_TOTAL_DURATION_MS.toFloat()

    // (5) Çıkış fazı: logo + yazı 1.0 -> 1.08 ölçeklenip solar, Grafit zemin dairesel açılır
    val exitRaw = ((ms - 1180f) / 280f).coerceIn(0f, 1f)
    val exitEased = FastOutSlowInEasing.transform(exitRaw)
    val contentScale = 1f + 0.08f * exitEased
    val contentAlpha = 1f - exitEased

    val revealRaw = ((ms - 1210f) / 340f).coerceIn(0f, 1f)
    val revealFraction = FastOutSlowInEasing.transform(revealRaw)

    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onFinished
            ),
        contentAlignment = Alignment.Center
    ) {
        // Grafit zemin: çıkışta merkezden dışa dairesel açılım (clip ile)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(InvertedCircleRevealShape(revealFraction))
                .background(BackgroundGrafit)
        )

        // Merkezde logo + arkasında genişleyen iki ince halka ve 12 küçük parçacık
        // Sistem splash ikonunun tam konum ve boyutunda kalması için metin ayrı offset ile yerleştirilir
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = contentScale
                    scaleY = contentScale
                    alpha = contentAlpha
                },
            contentAlignment = Alignment.Center
        ) {
            // (3) İki kez genişleyip solan ince halkalar ve 12 parçacık
            Canvas(
                modifier = Modifier.fillMaxSize()
            ) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val logoPx = logoSize.toPx()

                // 1. halka
                val r1 = ((ms - 560f) / 520f).coerceIn(0f, 1f)
                if (r1 > 0f && r1 < 1f) {
                    val radius = logoPx * (0.18f + 0.44f * FastOutSlowInEasing.transform(r1))
                    val alphaIn = (r1 / 0.14f).coerceIn(0f, 1f)
                    val alphaOut = (1f - r1).coerceIn(0f, 1f)
                    drawCircle(
                        color = accentColor.copy(alpha = alphaIn * alphaOut * 0.65f),
                        radius = radius,
                        center = center,
                        style = Stroke(width = 1.8.dp.toPx())
                    )
                }

                // 2. halka
                val r2 = ((ms - 740f) / 500f).coerceIn(0f, 1f)
                if (r2 > 0f && r2 < 1f) {
                    val radius = logoPx * (0.16f + 0.40f * FastOutSlowInEasing.transform(r2))
                    val alphaIn = (r2 / 0.14f).coerceIn(0f, 1f)
                    val alphaOut = (1f - r2).coerceIn(0f, 1f)
                    drawCircle(
                        color = accentColor.copy(alpha = alphaIn * alphaOut * 0.55f),
                        radius = radius,
                        center = center,
                        style = Stroke(width = 1.4.dp.toPx())
                    )
                }

                // 12 küçük parçacık
                INTRO_PARTICLES.forEach { particle ->
                    val pt = ((ms - (600f + particle.delayMs)) / 540f).coerceIn(0f, 1f)
                    if (pt > 0f && pt < 1f) {
                        val travel = FastOutSlowInEasing.transform(pt)
                        val startDist = logoPx * 0.18f
                        val endDist = logoPx * particle.distanceFactor
                        val dist = startDist + (endDist - startDist) * travel
                        val rad = particle.angleDeg * PI.toFloat() / 180f
                        val px = center.x + cos(rad) * dist
                        val py = center.y + sin(rad) * dist
                        val fadeIn = (pt / 0.16f).coerceIn(0f, 1f)
                        val fadeOut = ((1f - pt) / 0.48f).coerceIn(0f, 1f)
                        val particleAlpha = fadeIn * fadeOut * 0.9f
                        if (particleAlpha > 0.01f) {
                            drawCircle(
                                color = accentColor.copy(alpha = particleAlpha),
                                radius = particle.radiusDp.dp.toPx() * (1f - 0.25f * pt),
                                center = Offset(px, py)
                            )
                        }
                    }
                }
            }

            // (1) Üç basamak yaylı yükselir + (2) filiz yaprağı ölçeklenip dönerek açılır
            Canvas(
                modifier = Modifier
                    .size(logoSize)
                    .semantics { contentDescription = "Gelişiyorum açılış logosu" }
            ) {
                val b1Raw = ((ms - 0f) / 300f).coerceIn(0f, 1f)
                val b2Raw = ((ms - 130f) / 300f).coerceIn(0f, 1f)
                val b3Raw = ((ms - 260f) / 300f).coerceIn(0f, 1f)
                val leafRaw = ((ms - 460f) / 320f).coerceIn(0f, 1f)

                drawGelisiyorumLogo(
                    tint = accentColor,
                    bar1ScaleY = springRise(b1Raw),
                    bar2ScaleY = springRise(b2Raw),
                    bar3ScaleY = springRise(b3Raw),
                    bar1Alpha = (b1Raw / 0.35f).coerceIn(0f, 1f),
                    bar2Alpha = (b2Raw / 0.35f).coerceIn(0f, 1f),
                    bar3Alpha = (b3Raw / 0.35f).coerceIn(0f, 1f),
                    leafScale = springRise(leafRaw),
                    leafAlpha = (leafRaw / 0.35f).coerceIn(0f, 1f),
                    leafRotationDegrees = -18f * (1f - FastOutSlowInEasing.transform(leafRaw))
                )
            }

            // (4) "Gelişiyorum" yazısı harf harf (25 ms arayla) aşağıdan solarak gelir
            Row(
                modifier = Modifier.offset(y = logoSize * 0.33f),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BRAND_TITLE.forEachIndexed { index, ch ->
                    val charStart = LETTER_START_MS + index * LETTER_STAGGER_MS
                    val charRaw = ((ms - charStart) / LETTER_DURATION_MS).coerceIn(0f, 1f)
                    val charEased = FastOutSlowInEasing.transform(charRaw)
                    Text(
                        text = ch.toString(),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = OnBackgroundGrafit,
                        modifier = Modifier.graphicsLayer {
                            alpha = charEased
                            translationY = (1f - charEased) * 14.dp.toPx()
                        }
                    )
                }
            }
        }
    }
}
