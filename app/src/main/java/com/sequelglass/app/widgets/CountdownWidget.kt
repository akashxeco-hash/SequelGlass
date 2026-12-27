package com.sequelglass.app.widgets

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.sequelglass.app.MainActivity
import com.sequelglass.app.core.util.DateUtils
import com.sequelglass.app.data.mock.MockMediaData

/**
 * 2x2 Countdown Glance Widget — full-bleed artwork with large bold remaining days.
 */
class CountdownWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val upcoming = MockMediaData.seedMediaItems()
            .filter { it.isUpcoming }
            .minByOrNull { it.releaseDate }
            ?: MockMediaData.seedMediaItems().first()

        val daysLeft = DateUtils.daysUntil(upcoming.releaseDate).coerceAtLeast(0)

        provideContent {
            CountdownContent(
                title = upcoming.title,
                dateText = DateUtils.formatShortDate(upcoming.releaseDate),
                daysText = "$daysLeft days",
                posterRes = upcoming.posterRes,
                isWide = false
            )
        }
    }
}

/**
 * 4x2 Wide Countdown Glance Widget — expansive full-bleed artwork + countdown.
 */
class CountdownWideWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val upcoming = MockMediaData.seedMediaItems()
            .filter { it.isUpcoming }
            .sortedBy { it.releaseDate }
            .getOrElse(1) { MockMediaData.seedMediaItems().first() }

        val daysLeft = DateUtils.daysUntil(upcoming.releaseDate).coerceAtLeast(0)

        provideContent {
            CountdownContent(
                title = upcoming.title,
                dateText = "${upcoming.type.badgeLabel} · ${DateUtils.formatShortDate(upcoming.releaseDate)}",
                daysText = "$daysLeft days",
                posterRes = upcoming.backdropRes,
                isWide = true
            )
        }
    }
}

@Composable
private fun CountdownContent(
    title: String,
    dateText: String,
    daysText: String,
    posterRes: Int,
    isWide: Boolean
) {
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(26.dp)
            .clickable(actionStartActivity<MainActivity>()),
        contentAlignment = Alignment.BottomStart
    ) {
        Image(
            provider = ImageProvider(posterRes),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = GlanceModifier.fillMaxSize()
        )
        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(ColorProvider(Color(0x88080A12)))
        ) {}
        Column(
            modifier = GlanceModifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = daysText,
                style = TextStyle(
                    color = ColorProvider(Color.White),
                    fontSize = if (isWide) 34.sp else 28.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = title,
                style = TextStyle(
                    color = ColorProvider(Color.White),
                    fontSize = if (isWide) 16.sp else 14.sp,
                    fontWeight = FontWeight.Medium
                ),
                maxLines = 1
            )
            Text(
                text = dateText,
                style = TextStyle(
                    color = ColorProvider(Color(0xCCFFFFFF)),
                    fontSize = 11.sp
                ),
                maxLines = 1
            )
        }
    }
}

class CountdownWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CountdownWidget()
}

class CountdownWideWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CountdownWideWidget()
}
