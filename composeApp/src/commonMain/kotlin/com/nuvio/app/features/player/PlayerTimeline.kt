package com.nuvio.app.features.player

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.layout.layout
import com.nuvio.app.core.ui.isAscii
import com.nuvio.app.core.ui.nuvio
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.nuvio.app.core.ui.accentBrush
import com.nuvio.app.core.ui.themePalette
import com.nuvio.app.core.ui.nuvioTypeScale
import com.nuvio.app.features.streams.StreamBadge
import nuvio.composeapp.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import com.nuvio.app.core.i18n.localizedEpisodeTitle

internal val PlayerTimelineContentInset = 2.dp

@Composable
internal fun PlayerTimelineDetails(
    title: String,
    seasonNumber: Int?,
    episodeNumber: Int?,
    episodeTitle: String?,
    releaseInfo: String?,
    metrics: PlayerLayoutMetrics,
    badges: List<StreamBadge> = emptyList(),
) {
    val typeScale = MaterialTheme.nuvioTypeScale
    Column(Modifier.padding(horizontal = PlayerTimelineContentInset)) {
        com.nuvio.app.core.ui.AsciiCaption(
            text = stringResource(Res.string.compose_player_now_playing),
            modifier = Modifier.padding(bottom = 4.dp),
        )
        Text(
            text = title,
            style = typeScale.titleLg.copy(
                fontSize = metrics.titleSize * 1.15f,
                lineHeight = metrics.titleSize * 1.4f,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.4).sp,
            ),
            color = playerInk(),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (seasonNumber != null && episodeNumber != null) {
            val episodeCode = stringResource(Res.string.compose_player_episode_code_full, seasonNumber, episodeNumber)
            val displayEpisodeTitle = localizedEpisodeTitle(episodeTitle, episodeNumber)
            Text(
                text = if (displayEpisodeTitle.isNullOrBlank()) episodeCode else "$episodeCode • $displayEpisodeTitle",
                style = typeScale.bodyMd.copy(fontSize = metrics.episodeInfoSize),
                color = playerInk(0.82f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (badges.isNotEmpty()) {
            PlayerBadges(badges = badges, modifier = Modifier.padding(vertical = 4.dp))
        }
        if (!releaseInfo.isNullOrBlank()) {
            Text(
                text = releaseInfo,
                style = typeScale.labelSm.copy(fontSize = metrics.metadataSize),
                color = playerInk(0.62f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PlayerTimeline(
    snapshot: PlayerPlaybackSnapshot,
    displayedPositionMs: Long,
    onScrubChange: (Long) -> Unit,
    onScrubFinished: (Long) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    /** Each chapter after the first gets a mark where it starts. */
    chapters: List<PlayerChapter> = emptyList(),
) {
    val durationMs = snapshot.durationMs.coerceAtLeast(0L)
    val rangeEnd = durationMs.coerceAtLeast(1L).toFloat()
    val bufferedFraction = (snapshot.bufferedPositionMs.toFloat() / rangeEnd).coerceIn(0f, 1f)
    val accentBrush = playerProgressBrush()
    val ascii = MaterialTheme.isAscii
    val knobColor = if (ascii) MaterialTheme.nuvio.colors.accent else MaterialTheme.nuvio.colors.textPrimary
    val description = stringResource(Res.string.player_seek_position)
    var scrubPosition by remember { mutableStateOf<Long?>(null) }
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isDragged by interactionSource.collectIsDraggedAsState()
    val isInteracting = enabled && durationMs > 0L && (isPressed || isDragged)
    val trackThickness by animateDpAsState(
        targetValue = if (isInteracting) 8.dp else 4.dp,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 600f),
        label = "playerTimelineThickness",
    )
    val knobRadius by animateDpAsState(
        targetValue = if (isInteracting) 8.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 520f),
        label = "playerTimelineKnob",
    )

    val sliderState = remember(rangeEnd) { SliderState(trackRange = 0f..rangeEnd) }
    sliderState.value = displayedPositionMs.coerceIn(0L, durationMs).toFloat()

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(modifier = modifier.fillMaxWidth()) {
            Slider(
                state = sliderState,
                onValueChange = { value ->
                    val position = value.toLong().coerceIn(0L, durationMs)
                    scrubPosition = position
                    onScrubChange(position)
                },
                onValueChangeFinished = {
                    onScrubFinished((scrubPosition ?: displayedPositionMs).coerceIn(0L, durationMs))
                    scrubPosition = null
                },
                enabled = enabled && durationMs > 0L,
                interactionSource = interactionSource,
                thumb = {},
                track = { state ->
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .drawBehind {
                                val trackHeight = trackThickness.toPx()
                                val centerY = 35.dp.toPx()
                                val trackOrigin = Offset(0f, centerY - trackHeight / 2)
                                val radius = if (ascii) CornerRadius.Zero else CornerRadius(trackHeight / 2)
                                val played = (state.value / rangeEnd).coerceIn(0f, 1f)
                                drawRoundRect(
                                    color = Color.White.copy(alpha = 0.14f),
                                    topLeft = trackOrigin,
                                    size = Size(size.width, trackHeight),
                                    cornerRadius = radius,
                                )
                                drawRoundRect(
                                    color = Color.White.copy(alpha = 0.22f),
                                    topLeft = trackOrigin,
                                    size = Size(size.width * bufferedFraction, trackHeight),
                                    cornerRadius = radius,
                                )
                                drawRoundRect(
                                    brush = accentBrush,
                                    topLeft = trackOrigin,
                                    size = Size(size.width * played, trackHeight),
                                    cornerRadius = radius,
                                )
                                if (durationMs > 0L) {
                                    val markWidth = 2.dp.toPx()
                                    chapters.forEach { chapter ->
                                        val fraction = chapter.startMs / rangeEnd
                                        if (fraction <= 0f || fraction >= 1f) return@forEach
                                        drawRect(
                                            color = Color.Black.copy(alpha = 0.55f),
                                            topLeft = Offset(size.width * fraction - markWidth / 2f, trackOrigin.y),
                                            size = Size(markWidth, trackHeight),
                                        )
                                    }
                                }
                                val knob = knobRadius.toPx()
                                if (knob > 0.5f) {
                                    val center = Offset(size.width * played, centerY)
                                    if (ascii) {
                                        drawRect(knobColor, topLeft = Offset(center.x - knob / 2, center.y - knob), size = Size(knob, knob * 2))
                                    } else {
                                        drawCircle(Color.Black.copy(alpha = 0.28f), radius = knob + 3.dp.toPx(), center = center)
                                        drawCircle(knobColor, radius = knob, center = center)
                                    }
                                }
                            },
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(24.dp)
                    .wrapContentHeight(Alignment.Bottom, unbounded = true)
                    .requiredHeight(48.dp)
                    .semantics { contentDescription = description },
            )
            ScrubTimeBubble(
                visible = isInteracting,
                text = formatPlaybackTime(scrubPosition ?: displayedPositionMs),
                fraction = { (sliderState.value / rangeEnd).coerceIn(0f, 1f) },
                modifier = Modifier.align(Alignment.BottomStart),
            )
        }
    }
}

/** Charcoal time pill that rides above the playhead while scrubbing. */
@Composable
private fun ScrubTimeBubble(
    visible: Boolean,
    text: String,
    fraction: () -> Float,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(140)) + scaleIn(spring(dampingRatio = 0.9f, stiffness = 600f), initialScale = 0.7f),
        exit = fadeOut(tween(120)) + scaleOut(tween(120), targetScale = 0.8f),
        modifier = modifier.layout { measurable, constraints ->
            val placeable = measurable.measure(constraints.copy(minWidth = 0))
            val width = constraints.maxWidth
            // Zero-height so the bubble never pushes the deck around; it floats above the track centre.
            layout(width, 0) {
                val x = (width * fraction() - placeable.width / 2f)
                    .coerceIn(0f, (width - placeable.width).toFloat().coerceAtLeast(0f))
                placeable.place(x.toInt(), -placeable.height - 30.dp.roundToPx())
            }
        },
    ) {
        Text(
            text = text,
            modifier = Modifier
                .playerControlSurface(playerChipShape(), fill = playerMenuFill())
                .padding(horizontal = 12.dp, vertical = 6.dp),
            style = playerTimeStyle(MaterialTheme.nuvioTypeScale.labelSm),
            color = playerInk(),
            maxLines = 1,
        )
    }
}

/**
 * The name of the chapter at [positionMs], or "Chapter N" when the file gives it none. Hidden when
 * "Show Chapter Title" is off.
 */
@Composable
internal fun PlayerChapterTitle(
    chapters: List<PlayerChapter>,
    positionMs: Long,
    modifier: Modifier = Modifier,
) {
    val settings by PlayerSettingsRepository.uiState.collectAsState()
    if (!settings.chapterTitleEnabled) return
    val index = PlayerChapters.indexAt(chapters, positionMs)
    if (index < 0) return
    Text(
        text = chapters[index].title ?: stringResource(Res.string.compose_player_chapter_number, index + 1),
        style = MaterialTheme.nuvioTypeScale.bodyMd,
        color = playerInk(0.88f),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier.padding(horizontal = PlayerTimelineContentInset),
    )
}
