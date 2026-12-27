package com.sequelglass.app.ui.previews

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sequelglass.app.core.designsystem.AmbientGlassBackground
import com.sequelglass.app.core.designsystem.FloatingGlassNavBar
import com.sequelglass.app.core.designsystem.GlassIconButton
import com.sequelglass.app.core.designsystem.GlassNavTab
import com.sequelglass.app.core.designsystem.GlassPillButton
import com.sequelglass.app.core.designsystem.GlassSegmentedControl
import com.sequelglass.app.core.designsystem.LiquidGlassSurface
import com.sequelglass.app.core.designsystem.SequelGlassTheme
import com.sequelglass.app.core.designsystem.ThemeMode
import com.sequelglass.app.data.mock.MockMediaData
import com.sequelglass.app.ui.components.FannedPosterStack
import dev.chrisbanes.haze.HazeState

@Preview(name = "Liquid Glass Components - Dark", showBackground = true, widthDp = 390, heightDp = 640)
@Composable
private fun LiquidGlassDarkPreview() {
    SequelGlassTheme(themeMode = ThemeMode.DARK) {
        val haze = remember { HazeState() }
        val sampleMovies = MockMediaData.seedMediaItems().take(3)
        AmbientGlassBackground(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Text("Saved", style = MaterialTheme.typography.displayLarge)
                GlassIconButton(
                    icon = Icons.Rounded.Settings,
                    contentDescription = "Settings",
                    onClick = {}
                )
                LiquidGlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Movies", style = MaterialTheme.typography.headlineMedium)
                            GlassPillButton(
                                text = "Watchlist",
                                selected = true,
                                leadingIcon = Icons.Rounded.Bookmark,
                                onClick = {}
                            )
                        }
                        FannedPosterStack(
                            items = sampleMovies,
                            modifier = Modifier.align(Alignment.CenterEnd)
                        )
                    }
                }
                GlassSegmentedControl(
                    options = listOf("Details", "Episodes"),
                    selectedIndex = 0,
                    onSelect = {}
                )
            }
            FloatingGlassNavBar(
                currentTab = GlassNavTab.SAVED,
                onTabSelected = {},
                onSearchClick = {},
                hazeState = haze,
                isCompact = false,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

@Preview(name = "Liquid Glass Components - Light", showBackground = true, widthDp = 390, heightDp = 640)
@Composable
private fun LiquidGlassLightPreview() {
    SequelGlassTheme(themeMode = ThemeMode.LIGHT) {
        val haze = remember { HazeState() }
        AmbientGlassBackground(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Text("Saved", style = MaterialTheme.typography.displayLarge)
                GlassSegmentedControl(
                    options = listOf("Details", "Episodes"),
                    selectedIndex = 1,
                    onSelect = {}
                )
            }
            FloatingGlassNavBar(
                currentTab = GlassNavTab.SAVED,
                onTabSelected = {},
                onSearchClick = {},
                hazeState = haze,
                isCompact = false,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}
