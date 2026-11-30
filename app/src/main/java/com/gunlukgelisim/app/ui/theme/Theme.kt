package com.gunlukgelisim.app.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.gunlukgelisim.app.data.AccentColor
import com.gunlukgelisim.app.data.AppTheme
import com.gunlukgelisim.app.ui.components.rememberReduceMotion

val LocalIsDarkTheme = staticCompositionLocalOf { true }

internal fun buildLightColorScheme(accentColor: AccentColor = AccentColor.NANE): ColorScheme {
    val accent = accentPalette(accentColor, darkTheme = false)
    return lightColorScheme(
        primary = accent.primary,
        onPrimary = accent.onPrimary,
        primaryContainer = accent.primaryContainer,
        onPrimaryContainer = accent.onPrimaryContainer,
        secondary = accent.secondary,
        onSecondary = accent.onSecondary,
        secondaryContainer = accent.secondaryContainer,
        onSecondaryContainer = accent.onSecondaryContainer,
        tertiary = AmberTertiaryLight,
        onTertiary = AmberOnTertiaryLight,
        tertiaryContainer = AmberTertiaryContainerLight,
        onTertiaryContainer = AmberOnTertiaryContainerLight,
        background = BackgroundLight,
        onBackground = OnBackgroundLight,
        surface = SurfaceLight,
        onSurface = OnSurfaceLight,
        surfaceVariant = SurfaceVariantLight,
        onSurfaceVariant = OnSurfaceVariantLight,
        surfaceContainerLowest = SurfaceContainerLowestLight,
        surfaceContainerLow = SurfaceContainerLowLight,
        surfaceContainer = SurfaceContainerLight,
        surfaceContainerHigh = SurfaceContainerHighLight,
        surfaceContainerHighest = SurfaceContainerHighestLight,
        outline = OutlineLight,
        outlineVariant = OutlineVariantLight,
        error = ErrorLight,
        onError = OnErrorLight,
        errorContainer = ErrorContainerLight,
        onErrorContainer = OnErrorContainerLight
    )
}

internal fun buildGrafitColorScheme(accentColor: AccentColor = AccentColor.NANE): ColorScheme {
    val accent = accentPalette(accentColor, darkTheme = true)
    return darkColorScheme(
        primary = accent.primary,
        onPrimary = accent.onPrimary,
        primaryContainer = accent.primaryContainer,
        onPrimaryContainer = accent.onPrimaryContainer,
        secondary = accent.secondary,
        onSecondary = accent.onSecondary,
        secondaryContainer = accent.secondaryContainer,
        onSecondaryContainer = accent.onSecondaryContainer,
        tertiary = AmberTertiaryDark,
        onTertiary = AmberOnTertiaryDark,
        tertiaryContainer = AmberTertiaryContainerDark,
        onTertiaryContainer = AmberOnTertiaryContainerDark,
        background = BackgroundGrafit,
        onBackground = OnBackgroundGrafit,
        surface = SurfaceGrafit,
        onSurface = OnSurfaceGrafit,
        surfaceVariant = SurfaceVariantGrafit,
        onSurfaceVariant = OnSurfaceVariantGrafit,
        surfaceContainerLowest = SurfaceContainerLowestGrafit,
        surfaceContainerLow = SurfaceContainerLowGrafit,
        surfaceContainer = SurfaceContainerGrafit,
        surfaceContainerHigh = SurfaceContainerHighGrafit,
        surfaceContainerHighest = SurfaceContainerHighestGrafit,
        outline = OutlineGrafit,
        outlineVariant = OutlineVariantGrafit,
        error = ErrorDark,
        onError = OnErrorDark,
        errorContainer = ErrorContainerDark,
        onErrorContainer = OnErrorContainerDark
    )
}

internal fun buildSiyahColorScheme(accentColor: AccentColor = AccentColor.NANE): ColorScheme {
    val accent = accentPalette(accentColor, darkTheme = true)
    return darkColorScheme(
        primary = accent.primary,
        onPrimary = accent.onPrimary,
        primaryContainer = accent.primaryContainer,
        onPrimaryContainer = accent.onPrimaryContainer,
        secondary = accent.secondary,
        onSecondary = accent.onSecondary,
        secondaryContainer = accent.secondaryContainer,
        onSecondaryContainer = accent.onSecondaryContainer,
        tertiary = AmberTertiaryDark,
        onTertiary = AmberOnTertiaryDark,
        tertiaryContainer = AmberTertiaryContainerDark,
        onTertiaryContainer = AmberOnTertiaryContainerDark,
        background = BackgroundSiyah,
        onBackground = OnBackgroundGrafit,
        surface = SurfaceSiyah,
        onSurface = OnSurfaceGrafit,
        surfaceVariant = SurfaceVariantSiyah,
        onSurfaceVariant = OnSurfaceVariantGrafit,
        surfaceContainerLowest = SurfaceContainerLowestSiyah,
        surfaceContainerLow = SurfaceContainerLowSiyah,
        surfaceContainer = SurfaceContainerSiyah,
        surfaceContainerHigh = SurfaceContainerHighSiyah,
        surfaceContainerHighest = SurfaceContainerHighestSiyah,
        outline = OutlineGrafit,
        outlineVariant = OutlineVariantSiyah,
        error = ErrorDark,
        onError = OnErrorDark,
        errorContainer = ErrorContainerDark,
        onErrorContainer = OnErrorContainerDark
    )
}

