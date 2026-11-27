package com.nuvio.app.features.player

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import com.nuvio.app.core.ui.LocalNuvioVisualStyle
import com.nuvio.app.core.ui.NuvioVisualStyle
import com.nuvio.app.core.ui.asciiFrame
import com.nuvio.app.core.ui.isAscii
import com.nuvio.app.core.ui.nuvio
import com.nuvio.app.core.ui.nuvioGlass
import com.nuvio.app.core.ui.nuvioTypeScale

/*
 * The one visual vocabulary for everything drawn over video: control discs, menus, rails, rows,
 * chips and selection marks. Every player surface reads from here, so the player follows the active
 * visual style (smoky glass for Cinematic, black and pink for ASCII) without per-screen special cases.
 */

/** Colours for one list row in a player menu. */
@Immutable
internal data class PlayerMenuColors(
    val container: Color,
    val content: Color,
    val secondary: Color,
    val chip: Color,
    val chipContent: Color,
)

@Composable
@ReadOnlyComposable
internal fun playerMenuColors(selected: Boolean): PlayerMenuColors {
    val tokens = MaterialTheme.nuvio
    val ascii = LocalNuvioVisualStyle.current == NuvioVisualStyle.ASCII
    return when {
        selected && ascii -> PlayerMenuColors(
            container = tokens.colors.accent.copy(alpha = 0.14f),
            content = tokens.colors.accent,
            secondary = tokens.colors.accent.copy(alpha = 0.7f),
            chip = tokens.colors.accent.copy(alpha = 0.16f),
            chipContent = tokens.colors.accent,
        )
        selected -> PlayerMenuColors(
            container = Color.White.copy(alpha = 0.13f),
            content = tokens.colors.textPrimary,
            secondary = tokens.colors.textSecondary,
            chip = Color.White.copy(alpha = 0.14f),
            chipContent = tokens.colors.textPrimary,
        )
        else -> PlayerMenuColors(
            container = Color.Transparent,
            content = tokens.colors.textPrimary.copy(alpha = 0.92f),
            secondary = tokens.colors.textMuted,
            chip = Color.White.copy(alpha = 0.07f),
            chipContent = tokens.colors.textSecondary,
        )
    }
}

/** Shape of a floating menu or rail over video. */
@Composable
@ReadOnlyComposable
internal fun playerMenuShape(): Shape =
    if (LocalNuvioVisualStyle.current == NuvioVisualStyle.ASCII) RoundedCornerShape(6.dp) else RoundedCornerShape(24.dp)

/** Shape of a row inside a player menu. */
@Composable
@ReadOnlyComposable
internal fun playerRowShape(): Shape =
    if (LocalNuvioVisualStyle.current == NuvioVisualStyle.ASCII) RoundedCornerShape(3.dp) else RoundedCornerShape(14.dp)

/** Shape of a small chip or badge in a player menu. */
@Composable
@ReadOnlyComposable
internal fun playerChipShape(): Shape =
    if (LocalNuvioVisualStyle.current == NuvioVisualStyle.ASCII) RoundedCornerShape(2.dp) else RoundedCornerShape(999.dp)

/** Shape of a control button over video: a disc, or a squared frame in ASCII. */
@Composable
@ReadOnlyComposable
internal fun playerControlShape(): Shape =
    if (LocalNuvioVisualStyle.current == NuvioVisualStyle.ASCII) RoundedCornerShape(6.dp) else CircleShape

/**
 * A menu or rail surface over video. Video can't be blurred through (it is a separate surface), so
 * Cinematic uses a dense smoky tint lit from above; ASCII is black with pink corner brackets.
 */
@Composable
internal fun Modifier.playerMenuSurface(shape: Shape = playerMenuShape()): Modifier =
    nuvioGlass(shape, tint = playerMenuFill()).asciiFrame(arm = 10.dp)

/** A control (disc, capsule) over video. */
@Composable
internal fun Modifier.playerControlSurface(shape: Shape = playerControlShape(), fill: Color? = null): Modifier =
    nuvioGlass(shape, tint = fill ?: MaterialTheme.nuvio.surfaces.overVideo)

