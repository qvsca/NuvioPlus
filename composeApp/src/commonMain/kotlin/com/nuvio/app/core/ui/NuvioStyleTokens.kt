package com.nuvio.app.core.ui

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Text and hairline tones for one visual style. */
@Immutable
internal data class NuvioToneSet(
    val primary: Color,
    val secondary: Color,
    val muted: Color,
    val disabled: Color,
    val inverse: Color,
    val borderSubtle: Color,
    val border: Color,
    val borderStrong: Color,
)

/**
 * Surface recipes. Cinematic surfaces are smoky glass (translucent, lit from above, hairline edge);
 * ASCII surfaces are opaque black with a dim pink frame. Components read these instead of hard-coding.
 */
@Immutable
data class NuvioSurfaceTokens(
    val panelFill: Color,
    val panelRaised: Color,
    /** Controls drawn directly over video or artwork. */
    val overVideo: Color,
    val edge: Brush,
    val edgeColor: Color,
    /** Soft light from above layered on panels; transparent where a style wants flat surfaces. */
    val tone: Brush,
    /** Tint laid over blurred content when real blur is available. */
    val glassTint: Color,
    /** Fill used instead of blur when it isn't (old Android versions, or blur disabled). */
    val glassFallback: Color,
    val glassBlurRadius: Dp,
    val scrim: Color,
    val selectedFill: Color,
)

internal object NuvioStyles {
    val CinematicTone = NuvioToneSet(
        primary = Color(0xFFEEF1F5),
        secondary = Color(0xFFA6ADB8),
        muted = Color(0xFF757D89),
        disabled = Color(0xFF525862),
        inverse = Color(0xFF0C0F13),
        borderSubtle = Color(0xFF1C2128),
        border = Color(0xFF272D35),
        borderStrong = Color(0xFF384049),
    )

    val AsciiTone = NuvioToneSet(
        primary = Color(0xFFECEAEC),
        secondary = Color(0xFFA5A0A6),
        muted = Color(0xFF736E74),
        disabled = Color(0xFF4F4B50),
        inverse = Color(0xFF0A0A0B),
        borderSubtle = Color(0xFF1D1B1E),
        border = Color(0xFF2A262B),
        borderStrong = Color(0xFF3E373F),
    )

    /** Nuvio+ ASCII ignores the colour theme: black and one restrained pink is the identity. */
    val AsciiPalette = ThemeColorPalette(
        secondary = Color(0xFFF0559A),
        secondaryVariant = Color(0xFFC7387A),
        accentGradient = listOf(Color(0xFFF0559A)),
        nativeAccentHex = "#F0559A",
        onSecondary = Color(0xFF0A0A0B),
        onSecondaryVariant = Color.White,
        focusRing = Color(0xFFFF86BC),
        focusBackground = Color(0xFF2A1220),
        background = Color(0xFF070708),
        backgroundElevated = Color(0xFF0E0D0F),
        backgroundCard = Color(0xFF141315),
    )

    fun tone(style: NuvioVisualStyle): NuvioToneSet = when (style) {
        NuvioVisualStyle.CINEMATIC -> CinematicTone
        NuvioVisualStyle.ASCII -> AsciiTone
    }

    fun palette(style: NuvioVisualStyle, selected: ThemeColorPalette): ThemeColorPalette = when (style) {
        NuvioVisualStyle.CINEMATIC -> selected
        NuvioVisualStyle.ASCII -> AsciiPalette
    }

    fun surfaces(style: NuvioVisualStyle, palette: ThemeColorPalette, amoled: Boolean): NuvioSurfaceTokens = when (style) {
        NuvioVisualStyle.CINEMATIC -> {
            val base = if (amoled) Color(0xFF07080A) else palette.backgroundElevated
            NuvioSurfaceTokens(
                panelFill = base,
                panelRaised = palette.backgroundCard,
                overVideo = Color(0xFF0D1015).copy(alpha = 0.58f),
                edge = SolidColor(Color.White.copy(alpha = 0.075f)),
                edgeColor = Color.White.copy(alpha = 0.075f),
                tone = Brush.verticalGradient(
                    0f to Color.White.copy(alpha = 0.055f),
                    0.55f to Color.Transparent,
                ),
                glassTint = Color(0xFF0E1217).copy(alpha = 0.52f),
                glassFallback = Color(0xFF141920).copy(alpha = 0.94f),
                glassBlurRadius = 26.dp,
                scrim = Color(0xFF020305).copy(alpha = 0.62f),
                selectedFill = Color.White.copy(alpha = 0.10f),
            )
        }
        NuvioVisualStyle.ASCII -> NuvioSurfaceTokens(
            panelFill = palette.backgroundElevated,
            panelRaised = palette.backgroundCard,
            overVideo = Color(0xFF070708).copy(alpha = 0.86f),
            edge = SolidColor(Color(0xFF3A2431)),
            edgeColor = Color(0xFF3A2431),
            tone = SolidColor(Color.Transparent),
            glassTint = palette.backgroundElevated,
            glassFallback = palette.backgroundElevated,
            glassBlurRadius = 0.dp,
            scrim = Color.Black.copy(alpha = 0.78f),
            selectedFill = palette.secondary.copy(alpha = 0.12f),
        )
    }
}
