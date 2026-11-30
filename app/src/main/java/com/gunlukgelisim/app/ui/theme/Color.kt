package com.gunlukgelisim.app.ui.theme

import androidx.compose.ui.graphics.Color
import com.gunlukgelisim.app.data.AccentColor

data class AccentPalette(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondary: Color,
    val onSecondary: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color
)

// Sabit seri rozeti (Amber tertiary)
val AmberTertiaryLight = Color(0xFFB45309)
val AmberOnTertiaryLight = Color(0xFFFFFFFF)
val AmberTertiaryContainerLight = Color(0xFFFEF3C7)
val AmberOnTertiaryContainerLight = Color(0xFF451A03)

val AmberTertiaryDark = Color(0xFFFBBF24)
val AmberOnTertiaryDark = Color(0xFF451A03)
val AmberTertiaryContainerDark = Color(0xFF5C2D0C)
val AmberOnTertiaryContainerDark = Color(0xFFFEF3C7)

// Hata renkleri
val ErrorLight = Color(0xFFBA1A1A)
val OnErrorLight = Color(0xFFFFFFFF)
val ErrorContainerLight = Color(0xFFFFDAD6)
val OnErrorContainerLight = Color(0xFF410002)

val ErrorDark = Color(0xFFF2B8B5)
val OnErrorDark = Color(0xFF601410)
val ErrorContainerDark = Color(0xFF8C1D18)
val OnErrorContainerDark = Color(0xFFF9DEDC)

// Açık tema nötr yüzeyleri (beyaz kartlar, nötr açık gri arka plan)
val BackgroundLight = Color(0xFFF5F6F8)
val OnBackgroundLight = Color(0xFF141619)
val SurfaceLight = Color(0xFFF5F6F8)
val OnSurfaceLight = Color(0xFF141619)
val SurfaceVariantLight = Color(0xFFE5E7EB)
val OnSurfaceVariantLight = Color(0xFF525860)
val SurfaceContainerLowestLight = Color(0xFFFFFFFF)
val SurfaceContainerLowLight = Color(0xFFFFFFFF)
val SurfaceContainerLight = Color(0xFFEFEFF2)
val SurfaceContainerHighLight = Color(0xFFE8EAEE)
val SurfaceContainerHighestLight = Color(0xFFE0E2E7)
val OutlineLight = Color(0xFF767C85)
val OutlineVariantLight = Color(0xFFD8DCE2)

// Grafit koyu tema yüzeyleri (varsayılan, soğuk nötr gri)
val BackgroundGrafit = Color(0xFF111214)
val OnBackgroundGrafit = Color(0xFFECEDEF)
val SurfaceGrafit = Color(0xFF111214)
val OnSurfaceGrafit = Color(0xFFECEDEF)
val SurfaceVariantGrafit = Color(0xFF2C2E32)
val OnSurfaceVariantGrafit = Color(0xFFA8ACB3)
val SurfaceContainerLowestGrafit = Color(0xFF0B0C0D)
val SurfaceContainerLowGrafit = Color(0xFF16171A)
val SurfaceContainerGrafit = Color(0xFF1B1D20)
val SurfaceContainerHighGrafit = Color(0xFF232528)
val SurfaceContainerHighestGrafit = Color(0xFF2C2E32)
val OutlineGrafit = Color(0xFF8A8E96)
val OutlineVariantGrafit = Color(0xFF33363A)

// Siyah AMOLED tema yüzeyleri
val BackgroundSiyah = Color(0xFF000000)
val SurfaceSiyah = Color(0xFF000000)
val SurfaceVariantSiyah = Color(0xFF282828)
val SurfaceContainerLowestSiyah = Color(0xFF0A0A0A)
val SurfaceContainerLowSiyah = Color(0xFF111111)
val SurfaceContainerSiyah = Color(0xFF181818)
val SurfaceContainerHighSiyah = Color(0xFF202020)
val SurfaceContainerHighestSiyah = Color(0xFF282828)
val OutlineVariantSiyah = Color(0xFF2E2E32)

