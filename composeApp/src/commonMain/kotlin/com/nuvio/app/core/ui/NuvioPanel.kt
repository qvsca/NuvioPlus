package com.nuvio.app.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The Nuvio+ panel recipe, resolved from the active visual style: smoky lit glass for Cinematic,
 * opaque black with a dim pink frame for ASCII.
 */
object NuvioPanel {
    val Fill: Color
        @Composable @ReadOnlyComposable get() = LocalNuvioThemeTokens.current.surfaces.panelFill
    val Raised: Color
        @Composable @ReadOnlyComposable get() = LocalNuvioThemeTokens.current.surfaces.panelRaised
    /** Controls over video stay legible on any frame while the picture still reads behind. */
    val OverVideo: Color
        @Composable @ReadOnlyComposable get() = LocalNuvioThemeTokens.current.surfaces.overVideo
    val Tone: Brush
        @Composable @ReadOnlyComposable get() = LocalNuvioThemeTokens.current.surfaces.tone
    val Edge: Brush
        @Composable @ReadOnlyComposable get() = LocalNuvioThemeTokens.current.surfaces.edge
}

@Composable
fun Modifier.nuvioPanel(shape: Shape, fill: Color = NuvioPanel.Fill, elevation: Dp = 0.dp): Modifier {
    val surfaces = LocalNuvioThemeTokens.current.surfaces
    return (if (elevation > 0.dp) shadow(elevation, shape, ambientColor = Color.Black, spotColor = Color.Black) else this)
        .clip(shape)
        .background(fill)
        .background(surfaces.tone)
        .border(1.dp, surfaces.edge, shape)
}
