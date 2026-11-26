package com.nuvio.app

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import com.nuvio.app.core.ui.NuvioWordmark
import com.nuvio.app.core.ui.rememberNuvioWordmarkLayout
import kotlinx.coroutines.launch
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.app_brand_name
import org.jetbrains.compose.resources.stringResource
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.roundToInt

/** One opening per process; configuration changes and restored activities never replay it. */
internal object NuvioIntroSession {
    var started = false
}

/**
 * The Nuvio+ opening, a short studio ident:
 * a line of pink light is drawn through the dark, gathers into the "+", the name rises in letter by
 * letter beside it, a sheen passes, then an iris opens from the plus onto the home hero beneath.
 */
@Composable
internal fun NuvioIntroHost(modifier: Modifier = Modifier) {
    var visible by rememberSaveable { mutableStateOf(!NuvioIntroSession.started) }
    if (!visible) return
    // Recreated mid-sequence (rotation, process restore): don't restart, just open the iris.
    val fullSequence = remember { (!NuvioIntroSession.started).also { NuvioIntroSession.started = true } }
    NuvioIntro(fullSequence = fullSequence, onFinished = { visible = false }, modifier = modifier)
}

@Composable
private fun NuvioIntro(
    fullSequence: Boolean,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val word = rememberNuvioWordmarkLayout()
    val clock = remember { Animatable(if (fullSequence) 0f else Beat.IrisStart) }
    val scope = rememberCoroutineScope()
    val finish by rememberUpdatedState(onFinished)

    LaunchedEffect(Unit) {
        clock.animateTo(Beat.Total, tween((Beat.Total - clock.value).roundToInt(), easing = LinearEasing))
        finish()
    }
    val skip = {
        if (clock.value < Beat.IrisStart) {
            scope.launch {
                clock.snapTo(Beat.IrisStart)
                clock.animateTo(Beat.Total, tween((Beat.Total - Beat.IrisStart).roundToInt(), easing = LinearEasing))
                finish()
            }
        }
    }
    val brand = stringResource(Res.string.app_brand_name)

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .semantics { contentDescription = brand }
            .pointerInput(Unit) {
                // Swallow every touch so nothing beneath reacts; a tap goes straight to the iris.
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false).consume()
                    skip()
                    do {
                        val event = awaitPointerEvent()
                        event.changes.forEach { it.consume() }
                    } while (event.changes.any { it.pressed })
                }
            },
    ) {
        drawIntro(clock.value, word)
    }
}

