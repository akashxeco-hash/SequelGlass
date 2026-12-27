package com.sequelglass.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.sequelglass.app.core.designsystem.MediaArtworkImage
import com.sequelglass.app.core.designsystem.SequelTheme
import com.sequelglass.app.core.util.DateUtils
import com.sequelglass.app.domain.model.MediaItem
import com.sequelglass.app.domain.model.MediaType
import com.sequelglass.app.domain.model.WatchProvider

fun MediaType.icon(): ImageVector = when (this) {
    MediaType.MOVIE -> Icons.Rounded.Movie
    MediaType.SERIES -> Icons.Rounded.LiveTv
    MediaType.GAME -> Icons.Rounded.SportsEsports
    MediaType.BOOK -> Icons.Rounded.AutoStories
}

@Composable
fun CategoryIconBadge(
    type: MediaType,
    modifier: Modifier = Modifier,
    size: Dp = 50.dp
) {
    val colors = SequelTheme.colors
    val accent = type.accentColor(colors)
    val soft = type.softColor(colors)

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(accent.copy(alpha = 0.92f), accent.copy(alpha = 0.72f))
                )
            )
            .border(
                BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                RoundedCornerShape(16.dp)
            )
            .shadow(elevation = 0.dp, shape = RoundedCornerShape(16.dp), ambientColor = soft),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = type.icon(),
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(size * 0.52f)
        )
    }
}

/**
 * Fanned, overlapping stack of up to 3 posters displayed on the right side of each
 * Saved category card.
 */
@Composable
fun FannedPosterStack(
    items: List<MediaItem>,
    modifier: Modifier = Modifier,
    posterWidth: Dp = 58.dp,
    posterHeight: Dp = 84.dp
) {
    val display = items.take(3)
    Box(
        modifier = modifier.width(posterWidth + 54.dp).height(posterHeight + 8.dp),
        contentAlignment = Alignment.CenterEnd
    ) {
        display.reversed().forEachIndexed { revIdx, item ->
            val indexFromFront = display.lastIndex - revIdx
            val offsetX = (-indexFromFront * 24).dp
            val rotation = when (indexFromFront) {
                0 -> 6f
                1 -> -2f
                else -> -10f
            }
            val offsetY = (indexFromFront * 3).dp
            val scale = 1f - (indexFromFront * 0.05f)

            Box(
                modifier = Modifier
                    .zIndex((3 - indexFromFront).toFloat())
                    .offset(x = offsetX, y = offsetY)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .rotate(rotation)
                    .size(width = posterWidth, height = posterHeight)
                    .shadow(
                        elevation = (10 - indexFromFront * 2).dp,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clip(RoundedCornerShape(12.dp))
                    .border(
                        BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                        RoundedCornerShape(12.dp)
                    )
            ) {
                MediaArtworkImage(
                    drawableRes = item.posterRes,
                    remoteUrl = item.remotePosterUrl,
                    contentDescription = item.title,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
fun MediaTypeTag(
    type: MediaType,
    modifier: Modifier = Modifier
) {
    val colors = SequelTheme.colors
    val accent = type.accentColor(colors)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(accent.copy(alpha = if (colors.isDark) 0.22f else 0.14f))
            .border(
                BorderStroke(0.5.dp, accent.copy(alpha = 0.45f)),
                RoundedCornerShape(6.dp)
            )
            .padding(horizontal = 7.dp, vertical = 2.dp)
    ) {
        Text(
            text = type.badgeLabel,
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            maxLines = 1
        )
    }
}

@Composable
fun WatchProviderBadge(
    provider: WatchProvider,
    modifier: Modifier = Modifier
) {
    val colors = SequelTheme.colors
    val brandColor = Color(provider.colorHex)

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (colors.isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.05f)
            )
            .border(
                BorderStroke(
                    0.75.dp,
                    if (colors.isDark) Color.White.copy(alpha = 0.18f) else Color.Black.copy(alpha = 0.1f)
                ),
                RoundedCornerShape(14.dp)
            )
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(brandColor),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = provider.shortBadge.take(3),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = Color.White
            )
        }
        Text(
            text = provider.name,
            style = MaterialTheme.typography.labelMedium,
            color = colors.textPrimary,
            maxLines = 1
        )
    }
}

@Composable
fun CircularCheckButton(
    checked: Boolean,
    accentColor: Color,
    contentDescription: String,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val bg by animateColorAsState(
        targetValue = if (checked) accentColor else Color.White.copy(alpha = 0.18f),
        label = "checkBg"
    )
    val scale by animateFloatAsState(
        targetValue = if (checked) 1.06f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "checkScale"
    )

    Box(
        modifier = modifier
            .size(48.dp) // Accessible 48x48dp touch target
            .semantics { this.contentDescription = contentDescription }
            .clip(CircleShape)
            .clickable(
                role = Role.Checkbox,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onToggle()
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clip(CircleShape)
                .background(bg)
                .border(
                    BorderStroke(1.25.dp, Color.White.copy(alpha = if (checked) 0.7f else 0.55f)),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun MediaPosterCard(
    item: MediaItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    width: Dp = 138.dp,
    showCountdown: Boolean = false
) {
    val colors = SequelTheme.colors
    val accent = item.type.accentColor(colors)

    Column(
        modifier = modifier
            .width(width)
            .clip(RoundedCornerShape(20.dp))
            .clickable(role = Role.Button, onClick = onClick),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .shadow(elevation = 10.dp, shape = RoundedCornerShape(20.dp))
                .clip(RoundedCornerShape(20.dp))
                .border(
                    BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                    RoundedCornerShape(20.dp)
                )
        ) {
            MediaArtworkImage(
                drawableRes = item.posterRes,
                remoteUrl = item.remotePosterUrl,
                contentDescription = item.title,
                modifier = Modifier.fillMaxSize()
            )
            // Subtle bottom gradient scrim for badge readability
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f))
                        )
                    )
            )
            if (showCountdown) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.92f))
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = DateUtils.formatCountdown(item.releaseDate),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        maxLines = 1
                    )
                }
            } else {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.55f))
                        .padding(horizontal = 7.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = Color(0xFFFBBF24),
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = String.format(java.util.Locale.US, "%.1f", item.rating),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleSmall,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (showCountdown) DateUtils.formatShortDate(item.releaseDate) else item.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
