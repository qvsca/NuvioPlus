package com.nuvio.app.features.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.nuvio.app.core.format.formatReleaseDateForDisplay
import com.nuvio.app.core.ui.NuvioPosterWatchedOverlay
import com.nuvio.app.core.ui.nuvio
import com.nuvio.app.core.ui.nuvioTypeScale
import com.nuvio.app.core.ui.posterCardClickable
import com.nuvio.app.features.home.MetaPreview

private val FeatureCardShape = RoundedCornerShape(14.dp)

/**
 * A large 16:10 cinematic card for feature rows: backdrop art, a floor of shade, then the title
 * (logo when the addon provides one) and a single line of metadata. Opens through the same
 * poster-zoom transition as every other card.
 */
@Composable
internal fun HomeFeatureCard(
    item: MetaPreview,
    width: Dp,
    isWatched: Boolean,
    onClick: (() -> Unit)?,
    onLongClick: (() -> Unit)?,
) {
    val tokens = MaterialTheme.nuvio
    val artwork = item.banner ?: item.landscapePoster ?: item.poster
    var logoFailed by remember(item.logo) { mutableStateOf(false) }
    val logo = item.logo?.takeIf { it.isNotBlank() && !logoFailed }
    val meta = listOfNotNull(
        item.releaseInfo?.takeIf { it.isNotBlank() }?.let(::formatReleaseDateForDisplay),
        item.genres.firstOrNull()?.takeIf { it.isNotBlank() },
        item.runtime?.takeIf { it.isNotBlank() },
    ).joinToString("  ·  ")

    Box(
        modifier = Modifier
            .width(width)
            .aspectRatio(16f / 10f)
            .clip(FeatureCardShape)
            .background(tokens.colors.surfaceCard)
            .border(1.dp, Color.White.copy(alpha = 0.06f), FeatureCardShape)
            .posterCardClickable(
                onClick = onClick,
                onLongClick = onLongClick,
                zoomImageUrl = artwork,
                zoomCornerRadius = 14.dp,
            ),
    ) {
        if (artwork != null) {
            AsyncImage(
                model = artwork,
                contentDescription = item.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val floor = Brush.verticalGradient(
                        0.35f to Color.Transparent,
                        1f to Color.Black.copy(alpha = 0.82f),
                    )
                    onDrawBehind { drawRect(floor) }
                },
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (logo != null) {
                AsyncImage(
                    model = logo,
                    contentDescription = item.name,
                    modifier = Modifier
                        .fillMaxWidth(0.55f)
                        .height(44.dp),
                    alignment = Alignment.BottomStart,
                    contentScale = ContentScale.Fit,
                    onError = { logoFailed = true },
                )
            } else {
                Text(
                    text = item.name,
                    style = MaterialTheme.nuvioTypeScale.titleMd,
                    color = tokens.colors.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (meta.isNotEmpty()) {
                Text(
                    text = meta,
                    style = MaterialTheme.typography.labelLarge,
                    color = tokens.colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        NuvioPosterWatchedOverlay(isWatched = isWatched)
    }
}
