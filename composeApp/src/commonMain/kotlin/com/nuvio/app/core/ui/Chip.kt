package com.nuvio.app.core.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow

/** Nuvio+ chip: a capsule that turns solid accent when chosen, the same language as the dock. */
@Composable
fun Chip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val tokens = MaterialTheme.nuvio
    val container by animateColorAsState(
        targetValue = if (selected) tokens.colors.accent else Color.White.copy(alpha = 0.04f),
        animationSpec = tween(tokens.motion.normalMillis, easing = tokens.motion.standard),
        label = "chip_container",
    )
    val content by animateColorAsState(
        targetValue = when {
            !enabled -> tokens.colors.textDisabled
            selected -> tokens.colors.onAccent
            else -> tokens.colors.textSecondary
        },
        animationSpec = tween(tokens.motion.normalMillis, easing = tokens.motion.standard),
        label = "chip_content",
    )
    Surface(
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = tokens.shapes.chip,
        color = container,
        contentColor = content,
        border = if (selected) null else BorderStroke(tokens.borders.thin, SurfaceEdge),
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(
                horizontal = NuvioTokens.Space.s14,
                vertical = tokens.components.chipVerticalPadding,
            ),
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
