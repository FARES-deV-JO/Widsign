package com.widsign.app

import android.content.Context
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.launch
import coil.compose.AsyncImage

private val Ink = Color(0xFF171717)
private val Soft = Color(0xFFF6F6F6)
private val GlassBorder = Color(0xFFFFFFFF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { WidsignScreen() }
    }
}

@Composable
fun WidsignScreen() {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val prefs = remember { context.getSharedPreferences("widsign", Context.MODE_PRIVATE) }
    var design by remember { mutableIntStateOf(prefs.getInt("design", 0)) }
    var gameName by remember { mutableStateOf(prefs.getString("name", "") ?: "") }
    var region by remember { mutableStateOf(prefs.getString("region", "") ?: "") }
    var progress by remember { mutableFloatStateOf(prefs.getInt("progress", 0).toFloat()) }
    var cover by remember { mutableStateOf(prefs.getString("cover", "") ?: "") }
    var saved by remember { mutableStateOf(false) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {}
            cover = uri.toString()
            saved = false
        }
    }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Ink, onPrimary = Color.White, background = Color.White,
            surface = Color.White, onSurface = Ink
        )
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = Color.White) {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(12.dp))
                Text("widsign", fontSize = 34.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-1.5).sp)
                Text("Your game. Your progress.", color = Color.Gray, fontSize = 13.sp)
                Spacer(Modifier.height(34.dp))

                Text("اختر تصميم الويدجت", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(16.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    WidgetPreview(0, design == 0, Modifier.weight(1f)) { design = 0; saved = false }
                    WidgetPreview(1, design == 1, Modifier.weight(1f)) { design = 1; saved = false }
                }

                Spacer(Modifier.height(30.dp))
                Text("بيانات اللعبة", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(14.dp))

                GlassPanel {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(94.dp).clip(RoundedCornerShape(22.dp))
                                .background(Brush.linearGradient(listOf(Color(0xFFF2F2F2), Color.White)))
                                .border(1.dp, Color.White, RoundedCornerShape(22.dp))
                                .clickable { imagePicker.launch(arrayOf("image/*")) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (cover.isNotBlank()) {
                                AsyncImage(
                                    model = Uri.parse(cover), contentDescription = "Game cover",
                                    modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop
                                )
                            } else {
                                Text("+", fontSize = 34.sp, color = Color.LightGray)
                            }
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text("صورة اللعبة", fontWeight = FontWeight.SemiBold)
                            Text("اضغط لاختيار الغلاف", color = Color.Gray, fontSize = 12.sp)
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = { imagePicker.launch(arrayOf("image/*")) },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                            ) { Text("اختيار صورة") }
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                    CleanField("اسم اللعبة", gameName) { gameName = it; saved = false }
                    Spacer(Modifier.height(12.dp))
                    CleanField("المنطقة الحالية", region) { region = it; saved = false }
                    Spacer(Modifier.height(20.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("التقدم", fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.weight(1f))
                        Text("${progress.toInt()}%", fontSize = 23.sp, fontWeight = FontWeight.Medium)
                    }
                    Slider(
                        value = progress, onValueChange = { progress = it; saved = false },
                        valueRange = 0f..100f, colors = SliderDefaults.colors(
                            thumbColor = Ink, activeTrackColor = Ink, inactiveTrackColor = Color(0xFFEAEAEA)
                        )
                    )
                }

                Spacer(Modifier.height(22.dp))
                Button(
                    onClick = {
                        prefs.edit()
                            .putInt("design", design)
                            .putString("name", gameName.ifBlank { "اسم اللعبة" })
                            .putString("region", region.ifBlank { "المنطقة الحالية" })
                            .putInt("progress", progress.toInt())
                            .putString("cover", cover)
                            .apply()
                        saved = true
                        coroutineScope.launch {
                            GameWidget().updateAll(context)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Ink)
                ) {
                    Text("حفظ الويدجت", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
                AnimatedContent(saved, transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) }, label = "save") {
                    if (it) Text("تم الحفظ — أضف Widsign من قائمة الويدجت", color = Color(0xFF39835A), modifier = Modifier.padding(top = 12.dp))
                    else Spacer(Modifier.height(28.dp))
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun CleanField(label: String, value: String, onValue: (String) -> Unit) {
    Column {
        Text(label, color = Color.Gray, fontSize = 12.sp)
        Spacer(Modifier.height(5.dp))
        OutlinedTextField(
            value = value, onValueChange = onValue, modifier = Modifier.fillMaxWidth(),
            singleLine = true, shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFBDBDBD),
                unfocusedBorderColor = Color(0xFFEAEAEA),
                focusedContainerColor = Color(0xFFFAFAFA),
                unfocusedContainerColor = Color(0xFFFAFAFA)
            )
        )
    }
}

@Composable
private fun GlassPanel(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().shadow(12.dp, RoundedCornerShape(30.dp), ambientColor = Color(0x14000000), spotColor = Color(0x10000000))
            .clip(RoundedCornerShape(30.dp))
            .background(Brush.linearGradient(listOf(Color(0xFFFDFDFD), Color(0xFFF4F4F4), Color.White)))
            .border(BorderStroke(1.dp, Brush.linearGradient(listOf(Color.White, Color(0xFFECECEC), Color.White))), RoundedCornerShape(30.dp))
            .padding(20.dp),
        content = content
    )
}

@Composable
private fun WidgetPreview(type: Int, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(25.dp)
    Column(
        modifier = modifier.clip(shape).clickable(onClick = onClick)
            .background(Brush.linearGradient(listOf(Color(0xFFF9F9F9), Color(0xFFEFEFEF), Color.White)))
            .border(if (selected) 2.dp else 1.dp, if (selected) Ink else Color(0xFFE8E8E8), shape)
            .padding(12.dp)
    ) {
        if (type == 0) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("اسم اللعبة", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text("88%", fontSize = 22.sp)
                    Text("المنطقة الحالية", fontSize = 10.sp, color = Color.Gray)
                }
                Box(Modifier.size(54.dp).clip(RoundedCornerShape(15.dp)).background(Color.White))
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("اسم اللعبة", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("88%", fontSize = 18.sp)
                    Text("المنطقة الحالية", fontSize = 9.sp, color = Color.Gray)
                }
                Box(Modifier.size(48.dp).clip(RoundedCornerShape(15.dp)).background(Color.White))
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(if (selected) "✓ محدد" else "اختيار التصميم", fontSize = 11.sp, color = if (selected) Ink else Color.Gray)
    }
}

private fun fadeIn(duration: Int) = androidx.compose.animation.fadeIn(tween(duration))
private fun fadeOut(duration: Int) = androidx.compose.animation.fadeOut(tween(duration))
