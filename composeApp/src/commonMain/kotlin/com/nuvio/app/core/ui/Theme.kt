package com.nuvio.app.core.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RippleConfiguration
import androidx.compose.material3.Typography
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.jetbrains_mono_bold
import nuvio.composeapp.generated.resources.jetbrains_mono_medium
import nuvio.composeapp.generated.resources.jetbrains_mono_regular
import nuvio.composeapp.generated.resources.manrope_bold
import nuvio.composeapp.generated.resources.manrope_extrabold
import nuvio.composeapp.generated.resources.manrope_medium
import nuvio.composeapp.generated.resources.manrope_regular
import nuvio.composeapp.generated.resources.manrope_semibold
import org.jetbrains.compose.resources.Font

val LocalAppTheme = staticCompositionLocalOf { AppTheme.WHITE }
val LocalThemePalette = staticCompositionLocalOf { ThemeColors.White }

val MaterialTheme.themePalette: ThemeColorPalette
    @Composable
    @ReadOnlyComposable
    get() = LocalThemePalette.current

val MaterialTheme.appTheme: AppTheme
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTheme.current

/** Cinematic tones, kept for code that needs a constant outside composition. */
internal object NuvioTone {
    val Primary = NuvioStyles.CinematicTone.primary
    val Secondary = NuvioStyles.CinematicTone.secondary
    val Muted = NuvioStyles.CinematicTone.muted
    val Inverse = NuvioStyles.CinematicTone.inverse
    /** The bright pink reserved for Nuvio+ ASCII highlights. */
    val PinkBright = Color(0xFFFF5FA2)
}

private fun contentColorFor(background: Color, tone: NuvioToneSet): Color =
    if (background.luminance() > 0.5f) tone.inverse else tone.primary

private fun buildColorScheme(palette: ThemeColorPalette, tone: NuvioToneSet, amoled: Boolean = false) = darkColorScheme(
    primary = palette.secondary,
    onPrimary = palette.onSecondary,
    primaryContainer = palette.focusBackground,
    onPrimaryContainer = contentColorFor(palette.focusBackground, tone),
    secondary = palette.secondaryVariant,
    onSecondary = palette.onSecondaryVariant,
    background = if (amoled) Color.Black else palette.background,
    onBackground = tone.primary,
    surface = palette.backgroundElevated,
    onSurface = tone.primary,
    surfaceVariant = palette.backgroundCard,
    onSurfaceVariant = tone.secondary,
    // Material defaults these to purple-tinted neutrals; menus, switches and fields would drift off-palette.
    surfaceDim = if (amoled) Color.Black else palette.background,
    surfaceBright = palette.backgroundCard,
    surfaceContainerLowest = if (amoled) Color.Black else palette.background,
    surfaceContainerLow = palette.backgroundElevated,
    surfaceContainer = palette.backgroundElevated,
    surfaceContainerHigh = palette.backgroundCard,
    surfaceContainerHighest = palette.backgroundCard,
    outline = tone.border,
    outlineVariant = tone.borderSubtle,
    scrim = Color.Black,
    error = Color(0xFFE5737A),
    onError = Color(0xFF1C0D0E),
)

/** Manrope, the one typeface of Nuvio+: a refined grotesk, crafted at title sizes and calm in body copy. */
internal val NuvioSans: FontFamily
    @Composable
    get() = FontFamily(
        Font(Res.font.manrope_regular, FontWeight.Normal, FontStyle.Normal),
        Font(Res.font.manrope_medium, FontWeight.Medium, FontStyle.Normal),
        Font(Res.font.manrope_semibold, FontWeight.SemiBold, FontStyle.Normal),
        Font(Res.font.manrope_bold, FontWeight.Bold, FontStyle.Normal),
        Font(Res.font.manrope_extrabold, FontWeight.ExtraBold, FontStyle.Normal),
    )

