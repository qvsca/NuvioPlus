package com.nuvio.app.features.home.components

import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.border
import com.nuvio.app.core.ui.nuvioGlass
import com.nuvio.app.core.ui.isAscii
import com.nuvio.app.core.ui.nuvioSafeBottomPadding
import com.nuvio.app.core.ui.NuvioTokens
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.nuvio.app.core.ui.nuvio
import com.nuvio.app.core.ui.nuvioPressScale
import com.nuvio.app.core.ui.nuvioTypeScale
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.MutatePriority
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.stopScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.nuvio.app.core.ui.focusedAlignment
import com.nuvio.app.core.ui.rememberBackdropFocusState
import com.nuvio.app.core.ui.revealAlpha
import com.nuvio.app.core.ui.heroStretchHeight
import com.nuvio.app.core.ui.LocalVerticalBarPadding
import com.nuvio.app.core.ui.ScreenActivityEffect
import com.nuvio.app.core.ui.heroStretchZoom
import com.nuvio.app.core.ui.centeredVerticalBarPadding
import com.nuvio.app.core.ui.withVerticalBar
import com.nuvio.app.features.home.MetaPreview
import com.nuvio.app.features.home.stableKey
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import nuvio.composeapp.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import kotlin.math.abs

private const val HERO_BACKGROUND_PARALLAX = 0.055f
private const val HERO_BACKGROUND_SCALE = 1.14f
private const val HERO_CONTENT_PARALLAX = 0.18f
private const val HERO_SCROLL_PARALLAX = 0.3f
private const val HERO_SCROLL_DOWN_SCALE_MULTIPLIER = 0.0001f
private const val HERO_SCROLL_UP_SCALE_MULTIPLIER = 0.002f
private const val HERO_SCROLL_MAX_SCALE = 1.3f
private const val HERO_SWIPE_THRESHOLD_FRACTION = 0.16f
private const val HERO_SWIPE_VELOCITY_THRESHOLD = 300f
private const val HERO_AUTO_SCROLL_INTERVAL_MS = 8_000L
private const val HERO_DRIFT_SCALE = 0.06f
private const val HERO_CONTENT_SCROLL_LIFT = 0.35f
private val HERO_CUE_CLEARANCE = 52.dp
private const val MOBILE_HERO_MIN_HEIGHT_DP = 360f
private const val MOBILE_HERO_MAX_HEIGHT_DP = 760f

internal data class HomeHeroLayout(
    val isTablet: Boolean,
    val heroHeight: Dp,
    val contentMaxWidth: Dp,
    val contentWidthFraction: Float,
    val contentHorizontalPadding: Dp,
    val contentVerticalPadding: Dp,
    val bottomFadeHeight: Dp,
    val logoWidthFraction: Float,
)

