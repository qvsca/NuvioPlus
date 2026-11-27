package com.nuvio.app.core.ui

import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Where a screen sits in the Nuvio+ world. Each kind gets its own environment: fog banks for Home,
 * a low horizon for profile selection, a faint top haze for Settings. [Plain] is a solid fill.
 */
enum class NuvioAtmosphere(internal val seed: Int) {
    Plain(0),
    Home(11),
    Profiles(23),
    Settings(37),
    Player(41),
}

/**
 * Paints the screen background for the active visual style.
 *
 * The environment is rendered once per (style, kind, size) into a small offscreen bitmap and then
 * drawn as a single image: no per-frame gradients, no animation, no blur. Cinematic fog is rendered
 * at quarter resolution, so bilinear upscaling softens it further for free.
 */
/** The environment of the screen being composed; sticky headers paint a window-aligned slice of it. */
val LocalNuvioAtmosphere = androidx.compose.runtime.staticCompositionLocalOf { NuvioAtmosphere.Plain }

/**
 * An opaque surface (e.g. a sticky header) that shows the slice of the screen environment behind it,
 * so it hides scrolling content without cutting a band through the fog. Reuses the screen bitmap.
 */
@Composable
fun Modifier.nuvioBackgroundSlice(atmosphere: NuvioAtmosphere = LocalNuvioAtmosphere.current): Modifier =
    nuvioBackground(atmosphere)

@Composable
fun Modifier.nuvioBackground(atmosphere: NuvioAtmosphere = NuvioAtmosphere.Plain): Modifier {
    val tokens = LocalNuvioThemeTokens.current
    val background = tokens.colors.background
    if (atmosphere == NuvioAtmosphere.Plain) return background(background)
    // Always window-aligned: a screen, its sticky headers and the root all show one continuous
    // environment, and all of them hit the same cached bitmap.
    val window = remember { WindowSlice() }
    val style = tokens.style
    val accent = tokens.colors.accent
    val measurer = if (style == NuvioVisualStyle.ASCII) rememberTextMeasurer(cacheSize = 16) else null
    val glyphStyle = MaterialTheme.nuvioTypeScale.monoCaption.copy(fontSize = 10.sp)
    val base = onGloballyPositioned { coordinates ->
        window.offset = coordinates.positionInRoot()
        window.rootSize = coordinates.findRootCoordinates().size
    }
    return base.background(background).drawWithCache {
        val target = window.rootSize?.takeIf { it.width > 0 }
        val width = target?.width ?: size.width.roundToInt()
        val height = target?.height ?: size.height.roundToInt()
        val origin = window.offset
        val image = if (width > 0 && height > 0) {
            AtmosphereCache.get(
                AtmosphereKey(style, atmosphere, width, height, background.toArgb(), accent.toArgb()),
            ) {
                when (style) {
                    NuvioVisualStyle.CINEMATIC -> renderFog(atmosphere, width, height, background, this)
                    NuvioVisualStyle.ASCII -> renderGlyphField(
                        atmosphere, width, height, background, accent, measurer!!, glyphStyle, this,
                    )
                }
            }
        } else {
            null
        }
        onDrawBehind {
            if (image != null) clipRect {
                // The image is window-sized and offset; clip so a header only paints its own slice.
                drawImage(
                    image = image,
                    srcOffset = IntOffset.Zero,
                    srcSize = IntSize(image.width, image.height),
                    dstOffset = IntOffset(-origin.x.roundToInt(), -origin.y.roundToInt()),
                    dstSize = IntSize(width, height),
                    filterQuality = FilterQuality.Low,
                )
            }
        }
    }
}

private data class AtmosphereKey(
    val style: NuvioVisualStyle,
    val atmosphere: NuvioAtmosphere,
    val width: Int,
    val height: Int,
    val background: Int,
    val accent: Int,
)

/** A handful of screen-sized environments at most; least recently used is dropped. */
private object AtmosphereCache {
    private const val MAX_ENTRIES = 6
    private val entries = LinkedHashMap<AtmosphereKey, ImageBitmap>()

    fun get(key: AtmosphereKey, render: () -> ImageBitmap): ImageBitmap {
        entries.remove(key)?.let { cached ->
            entries[key] = cached
            return cached
        }
        val image = render()
        entries[key] = image
        while (entries.size > MAX_ENTRIES) entries.remove(entries.keys.first())
        return image
    }
}

private fun offscreen(width: Int, height: Int, density: Density, block: DrawScope.(Size) -> Unit): ImageBitmap {
    val image = ImageBitmap(width, height)
    val size = Size(width.toFloat(), height.toFloat())
    CanvasDrawScope().draw(density, LayoutDirection.Ltr, Canvas(image), size) { block(size) }
    return image
}

/** Cloud puffs: (centre x, centre y) bands in fractions of the screen, and how many puffs. */
private class FogLayout(
    val bands: List<Pair<ClosedFloatingPointRange<Float>, ClosedFloatingPointRange<Float>>>,
    val puffs: Int,
    val strength: Float,
    val glowY: Float,
)