@Composable
@ReadOnlyComposable
internal fun playerMenuFill(): Color {
    val tokens = MaterialTheme.nuvio
    return if (tokens.style == NuvioVisualStyle.ASCII) {
        Color(0xFF070708).copy(alpha = 0.94f)
    } else {
        Color(0xFF0D1015).copy(alpha = 0.84f)
    }
}

/** Ink for text and icons drawn directly over video. */
@Composable
@ReadOnlyComposable
internal fun playerInk(alpha: Float = 1f): Color = MaterialTheme.nuvio.colors.textPrimary.copy(alpha = alpha)

/** The played part of a progress track. */
@Composable
@ReadOnlyComposable
internal fun playerProgressBrush(): Brush {
    val tokens = MaterialTheme.nuvio
    return if (tokens.style == NuvioVisualStyle.ASCII) {
        Brush.horizontalGradient(listOf(tokens.colors.accentStrong, tokens.colors.accent))
    } else {
        Brush.horizontalGradient(listOf(Color(0xFFC9D3E0), tokens.colors.textPrimary))
    }
}

/** Scrim colour behind controls; cool near-black for Cinematic, pure black for ASCII. */
@Composable
@ReadOnlyComposable
internal fun playerScrimColor(): Color =
    if (LocalNuvioVisualStyle.current == NuvioVisualStyle.ASCII) Color.Black else Color(0xFF04060A)

/** Time and counters: tabular Manrope, or JetBrains Mono in ASCII. */
@Composable
internal fun playerTimeStyle(base: TextStyle): TextStyle =
    if (MaterialTheme.isAscii) {
        base.merge(MaterialTheme.nuvioTypeScale.monoLabel.copy(fontSize = base.fontSize, lineHeight = base.lineHeight))
    } else {
        base.copy(fontFeatureSettings = "tnum")
    }

/** Section title in a player menu; ASCII prefixes `// ` in mono. */
@Composable
internal fun PlayerMenuTitle(text: String, modifier: Modifier = Modifier) {
    val tokens = MaterialTheme.nuvio
    if (MaterialTheme.isAscii) {
        Text(
            text = "// " + text.lowercase(),
            modifier = modifier,
            style = MaterialTheme.nuvioTypeScale.monoLabel,
            color = tokens.colors.accent.copy(alpha = 0.85f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    } else {
        Text(
            text = text,
            modifier = modifier,
            style = MaterialTheme.nuvioTypeScale.labelSm,
            color = tokens.colors.textMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Trailing selection mark: a soft-white check, or a mono `[x]` in ASCII. */
@Composable
internal fun PlayerSelectionMark(modifier: Modifier = Modifier) {
    val colors = playerMenuColors(selected = true)
    if (MaterialTheme.isAscii) {
        Text(
            text = "[x]",
            modifier = modifier.padding(start = 8.dp),
            style = MaterialTheme.nuvioTypeScale.monoLabel,
            color = colors.content,
        )
    } else {
        Box(
            modifier = modifier
                .padding(start = 8.dp)
                .size(22.dp)
                .background(Color.White.copy(alpha = 0.16f), CircleShape),
        ) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = colors.content,
                modifier = Modifier.padding(3.dp).size(16.dp),
            )
        }
    }
}

/** A capsule grouping several controls: a pill, or a squared bar in ASCII. */
@Composable
@ReadOnlyComposable
internal fun playerCapsuleShape(): Shape =
    if (LocalNuvioVisualStyle.current == NuvioVisualStyle.ASCII) RoundedCornerShape(6.dp) else RoundedCornerShape(999.dp)

/** The large heading above a player menu: a bold title, or a mono `> title` prompt in ASCII. */
@Composable
internal fun PlayerMenuHeading(text: String, modifier: Modifier = Modifier) {
    val tokens = MaterialTheme.nuvio
    if (MaterialTheme.isAscii) {
        Text(
            text = "> " + text.lowercase(),
            modifier = modifier,
            style = MaterialTheme.nuvioTypeScale.monoLabel.copy(fontSize = 18.sp, lineHeight = 24.sp),
            color = tokens.colors.accent,
            maxLines = 1,
        )
    } else {
        Text(
            text = text,
            modifier = modifier,
            style = MaterialTheme.nuvioTypeScale.titleMd.copy(fontWeight = FontWeight.Bold, letterSpacing = (-0.3).sp),
            color = tokens.colors.textPrimary,
            maxLines = 1,
        )
    }
}