@Composable
fun HomeHeroSection(
    items: List<MetaPreview>,
    modifier: Modifier = Modifier,
    viewportHeight: Dp? = null,
    listState: LazyListState? = null,
    stretchPx: () -> Float = { 0f },
    showImdbRating: Boolean = true,
    showMdbListRatings: Boolean = false,
    onItemClick: ((MetaPreview) -> Unit)? = null,
) {
    if (items.isEmpty()) return

    val pagerState = key(items.size) {
        rememberPagerState(
            initialPage = if (items.size > 1) {
                Int.MAX_VALUE / 2 - (Int.MAX_VALUE / 2) % items.size
            } else {
                0
            },
            pageCount = { if (items.size > 1) Int.MAX_VALUE else 1 },
        )
    }
    val coroutineScope = rememberCoroutineScope()
    val autoScrollPage = pagerState.settledPage

    LaunchedEffect(pagerState) {
        pagerState.scrollToPage(pagerState.currentPage)
    }

    ScreenActivityEffect(pagerState) { active ->
        if (!active) {
            pagerState.stopScroll(MutatePriority.PreventUserInput)
            pagerState.scrollToPage(pagerState.currentPage)
        }
    }

    ScreenActivityEffect(autoScrollPage, items.size) { active ->
        if (!active || items.size <= 1) return@ScreenActivityEffect
        delay(HERO_AUTO_SCROLL_INTERVAL_MS)
        while (pagerState.isScrollInProgress) {
            delay(100L)
        }

        val nextPage = pagerState.currentPage + 1
        pagerState.animateScrollToPage(nextPage)
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .homeHeroPagerGesture(
                pagerState = pagerState,
                itemCount = items.size,
                coroutineScope = coroutineScope,
            )
            // The backdrop is over-scaled for parallax; keep it inside the hero.
            .clipToBounds(),
    ) {
        val layout = homeHeroLayout(
            maxWidthDp = maxWidth.value,
            viewportHeightDp = viewportHeight?.value,
        )
        val heroWidthPx = with(LocalDensity.current) { maxWidth.toPx() }
        val heroHeightPx = with(LocalDensity.current) { layout.heroHeight.toPx() }
        val scrollOffsetPx by remember(listState, heroHeightPx) {
            derivedStateOf {
                when {
                    listState == null -> 0f
                    listState.firstVisibleItemIndex > 0 -> heroHeightPx
                    else -> listState.firstVisibleItemScrollOffset.toFloat()
                }
            }
        }
        val currentPage = pagerState.currentPage
        val visiblePages = listOf(
            currentPage,
            (currentPage - 1).coerceAtLeast(0),
            (currentPage + 1).coerceAtMost(pagerState.pageCount - 1),
        ).distinct()
            .mapNotNull { index ->
                val pageOffset = heroPageOffset(pagerState, index)
                val visibility = (1f - abs(pageOffset)).coerceIn(0f, 1f)
                if (visibility <= 0f) {
                    null
                } else {
                    HeroPageLayer(
                        itemIndex = index % items.size,
                        visibility = visibility,
                        offset = pageOffset,
                    )
                }
            }
            .sortedBy(HeroPageLayer::visibility)
        val currentItem = visiblePages
            .lastOrNull()
            ?.itemIndex
            ?.let(items::get)
            ?: items[currentPage % items.size]

        val heroProgress = remember { Animatable(0f) }
        val heroOnScreen by remember(listState) {
            derivedStateOf { listState == null || listState.firstVisibleItemIndex == 0 }
        }
        ScreenActivityEffect(autoScrollPage, items.size, heroOnScreen) { active ->
            heroProgress.snapTo(0f)
            // Only spend frames on the drift/progress while the hero is actually visible. Declared
            // infinite (it simply restarts if a page change is late) so idle-waiting tests aren't held.
            if (active && heroOnScreen && items.size > 1) {
                heroProgress.animateTo(
                    1f,
                    infiniteRepeatable(tween(HERO_AUTO_SCROLL_INTERVAL_MS.toInt(), easing = LinearEasing), RepeatMode.Restart),
                )
            }
        }
        val settledItemIndex = autoScrollPage % items.size
        val background = MaterialTheme.colorScheme.background
        val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
        // Rest the cue just above the app's bottom chrome (system bar + dock); the title block above it.
        val chromeBottom = nuvioSafeBottomPadding(12.dp)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heroStretchHeight(layout.heroHeight, stretchPx),
        ) {
            HorizontalPager(
                state = pagerState,
                userScrollEnabled = false,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = 0.01f },
            ) {
                Box(modifier = Modifier.fillMaxSize())
            }

            Box(
                modifier = Modifier.fillMaxSize(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(layout.heroHeight)
                        .heroStretchZoom(stretchPx)
                        // The artwork dissolves into the environment behind it (fog, glyph field) instead of
                        // ending on a painted colour, so there is no seam wherever the backdrop stops.
                        .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                        .drawWithCache {
                            val mask = Brush.verticalGradient(
                                0.5f to Color.Black,
                                0.97f to Color.Transparent,
                            )
                            onDrawWithContent {
                                drawContent()
                                drawRect(mask, blendMode = BlendMode.DstIn)
                            }
                        },
                ) {
                    visiblePages.forEach { layer ->
                        key(layer.itemIndex) {
                            val layerImageUrl = items[layer.itemIndex].banner ?: items[layer.itemIndex].poster
                            val backdropFocus = rememberBackdropFocusState(layerImageUrl)
                            val drifts = layer.itemIndex == settledItemIndex
                            AsyncImage(
                                model = layerImageUrl,
                                contentDescription = items[layer.itemIndex].name,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        val offset = scrollOffsetPx
                                        val scrollScale = heroBackgroundScrollScale(offset)
                                        // Slow cinematic push-in on the featured still, reset per title.
                                        val drift = if (drifts) 1f + HERO_DRIFT_SCALE * heroProgress.value else 1f
                                        alpha = layer.visibility * backdropFocus.revealAlpha
                                        translationX = -layer.offset * heroWidthPx * HERO_BACKGROUND_PARALLAX
                                        translationY = heroBackgroundScrollTranslationY(offset)
                                        scaleX = HERO_BACKGROUND_SCALE * scrollScale * drift
                                        scaleY = HERO_BACKGROUND_SCALE * scrollScale * drift
                                    },
                                alignment = backdropFocus.focusedAlignment(
                                    if (layout.isTablet) Alignment.TopCenter else Alignment.Center,
                                ),
                                contentScale = ContentScale.Crop,
                                onSuccess = { state -> backdropFocus.onImageLoaded(state.result.image) },
                                onError = { backdropFocus.onImageFailed() },
                            )
                        }
                    }
                }

                // Three scrims: status-bar fall-off, a reading shade on the text side, and the floor.
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawWithCache {
                            val top = Brush.verticalGradient(
                                0f to background.copy(alpha = 0.62f),
                                0.24f to background.copy(alpha = 0f),
                            )
                            val sideStops = arrayOf(
                                0f to background.copy(alpha = 0.78f),
                                0.62f to background.copy(alpha = 0f),
                            )
                            val side = if (isRtl) {
                                Brush.horizontalGradient(*sideStops, startX = size.width, endX = 0f)
                            } else {
                                Brush.horizontalGradient(*sideStops)
                            }
                            // The floor only deepens the reading area; the artwork itself fades out through its mask.
                            val floor = Brush.verticalGradient(
                                0.38f to background.copy(alpha = 0f),
                                0.78f to background.copy(alpha = 0.55f),
                                1f to background.copy(alpha = 0f),
                            )
                            onDrawBehind {
                                drawRect(top)
                                drawRect(side)
                                drawRect(floor)
                                val dim = (scrollOffsetPx / (heroHeightPx * 0.7f)).coerceIn(0f, 1f)
                                if (dim > 0f) drawRect(background, alpha = 0.75f * dim)
                            }
                        },
                )

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(
                            if (layout.isTablet) {
                                PaddingValues(horizontal = layout.contentHorizontalPadding).withVerticalBar()
                            } else {
                                centeredVerticalBarPadding(layout.contentHorizontalPadding)
                            },
                        )
                        .padding(top = layout.contentVerticalPadding, bottom = chromeBottom + HERO_CUE_CLEARANCE)
                        .graphicsLayer {
                            // Moving deeper: the title block lifts faster than the page and fades out.
                            val offset = scrollOffsetPx.coerceAtLeast(0f)
                            translationY = -offset * HERO_CONTENT_SCROLL_LIFT
                            alpha = (1f - offset / (heroHeightPx * 0.45f)).coerceIn(0f, 1f)
                        },
                    horizontalAlignment = Alignment.Start,
                ) {
                    HeroEyebrow(
                        index = items.indexOf(currentItem).coerceAtLeast(0),
                        count = items.size,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(layout.contentWidthFraction)
                            .widthIn(max = layout.contentMaxWidth),
                        contentAlignment = Alignment.BottomStart,
                    ) {
                        visiblePages.forEach { layer ->
                            val item = items[layer.itemIndex]
                            key(item.stableKey()) {
                                Box(
                                    modifier = Modifier.graphicsLayer {
                                        alpha = layer.visibility
                                        translationX = -layer.offset * heroWidthPx * HERO_CONTENT_PARALLAX
                                    },
                                ) {
                                    HeroContentBlock(
                                        item = item,
                                        layout = layout,
                                        showImdbRating = showImdbRating,
                                        showMdbListRatings = showMdbListRatings,
                                        onItemClick = onItemClick,
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    HeroDetailsButton(
                        enabled = onItemClick != null,
                        onClick = { onItemClick?.invoke(currentItem) },
                    )

                    if (items.size > 1) {
                        Spacer(modifier = Modifier.height(if (layout.isTablet) 22.dp else 18.dp))
                        HeroProgressSegments(
                            count = items.size,
                            activeIndex = visiblePages.lastOrNull()?.itemIndex ?: settledItemIndex,
                            progress = { heroProgress.value },
                            modifier = Modifier
                                .fillMaxWidth(layout.contentWidthFraction)
                                .widthIn(max = layout.contentMaxWidth),
                            onSelect = { index ->
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(
                                        heroPageForItem(pagerState.currentPage, index, items.size),
                                    )
                                }
                            },
                        )
                    }
                }

                HeroScrollCue(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = chromeBottom)
                        .graphicsLayer {
                            alpha = (1f - scrollOffsetPx.coerceAtLeast(0f) / 160.dp.toPx()).coerceIn(0f, 1f)
                        },
                )
            }
        }
    }
}