private fun fogLayout(atmosphere: NuvioAtmosphere): FogLayout = when (atmosphere) {
    // Fog banks drifting across the upper screen, a second faint layer low on the left.
    NuvioAtmosphere.Home -> FogLayout(listOf(0.35f..1.1f to -0.05f..0.3f, -0.1f..0.5f to 0.55f..0.85f), 30, 1f, -0.05f)
    // A horizon of mist behind the profile row with light breaking above it.
    NuvioAtmosphere.Profiles -> FogLayout(listOf(-0.1f..1.1f to 0.5f..0.78f, 0.2f..0.8f to 0.1f..0.35f), 34, 1.1f, 0.38f)
    NuvioAtmosphere.Settings -> FogLayout(listOf(0.45f..1.15f to 0.08f..0.42f), 14, 0.6f, 0.05f)
    NuvioAtmosphere.Player -> FogLayout(listOf(-0.1f..1.1f to 0.65f..1.05f), 18, 0.7f, 1.1f)
    NuvioAtmosphere.Plain -> FogLayout(emptyList(), 0, 0f, 0f)
}

private fun renderFog(atmosphere: NuvioAtmosphere, width: Int, height: Int, background: Color, density: Density): ImageBitmap {
    val w = max(1, width / 4)
    val h = max(1, height / 4)
    val layout = fogLayout(atmosphere)
    val random = Random(atmosphere.seed)
    val mist = Color(0xFF9DB0C6)
    val light = Color(0xFFDCE6F2)
    return offscreen(w, h, density) { size ->
        drawRect(background)
        // Ambient light: one wide, very soft source.
        drawRect(
            Brush.radialGradient(
                colors = listOf(light.copy(alpha = 0.075f * layout.strength), Color.Transparent),
                center = Offset(size.width * 0.62f, size.height * layout.glowY),
                radius = size.width * 1.05f,
            ),
        )
        repeat(layout.puffs) { index ->
            val (xs, ys) = layout.bands[index % layout.bands.size]
            val cx = size.width * (xs.start + random.nextFloat() * (xs.endInclusive - xs.start))
            val cy = size.height * (ys.start + random.nextFloat() * (ys.endInclusive - ys.start))
            val radius = size.width * (0.14f + random.nextFloat() * 0.34f)
            val alpha = (0.018f + random.nextFloat() * 0.05f) * layout.strength
            drawCircle(
                brush = Brush.radialGradient(
                    0f to mist.copy(alpha = alpha),
                    0.55f to mist.copy(alpha = alpha * 0.45f),
                    1f to Color.Transparent,
                    center = Offset(cx, cy),
                    radius = radius,
                ),
                radius = radius,
                center = Offset(cx, cy),
            )
        }
        // Settle into near-black toward the bottom so content always sits on a calm floor.
        drawRect(
            Brush.verticalGradient(
                0.45f to Color.Transparent,
                1f to background.copy(alpha = 0.85f),
            ),
        )
    }
}

private val GlyphSet = charArrayOf('·', '·', '·', '·', '+', '·', '.', ':', '+', '*')

private fun glyphDensity(atmosphere: NuvioAtmosphere, fy: Float): Float = when (atmosphere) {
    // A drifting field near the top that thins out toward the content.
    NuvioAtmosphere.Home -> (1f - fy * 2.4f).coerceIn(0f, 1f) * 0.16f
    // A low band behind the profiles plus a faint scatter above.
    NuvioAtmosphere.Profiles -> if (fy in 0.58f..0.8f) 0.13f else 0.03f
    NuvioAtmosphere.Settings -> if (fy in 0.1f..0.3f) 0.06f else 0f
    NuvioAtmosphere.Player -> (fy * 2f - 1.2f).coerceIn(0f, 1f) * 0.1f
    NuvioAtmosphere.Plain -> 0f
}

private fun renderGlyphField(
    atmosphere: NuvioAtmosphere,
    width: Int,
    height: Int,
    background: Color,
    accent: Color,
    measurer: TextMeasurer,
    style: TextStyle,
    density: Density,
): ImageBitmap {
    val w = max(1, width / 2)
    val h = max(1, height / 2)
    val random = Random(atmosphere.seed)
    val layouts = HashMap<Char, TextLayoutResult>()
    // Rendered at half size, so glyphs and spacing are halved too.
    val halfDensity = Density(density.density / 2f, 1f)
    val cell = with(halfDensity) { 18.sp.toPx() }
    return offscreen(w, h, halfDensity) { size ->
        drawRect(background)
        val columns = (size.width / cell).toInt() + 1
        val rows = (size.height / cell).toInt() + 1
        for (row in 0 until rows) {
            val fy = row / rows.toFloat()
            val chance = glyphDensity(atmosphere, fy)
            if (chance <= 0f) continue
            for (column in 0 until columns) {
                if (random.nextFloat() > chance) continue
                val glyph = GlyphSet[random.nextInt(GlyphSet.size)]
                val layout = layouts.getOrPut(glyph) { measurer.measure(glyph.toString(), style, density = halfDensity) }
                val alpha = 0.10f + random.nextFloat() * 0.22f
                drawText(
                    textLayoutResult = layout,
                    color = if (glyph == '*' || glyph == '+') accent.copy(alpha = alpha) else Color.White.copy(alpha = alpha * 0.55f),
                    topLeft = Offset(column * cell, row * cell),
                )
            }
        }
        // A faint pink wash where the field is densest, so the black never reads as dead.
        drawRect(
            Brush.radialGradient(
                colors = listOf(accent.copy(alpha = 0.06f), Color.Transparent),
                center = Offset(size.width * 0.8f, size.height * if (atmosphere == NuvioAtmosphere.Profiles) 0.7f else 0f),
                radius = size.width * 0.9f,
            ),
        )
    }
}

/** Where a window-aligned slice sits; state so the slice redraws when its header moves or resizes. */
private class WindowSlice {
    var offset by mutableStateOf(Offset.Zero)
    var rootSize by mutableStateOf<IntSize?>(null)
}
