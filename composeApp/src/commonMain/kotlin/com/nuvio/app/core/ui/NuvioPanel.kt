package com.nuvio.app.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The single Nuvio+ panel recipe: an opaque charcoal layer, a barely-there tonal lift at the top
 * and a thin cool-grey edge. Depth comes from tone and an optional soft shadow, never from blur.
 */
object NuvioPanel {
    val Fill = Color(0xFF1C1B20)
    val Raised = Color(0xFF222126)
    /** Mostly opaque so controls stay legible on any frame while the picture still reads behind. */
    val OverVideo = Color(0xFF161519).copy(alpha = 0.88f)

    val Tone = Brush.verticalGradient(
        0f to Color.White.copy(alpha = 0.03f),
        0.6f to Color.Transparent,
    )
    val Edge: Brush = SolidColor(Color(0xFF2E2E35))
}

fun Modifier.nuvioPanel(shape: Shape, fill: Color = NuvioPanel.Fill, elevation: Dp = 0.dp): Modifier =
    (if (elevation > 0.dp) shadow(elevation, shape, ambientColor = Color.Black, spotColor = Color.Black) else this)
        .clip(shape)
        .background(fill)
        .background(NuvioPanel.Tone)
        .border(1.dp, NuvioPanel.Edge, shape)