private data class HeroPageLayer(
    val itemIndex: Int,
    val visibility: Float,
    val offset: Float,
)

private fun heroPageOffset(
    pagerState: PagerState,
    page: Int,
): Float = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction

internal fun heroPageForItem(currentPage: Int, itemIndex: Int, itemCount: Int): Int {
    val page = currentPage.toLong() - currentPage % itemCount + itemIndex
    return listOf(page - itemCount, page, page + itemCount)
        .filter { it in 0L until Int.MAX_VALUE.toLong() }
        .minBy { abs(it - currentPage) }
        .toInt()
}

@Composable
fun HomeHeroReservedSpace(
    modifier: Modifier = Modifier,
    viewportHeight: Dp? = null,
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
    ) {
        val layout = homeHeroLayout(
            maxWidthDp = maxWidth.value,
            viewportHeightDp = viewportHeight?.value,
        )

        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(layout.heroHeight),
        )
    }
}

@Composable
private fun HeroContentBlock(
    item: MetaPreview,
    layout: HomeHeroLayout,
    showImdbRating: Boolean,
    showMdbListRatings: Boolean,
    onItemClick: ((MetaPreview) -> Unit)?,
) {
    var logoLoadError by remember(item.type, item.id, item.logo) {
        mutableStateOf(false)
    }
    val logoUrl = item.logo?.takeIf { it.isNotBlank() }
    val tokens = MaterialTheme.nuvio

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        horizontalAlignment = Alignment.Start,
    ) {
        if (logoUrl != null && !logoLoadError) {
            AsyncImage(
                model = logoUrl,
                contentDescription = item.name,
                modifier = Modifier
                    .fillMaxWidth(layout.logoWidthFraction)
                    .aspectRatio(2.6f)
                    .clickable(enabled = onItemClick != null) {
                        onItemClick?.invoke(item)
                    },
                alignment = Alignment.BottomStart,
                contentScale = ContentScale.Fit,
                onError = { logoLoadError = true },
            )
        } else {
            Text(
                text = item.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = onItemClick != null) {
                        onItemClick?.invoke(item)
                    },
                style = if (layout.isTablet) MaterialTheme.nuvioTypeScale.displayMd else MaterialTheme.nuvioTypeScale.displaySm,
                color = tokens.colors.textPrimary,
                textAlign = TextAlign.Start,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(modifier = Modifier.height(14.dp))
        // Left-aligned on every width: the hero reads like a film title card.
        HomeHeroMetaRows(
            item = item,
            isTablet = true,
            showImdbRating = showImdbRating,
            showMdbListRatings = showMdbListRatings,
        )
        item.description?.takeIf { it.isNotBlank() }?.let { description ->
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = description,
                modifier = Modifier.widthIn(max = 420.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = tokens.colors.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

internal fun homeHeroLayout(
    maxWidthDp: Float,
    viewportHeightDp: Float? = null,
): HomeHeroLayout {
    // Nuvio+ opens on one full-screen title: the hero owns the whole viewport on every width.
    fun fullScreen(widthDriven: Dp): Dp = viewportHeightDp?.dp?.coerceAtLeast(MOBILE_HERO_MIN_HEIGHT_DP.dp) ?: widthDriven
    return when {
        maxWidthDp >= 1200f -> HomeHeroLayout(
            isTablet = true,
            heroHeight = fullScreen((maxWidthDp * 0.42f).dp.coerceIn(360.dp, 440.dp)),
            contentMaxWidth = 680.dp,
            contentWidthFraction = 0.5f,
            contentHorizontalPadding = 64.dp,
            contentVerticalPadding = 22.dp,
            bottomFadeHeight = 260.dp,
            logoWidthFraction = 0.58f,
        )
        maxWidthDp >= 840f -> HomeHeroLayout(
            isTablet = true,
            heroHeight = fullScreen((maxWidthDp * 0.46f).dp.coerceIn(340.dp, 420.dp)),
            contentMaxWidth = 600.dp,
            contentWidthFraction = 0.58f,
            contentHorizontalPadding = 48.dp,
            contentVerticalPadding = 20.dp,
            bottomFadeHeight = 240.dp,
            logoWidthFraction = 0.56f,
        )
        maxWidthDp >= 600f -> HomeHeroLayout(
            isTablet = true,
            heroHeight = fullScreen((maxWidthDp * 0.58f).dp.coerceIn(320.dp, 380.dp)),
            contentMaxWidth = 540.dp,
            contentWidthFraction = 0.72f,
            contentHorizontalPadding = 36.dp,
            contentVerticalPadding = 18.dp,
            bottomFadeHeight = 230.dp,
            logoWidthFraction = 0.54f,
        )
        else -> HomeHeroLayout(
            isTablet = false,
            heroHeight = fullScreen((maxWidthDp * 1.16f).dp.coerceIn(MOBILE_HERO_MIN_HEIGHT_DP.dp, MOBILE_HERO_MAX_HEIGHT_DP.dp)),
            contentMaxWidth = 480.dp,
            contentWidthFraction = 1f,
            contentHorizontalPadding = 24.dp,
            contentVerticalPadding = 16.dp,
            bottomFadeHeight = 260.dp,
            logoWidthFraction = 0.66f,
        )
    }
}

private fun heroBackgroundScrollScale(scrollOffsetPx: Float): Float {
    val scaleIncrease = if (scrollOffsetPx < 0f) {
        abs(scrollOffsetPx) * HERO_SCROLL_UP_SCALE_MULTIPLIER
    } else {
        scrollOffsetPx * HERO_SCROLL_DOWN_SCALE_MULTIPLIER
    }
    return (1f + scaleIncrease).coerceAtMost(HERO_SCROLL_MAX_SCALE)
}

private fun heroBackgroundScrollTranslationY(scrollOffsetPx: Float): Float {
    return scrollOffsetPx * HERO_SCROLL_PARALLAX
}

private fun Modifier.homeHeroPagerGesture(
    pagerState: PagerState,
    itemCount: Int,
    coroutineScope: CoroutineScope,
): Modifier {
    if (itemCount <= 1) return this

    return pointerInput(pagerState, itemCount) {
        awaitEachGesture {
            val down = awaitFirstDown(pass = PointerEventPass.Initial)
            val widthPx = size.width.toFloat().takeIf { it > 0f } ?: return@awaitEachGesture
            val velocityTracker = VelocityTracker().apply {
                addPosition(down.uptimeMillis, down.position)
            }
            val startPage = pagerState.currentPage
            var totalDx = 0f
            var totalDy = 0f
            var dragging = false

            while (true) {
                val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                velocityTracker.addPosition(change.uptimeMillis, change.position)

                if (!change.pressed) {
                    if (dragging) {
                        val targetPage = resolveHeroTargetPage(
                            startPage = startPage,
                            pageCount = pagerState.pageCount,
                            totalDx = totalDx,
                            velocityX = velocityTracker.calculateVelocity().x,
                            widthPx = widthPx,
                        )
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(targetPage)
                        }
                    }
                    break
                }

                val delta = change.position - change.previousPosition
                totalDx += delta.x
                totalDy += delta.y

                if (!dragging) {
                    val horizontalDrag =
                        abs(totalDx) > viewConfiguration.touchSlop && abs(totalDx) > abs(totalDy)
                    val verticalDrag =
                        abs(totalDy) > viewConfiguration.touchSlop && abs(totalDy) > abs(totalDx)

                    when {
                        verticalDrag -> break
                        horizontalDrag -> dragging = true
                        else -> continue
                    }
                }

                pagerState.dispatchRawDelta(-delta.x)
                change.consume()
            }
        }
    }
}

private fun resolveHeroTargetPage(
    startPage: Int,
    pageCount: Int,
    totalDx: Float,
    velocityX: Float,
    widthPx: Float,
): Int {
    val thresholdPassed = abs(totalDx) > widthPx * HERO_SWIPE_THRESHOLD_FRACTION ||
        abs(velocityX) > HERO_SWIPE_VELOCITY_THRESHOLD
    if (!thresholdPassed) return startPage

    val currentPage = startPage.coerceIn(0, pageCount - 1)
    return when {
        totalDx > 0f -> (currentPage - 1).coerceAtLeast(0)
        totalDx < 0f -> (currentPage + 1).coerceAtMost(pageCount - 1)
        else -> currentPage
    }
}

@Composable
private fun HeroEyebrow(index: Int, count: Int) {
    val tokens = MaterialTheme.nuvio
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = stringResource(Res.string.home_hero_featured),
            style = MaterialTheme.typography.labelLarge,
            color = tokens.colors.accent,
        )
        if (count > 1) {
            Box(
                modifier = Modifier
                    .padding(horizontal = 10.dp)
                    .width(18.dp)
                    .height(1.dp)
                    .background(tokens.colors.textMuted),
            )
            Text(
                text = "${(index + 1).toString().padStart(2, '0')} / ${count.toString().padStart(2, '0')}",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Normal),
                color = tokens.colors.textMuted,
            )
        }
    }
}

