package com.gunlukgelisim.app.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale

/**
 * Gelişiyorum logosunun (ic_logo / ic_launcher_foreground, 108x108 viewport)
 * ortak çizim kodu. Onboarding ve açılış animasyonu aynı koordinatları kullanır.
 */
fun DrawScope.drawGelisiyorumLogo(
    tint: Color,
    bar1ScaleY: Float = 1f,
    bar2ScaleY: Float = 1f,
    bar3ScaleY: Float = 1f,
    bar1Alpha: Float = bar1ScaleY.coerceIn(0f, 1f),
    bar2Alpha: Float = bar2ScaleY.coerceIn(0f, 1f),
    bar3Alpha: Float = bar3ScaleY.coerceIn(0f, 1f),
    leafScale: Float = 1f,
    leafAlpha: Float = leafScale.coerceIn(0f, 1f),
    leafRotationDegrees: Float = 0f
) {
    val sx = size.width / 108f
    val sy = size.height / 108f
    val cornerR = CornerRadius(3f * sx, 3f * sy)

    drawLogoBar(
        left = 32.5f,
        top = 62.5f,
        right = 42f,
        bottom = 78f,
        scaleY = bar1ScaleY,
        alpha = bar1Alpha,
        tint = tint,
        sx = sx,
        sy = sy,
        cornerRadius = cornerR
    )
    drawLogoBar(
        left = 47f,
        top = 52.5f,
        right = 56.5f,
        bottom = 78f,
        scaleY = bar2ScaleY,
        alpha = bar2Alpha,
        tint = tint,
        sx = sx,
        sy = sy,
        cornerRadius = cornerR
    )
    drawLogoBar(
        left = 61.5f,
        top = 42.5f,
        right = 71f,
        bottom = 78f,
        scaleY = bar3ScaleY,
        alpha = bar3Alpha,
        tint = tint,
        sx = sx,
        sy = sy,
        cornerRadius = cornerR
    )

    val safeLeafScale = leafScale.coerceAtLeast(0f)
    val safeLeafAlpha = leafAlpha.coerceIn(0f, 1f)
    if (safeLeafScale > 0.01f && safeLeafAlpha > 0.01f) {
        val pivot = Offset(65.5f * sx, 40.3f * sy)
        rotate(degrees = leafRotationDegrees, pivot = pivot) {
            scale(scale = safeLeafScale, pivot = pivot) {
                val rightLeaf = Path().apply {
                    moveTo(66.2f * sx, 40.3f * sy)
                    cubicTo(65.8f * sx, 34.1f * sy, 69.6f * sx, 30.0f * sy, 75.5f * sx, 29.5f * sy)
                    cubicTo(75.5f * sx, 35.7f * sy, 71.8f * sx, 40.3f * sy, 66.2f * sx, 40.3f * sy)
                    close()
                }
                val leftLeaf = Path().apply {
                    moveTo(64.8f * sx, 40.3f * sy)
                    cubicTo(60.5f * sx, 39.7f * sy, 57.6f * sx, 36.7f * sy, 58.1f * sx, 32.7f * sy)
                    cubicTo(62.0f * sx, 32.7f * sy, 65.1f * sx, 35.9f * sy, 64.8f * sx, 40.3f * sy)
                    close()
                }
                val leafColor = tint.copy(alpha = safeLeafAlpha)
                drawPath(path = rightLeaf, color = leafColor)
                drawPath(path = leftLeaf, color = leafColor)
            }
        }
    }
}

private fun DrawScope.drawLogoBar(
    left: Float,
    top: Float,
    right: Float,
    bottom: Float,
    scaleY: Float,
    alpha: Float,
    tint: Color,
    sx: Float,
    sy: Float,
    cornerRadius: CornerRadius
) {
    val safeScale = scaleY.coerceAtLeast(0f)
    val safeAlpha = alpha.coerceIn(0f, 1f)
    if (safeScale <= 0.01f || safeAlpha <= 0.01f) return

    val fullHeight = bottom - top
    val currentHeight = fullHeight * safeScale
    val currentTop = bottom - currentHeight
    drawRoundRect(
        color = tint.copy(alpha = safeAlpha),
        topLeft = Offset(left * sx, currentTop * sy),
        size = Size((right - left) * sx, currentHeight * sy),
        cornerRadius = cornerRadius
    )
}