fun accentPalette(accent: AccentColor, darkTheme: Boolean): AccentPalette =
    if (darkTheme) {
        when (accent) {
            AccentColor.NANE -> AccentPalette(
                primary = Color(0xFF6EE7B7),
                onPrimary = Color(0xFF062E22),
                primaryContainer = Color(0xFF19382E),
                onPrimaryContainer = Color(0xFFC8F7E4),
                secondary = Color(0xFFA3C9BC),
                onSecondary = Color(0xFF112A22),
                secondaryContainer = Color(0xFF23332E),
                onSecondaryContainer = Color(0xFFD6EAE2)
            )

            AccentColor.TURKUAZ -> AccentPalette(
                primary = Color(0xFF5EEAD4),
                onPrimary = Color(0xFF003733),
                primaryContainer = Color(0xFF163735),
                onPrimaryContainer = Color(0xFFC7F5EE),
                secondary = Color(0xFF9FC8C2),
                onSecondary = Color(0xFF102B28),
                secondaryContainer = Color(0xFF213230),
                onSecondaryContainer = Color(0xFFD4EAE6)
            )

            AccentColor.MAVI -> AccentPalette(
                primary = Color(0xFF6FB6FF),
                onPrimary = Color(0xFF062547),
                primaryContainer = Color(0xFF1B2E45),
                onPrimaryContainer = Color(0xFFD1E7FF),
                secondary = Color(0xFFA2BDD9),
                onSecondary = Color(0xFF12263A),
                secondaryContainer = Color(0xFF222F3D),
                onSecondaryContainer = Color(0xFFD6E4F2)
            )

            AccentColor.MOR -> AccentPalette(
                primary = Color(0xFFC4B5FD),
                onPrimary = Color(0xFF281459),
                primaryContainer = Color(0xFF2D2545),
                onPrimaryContainer = Color(0xFFE6DFFF),
                secondary = Color(0xFFBCB2D9),
                onSecondary = Color(0xFF251C3D),
                secondaryContainer = Color(0xFF2E293D),
                onSecondaryContainer = Color(0xFFE3DEF2)
            )

            AccentColor.AMBER -> AccentPalette(
                primary = Color(0xFFFCD34D),
                onPrimary = Color(0xFF3A2500),
                primaryContainer = Color(0xFF3D311A),
                onPrimaryContainer = Color(0xFFFDECC0),
                secondary = Color(0xFFD4C39A),
                onSecondary = Color(0xFF30250D),
                secondaryContainer = Color(0xFF362F22),
                onSecondaryContainer = Color(0xFFEDE4CE)
            )

            AccentColor.GUL -> AccentPalette(
                primary = Color(0xFFFDA4AF),
                onPrimary = Color(0xFF4C0B1B),
                primaryContainer = Color(0xFF3F222A),
                onPrimaryContainer = Color(0xFFFFDCE2),
                secondary = Color(0xFFD6AEBA),
                onSecondary = Color(0xFF3B1A24),
                secondaryContainer = Color(0xFF38262C),
                onSecondaryContainer = Color(0xFFF0DCE2)
            )
        }
    } else {
        when (accent) {
            AccentColor.NANE -> AccentPalette(
                primary = Color(0xFF057A55),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFD6F5E8),
                onPrimaryContainer = Color(0xFF043324),
                secondary = Color(0xFF3D6659),
                onSecondary = Color(0xFFFFFFFF),
                secondaryContainer = Color(0xFFDCEBE5),
                onSecondaryContainer = Color(0xFF163028)
            )

            AccentColor.TURKUAZ -> AccentPalette(
                primary = Color(0xFF0F766E),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFCCFBF1),
                onPrimaryContainer = Color(0xFF042F2E),
                secondary = Color(0xFF3F665E),
                onSecondary = Color(0xFFFFFFFF),
                secondaryContainer = Color(0xFFDCECE8),
                onSecondaryContainer = Color(0xFF132D27)
            )

            AccentColor.MAVI -> AccentPalette(
                primary = Color(0xFF1D63C6),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFDBEAFE),
                onPrimaryContainer = Color(0xFF0C2A57),
                secondary = Color(0xFF476082),
                onSecondary = Color(0xFFFFFFFF),
                secondaryContainer = Color(0xFFDFE8F5),
                onSecondaryContainer = Color(0xFF192B42)
            )

            AccentColor.MOR -> AccentPalette(
                primary = Color(0xFF6D42C7),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFEDE9FE),
                onPrimaryContainer = Color(0xFF2B1361),
                secondary = Color(0xFF5D517A),
                onSecondary = Color(0xFFFFFFFF),
                secondaryContainer = Color(0xFFE8E3F5),
                onSecondaryContainer = Color(0xFF261E3B)
            )

            AccentColor.AMBER -> AccentPalette(
                primary = Color(0xFFB45309),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFFEF3C7),
                onPrimaryContainer = Color(0xFF451A03),
                secondary = Color(0xFF735A38),
                onSecondary = Color(0xFFFFFFFF),
                secondaryContainer = Color(0xFFF2E8D8),
                onSecondaryContainer = Color(0xFF2F210D)
            )

            AccentColor.GUL -> AccentPalette(
                primary = Color(0xFFBE185D),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFFCE7F3),
                onPrimaryContainer = Color(0xFF500724),
                secondary = Color(0xFF7A4C5E),
                onSecondary = Color(0xFFFFFFFF),
                secondaryContainer = Color(0xFFF2E1E8),
                onSecondaryContainer = Color(0xFF361925)
            )
        }
    }