/** JetBrains Mono, for the few decorative monospaced details (Nuvio+ ASCII frames, timecodes). */
internal val NuvioMono: FontFamily
    @Composable
    get() = FontFamily(
        Font(Res.font.jetbrains_mono_regular, FontWeight.Normal, FontStyle.Normal),
        Font(Res.font.jetbrains_mono_medium, FontWeight.Medium, FontStyle.Normal),
        Font(Res.font.jetbrains_mono_bold, FontWeight.Bold, FontStyle.Normal),
    )

@Composable
private fun manrope(size: TextUnit, lineHeight: TextUnit, weight: FontWeight, tracking: TextUnit = NuvioTokens.LetterSpacing.none) = TextStyle(
    fontFamily = NuvioSans,
    fontSize = size,
    lineHeight = lineHeight,
    fontWeight = weight,
    letterSpacing = tracking,
)

private val NuvioTypography: Typography
    @Composable
    get() = Typography(
        displayLarge = manrope(NuvioTokens.Type.pageDisplay, NuvioTokens.LineHeight.pageDisplay, FontWeight.Bold, NuvioTokens.LetterSpacing.pageDisplay),
        displayMedium = manrope(NuvioTokens.Type.displaySm, NuvioTokens.LineHeight.displaySm, FontWeight.SemiBold, NuvioTokens.LetterSpacing.headline),
        displaySmall = manrope(NuvioTokens.Type.headline, NuvioTokens.LineHeight.headline, FontWeight.SemiBold, NuvioTokens.LetterSpacing.headline),
        headlineLarge = manrope(NuvioTokens.Type.headline, NuvioTokens.LineHeight.headline, FontWeight.SemiBold, NuvioTokens.LetterSpacing.headline),
        headlineMedium = manrope(NuvioTokens.Type.titleMd, NuvioTokens.LineHeight.titleMd, FontWeight.SemiBold, NuvioTokens.LetterSpacing.title),
        headlineSmall = manrope(NuvioTokens.Type.titleSection, NuvioTokens.LineHeight.titleSection, FontWeight.SemiBold, NuvioTokens.LetterSpacing.title),
        titleLarge = manrope(NuvioTokens.Type.titleSection, NuvioTokens.LineHeight.titleSection, FontWeight.SemiBold, NuvioTokens.LetterSpacing.title),
        titleMedium = manrope(NuvioTokens.Type.bodyLg, NuvioTokens.LineHeight.bodyLg, FontWeight.SemiBold),
        titleSmall = manrope(NuvioTokens.Type.bodyMd, NuvioTokens.LineHeight.bodyMd, FontWeight.Medium),
        bodyLarge = manrope(NuvioTokens.Type.bodyApp, NuvioTokens.LineHeight.bodyApp, FontWeight.Normal),
        bodyMedium = manrope(NuvioTokens.Type.bodyMd, NuvioTokens.LineHeight.bodyMd, FontWeight.Normal),
        bodySmall = manrope(NuvioTokens.Type.bodySm, NuvioTokens.LineHeight.bodySm, FontWeight.Normal),
        labelLarge = manrope(NuvioTokens.Type.bodyMd, NuvioTokens.LineHeight.bodySm, FontWeight.Medium),
        labelMedium = manrope(NuvioTokens.Type.labelSm, NuvioTokens.LineHeight.labelSm, FontWeight.Medium, NuvioTokens.LetterSpacing.label),
        labelSmall = manrope(NuvioTokens.Type.labelXs, NuvioTokens.LineHeight.labelXs, FontWeight.Medium),
    )