@Composable
private fun HeroDetailsButton(enabled: Boolean, onClick: () -> Unit) {
    val tokens = MaterialTheme.nuvio
    val ascii = MaterialTheme.isAscii
    val ink = if (ascii) tokens.colors.accent else tokens.colors.textPrimary
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .nuvioPressScale(interactionSource)
            // Frosted light glass over the hero artwork; a pink frame in ASCII.
            .nuvioGlass(tokens.shapes.button, tint = if (ascii) tokens.colors.accent.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.16f))
            .border(1.dp, if (ascii) tokens.colors.accent.copy(alpha = 0.8f) else Color.White.copy(alpha = 0.22f), tokens.shapes.button)
            .clip(tokens.shapes.button)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick,
            )
            .padding(start = 22.dp, end = 18.dp, top = 13.dp, bottom = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = stringResource(Res.string.home_view_details),
            style = MaterialTheme.typography.titleMedium,
            color = ink,
        )
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
            contentDescription = null,
            tint = ink,
            modifier = Modifier.size(18.dp),
        )
    }
}

/** Editorial segment lines; the active one fills across the autoplay interval (drawn, not recomposed). */
@Composable
private fun HeroProgressSegments(
    count: Int,
    activeIndex: Int,
    progress: () -> Float,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val track = MaterialTheme.nuvio.colors.textPrimary.copy(alpha = 0.18f)
    val fill = if (MaterialTheme.isAscii) MaterialTheme.nuvio.colors.accent else MaterialTheme.nuvio.colors.textPrimary
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(count) { index ->
            val active = index == activeIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(20.dp)
                    .clickable(interactionSource = null, indication = null) { onSelect(index) }
                    .drawBehind {
                        val thickness = 2.dp.toPx()
                        val top = (size.height - thickness) / 2f
                        val radius = CornerRadius(thickness / 2f)
                        drawRoundRect(track, topLeft = Offset(0f, top), size = Size(size.width, thickness), cornerRadius = radius)
                        if (active) {
                            val width = size.width * progress().coerceIn(0.04f, 1f)
                            val left = if (layoutDirection == LayoutDirection.Rtl) size.width - width else 0f
                            drawRoundRect(fill, topLeft = Offset(left, top), size = Size(width, thickness), cornerRadius = radius)
                        }
                    },
            )
        }
    }
}

/** A quiet invitation to swipe deeper: it breathes rather than bounces, and leaves on first scroll. */
@Composable
private fun HeroScrollCue(modifier: Modifier = Modifier) {
    val breathe by rememberInfiniteTransition(label = "hero_scroll_cue").animateFloat(
        initialValue = 0.4f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(tween(1600, easing = NuvioTokens.Motion.standard), RepeatMode.Reverse),
        label = "hero_scroll_cue_alpha",
    )
    Column(
        modifier = modifier.graphicsLayer { alpha *= breathe },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(Res.string.home_scroll_cue),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.nuvio.colors.textSecondary,
        )
        Icon(
            imageVector = Icons.Rounded.KeyboardArrowDown,
            contentDescription = null,
            tint = MaterialTheme.nuvio.colors.textSecondary,
            modifier = Modifier.size(20.dp),
        )
    }
}
