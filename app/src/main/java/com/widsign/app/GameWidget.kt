package com.widsign.app

import android.content.Context
import android.net.Uri
import androidx.compose.ui.graphics.Color
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.clickable
import androidx.glance.action.actionStartActivity
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.*
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import androidx.glance.unit.dp
import androidx.glance.unit.sp

class GameWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val prefs = context.getSharedPreferences("widsign", Context.MODE_PRIVATE)
        val name = prefs.getString("name", "اسم اللعبة") ?: "اسم اللعبة"
        val region = prefs.getString("region", "المنطقة الحالية") ?: "المنطقة الحالية"
        val progress = prefs.getInt("progress", 0)
        val cover = prefs.getString("cover", "") ?: ""
        val design = prefs.getInt("design", 0)

        provideContent {
            val radius = if (design == 0) 42.dp else 34.dp
            Row(
                modifier = GlanceModifier.fillMaxWidth().height(if (design == 0) 150.dp else 116.dp)
                    .background(ColorProvider(Color(0xFFF5F5F5)))
                    .cornerRadius(radius)
                    .padding(horizontal = 18.dp, vertical = 14.dp)
                    .clickable(actionStartActivity(android.content.ComponentName(context, MainActivity::class.java))),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = GlanceModifier.defaultWeight(), verticalAlignment = Alignment.CenterVertically) {
                    Text(name, style = TextStyle(color = ColorProvider(Color(0xFF171717)), fontSize = if (design == 0) 22.sp else 17.sp))
                    Text("$progress%", style = TextStyle(color = ColorProvider(Color(0xFF333333)), fontSize = if (design == 0) 30.sp else 24.sp))
                    Text(region, style = TextStyle(color = ColorProvider(Color(0xFF777777)), fontSize = 12.sp))
                }
                Spacer(GlanceModifier.width(12.dp))
                if (cover.isNotBlank()) {
                    Image(
                        provider = ImageProvider(Uri.parse(cover)),
                        contentDescription = "Game cover",
                        modifier = GlanceModifier.size(if (design == 0) 92.dp else 72.dp).cornerRadius(22.dp)
                    )
                } else {
                    Box(
                        modifier = GlanceModifier.size(if (design == 0) 92.dp else 72.dp)
                            .background(ColorProvider(Color.White)).cornerRadius(22.dp)
                    ) {}
                }
            }
        }
    }
}

class GameWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = GameWidget()
}