private val NuvioTypeTokens: NuvioTypeScale
    @Composable
    get() = NuvioTypeScale(
        labelXs = manrope(NuvioTokens.Type.labelXs, NuvioTokens.LineHeight.labelXs, FontWeight.Medium),
        labelSm = manrope(NuvioTokens.Type.labelSm, NuvioTokens.LineHeight.labelSm, FontWeight.Medium),
        bodySm = manrope(NuvioTokens.Type.bodySm, NuvioTokens.LineHeight.bodySm, FontWeight.Normal),
        bodyMd = manrope(NuvioTokens.Type.bodyMd, NuvioTokens.LineHeight.bodyMd, FontWeight.Normal),
        bodyLg = manrope(NuvioTokens.Type.bodyLg, NuvioTokens.LineHeight.bodyLg, FontWeight.Normal),
        titleSm = manrope(NuvioTokens.Type.titleSm, NuvioTokens.LineHeight.titleSm, FontWeight.SemiBold),
        titleMd = manrope(NuvioTokens.Type.titleMd, NuvioTokens.LineHeight.titleMd, FontWeight.SemiBold, NuvioTokens.LetterSpacing.title),
        titleLg = manrope(NuvioTokens.Type.titleLg, NuvioTokens.LineHeight.titleLg, FontWeight.SemiBold, NuvioTokens.LetterSpacing.headline),
        // Film titles: Bold, tightened as they grow, so a name sits on the artwork like a title card.
        displaySm = manrope(NuvioTokens.Type.displaySm, NuvioTokens.LineHeight.displaySm, FontWeight.Bold, NuvioTokens.LetterSpacing.titleCard),
        displayMd = manrope(NuvioTokens.Type.displayMd, NuvioTokens.LineHeight.displayMd, FontWeight.Bold, NuvioTokens.LetterSpacing.titleCardLarge),
        monoLabel = TextStyle(fontFamily = NuvioMono, fontSize = NuvioTokens.Type.labelSm, lineHeight = NuvioTokens.LineHeight.labelSm, fontWeight = FontWeight.Medium, letterSpacing = 0.4.sp),
        monoCaption = TextStyle(fontFamily = NuvioMono, fontSize = NuvioTokens.Type.labelXs, lineHeight = NuvioTokens.LineHeight.labelXs, fontWeight = FontWeight.Normal, letterSpacing = 0.6.sp),
    )

private val NuvioRippleConfiguration = RippleConfiguration(
    color = NuvioTone.Primary,
)

private val AsciiRippleConfiguration = RippleConfiguration(
    color = NuvioStyles.AsciiPalette.secondary,
)

@Composable
fun NuvioTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    appTheme: AppTheme = AppTheme.WHITE,
    amoled: Boolean = false,
    customThemeColors: CustomThemeColors = CustomThemeColors.Default,
    visualStyle: NuvioVisualStyle = NuvioVisualStyle.CINEMATIC,
    content: @Composable () -> Unit,
) {
    val palette = remember(appTheme, customThemeColors, visualStyle) {
        NuvioStyles.palette(visualStyle, ThemeColors.getColorPalette(appTheme, customThemeColors))
    }
    val tone = NuvioStyles.tone(visualStyle)
    val colorScheme = remember(palette, tone, amoled) { buildColorScheme(palette, tone, amoled = amoled) }
    val tokens = remember(palette, amoled, colorScheme, visualStyle) {
        defaultNuvioThemeTokens(palette, amoled = amoled, colorScheme = colorScheme, style = visualStyle)
    }

    // Fonts resolve in composition; the derived styles are remembered so a theme recomposition
    // never hands every Text a new Typography instance.
    val sans = NuvioSans
    val mono = NuvioMono
    val typeScale = NuvioTypeTokens
    val typography = NuvioTypography
    val stableTypeScale = remember(sans, mono) { typeScale }
    val stableTypography = remember(sans) { typography }
    val density = LocalDensity.current
    CompositionLocalProvider(
        LocalDensity provides Density(
            density = density.density,
            fontScale = 1f,
        ),
        LocalNuvioThemeTokens provides tokens,
        LocalNuvioTypeScale provides stableTypeScale,
        LocalRippleConfiguration provides if (visualStyle == NuvioVisualStyle.ASCII) AsciiRippleConfiguration else NuvioRippleConfiguration,
        LocalNuvioVisualStyle provides visualStyle,
        LocalAppTheme provides appTheme,
        LocalThemePalette provides palette,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = stableTypography,
        ) {
            SkeletonAnimationProvider(content = content)
        }
    }
}
