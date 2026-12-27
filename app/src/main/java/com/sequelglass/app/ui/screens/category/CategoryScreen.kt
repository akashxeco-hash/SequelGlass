package com.sequelglass.app.ui.screens.category

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.sequelglass.app.core.designsystem.GlassPillButton
import com.sequelglass.app.core.designsystem.MediaArtworkImage
import com.sequelglass.app.core.designsystem.SequelTheme
import com.sequelglass.app.domain.model.Episode
import com.sequelglass.app.domain.model.MediaItem
import com.sequelglass.app.ui.components.CircularCheckButton
import com.sequelglass.app.ui.components.MediaPosterCard
import dev.chrisbanes.haze.HazeState

@Composable
fun CategoryScreen(
    viewModel: CategoryViewModel,
    listState: LazyListState,
    hazeState: HazeState,
    onBackClick: () -> Unit,
    onMediaClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = SequelTheme.colors
    val accent = state.type.accentColor(colors)

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        // Top header bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                GlassIconButton(
                    icon = Icons.Rounded.ArrowBackIosNew,
                    contentDescription = "Navigate back",
                    onClick = onBackClick,
                    hazeState = hazeState
                )
                Text(
                    text = state.type.displayName,
                    style = MaterialTheme.typography.headlineLarge,
                    color = colors.textPrimary
                )
            }
        }

        // Hero OUT NOW Carousel
        if (state.outNowHero.isNotEmpty()) {
            item {
                val pagerState = rememberPagerState(pageCount = { state.outNowHero.size })
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HorizontalPager(
                        state = pagerState,
                        contentPadding = PaddingValues(horizontal = 18.dp),
                        pageSpacing = 12.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) { page ->
                        val hero = state.outNowHero[page]
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(228.dp)
                                .shadow(16.dp, RoundedCornerShape(30.dp))
                                .clip(RoundedCornerShape(30.dp))
                                .border(
                                    BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                                    RoundedCornerShape(30.dp)
                                )
                                .clickable(role = Role.Button) { onMediaClick(hero.id) }
                        ) {
                            MediaArtworkImage(
                                drawableRes = hero.backdropRes,
                                remoteUrl = hero.remotePosterUrl,
                                contentDescription = hero.title,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                Color.Black.copy(alpha = 0.35f),
                                                Color.Black.copy(alpha = 0.88f)
                                            )
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(accent)
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "OUT NOW",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White
                                    )
                                }
                                Text(
                                    text = hero.title,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = hero.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }

                    if (state.outNowHero.size > 1) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            repeat(state.outNowHero.size) { index ->
                                val active = pagerState.currentPage == index
                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 3.dp)
                                        .height(6.dp)
                                        .width(if (active) 20.dp else 6.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (active) accent else colors.textTertiary.copy(alpha = 0.35f)
                                        )
                                )
                            }
                        }
                    }
                }
            }
        }

        // Horizontal pill filter bar
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.filters) { filter ->
                    GlassPillButton(
                        text = filter.label,
                        selected = state.selectedFilter == filter,
                        selectedColor = accent,
                        onClick = { viewModel.selectFilter(filter) },
                        hazeState = hazeState
                    )
                }
            }
        }

        // Watch Next horizontal scroll (Series episodes with quick-tap checkmark)
        if (state.watchNext.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Watch Next",
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.textPrimary,
                        modifier = Modifier.padding(horizontal = 18.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(state.watchNext, key = { it.second.id }) { (media, episode) ->
                            WatchNextEpisodeCard(
                                media = media,
                                episode = episode,
                                accentColor = accent,
                                onOpenDetail = { onMediaClick(media.id) },
                                onToggleWatched = {
                                    viewModel.markEpisodeWatched(episode.id, !episode.isWatched)
                                }
                            )
                        }
                    }
                }
            }
        }

        // Upcoming horizontal scroll with live countdowns
        if (state.upcoming.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Upcoming",
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.textPrimary,
                        modifier = Modifier.padding(horizontal = 18.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(state.upcoming, key = { it.id }) { item ->
                            MediaPosterCard(
                                item = item,
                                onClick = { onMediaClick(item.id) },
                                showCountdown = true
                            )
                        }
                    }
                }
            }
        }

        // Filtered Library Section
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = state.selectedFilter.label,
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.textPrimary,
                    modifier = Modifier.padding(horizontal = 18.dp)
                )
                if (state.filteredItems.isEmpty()) {
                    Text(
                        text = "Nothing in ${state.selectedFilter.label} yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                        modifier = Modifier.padding(horizontal = 18.dp)
                    )
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(state.filteredItems, key = { it.id }) { item ->
                            MediaPosterCard(
                                item = item,
                                onClick = { onMediaClick(item.id) },
                                width = 148.dp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WatchNextEpisodeCard(
    media: MediaItem,
    episode: Episode,
    accentColor: Color,
    onOpenDetail: () -> Unit,
    onToggleWatched: () -> Unit
) {
    val colors = SequelTheme.colors

    Column(
        modifier = Modifier
            .width(256.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(colors.surfaceCard)
            .border(
                BorderStroke(
                    1.dp,
                    Color.White.copy(alpha = if (colors.isDark) 0.14f else 0.85f)
                ),
                RoundedCornerShape(24.dp)
            )
            .clickable(role = Role.Button, onClick = onOpenDetail)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(142.dp)
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
        ) {
            MediaArtworkImage(
                drawableRes = episode.stillRes,
                contentDescription = "${media.title} ${episode.code}",
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f))
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.92f))
                    .padding(horizontal = 9.dp, vertical = 3.dp)
            ) {
                Text(
                    text = episode.code,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color.White
                )
            }
            CircularCheckButton(
                checked = episode.isWatched,
                accentColor = accentColor,
                contentDescription = "Mark ${episode.code} watched",
                onToggle = onToggleWatched,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(2.dp)
            )
        }
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = media.title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = episode.title,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
