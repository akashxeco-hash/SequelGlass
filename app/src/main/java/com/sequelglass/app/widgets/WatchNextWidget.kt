package com.sequelglass.app.widgets

import android.content.Context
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
import com.sequelglass.app.data.mock.MockMediaData

/**
 * 2x2 Watch Next Episode Glance Widget — displays the next unwatched episode thumbnail and `S1 E9` label.
 */
class WatchNextWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val nextEpisode = MockMediaData.seedEpisodes().firstOrNull { !it.isWatched }
            ?: MockMediaData.seedEpisodes().first()
        val series = MockMediaData.seedMediaItems().find { it.id == nextEpisode.mediaId }

        provideContent {
            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .cornerRadius(26.dp)
                    .clickable(actionStartActivity<MainActivity>()),
                contentAlignment = Alignment.BottomStart
            ) {
                Image(
                    provider = ImageProvider(nextEpisode.stillRes),
                    contentDescription = nextEpisode.title,
                    contentScale = ContentScale.Crop,
                    modifier = GlanceModifier.fillMaxSize()
                )
                Box(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .background(ColorProvider(Color(0x990A0816)))
                ) {}
                Column(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {
                    Text(
                        text = nextEpisode.code,
                        style = TextStyle(
                            color = ColorProvider(Color(0xFFD896FF)),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = series?.title ?: "Up Next",
                        style = TextStyle(
                            color = ColorProvider(Color.White),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                    Text(
                        text = nextEpisode.title,
                        style = TextStyle(
                            color = ColorProvider(Color(0xCCFFFFFF)),
                            fontSize = 11.sp
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

class WatchNextWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = WatchNextWidget()
}
