package com.nuvio.app.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

/**
 * A Nuvio+ glass surface.
 *
 * Cinematic: when [hazeState] is given (its source placed on the content behind), the surface blurs
 * that content through a smoky tint; Haze falls back to the opaque smoky tint on Android < 12.
 * Without a source it is a translucent smoky panel. Blur is only used where it is scoped to one
 * small floating surface (dock, player bars, sheets): never on list items.
 *
 * ASCII: an opaque black panel with a dim pink frame. No blur: that style is flat by design.
 */
@Composable
fun Modifier.nuvioGlass(
    shape: Shape,
    hazeState: HazeState? = null,
    elevation: Dp = 0.dp,
    tint: Color? = null,
): Modifier {
    val tokens = LocalNuvioThemeTokens.current
    val surfaces = tokens.surfaces
    val shadowed = if (elevation > 0.dp) {
        shadow(elevation, shape, ambientColor = Color.Black, spotColor = Color.Black)
    } else {
        this
    }
    if (tokens.style == NuvioVisualStyle.ASCII) {
        return shadowed
            .clip(shape)
            .background(tint ?: surfaces.panelFill)
            .border(1.dp, surfaces.edge, shape)
    }
    val glassTint = tint ?: surfaces.glassTint
    val base = if (hazeState != null) {
        shadowed
            .clip(shape)
            .hazeEffect(
                state = hazeState,
                style = HazeStyle(
                    backgroundColor = tokens.colors.background,
                    tint = HazeTint(glassTint),
                    blurRadius = surfaces.glassBlurRadius,
                    noiseFactor = 0.04f,
                    fallbackTint = HazeTint(surfaces.glassFallback),
                ),
            )
    } else {
        shadowed
            .clip(shape)
            .background(if (tint != null) tint else surfaces.glassFallback)
    }
    return base
        .background(surfaces.tone)
        .border(1.dp, surfaces.edge, shape)
}