internal fun isDarkAppTheme(appTheme: AppTheme, systemDark: Boolean): Boolean = when (appTheme) {
    AppTheme.GRAFIT -> true
    AppTheme.SIYAH -> true
    AppTheme.ACIK -> false
    AppTheme.SISTEM -> systemDark
}

@Composable
fun GunlukGelisimTheme(
    appTheme: AppTheme = AppTheme.GRAFIT,
    accentColor: AccentColor = AccentColor.NANE,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val darkTheme = isDarkAppTheme(appTheme, systemDark)
    val context = LocalContext.current

    val targetColorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val dynamic = if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            if (appTheme == AppTheme.SIYAH) {
                dynamic.copy(
                    background = BackgroundSiyah,
                    surface = SurfaceSiyah,
                    surfaceContainerLowest = SurfaceContainerLowestSiyah,
                    surfaceContainerLow = SurfaceContainerLowSiyah,
                    surfaceContainer = SurfaceContainerSiyah,
                    surfaceContainerHigh = SurfaceContainerHighSiyah,
                    surfaceContainerHighest = SurfaceContainerHighestSiyah
                )
            } else {
                dynamic
            }
        }

        appTheme == AppTheme.SIYAH -> buildSiyahColorScheme(accentColor)
        darkTheme -> buildGrafitColorScheme(accentColor)
        else -> buildLightColorScheme(accentColor)
    }

    val animateColors = !rememberReduceMotion()
    val colorScheme = targetColorScheme.animated(enabled = animateColors)

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !darkTheme
            insetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalIsDarkTheme provides darkTheme) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            content = content
        )
    }
}

@Composable
private fun ColorScheme.animated(enabled: Boolean): ColorScheme {
    if (!enabled) return this
    val spec = tween<Color>(durationMillis = 260)

    val primary by animateColorAsState(primary, spec, label = "theme_primary")
    val onPrimary by animateColorAsState(onPrimary, spec, label = "theme_onPrimary")
    val primaryContainer by animateColorAsState(primaryContainer, spec, label = "theme_primaryContainer")
    val onPrimaryContainer by animateColorAsState(onPrimaryContainer, spec, label = "theme_onPrimaryContainer")
    val secondary by animateColorAsState(secondary, spec, label = "theme_secondary")
    val onSecondary by animateColorAsState(onSecondary, spec, label = "theme_onSecondary")
    val secondaryContainer by animateColorAsState(secondaryContainer, spec, label = "theme_secondaryContainer")
    val onSecondaryContainer by animateColorAsState(onSecondaryContainer, spec, label = "theme_onSecondaryContainer")
    val tertiary by animateColorAsState(tertiary, spec, label = "theme_tertiary")
    val onTertiary by animateColorAsState(onTertiary, spec, label = "theme_onTertiary")
    val tertiaryContainer by animateColorAsState(tertiaryContainer, spec, label = "theme_tertiaryContainer")
    val onTertiaryContainer by animateColorAsState(onTertiaryContainer, spec, label = "theme_onTertiaryContainer")
    val background by animateColorAsState(background, spec, label = "theme_background")
    val onBackground by animateColorAsState(onBackground, spec, label = "theme_onBackground")
    val surface by animateColorAsState(surface, spec, label = "theme_surface")
    val onSurface by animateColorAsState(onSurface, spec, label = "theme_onSurface")
    val surfaceVariant by animateColorAsState(surfaceVariant, spec, label = "theme_surfaceVariant")
    val onSurfaceVariant by animateColorAsState(onSurfaceVariant, spec, label = "theme_onSurfaceVariant")
    val surfaceContainerLowest by animateColorAsState(surfaceContainerLowest, spec, label = "theme_scLowest")
    val surfaceContainerLow by animateColorAsState(surfaceContainerLow, spec, label = "theme_scLow")
    val surfaceContainer by animateColorAsState(surfaceContainer, spec, label = "theme_sc")
    val surfaceContainerHigh by animateColorAsState(surfaceContainerHigh, spec, label = "theme_scHigh")
    val surfaceContainerHighest by animateColorAsState(surfaceContainerHighest, spec, label = "theme_scHighest")
    val outline by animateColorAsState(outline, spec, label = "theme_outline")
    val outlineVariant by animateColorAsState(outlineVariant, spec, label = "theme_outlineVariant")
    val error by animateColorAsState(error, spec, label = "theme_error")
    val onError by animateColorAsState(onError, spec, label = "theme_onError")
    val errorContainer by animateColorAsState(errorContainer, spec, label = "theme_errorContainer")
    val onErrorContainer by animateColorAsState(onErrorContainer, spec, label = "theme_onErrorContainer")

    return copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        secondary = secondary,
        onSecondary = onSecondary,
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = onSecondaryContainer,
        tertiary = tertiary,
        onTertiary = onTertiary,
        tertiaryContainer = tertiaryContainer,
        onTertiaryContainer = onTertiaryContainer,
        background = background,
        onBackground = onBackground,
        surface = surface,
        onSurface = onSurface,
        surfaceVariant = surfaceVariant,
        onSurfaceVariant = onSurfaceVariant,
        surfaceContainerLowest = surfaceContainerLowest,
        surfaceContainerLow = surfaceContainerLow,
        surfaceContainer = surfaceContainer,
        surfaceContainerHigh = surfaceContainerHigh,
        surfaceContainerHighest = surfaceContainerHighest,
        outline = outline,
        outlineVariant = outlineVariant,
        error = error,
        onError = onError,
        errorContainer = errorContainer,
        onErrorContainer = onErrorContainer
    )
}
