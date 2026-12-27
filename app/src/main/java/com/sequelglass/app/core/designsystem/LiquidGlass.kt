package com.sequelglass.app.core.designsystem

import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CollectionsBookmark
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

/**
 * Custom AGSL specular sheen & subtle refraction caustic overlay (API 33+).
 * Adds an optical iOS 26 Liquid Glass highlight across the upper-left rim
 * and gentle iridescent dispersion along the bottom edge.
 */
private const val LIQUID_GLASS_SHEEN_AGSL = """
    uniform float2 resolution;
    uniform float darkMode;
    uniform float strength;

    half4 main(float2 fragCoord) {
        float2 uv = fragCoord / max(resolution, float2(1.0));
        // Diagonal specular highlight band
        float diag = (uv.x * 0.65 + uv.y * 0.35);
        float glint = smoothstep(0.0, 0.38, 1.0 - abs(diag - 0.16) * 2.2);
        // Subtle top lip brightness
        float topRim = pow(1.0 - uv.y, 4.0);
        // Soft chromatic edge refraction tint near bottom rim
        float botRim = pow(uv.y, 5.0);
        float3 tintDark = float3(0.76, 0.86, 1.0);
        float3 tintLight = float3(1.0, 1.0, 1.0);
        float3 baseCol = mix(tintLight, tintDark, darkMode);

        float alphaTop = (topRim * 0.24 + glint * 0.08) * strength;
        float3 caustic = mix(float3(0.78, 0.65, 1.0), float3(0.55, 0.88, 1.0), uv.x);
        float alphaBot = botRim * 0.07 * strength;

        float3 finalCol = baseCol * alphaTop + caustic * alphaBot;
        float finalAlpha = clamp(alphaTop + alphaBot, 0.0, 0.35);
        return half4(finalCol, finalAlpha);
    }
"""

/**
 * Core iOS 26 Liquid Glass surface for Android Jetpack Compose.
 *
 * Combines:
 * - Chris Banes' Haze library real-time backdrop blur (RenderEffect on API 31+, smooth scrim fallback below)
 * - Optional AGSL RuntimeShader specular/caustic overlay (API 33+)
 * - Layered translucent gradient fills
 * - 1.dp specular white-to-edge border mimicking refractive glass thickness
 */
@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(28.dp),
    hazeState: HazeState? = null,
    tintColor: Color? = null,
    blurRadius: Dp = 24.dp,
    elevation: Dp = 14.dp,
    borderWidth: Dp = 1.dp,
    specularStrength: Float = 1f,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = SequelTheme.colors
    val baseTint = tintColor ?: if (colors.isDark) Color(0xFF1A1E2E) else Color(0xFFFFFFFF)
    val glassAlpha = if (colors.isDark) 0.42f else 0.68f

    val hazeModifier = if (hazeState != null) {
        Modifier.hazeEffect(
            state = hazeState,
            style = HazeStyle(
                backgroundColor = baseTint.copy(alpha = if (colors.isDark) 0.55f else 0.72f),
                tint = HazeTint(baseTint.copy(alpha = glassAlpha)),
                blurRadius = blurRadius,
                noiseFactor = if (colors.isDark) 0.04f else 0.02f
            )
        )
    } else {
        Modifier.background(
            Brush.verticalGradient(
                colors = listOf(
                    colors.glassFillTop.copy(alpha = if (colors.isDark) 0.24f else 0.88f),
                    colors.glassFillBottom.copy(alpha = if (colors.isDark) 0.36f else 0.74f)
                )
            )
        )
    }

    val borderBrush = Brush.linearGradient(
        colors = listOf(
            colors.glassBorderHighlight,
            colors.glassBorderEdge,
            Color.White.copy(alpha = if (colors.isDark) 0.16f else 0.45f),
            colors.glassBorderHighlight.copy(alpha = if (colors.isDark) 0.48f else 0.85f)
        ),
        start = Offset.Zero,
        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
    )

    val sheenShader = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            runCatching { RuntimeShader(LIQUID_GLASS_SHEEN_AGSL) }.getOrNull()
        } else {
            null
        }
    }

    Box(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = colors.glassShadow,
                spotColor = colors.glassShadow
            )
            .clip(shape)
            .then(hazeModifier)
            .drawBehind {
                // Soft inner glass sheen gradient
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = (if (colors.isDark) 0.14f else 0.42f) * specularStrength),
                            Color.Transparent,
                            Color.White.copy(alpha = (if (colors.isDark) 0.05f else 0.16f) * specularStrength)
                        )
                    )
                )
                // AGSL specular refraction highlight on Android 13+ (API 33+)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && sheenShader != null) {
                    sheenShader.setFloatUniform("resolution", size.width, size.height)
                    sheenShader.setFloatUniform("darkMode", if (colors.isDark) 1f else 0f)
                    sheenShader.setFloatUniform("strength", specularStrength)
                    drawRect(brush = ShaderBrush(sheenShader))
                }
            }
            .border(BorderStroke(borderWidth, borderBrush), shape),
        content = content
    )
}