private fun DrawScope.drawIntro(t: Float, word: TextLayoutResult) {
    val logoHeight = (size.width * 0.11f).coerceIn(36.dp.toPx(), 64.dp.toPx())
    val logoWidth = NuvioWordmark.width(word, logoHeight, this)
    val origin = Offset((size.width - logoWidth) / 2f, size.height * 0.46f - logoHeight / 2f)
    val finalPlus = NuvioWordmark.plusCenter(word, origin, logoHeight, this)
    val screenCenter = Offset(size.width / 2f, size.height * 0.46f)
    val iris = phase(t, Beat.IrisStart, Beat.Total, IrisOpen)
    val irisRadius = hypot(size.width, size.height) * iris
    val plusArmFinal = logoHeight * 0.466f // matches the wordmark plus (700 / 1502 of the ink height)
    val plusStrokeFinal = logoHeight * 0.146f

    // The room: deep charcoal with a faint vignette, opened by the iris at the end.
    drawContext.canvas.saveLayer(Rect(Offset.Zero, size), Paint())
    drawRect(Charcoal)
    drawRect(
        brush = Brush.radialGradient(
            0f to Color.Transparent,
            1f to Color.Black.copy(alpha = 0.45f),
            center = screenCenter,
            radius = hypot(size.width, size.height) / 2f,
        ),
    )

    // Atmosphere: a pink light that wakes with the beam and breathes behind the name.
    val glowIn = phase(t, 200f, 1300f, Decelerate)
    val glowOut = 1f - phase(t, Beat.IrisStart, Beat.IrisStart + 500f, Standard)
    val glow = glowIn * glowOut
    if (glow > 0f) {
        val radius = min(size.width, size.height) * (0.42f + 0.18f * glowIn)
        drawCircle(
            brush = Brush.radialGradient(
                0f to Pink.copy(alpha = 0.16f * glow),
                0.5f to Pink.copy(alpha = 0.05f * glow),
                1f to Color.Transparent,
                center = screenCenter,
                radius = radius,
            ),
            radius = radius,
            center = screenCenter,
        )
    }

    // 1. The beam: a fine line of light drawn outward from the centre.
    val beamGrow = phase(t, 0f, 700f, Emphasized)
    // 2. ...which gathers into the plus's bar while the upright rises.
    val gather = phase(t, 520f, 1150f, Emphasized)
    // 3. The plus glides from centre into the lockup as the name rises in.
    val settle = phase(t, 1100f, 1750f, Emphasized)
    val recede = 1f - phase(t, Beat.IrisStart, Beat.IrisStart + 420f, Accelerate)
    val plusCenter = lerp(screenCenter, finalPlus, settle)
    val plusScale = lerp(1.7f, 1f, settle)
    val beamHalf = lerp(size.width * 0.3f * beamGrow, plusArmFinal * plusScale / 2f, gather)
    val beamThickness = lerp(1.5.dp.toPx(), plusStrokeFinal * plusScale, gather)
    if (beamGrow > 0f && recede > 0f) {
        // Bloom first, then the hard line, so the light reads as light.
        val bloomAlpha = (1f - gather) * beamGrow * recede
        if (bloomAlpha > 0f) {
            drawRect(
                brush = Brush.verticalGradient(
                    0f to Color.Transparent,
                    0.5f to PinkBright.copy(alpha = 0.35f * bloomAlpha),
                    1f to Color.Transparent,
                    startY = plusCenter.y - 18.dp.toPx(),
                    endY = plusCenter.y + 18.dp.toPx(),
                ),
                topLeft = Offset(plusCenter.x - beamHalf * 1.15f, plusCenter.y - 18.dp.toPx()),
                size = Size(beamHalf * 2.3f, 36.dp.toPx()),
            )
        }
        val color = lerpColor(PinkBright, Pink, settle).copy(alpha = recede)
        val corner = CornerRadius(beamThickness / 2f)
        drawRoundRect(color, Offset(plusCenter.x - beamHalf, plusCenter.y - beamThickness / 2f), Size(beamHalf * 2f, beamThickness), corner)
        val upright = plusArmFinal * plusScale * gather
        if (upright > 0f) {
            drawRoundRect(color, Offset(plusCenter.x - beamThickness / 2f, plusCenter.y - upright / 2f), Size(beamThickness, upright), corner)
        }
    }

    // The name rises in, one letter after another, as the plus arrives beside it.
    if (recede > 0f) {
        // Letters get their own layer so the sheen (SrcAtop) lands on the type and nothing else.
        val margin = 24.dp.toPx()
        drawContext.canvas.saveLayer(Rect(origin.x - margin, origin.y - margin, origin.x + logoWidth + margin, origin.y + logoHeight + margin), Paint())
        NuvioWordmark.drawLetters(this, word, origin, logoHeight, Ink.copy(alpha = recede), rise = 14.dp.toPx()) { index ->
            phase(t, 1180f + index * 70f, 1180f + index * 70f + 520f, Emphasized)
        }
        // 4. A quiet sheen across the letters before the reveal.
        val sheen = phase(t, 1800f, 2250f, Standard)
        if (sheen in 0.001f..0.999f) {
            val x = lerp(origin.x - logoWidth * 0.3f, origin.x + logoWidth, sheen)
            drawRect(
                brush = Brush.linearGradient(
                    0f to Color.Transparent,
                    0.5f to Color.White.copy(alpha = 0.22f * recede),
                    1f to Color.Transparent,
                    start = Offset(x, origin.y),
                    end = Offset(x + logoWidth * 0.25f, origin.y + logoHeight),
                ),
                topLeft = origin,
                size = Size(logoWidth, logoHeight),
                blendMode = BlendMode.SrcAtop,
            )
        }
        drawContext.canvas.restore()
    }

    // 5. The iris opens from the plus onto the app, its edge briefly lit in pink.
    if (iris > 0f) {
        drawCircle(Color.Black, radius = irisRadius, center = finalPlus, blendMode = BlendMode.Clear)
    }
    drawContext.canvas.restore()
    if (iris in 0.001f..0.999f) {
        drawCircle(
            color = Pink.copy(alpha = 0.5f * (1f - iris)),
            radius = irisRadius,
            center = finalPlus,
            style = Stroke(width = 2.dp.toPx()),
        )
    }
}

/** Eased progress of [t] through [start, end]. */
private fun phase(t: Float, start: Float, end: Float, easing: Easing): Float =
    easing.transform(((t - start) / (end - start)).coerceIn(0f, 1f))

private fun lerp(start: Float, stop: Float, fraction: Float): Float = start + (stop - start) * fraction

private fun lerp(start: Offset, stop: Offset, fraction: Float): Offset =
    Offset(lerp(start.x, stop.x, fraction), lerp(start.y, stop.y, fraction))

private fun lerpColor(start: Color, stop: Color, fraction: Float): Color = Color(
    red = lerp(start.red, stop.red, fraction),
    green = lerp(start.green, stop.green, fraction),
    blue = lerp(start.blue, stop.blue, fraction),
    alpha = lerp(start.alpha, stop.alpha, fraction),
)

private object Beat {
    const val IrisStart = 2250f
    const val Total = 3200f
}

private val Charcoal = Color(0xFF121114)
private val Ink = Color(0xFFF4F2F4)
private val Pink = Color(0xFFEC4C8A)
private val PinkBright = Color(0xFFFF5FA2)
private val Emphasized: Easing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
private val Decelerate: Easing = CubicBezierEasing(0f, 0f, 0.2f, 1f)
private val Accelerate: Easing = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)
private val Standard: Easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
// The aperture starts slowly, then gathers pace and eases out as it clears the frame.
private val IrisOpen: Easing = CubicBezierEasing(0.7f, 0f, 0.2f, 1f)
