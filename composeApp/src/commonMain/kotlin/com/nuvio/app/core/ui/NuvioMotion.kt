package com.nuvio.app.core.ui

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.navigation3.scene.Scene
import kotlinx.coroutines.delay
import kotlin.time.TimeSource

/** Nuvio+ motion language: cinematic glides for structure, soft springs for touch. */
object NuvioMotion {
    const val PressedScale = 0.965f
    const val NavigationMillis = 420
    const val NavigationFadeMillis = 300
    const val NavigationPopMillis = 340
    const val NavigationPopFadeMillis = 240
    const val EntranceMillis = 520
    const val EntranceStaggerMillis = 60L
    const val EntranceMaxStaggerSteps = 6
    const val EntranceWindowMillis = 900L

    fun <T> pressSpring(): SpringSpec<T> =
        spring(dampingRatio = 0.9f, stiffness = Spring.StiffnessMediumLow)

    fun <T> selectionSpring(): SpringSpec<T> =
        spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMedium)
}

/** Forward navigation: the new page glides in from the trailing edge while the old one recedes. */
internal fun <T : Any> nuvioPushTransition(): AnimatedContentTransitionScope<Scene<T>>.() -> ContentTransform = {
    (
        slideIntoContainer(
            towards = AnimatedContentTransitionScope.SlideDirection.Start,
            animationSpec = tween(NuvioMotion.NavigationMillis, easing = NuvioTokens.Motion.emphasized),
            initialOffset = { it / 10 },
        ) + fadeIn(tween(NuvioMotion.NavigationFadeMillis, easing = NuvioTokens.Motion.standard))
        ) togetherWith (
        scaleOut(
            animationSpec = tween(NuvioMotion.NavigationMillis, easing = NuvioTokens.Motion.emphasized),
            targetScale = 0.96f,
        ) + fadeOut(tween(NuvioMotion.NavigationFadeMillis, easing = NuvioTokens.Motion.standard))
        )
}

/** Back navigation: the mirror of [nuvioPushTransition], a little quicker so leaving feels light. */
internal fun <T : Any> nuvioPopTransition(): AnimatedContentTransitionScope<Scene<T>>.() -> ContentTransform = {
    (
        scaleIn(
            animationSpec = tween(NuvioMotion.NavigationMillis, easing = NuvioTokens.Motion.emphasized),
            initialScale = 0.96f,
        ) + fadeIn(tween(NuvioMotion.NavigationFadeMillis, easing = NuvioTokens.Motion.standard))
        ) togetherWith (
        slideOutOfContainer(
            towards = AnimatedContentTransitionScope.SlideDirection.End,
            animationSpec = tween(NuvioMotion.NavigationPopMillis, easing = NuvioTokens.Motion.standard),
            targetOffset = { it / 10 },
        ) + fadeOut(tween(NuvioMotion.NavigationPopFadeMillis, easing = NuvioTokens.Motion.standard))
        )
}

/** Springy press feedback. The animated value is only read in the layer, so presses never recompose children. */
@Composable
internal fun Modifier.nuvioPressScale(
    interactionSource: InteractionSource,
    pressedScale: Float = NuvioMotion.PressedScale,
): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = NuvioMotion.pressSpring(),
        label = "nuvioPressScale",
    )
    return graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Remembers which keys have already made their entrance, so lazy items that scroll back into
 * view (or recompose) never animate twice. Only keys claimed shortly after the first one are
 * staggered, which keeps the effect to the initial reveal and away from ordinary scrolling.
 */
internal class NuvioEntranceRegistry {
    private val revealed = mutableSetOf<Any>()
    private var firstReveal: TimeSource.Monotonic.ValueTimeMark? = null

    /** Delay before [key]'s entrance, or null when it should simply appear. */
    fun claim(key: Any, index: Int): Long? {
        if (!revealed.add(key)) return null
        val mark = firstReveal ?: TimeSource.Monotonic.markNow().also { firstReveal = it }
        val elapsed = mark.elapsedNow().inWholeMilliseconds
        if (elapsed > NuvioMotion.EntranceWindowMillis) return null
        val slot = index.coerceIn(0, NuvioMotion.EntranceMaxStaggerSteps)
        return (slot * NuvioMotion.EntranceStaggerMillis - elapsed).coerceAtLeast(0L)
    }
}

/** Staggered fade-and-rise for the first appearance of a content block. */
@Composable
internal fun Modifier.nuvioEntrance(
    registry: NuvioEntranceRegistry,
    key: Any,
    index: Int,
): Modifier {
    val delayMillis = remember(registry, key) { registry.claim(key, index) } ?: return this
    val progress = remember(registry, key) { Animatable(0f) }
    LaunchedEffect(progress) {
        delay(delayMillis)
        progress.animateTo(1f, tween(NuvioMotion.EntranceMillis, easing = NuvioTokens.Motion.emphasized))
    }
    return graphicsLayer {
        val value = progress.value
        alpha = value
        translationY = (1f - value) * 18.dp.toPx()
    }
}
