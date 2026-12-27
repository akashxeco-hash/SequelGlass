package com.sequelglass.app.ui.screens.detail

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Theaters
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sequelglass.app.core.designsystem.GlassIconButton
import com.sequelglass.app.core.designsystem.GlassSegmentedControl
import com.sequelglass.app.core.designsystem.LiquidGlassSurface
import com.sequelglass.app.core.designsystem.MediaArtworkImage
import com.sequelglass.app.core.designsystem.SequelTheme
import com.sequelglass.app.core.designsystem.rememberDominantDarkColor
import com.sequelglass.app.core.util.DateUtils
import com.sequelglass.app.domain.model.CastMember
import com.sequelglass.app.domain.model.Episode
import com.sequelglass.app.domain.model.MediaItem
import com.sequelglass.app.domain.model.TrackingStatus
import com.sequelglass.app.domain.model.TrailerExtra
import com.sequelglass.app.ui.components.CircularCheckButton
import com.sequelglass.app.ui.components.MediaTypeTag
import com.sequelglass.app.ui.components.WatchProviderBadge
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MediaDetailScreen(
    viewModel: MediaDetailViewModel,
    onBackClick: () -> Unit,
    onPersonClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val item by viewModel.mediaItem.collectAsStateWithLifecycle()
    val media = item ?: return
    val colors = SequelTheme.colors
    val accent = media.type.accentColor(colors)

    // Extract dominant dark backdrop color via Palette API
    val rawDominant = rememberDominantDarkColor(drawableRes = media.backdropRes)
    val dominantBg by animateColorAsState(targetValue = rawDominant, label = "detailDominantBg")
    val detailHaze = remember { HazeState() }

    var selectedTab by remember { mutableIntStateOf(0) }
    var synopsisExpanded by remember { mutableStateOf(false) }
    var statusMenuExpanded by remember { mutableStateOf(false) }
    var moreMenuExpanded by remember { mutableStateOf(false) }

    val segments = remember(media.episodes.isNotEmpty()) {
        if (media.episodes.isNotEmpty()) listOf("Details", "Episodes") else listOf("Details")
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0f to dominantBg,
                        0.55f to dominantBg.copy(alpha = 0.94f),
                        1f to Color(0xFF07080D)
                    )
                )
            )
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = detailHaze),
            contentPadding = PaddingValues(bottom = 52.dp)
        ) {
            // Full-bleed Hero Artwork fading seamlessly into extracted dark gradient
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(455.dp)
                ) {
                    MediaArtworkImage(
                        drawableRes = media.backdropRes,
                        remoteUrl = media.remotePosterUrl,
                        contentDescription = media.title,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colorStops = arrayOf(
                                        0f to Color.Black.copy(alpha = 0.35f),
                                        0.38f to Color.Transparent,
                                        0.72f to dominantBg.copy(alpha = 0.85f),
                                        1f to dominantBg
                                    )
                                )
                            )
                    )

                    // Bottom hero metadata overlay
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MediaTypeTag(type = media.type)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color.White.copy(alpha = 0.16f))
                                    .border(0.5.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = media.contentRating,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White
                                )
                            }
                            if (media.statusBadge.isNotBlank()) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(accent.copy(alpha = 0.25f))
                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = media.statusBadge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        Text(
                            text = media.title,
                            style = MaterialTheme.typography.displayLarge,
                            color = Color.White
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = Color(0xFFFBBF24),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = String.format(Locale.US, "%.1f", media.rating),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White
                                )
                            }
                            Text("•", color = Color.White.copy(alpha = 0.5f))
                            Text(
                                text = DateUtils.formatShortDate(media.releaseDate),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            if (media.runtimeOrLength.isNotBlank()) {
                                Text("•", color = Color.White.copy(alpha = 0.5f))
                                Text(
                                    text = media.runtimeOrLength,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.85f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            media.genres.forEach { genre ->
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.12f))
                                        .border(0.5.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = genre,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White.copy(alpha = 0.92f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Primary Tracking Status Pill Dropdown + Notification Bell
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        LiquidGlassSurface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .clip(CircleShape)
                                .clickable(role = Role.DropdownList) { statusMenuExpanded = true },
                            shape = CircleShape,
                            tintColor = accent,
                            elevation = 14.dp,
                            specularStrength = 0.85f
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(accent.copy(alpha = 0.82f))
                                    .padding(horizontal = 20.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (media.isSaved) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                    Text(
                                        text = media.trackingStatus.displayFor(media.type),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = "Change tracking status",
                                    tint = Color.White
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = statusMenuExpanded,
                            onDismissRequest = { statusMenuExpanded = false }
                        ) {
                            TrackingStatus.entries.forEach { status ->
                                DropdownMenuItem(
                                    text = { Text(status.displayFor(media.type)) },
                                    leadingIcon = {
                                        if (media.trackingStatus == status) {
                                            Icon(Icons.Rounded.Check, contentDescription = null, tint = accent)
                                        }
                                    },
                                    onClick = {
                                        viewModel.setTrackingStatus(status)
                                        statusMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    GlassIconButton(
                        icon = if (media.notifyOnRelease) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
                        contentDescription = "Toggle release day notification",
                        onClick = { viewModel.toggleReleaseNotification(!media.notifyOnRelease) },
                        size = 52.dp,
                        tint = Color.White,
                        containerTint = if (media.notifyOnRelease) accent.copy(alpha = 0.45f) else Color(0xFF1A1E2E)
                    )
                }
            }

            // Where to Watch / Platforms
            if (media.providers.isNotEmpty()) {
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Where to Watch",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(media.providers, key = { it.id }) { provider ->
                                WatchProviderBadge(provider = provider)
                            }
                        }
                    }
                }
            }

            // Liquid Glass Segmented Control (Details / Episodes)
            if (segments.size > 1) {
                item {
                    Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
                        GlassSegmentedControl(
                            options = segments,
                            selectedIndex = selectedTab,
                            onSelect = { selectedTab = it }
                        )
                    }
                }
            } else {
                item { Spacer(modifier = Modifier.height(10.dp)) }
            }

            if (selectedTab == 0) {
                // Expandable Synopsis Card
                item {
                    LiquidGlassSurface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .animateContentSize()
                            .clip(RoundedCornerShape(24.dp))
                            .clickable(role = Role.Button) { synopsisExpanded = !synopsisExpanded },
                        shape = RoundedCornerShape(24.dp),
                        tintColor = Color(0xFF141826),
                        elevation = 8.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Synopsis",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                            Text(
                                text = media.synopsis,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.84f),
                                maxLines = if (synopsisExpanded) Int.MAX_VALUE else 3,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (synopsisExpanded) "Show less" else "Read more",
                                style = MaterialTheme.typography.labelMedium,
                                color = accent
                            )
                        }
                    }
                }

                // Post-Credits / Bonus Scene Indicator
                if (media.hasPostCreditsScene) {
                    item {
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0xFFFBBF24).copy(alpha = 0.14f))
                                .border(1.dp, Color(0xFFFBBF24).copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Theaters,
                                contentDescription = null,
                                tint = Color(0xFFFBBF24),
                                modifier = Modifier.size(22.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Post-Credits Scene Included",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color(0xFFFDE68A)
                                )
                                Text(
                                    text = media.postCreditsNote ?: "Stay after the credits roll for bonus footage.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }

                // Extras (YouTube Trailer Thumbnails)
                if (media.extras.isNotEmpty()) {
                    item {
                        Column(
                            modifier = Modifier.padding(top = 24.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Extras & Trailers",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 20.dp)
                            )
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 20.dp),
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                items(media.extras, key = { it.id }) { extra ->
                                    TrailerThumbnailCard(extra = extra)
                                }
                            }
                        }
                    }
                }

                // Cast & Crew Horizontal Carousel
                if (media.cast.isNotEmpty()) {
                    item {
                        Column(
                            modifier = Modifier.padding(top = 24.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Cast & Crew",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 20.dp)
                            )
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 20.dp),
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                items(media.cast, key = { "${it.personId}_${it.role}" }) { member ->
                                    CastMemberCard(
                                        member = member,
                                        onClick = { onPersonClick(member.personId) }
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // Episodes Tab
                items(media.episodes, key = { it.id }) { ep ->
                    EpisodeRowCard(
                        episode = ep,
                        accentColor = accent,
                        onToggleWatched = {
                            viewModel.toggleEpisodeWatched(ep.id, !ep.isWatched)
                        }
                    )
                }
            }

            item { Spacer(modifier = Modifier.navigationBarsPadding()) }
        }

        // Floating Circular Liquid Glass Back (<) & More (...) buttons at top
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassIconButton(
                icon = Icons.Rounded.ArrowBackIosNew,
                contentDescription = "Navigate back",
                onClick = onBackClick,
                hazeState = detailHaze,
                tint = Color.White,
                containerTint = Color(0xFF141724)
            )
            Box {
                GlassIconButton(
                    icon = Icons.Rounded.MoreHoriz,
                    contentDescription = "More options",
                    onClick = { moreMenuExpanded = true },
                    hazeState = detailHaze,
                    tint = Color.White,
                    containerTint = Color(0xFF141724)
                )
                DropdownMenu(
                    expanded = moreMenuExpanded,
                    onDismissRequest = { moreMenuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text(if (media.notifyOnRelease) "Mute release alerts" else "Enable release alerts") },
                        onClick = {
                            viewModel.toggleReleaseNotification(!media.notifyOnRelease)
                            moreMenuExpanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Remove from Saved") },
                        onClick = {
                            viewModel.setTrackingStatus(TrackingStatus.NOT_SAVED)
                            moreMenuExpanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun TrailerThumbnailCard(extra: TrailerExtra) {
    Column(
        modifier = Modifier.width(232.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
                .shadow(10.dp, RoundedCornerShape(20.dp))
                .clip(RoundedCornerShape(20.dp))
                .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(20.dp))
        ) {
            MediaArtworkImage(
                drawableRes = extra.thumbnailRes,
                contentDescription = extra.title,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.25f))
            )
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .align(Alignment.Center)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.24f))
                    .border(1.dp, Color.White.copy(alpha = 0.72f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "Play trailer",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.65f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = extra.duration,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White
                )
            }
        }
        Text(
            text = extra.title,
            style = MaterialTheme.typography.titleSmall,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CastMemberCard(
    member: CastMember,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(108.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(role = Role.Button, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(width = 104.dp, height = 132.dp)
                .shadow(10.dp, RoundedCornerShape(22.dp))
                .clip(RoundedCornerShape(22.dp))
                .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(22.dp))
        ) {
            MediaArtworkImage(
                drawableRes = member.portraitRes,
                contentDescription = member.name,
                modifier = Modifier.fillMaxSize()
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = member.name,
                style = MaterialTheme.typography.titleSmall,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = member.role,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.68f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun EpisodeRowCard(
    episode: Episode,
    accentColor: Color,
    onToggleWatched: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Color.White.copy(alpha = 0.07f))
            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(22.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(width = 106.dp, height = 66.dp)
                .clip(RoundedCornerShape(14.dp))
        ) {
            MediaArtworkImage(
                drawableRes = episode.stillRes,
                contentDescription = episode.title,
                modifier = Modifier.fillMaxSize()
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = "${episode.code} · ${episode.runtimeMinutes}m",
                style = MaterialTheme.typography.labelSmall,
                color = accentColor
            )
            Text(
                text = episode.title,
                style = MaterialTheme.typography.titleSmall,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = episode.overview,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.72f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        CircularCheckButton(
            checked = episode.isWatched,
            accentColor = accentColor,
            contentDescription = "Mark ${episode.code} watched",
            onToggle = onToggleWatched
        )
    }
}
