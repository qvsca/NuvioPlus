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
import nuvio.composeapp.generated.resources.Res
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

/** Nuvio+ tones: soft white and muted greys over deep charcoal; cool-grey hairlines separate. */
internal object NuvioTone {
    val Primary = Color(0xFFF4F2F4)
    val Secondary = Color(0xFFA8A5AC)
    val Muted = Color(0xFF7E7B83)
    val Disabled = Color(0xFF57555B)
    val Inverse = Color(0xFF141216)
    val BorderSubtle = Color(0xFF232227)
    val Border = Color(0xFF2C2C32)
    val BorderStrong = Color(0xFF3A3A41)
    /** The bright pink reserved for the few moments that should feel electric (intro, live progress). */
    val PinkBright = Color(0xFFFF5FA2)
}

private fun contentColorFor(background: Color): Color =
    if (background.luminance() > 0.5f) NuvioTone.Inverse else NuvioTone.Primary

private fun buildColorScheme(palette: ThemeColorPalette, amoled: Boolean = false) = darkColorScheme(
    primary = palette.secondary,
    onPrimary = palette.onSecondary,
    primaryContainer = palette.focusBackground,
    onPrimaryContainer = contentColorFor(palette.focusBackground),
    secondary = palette.secondaryVariant,
    onSecondary = palette.onSecondaryVariant,
    background = if (amoled) Color.Black else palette.background,
    onBackground = NuvioTone.Primary,
    surface = palette.backgroundElevated,
    onSurface = NuvioTone.Primary,
    surfaceVariant = palette.backgroundCard,
    onSurfaceVariant = NuvioTone.Secondary,
    // Material defaults these to purple-tinted neutrals; menus, switches and fields would drift off-palette.
    surfaceDim = if (amoled) Color.Black else palette.background,
    surfaceBright = palette.backgroundCard,
    surfaceContainerLowest = if (amoled) Color.Black else palette.background,
    surfaceContainerLow = palette.backgroundElevated,
    surfaceContainer = palette.backgroundElevated,
    surfaceContainerHigh = palette.backgroundCard,
    surfaceContainerHighest = palette.backgroundCard,
    outline = NuvioTone.Border,
    outlineVariant = NuvioTone.BorderSubtle,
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
    )

private val NuvioRippleConfiguration = RippleConfiguration(
    color = NuvioTone.Primary,
)

@Composable
fun NuvioTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    appTheme: AppTheme = AppTheme.WHITE,
    amoled: Boolean = false,
    customThemeColors: CustomThemeColors = CustomThemeColors.Default,
    content: @Composable () -> Unit,
) {
    val palette = remember(appTheme, customThemeColors) {
        ThemeColors.getColorPalette(appTheme, customThemeColors)
    }
    val colorScheme = buildColorScheme(palette, amoled = amoled)
    val tokens = defaultNuvioThemeTokens(palette, amoled = amoled, colorScheme = colorScheme)

    val density = LocalDensity.current
    CompositionLocalProvider(
        LocalDensity provides Density(
            density = density.density,
            fontScale = 1f,
        ),
        LocalNuvioThemeTokens provides tokens,
        LocalNuvioTypeScale provides NuvioTypeTokens,
        LocalRippleConfiguration provides NuvioRippleConfiguration,
        LocalAppTheme provides appTheme,
        LocalThemePalette provides palette,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = NuvioTypography,
        ) {
            SkeletonAnimationProvider(content = content)
        }
    }
}
