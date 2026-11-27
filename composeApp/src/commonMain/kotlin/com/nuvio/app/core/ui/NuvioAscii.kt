package com.nuvio.app.core.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/*
 * Nuvio+ ASCII decoration. Every piece here renders nothing (or is a no-op modifier) unless the
 * ASCII visual style is active, so turning the style off can never leave a stray decoration behind.
 * Decoration frames and labels content; it never replaces titles, metadata or icons.
 */

/** Small monospaced tag such as `[02]` placed before a section title. */
@Composable
fun AsciiSectionTag(index: Int, modifier: Modifier = Modifier) {
    if (!MaterialTheme.isAscii) return
    val tokens = MaterialTheme.nuvio
    Text(
        text = "[" + (index + 1).toString().padStart(2, '0') + "]",
        modifier = modifier,
        style = MaterialTheme.nuvioTypeScale.monoCaption,
        color = tokens.colors.accent.copy(alpha = 0.85f),
        maxLines = 1,
    )
}

/** Monospaced caption such as `// settings`, used above page titles in ASCII. */
@Composable
fun AsciiCaption(text: String, modifier: Modifier = Modifier) {
    if (!MaterialTheme.isAscii) return
    Text(
        text = "// " + text.lowercase(),
        modifier = modifier,
        style = MaterialTheme.nuvioTypeScale.monoCaption,
        color = MaterialTheme.nuvio.colors.accent.copy(alpha = 0.75f),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

/** A separator: a dotted rule with `+` terminals in ASCII; nothing in Cinematic. */
@Composable
fun AsciiRule(modifier: Modifier = Modifier) {
    if (!MaterialTheme.isAscii) return
    Text(
        text = "+" + " -".repeat(120),
        modifier = modifier.fillMaxWidth(),
        style = MaterialTheme.nuvioTypeScale.monoCaption,
        color = MaterialTheme.nuvio.colors.accent.copy(alpha = 0.32f),
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Clip,
    )
}

/** A blinking block cursor. Only used in a couple of hero moments (intro, the theme card). */
@Composable
fun AsciiCursor(modifier: Modifier = Modifier, color: Color = MaterialTheme.nuvio.colors.accent) {
    val transition = rememberInfiniteTransition(label = "ascii_cursor")
    val visible by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(530, easing = LinearEasing), RepeatMode.Reverse),
        label = "ascii_cursor_alpha",
    )
    Text(
        text = "▍",
        modifier = modifier.alpha(if (visible > 0.5f) 1f else 0f),
        style = MaterialTheme.nuvioTypeScale.monoLabel,
        color = color,
    )
}

/**
 * Corner brackets (┌ ┐ └ ┘ drawn as strokes) around a surface. ASCII only; a no-op otherwise.
 * Drawn with the node's cache, so it costs four short lines per frame and nothing on recomposition.
 */
@Composable
fun Modifier.asciiFrame(color: Color? = null, arm: Dp = 10.dp, inset: Dp = 0.dp): Modifier {
    if (!MaterialTheme.isAscii) return this
    val stroke = color ?: MaterialTheme.nuvio.colors.accent.copy(alpha = 0.7f)
    return drawWithCache {
        val a = arm.toPx()
        val i = inset.toPx()
        val w = 1.dp.toPx()
        val l = i
        val t = i
        val r = size.width - i
        val b = size.height - i
        onDrawWithContent {
            drawContent()
            fun corner(x: Float, y: Float, dx: Float, dy: Float) {
                drawLine(stroke, Offset(x, y), Offset(x + dx * a, y), w, StrokeCap.Square)
                drawLine(stroke, Offset(x, y), Offset(x, y + dy * a), w, StrokeCap.Square)
            }
            corner(l, t, 1f, 1f)
            corner(r, t, -1f, 1f)
            corner(l, b, 1f, -1f)
            corner(r, b, -1f, -1f)
        }
    }
}

/** Picks one of two values by visual style. Keeps call sites short and the decision explicit. */
@Composable
fun <T> styled(cinematic: T, ascii: T): T = if (MaterialTheme.isAscii) ascii else cinematic
