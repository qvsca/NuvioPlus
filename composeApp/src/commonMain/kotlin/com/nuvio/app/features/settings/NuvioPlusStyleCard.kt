package com.nuvio.app.features.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateValue
import androidx.compose.animation.core.TwoWayConverter
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nuvio.app.core.ui.AsciiCursor
import com.nuvio.app.core.ui.NuvioStyles
import com.nuvio.app.core.ui.NuvioVisualStyle
import com.nuvio.app.core.ui.nuvio
import com.nuvio.app.core.ui.nuvioTypeScale
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.settings_nuvio_plus_ascii_description
import nuvio.composeapp.generated.resources.settings_nuvio_plus_ascii_note
import nuvio.composeapp.generated.resources.settings_nuvio_plus_ascii_off
import nuvio.composeapp.generated.resources.settings_nuvio_plus_ascii_on
import nuvio.composeapp.generated.resources.settings_nuvio_plus_ascii_title
import org.jetbrains.compose.resources.stringResource

// The preview always shows the ASCII identity, whichever style is active, so it reads as a showcase.
private val PreviewBlack = Color(0xFF070708)
private val PreviewPink = NuvioStyles.AsciiPalette.secondary
private val PreviewInk = Color(0xFFECEAEC)

/**
 * Settings → Appearance → Nuvio+: the showcase card for the Nuvio+ ASCII visual style. A live
 * miniature of the style (a framed window with a drifting glyph field and a blinking prompt), a short
 * description and one clear switch. The preview only animates while this card is on screen.
 */
@Composable
internal fun NuvioPlusStyleCard(
    isTablet: Boolean,
    modifier: Modifier = Modifier,
) {
    val style by ThemeSettingsRepository.visualStyle.collectAsStateWithLifecycle()
    val enabled = style == NuvioVisualStyle.ASCII
    val tokens = MaterialTheme.nuvio
    val toggle = {
        ThemeSettingsRepository.setVisualStyle(if (enabled) NuvioVisualStyle.CINEMATIC else NuvioVisualStyle.ASCII)
    }
    val edge by animateColorAsState(
        targetValue = if (enabled) PreviewPink.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.09f),
        animationSpec = tween(320),
        label = "nuvio_plus_card_edge",
    )
    val shape = RoundedCornerShape(if (enabled) 8.dp else 22.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(PreviewBlack)
            .border(1.dp, edge, shape)
            .clickable(role = Role.Switch, onClick = toggle),
    ) {
        AsciiPreview(
            active = enabled,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, PreviewPink.copy(alpha = 0.05f)),
                    ),
                )
                .padding(horizontal = if (isTablet) 22.dp else 18.dp)
                .padding(top = 4.dp, bottom = 18.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(Res.string.settings_nuvio_plus_ascii_title),
                        style = MaterialTheme.nuvioTypeScale.titleSm.copy(fontWeight = FontWeight.Bold),
                        color = PreviewInk,
                    )
                    Text(
                        text = if (enabled) {
                            stringResource(Res.string.settings_nuvio_plus_ascii_on)
                        } else {
                            stringResource(Res.string.settings_nuvio_plus_ascii_off)
                        },
                        style = MaterialTheme.nuvioTypeScale.monoCaption,
                        color = if (enabled) PreviewPink else PreviewInk.copy(alpha = 0.5f),
                    )
                }
                Switch(
                    checked = enabled,
                    onCheckedChange = { toggle() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = PreviewBlack,
                        checkedTrackColor = PreviewPink,
                        checkedBorderColor = PreviewPink,
                        uncheckedThumbColor = PreviewInk.copy(alpha = 0.6f),
                        uncheckedTrackColor = Color(0xFF1A181B),
                        uncheckedBorderColor = Color(0xFF3A3138),
                    ),
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = stringResource(Res.string.settings_nuvio_plus_ascii_description),
                style = MaterialTheme.nuvioTypeScale.bodyMd,
                color = PreviewInk.copy(alpha = 0.72f),
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(Res.string.settings_nuvio_plus_ascii_note),
                style = MaterialTheme.nuvioTypeScale.bodySm,
                color = tokens.colors.textMuted,
            )
        }
    }
}

private val IntStepConverter = TwoWayConverter<Int, AnimationVector1D>(
    convertToVector = { AnimationVector1D(it.toFloat()) },
    convertFromVector = { it.value.toInt() },
)

/** A miniature Nuvio+ window drawn in characters: header, glyph field, prompt, poster row, rule. */
@Composable
private fun AsciiPreview(active: Boolean, modifier: Modifier = Modifier) {
    val mono = MaterialTheme.nuvioTypeScale.monoCaption.copy(fontSize = 11.sp, lineHeight = 15.sp)
    val transition = rememberInfiniteTransition(label = "ascii_preview")
    // A slow drift through a fixed glyph strip; one text change every 180ms, never per-frame work.
    val step by transition.animateValue(
        initialValue = 0,
        targetValue = FieldStrip.length,
        typeConverter = IntStepConverter,
        animationSpec = infiniteRepeatable(tween(FieldStrip.length * 180, easing = LinearEasing)),
        label = "ascii_preview_step",
    )
    val glow by animateFloatAsState(if (active) 1f else 0.55f, tween(320), label = "ascii_preview_glow")
    val rows = remember(step) { glyphRows(step) }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = "+-- nuvio+ ascii " + "-".repeat(40),
            style = mono,
            color = PreviewPink.copy(alpha = 0.8f * glow),
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip,
        )
        rows.forEach { row ->
            Text(
                text = row,
                style = mono,
                color = PreviewInk.copy(alpha = 0.28f * glow),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip,
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "> continue watching",
                style = mono.copy(fontWeight = FontWeight.Medium),
                color = PreviewInk.copy(alpha = 0.92f),
                maxLines = 1,
            )
            AsciiCursor(color = PreviewPink.copy(alpha = glow))
        }
        Spacer(Modifier.height(4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(4) { index ->
                PosterGlyph(selected = index == 0, glow = glow)
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = "[01] trending " + "- ".repeat(30),
            style = mono,
            color = PreviewPink.copy(alpha = 0.5f * glow),
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip,
        )
    }
}

@Composable
private fun PosterGlyph(selected: Boolean, glow: Float) {
    val frame = if (selected) PreviewPink.copy(alpha = 0.9f * glow) else PreviewInk.copy(alpha = 0.18f)
    Box(
        modifier = Modifier
            .width(46.dp)
            .height(64.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(if (selected) PreviewPink.copy(alpha = 0.1f) else Color.White.copy(alpha = 0.03f))
            .border(1.dp, frame, RoundedCornerShape(3.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = if (selected) "▶" else "·",
            style = MaterialTheme.nuvioTypeScale.monoLabel,
            color = frame,
        )
    }
}

private const val FieldStrip = "·  +   ·    *  ·   ·  +    ·   :   ·  *    ·  +  ·     ·   ·"

private fun glyphRows(step: Int): List<String> {
    fun window(offset: Int): String {
        val start = (step + offset) % FieldStrip.length
        return (FieldStrip.substring(start) + FieldStrip).take(56)
    }
    return listOf(window(0), window(17))
}