/**
 * Floating circular Liquid Glass icon button (Back, More, Settings, Search).
 * Maintains a minimum 48.dp touch target for Android accessibility compliance.
 */
@Composable
fun GlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null,
    size: Dp = 48.dp,
    iconSize: Dp = 22.dp,
    tint: Color = SequelTheme.colors.textPrimary,
    containerTint: Color? = null,
    elevation: Dp = 12.dp
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }

    LiquidGlassSurface(
        modifier = modifier
            .size(size)
            .semantics { this.contentDescription = contentDescription }
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true),
                role = Role.Button,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            ),
        shape = CircleShape,
        hazeState = hazeState,
        tintColor = containerTint,
        elevation = elevation
    ) {
        Box(
            modifier = Modifier.matchParentSize(),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

/**
 * Pill-shaped Liquid Glass button used for filters and secondary actions.
 */
@Composable
fun GlassPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    selectedColor: Color = SequelTheme.colors.accent,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    hazeState: HazeState? = null
) {
    val colors = SequelTheme.colors
    val haptic = LocalHapticFeedback.current
    val bgTint by animateColorAsState(
        targetValue = if (selected) selectedColor else if (colors.isDark) Color(0xFF1D2030) else Color.White,
        label = "pillTint"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) Color.White else colors.textPrimary,
        label = "pillContent"
    )

    LiquidGlassSurface(
        modifier = modifier
            .height(44.dp)
            .clip(CircleShape)
            .clickable(
                role = Role.Button,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            ),
        shape = CircleShape,
        hazeState = if (selected) null else hazeState,
        tintColor = bgTint,
        elevation = if (selected) 8.dp else 6.dp,
        specularStrength = if (selected) 0.7f else 1f
    ) {
        Row(
            modifier = Modifier
                .fillMaxHeight()
                .background(if (selected) selectedColor.copy(alpha = 0.88f) else Color.Transparent)
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(17.dp)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
                maxLines = 1
            )
            if (trailingIcon != null) {
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

/**
 * Liquid Glass segmented control (e.g., Details / Episodes on Media Detail screen).
 */
@Composable
fun GlassSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null
) {
    val colors = SequelTheme.colors
    val haptic = LocalHapticFeedback.current

    LiquidGlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp),
        shape = CircleShape,
        hazeState = hazeState,
        elevation = 8.dp,
        specularStrength = 0.9f
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            options.forEachIndexed { index, label ->
                val isSelected = index == selectedIndex
                val bgAlpha by animateFloatAsState(
                    targetValue = if (isSelected) 1f else 0f,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "segAlpha"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(
                            if (colors.isDark) {
                                Color.White.copy(alpha = 0.18f * bgAlpha)
                            } else {
                                Color.White.copy(alpha = 0.95f * bgAlpha)
                            }
                        )
                        .drawBehind {
                            if (bgAlpha > 0.05f) {
                                drawRoundRect(
                                    color = Color.White.copy(alpha = (if (colors.isDark) 0.25f else 0.9f) * bgAlpha),
                                    cornerRadius = CornerRadius(size.height / 2f),
                                    size = Size(size.width, size.height),
                                    style = Stroke(width = 1.dp.toPx())
                                )
                            }
                        }
                        .clickable(
                            role = Role.Tab,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelect(index)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (isSelected) colors.textPrimary else colors.textSecondary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

enum class GlassNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    SAVED("saved", "Saved", Icons.Rounded.Bookmark, Icons.Outlined.BookmarkBorder),
    COLLECTIONS("collections", "Collections", Icons.Rounded.CollectionsBookmark, Icons.Outlined.CollectionsBookmark)
}

/**
 * Floating iOS 26 Liquid Glass navigation bar:
 * - Pill-shaped translucent bar containing `Saved` and `Collections`
 * - Separate floating circular `Search` glass button on the right
 * - Blurs scrolling content underneath via Haze
 * - Subtly shrinks & adapts when scrolled down
 */
@Composable
fun FloatingGlassNavBar(
    currentTab: GlassNavTab?,
    onTabSelected: (GlassNavTab) -> Unit,
    onSearchClick: () -> Unit,
    hazeState: HazeState,
    isCompact: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = SequelTheme.colors
    val haptic = LocalHapticFeedback.current

    val scale by animateFloatAsState(
        targetValue = if (isCompact) 0.92f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "navScale"
    )
    val verticalShift by animateDpAsState(
        targetValue = if (isCompact) 6.dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "navShift"
    )
    val barHeight by animateDpAsState(
        targetValue = if (isCompact) 58.dp else 66.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "navHeight"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp)
            .offset(y = verticalShift)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Floating pill tab container
        LiquidGlassSurface(
            modifier = Modifier
                .weight(1f)
                .height(barHeight),
            shape = CircleShape,
            hazeState = hazeState,
            blurRadius = 28.dp,
            elevation = 20.dp,
            specularStrength = 1.15f
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .padding(horizontal = 6.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                GlassNavTab.entries.forEach { tab ->
                    val selected = currentTab == tab
                    val activePillColor = if (colors.isDark) {
                        Color.White.copy(alpha = 0.16f)
                    } else {
                        Color.White.copy(alpha = 0.92f)
                    }
                    val iconTint by animateColorAsState(
                        targetValue = if (selected) colors.textPrimary else colors.textSecondary,
                        label = "tabIconTint"
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(if (selected) activePillColor else Color.Transparent)
                            .then(
                                if (selected) {
                                    Modifier.border(
                                        BorderStroke(
                                            0.75.dp,
                                            Color.White.copy(alpha = if (colors.isDark) 0.28f else 0.95f)
                                        ),
                                        CircleShape
                                    )
                                } else {
                                    Modifier
                                }
                            )
                            .clickable(
                                role = Role.Tab,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onTabSelected(tab)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.label,
                                tint = iconTint,
                                modifier = Modifier.size(21.dp)
                            )
                            if (!isCompact || selected) {
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = iconTint,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Separate floating circular Search glass button on the right
        GlassIconButton(
            icon = Icons.Rounded.Search,
            contentDescription = "Search movies, series, games, and books",
            onClick = onSearchClick,
            hazeState = hazeState,
            size = barHeight,
            iconSize = 25.dp,
            elevation = 20.dp
        )
    }
}

/**
 * Reusable ambient light/dark gradient canvas background so Liquid Glass surfaces
 * have soft depth and subtle color refraction even in empty areas.
 */
@Composable
fun AmbientGlassBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = SequelTheme.colors
    Box(
        modifier = modifier.background(
            Brush.verticalGradient(
                colorStops = arrayOf(
                    0f to colors.backgroundAmbientTop,
                    0.35f to colors.background,
                    0.75f to colors.background,
                    1f to colors.backgroundAmbientBottom
                )
            )
        ),
        content = content
    )
}
