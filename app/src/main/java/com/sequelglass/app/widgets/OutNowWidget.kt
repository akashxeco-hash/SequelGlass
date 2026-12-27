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
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.sequelglass.app.MainActivity
import com.sequelglass.app.data.mock.MockMediaData

/**
 * 4x2 Out Now Glance Widget — horizontal row of 4 newly released posters.
 */
class OutNowWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val outNow = MockMediaData.seedMediaItems()
            .filter { it.isOutNowHighlight }
            .take(4)

        provideContent {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .cornerRadius(26.dp)
                    .background(ColorProvider(Color(0xE8121422)))
                    .clickable(actionStartActivity<MainActivity>())
                    .padding(14.dp)
            ) {
                Text(
                    text = "OUT NOW",
                    style = TextStyle(
                        color = ColorProvider(Color(0xCCFFFFFF)),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = GlanceModifier.height(8.dp))
                Row(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .defaultWeight(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    outNow.forEachIndexed { idx, item ->
                        Image(
                            provider = ImageProvider(item.posterRes),
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            modifier = GlanceModifier
                                .defaultWeight()
                                .fillMaxHeight()
                                .cornerRadius(14.dp)
                        )
                        if (idx < outNow.lastIndex) {
                            Spacer(modifier = GlanceModifier.width(8.dp))
                        }
                    }
                }
            }
        }
    }
}

class OutNowWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = OutNowWidget()
}
