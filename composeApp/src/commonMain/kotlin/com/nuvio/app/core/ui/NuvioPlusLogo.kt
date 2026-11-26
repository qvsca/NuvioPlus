package com.nuvio.app.core.ui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/**
 * The Nuvio+ wordmark: lowercase "nuvio" in Manrope ExtraBold with a raised pink "+" cut to the
 * letters' own stroke. Sized purely by height (callers use `Modifier.height`). Geometry is in font
 * units (2000/em) measured from Manrope ExtraBold.
 */
@Composable
fun NuvioPlusLogo(
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    letterColor: Color = MaterialTheme.nuvio.colors.textPrimary,
    plusColor: Color = MaterialTheme.nuvio.colors.accent,
) {
    val word = rememberNuvioWordmarkLayout()
    Spacer(
        modifier = modifier
            .then(if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription } else Modifier)
            .layout { measurable, constraints ->
                val height = if (constraints.hasBoundedHeight) constraints.maxHeight else 32.dp.roundToPx()
                val width = NuvioWordmark.width(word, height.toFloat(), this).toInt()
                val placeable = measurable.measure(constraints.copy(minWidth = width, maxWidth = width, minHeight = height, maxHeight = height))
                layout(width, height) { placeable.place(0, 0) }
            }
            .drawBehind {
                NuvioWordmark.draw(this, word, Offset.Zero, size.height, letterColor, plusColor, letters = 1f, plus = 1f)
            },
    )
}

@Composable
internal fun rememberNuvioWordmarkLayout(): TextLayoutResult {
    val measurer = rememberTextMeasurer()
    val family = NuvioSans
    return remember(measurer, family) {
        measurer.measure(
            "nuvio",
            TextStyle(fontFamily = family, fontWeight = FontWeight.ExtraBold, fontSize = NuvioWordmark.ReferenceSp.sp, letterSpacing = (-0.03).em),
        )
    }
}

/** Shared geometry so the in-app logo and the opening sequence draw the exact same mark. */
internal object NuvioWordmark {
    const val ReferenceSp = 100f
    private const val Em = 2000f
    private const val InkTop = 1470f // top of the i's dot
    private const val InkHeight = 1502f // dot top to the round letters' overshoot
    private const val LeftBearing = 138f
    private const val PlusGap = 150f
    private const val PlusArm = 700f
    private const val PlusStroke = 220f
    private const val PlusCenterY = 860f // raised above the x-height centre, like a superscript
    private const val Trailing = 40f

    private fun scale(word: TextLayoutResult, height: Float, density: androidx.compose.ui.unit.Density): Float {
        val unit = height / InkHeight
        return unit * Em / with(density) { word.layoutInput.style.fontSize.toPx() }
    }

    fun width(word: TextLayoutResult, height: Float, density: androidx.compose.ui.unit.Density): Float {
        val unit = height / InkHeight
        return word.size.width * scale(word, height, density) - LeftBearing * unit + (PlusGap + PlusArm + Trailing) * unit
    }

    /** Centre of the plus relative to [origin], for choreography that orbits it. */
    fun plusCenter(word: TextLayoutResult, origin: Offset, height: Float, density: androidx.compose.ui.unit.Density): Offset {
        val unit = height / InkHeight
        val textWidth = word.size.width * scale(word, height, density) - LeftBearing * unit
        return Offset(origin.x + textWidth + (PlusGap + PlusArm / 2f) * unit, origin.y + (InkTop - PlusCenterY) * unit)
    }

    /**
     * Draws "nuvio" one letter at a time so the intro can stagger them: [progress] gives each
     * letter's 0..1 reveal, which fades it in and lifts it by up to [rise] px.
     */
    fun drawLetters(
        scope: DrawScope,
        word: TextLayoutResult,
        origin: Offset,
        height: Float,
        color: Color,
        rise: Float,
        progress: (Int) -> Float,
    ) = with(scope) {
        val unit = height / InkHeight
        val textScale = scale(word, height, this)
        for (index in 0 until word.layoutInput.text.length) {
            val p = progress(index)
            if (p <= 0f) continue
            val box = word.getBoundingBox(index)
            withTransform({
                translate(origin.x - LeftBearing * unit, origin.y + InkTop * unit - word.firstBaseline * textScale + rise * (1f - p))
                scale(textScale, textScale, pivot = Offset.Zero)
                clipRect(box.left, -word.size.height.toFloat(), box.right, word.size.height * 2f)
            }) {
                drawText(word, color = color.copy(alpha = color.alpha * p))
            }
        }
    }

    /**
     * Draws the wordmark with its top-left ink at [origin]. [letters] and [plus] (0..1) let the
     * intro reveal each part.
     */
    fun draw(
        scope: DrawScope,
        word: TextLayoutResult,
        origin: Offset,
        height: Float,
        letterColor: Color,
        plusColor: Color,
        letters: Float,
        plus: Float,
        plusRotation: Float = 0f,
        plusScale: Float = 1f,
    ) = with(scope) {
        val unit = height / InkHeight
        val textScale = scale(word, height, this)
        if (letters > 0f) {
            withTransform({
                translate(origin.x - LeftBearing * unit, origin.y + InkTop * unit - word.firstBaseline * textScale)
                scale(textScale, textScale, pivot = Offset.Zero)
            }) {
                drawText(word, color = letterColor.copy(alpha = letterColor.alpha * letters))
            }
        }
        if (plus > 0f) {
            val center = plusCenter(word, origin, height, this)
            val arm = PlusArm * unit
            val stroke = PlusStroke * unit
            withTransform({
                rotate(plusRotation, pivot = center)
                scale(plusScale, plusScale, pivot = center)
            }) {
                val color = plusColor.copy(alpha = plusColor.alpha * plus)
                val corner = CornerRadius(stroke / 2f)
                drawRoundRect(color, Offset(center.x - arm / 2f, center.y - stroke / 2f), Size(arm, stroke), corner)
                drawRoundRect(color, Offset(center.x - stroke / 2f, center.y - arm / 2f), Size(stroke, arm), corner)
            }
        }
    }
}
