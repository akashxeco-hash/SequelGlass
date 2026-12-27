package com.sequelglass.app.core.designsystem

import android.graphics.BitmapFactory
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.palette.graphics.Palette
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Loads media artwork cleanly: uses Coil for remote URLs when provided,
 * and falls back seamlessly to high-resolution bundled local drawables so
 * previews and offline usage always look sharp.
 */
@Composable
fun MediaArtworkImage(
    @DrawableRes drawableRes: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    remoteUrl: String? = null,
    contentScale: ContentScale = ContentScale.Crop,
    fallbackGradient: List<Color> = listOf(Color(0xFF1F2438), Color(0xFF10131F))
) {
    if (!remoteUrl.isNullOrBlank()) {
        AsyncImage(
            model = remoteUrl,
            contentDescription = contentDescription,
            placeholder = painterResource(id = drawableRes),
            error = painterResource(id = drawableRes),
            contentScale = contentScale,
            modifier = modifier.background(Brush.verticalGradient(fallbackGradient))
        )
    } else if (drawableRes != 0) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier.background(Brush.verticalGradient(fallbackGradient))
        )
    } else {
        Box(modifier = modifier.background(Brush.verticalGradient(fallbackGradient)))
    }
}

/**
 * Extracts a rich, dark-adapted dominant color from a poster/backdrop drawable
 * using the AndroidX Palette API for Media Detail dynamic gradients.
 */
@Composable
fun rememberDominantDarkColor(
    @DrawableRes drawableRes: Int,
    fallback: Color = Color(0xFF141322)
): Color {
    val context = LocalContext.current
    var extracted by remember(drawableRes) { mutableStateOf(fallback) }

    LaunchedEffect(drawableRes) {
        if (drawableRes == 0) return@LaunchedEffect
        val color = withContext(Dispatchers.Default) {
            runCatching {
                val options = BitmapFactory.Options().apply { inSampleSize = 4 }
                val bmp = BitmapFactory.decodeResource(context.resources, drawableRes, options)
                    ?: return@runCatching fallback
                val palette = Palette.from(bmp).generate()
                val rawInt = palette.getDarkVibrantColor(
                    palette.getDarkMutedColor(
                        palette.getDominantColor(0xFF141322.toInt())
                    )
                )
                bmp.recycle()
                val c = Color(rawInt)
                // Darken slightly so white text always meets >= 4.5:1 WCAG contrast
                Color(
                    red = (c.red * 0.62f).coerceIn(0.03f, 0.36f),
                    green = (c.green * 0.62f).coerceIn(0.03f, 0.36f),
                    blue = (c.blue * 0.62f).coerceIn(0.05f, 0.42f),
                    alpha = 1f
                )
            }.getOrDefault(fallback)
        }
        extracted = color
    }

    return extracted
}
