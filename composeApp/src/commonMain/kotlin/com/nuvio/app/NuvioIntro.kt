package com.nuvio.app

import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.TextMeasurer
import com.nuvio.app.core.ui.nuvioTypeScale
import com.nuvio.app.core.ui.isAscii
import androidx.compose.material3.MaterialTheme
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
    val ascii = MaterialTheme.isAscii
    val palette = if (ascii) AsciiIntroPalette else CinematicIntroPalette
    val measurer = rememberTextMeasurer(cacheSize = 64)
    val monoStyle = MaterialTheme.nuvioTypeScale.monoLabel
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
        if (ascii) {
            drawAsciiIntro(clock.value, measurer, monoStyle, palette)
        } else {
            drawIntro(clock.value, word, palette)
        }
    }
}

private fun DrawScope.drawIntro(t: Float, word: TextLayoutResult, palette: IntroPalette) {
    val Charcoal = palette.room
    val Ink = palette.ink
    val Pink = palette.light
    val PinkBright = palette.lightBright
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

    // Atmosphere: a cool light that wakes with the beam and breathes behind the name.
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

private class IntroPalette(val room: Color, val ink: Color, val light: Color, val lightBright: Color)

// Cinematic: near-black cool room, silver light. ASCII: black room, the Nuvio+ pink.
private val CinematicIntroPalette = IntroPalette(Color(0xFF090B0E), Color(0xFFEEF1F5), Color(0xFFB9C7D9), Color(0xFFF4F8FC))
private val AsciiIntroPalette = IntroPalette(Color(0xFF070708), Color(0xFFECEAEC), Color(0xFFF0559A), Color(0xFFFF5FA2))
private val Emphasized: Easing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
private val Decelerate: Easing = CubicBezierEasing(0f, 0f, 0.2f, 1f)
private val Accelerate: Easing = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)
private val Standard: Easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
// The aperture starts slowly, then gathers pace and eases out as it clears the frame.
private val IrisOpen: Easing = CubicBezierEasing(0.7f, 0f, 0.2f, 1f)

private const val AsciiWord = "nuvio+"
private const val ScrambleGlyphs = "#%&*+=/<>|:;~01"
private val AsciiFieldGlyphs = charArrayOf('·', '·', '+', '·', '.', ':', '*')

/**
 * The Nuvio+ ASCII opening: a pink cursor blinks, types "nuvio+" in mono while each letter decodes
 * through a few glyphs, a field of characters gathers behind it, then the screen opens like a shutter
 * from the centre line. Same beats and tap-to-skip as the cinematic ident.
 */
private fun DrawScope.drawAsciiIntro(t: Float, measurer: TextMeasurer, mono: TextStyle, palette: IntroPalette) {
    val fontSize = (size.width * 0.085f).coerceIn(30.dp.toPx(), 56.dp.toPx())
    val style = mono.copy(fontSize = (fontSize / density / fontScale).sp, lineHeight = (fontSize * 1.2f / density / fontScale).sp, letterSpacing = 0.sp)
    val cell = measurer.measure("M", style)
    val charWidth = cell.size.width.toFloat()
    val wordWidth = charWidth * AsciiWord.length
    val center = Offset(size.width / 2f, size.height * 0.46f)
    val origin = Offset(center.x - wordWidth / 2f, center.y - cell.size.height / 2f)
    val shutter = phase(t, Beat.IrisStart, Beat.Total, IrisOpen)

    drawContext.canvas.saveLayer(Rect(Offset.Zero, size), Paint())
    drawRect(palette.room)

    // The field: glyphs fade in on a fixed grid around the word (deterministic, no per-frame randomness).
    val fieldIn = phase(t, 400f, 1600f, Decelerate) * (1f - phase(t, Beat.IrisStart, Beat.IrisStart + 400f, Standard))
    if (fieldIn > 0f) {
        val glyphStyle = mono.copy(fontSize = 10.sp)
        val step = 20.dp.toPx()
        val columns = (size.width / step).toInt() + 1
        val rows = (size.height / step).toInt() + 1
        for (row in 0 until rows) {
            for (column in 0 until columns) {
                val hash = (row * 73856093) xor (column * 19349663)
                if ((hash and 31) > 2) continue
                val dy = (row * step - center.y) / size.height
                val falloff = (1f - kotlin.math.abs(dy) * 2.6f).coerceIn(0f, 1f)
                if (falloff <= 0f) continue
                val glyph = AsciiFieldGlyphs[(hash ushr 5 and 0x7fffffff) % AsciiFieldGlyphs.size]
                val tint = if (glyph == '*' || glyph == '+') palette.light else palette.ink
                drawText(measurer.measure(glyph.toString(), glyphStyle), color = tint.copy(alpha = 0.22f * falloff * fieldIn), topLeft = Offset(column * step, row * step))
            }
        }
    }

    // A thin rule underlines the word as it types.
    val rule = phase(t, 300f, 1400f, Emphasized) * (1f - phase(t, Beat.IrisStart, Beat.IrisStart + 300f, Standard))
    if (rule > 0f) {
        val half = wordWidth * 0.75f * rule
        drawRect(palette.light.copy(alpha = 0.35f * rule), Offset(center.x - half, origin.y + cell.size.height + 10.dp.toPx()), Size(half * 2f, 1.dp.toPx()))
    }

    // Typing and decoding: letter i appears at 500 + i*120ms and settles after cycling scramble glyphs.
    val recede = 1f - phase(t, Beat.IrisStart, Beat.IrisStart + 380f, Accelerate)
    var typed = 0
    AsciiWord.forEachIndexed { index, letter ->
        val appear = 500f + index * 120f
        if (t < appear) return@forEachIndexed
        typed = index + 1
        val settle = appear + 420f
        val glyph = if (t >= settle) {
            letter
        } else {
            ScrambleGlyphs[(((t - appear) / 60f).toInt() + index * 5) % ScrambleGlyphs.length]
        }
        val isPlus = letter == '+'
        val color = when {
            isPlus -> palette.light
            t < settle -> palette.light.copy(alpha = 0.75f)
            else -> palette.ink
        }
        drawText(measurer.measure(glyph.toString(), style), color = color.copy(alpha = color.alpha * recede), topLeft = Offset(origin.x + index * charWidth, origin.y))
    }

    // The cursor: blinks before typing, rides after the last typed letter, rests at the end.
    val blinkOn = ((t / 260f).toInt() % 2) == 0
    if (recede > 0f && (blinkOn || typed in 1 until AsciiWord.length)) {
        val x = origin.x + typed * charWidth + 2.dp.toPx()
        drawRect(palette.lightBright.copy(alpha = recede), Offset(x, origin.y + cell.size.height * 0.12f), Size(charWidth * 0.55f, cell.size.height * 0.8f))
    }

    // Shutter: the screen splits along the centre line and opens to the app.
    if (shutter > 0f) {
        val half = size.height * shutter * 0.62f
        drawRect(Color.Black, Offset(0f, center.y - half), Size(size.width, half * 2f), blendMode = BlendMode.Clear)
    }
    drawContext.canvas.restore()
    if (shutter in 0.001f..0.999f) {
        val half = size.height * shutter * 0.62f
        val edge = palette.light.copy(alpha = 0.6f * (1f - shutter))
        drawRect(edge, Offset(0f, center.y - half), Size(size.width, 1.dp.toPx()))
        drawRect(edge, Offset(0f, center.y + half), Size(size.width, 1.dp.toPx()))
    }
}
