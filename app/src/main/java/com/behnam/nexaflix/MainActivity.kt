package com.behnam.nexaflix

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Night = Color(0xFF10121B)
private val Panel = Color(0xFF1B1F2D)
private val Violet = Color(0xFF9B83FF)
private val Muted = Color(0xFFB7BBCB)

data class MediaItem(val titleFa: String, val titleEn: String, val kind: String,
                     val year: String, val genre: String, val description: String)

private val catalog = listOf(
    MediaItem("میان‌ستاره‌ای", "Interstellar", "فیلم", "2014", "علمی‌تخیلی",
        "یک ماجراجویی علمی‌تخیلی درباره سفر میان ستارگان و آینده بشر."),
    MediaItem("شوالیه تاریکی", "The Dark Knight", "فیلم", "2008", "اکشن",
        "گاتهام با تهدیدی تازه روبه‌رو می‌شود و بتمن باید تصمیم‌های دشواری بگیرد."),
    MediaItem("بریکینگ بد", "Breaking Bad", "سریال", "2008", "درام",
        "داستان یک معلم شیمی که زندگی‌اش وارد مسیری غیرمنتظره می‌شود."),
    MediaItem("بلک کلاور", "Black Clover", "انیمه", "2017", "فانتزی",
        "آستا در دنیایی جادویی رؤیای تبدیل شدن به امپراتور جادو را دنبال می‌کند."),
    MediaItem("حمله به تایتان", "Attack on Titan", "انیمه", "2013", "اکشن",
        "انسان‌ها برای بقا در برابر تایتان‌ها مبارزه می‌کنند.")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { NexaFlixApp() }
    }
}

@Composable
fun NexaFlixApp() {
    var english by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("همه") }
    var selected by remember { mutableStateOf<MediaItem?>(null) }
    var showDownload by remember { mutableStateOf(false) }
    var quality by remember { mutableStateOf("720p") }
    val categories = if (english) listOf("All", "Movie", "Series", "Anime") else listOf("همه", "فیلم", "سریال", "انیمه")
    val filtered = catalog.filter {
        val text = if (english) it.titleEn else it.titleFa
        (text.contains(query, true) || it.titleEn.contains(query, true) || it.titleFa.contains(query, true)) &&
        (category == categories[0] || it.kind == category ||
            (english && when(category) { "Movie" -> it.kind=="فیلم"; "Series" -> it.kind=="سریال"; else -> it.kind=="انیمه" }))
    }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Night, surface = Panel, primary = Violet, onBackground = Color.White,
        onSurface = Color.White, secondary = Muted
    )) {
        Surface(Modifier.fillMaxSize(), color = Night) {
            Column(Modifier.fillMaxSize().padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()) {
                    Column {
                        Text("NexaFlix", color = Color.White, fontSize = 29.sp, fontWeight = FontWeight.ExtraBold)
                        Text(if (english) "Your entertainment universe" else "دنیای فیلم، سریال و انیمه",
                            color = Muted, fontSize = 12.sp)
                    }
                    TextButton(onClick = { english = !english }) {
                        Text(if (english) "FA" else "EN", color = Violet, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(18.dp))
                OutlinedTextField(
                    value = query, onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(if (english) "Search titles..." else "جستجوی فیلم، سریال یا انیمه...") },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Violet, unfocusedBorderColor = Panel,
                        focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                        focusedPlaceholderColor = Muted, unfocusedPlaceholderColor = Muted
                    )
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    categories.forEach { c ->
                        FilterChip(selected = category == c, onClick = { category = c },
                            label = { Text(c) }, colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Violet, selectedLabelColor = Night
                            ))
                    }
                }
                Spacer(Modifier.height(12.dp))
                if (selected == null) {
                    Text(if (english) "Popular picks" else "پیشنهادهای منتخب",
                        color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(filtered) { item ->
                            Card(
                                modifier = Modifier.fillMaxWidth().clickable { selected = item },
                                colors = CardDefaults.cardColors(containerColor = Panel),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.size(58.dp, 76.dp).background(Color(0xFF34304D), RoundedCornerShape(10.dp)),
                                        contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.Movie, null, tint = Violet, modifier = Modifier.size(30.dp))
                                    }
                                    Spacer(Modifier.width(13.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(if (english) item.titleEn else item.titleFa,
                                            color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                        Text("${item.year}  •  ${if (english) item.genre else item.genre}  •  ${if (english) item.kind else item.kind}",
                                            color = Muted, fontSize = 12.sp)
                                        Text(if (english) "View details" else "مشاهده جزئیات",
                                            color = Violet, fontSize = 12.sp)
                                    }
                                    Icon(Icons.Default.ChevronRight, null, tint = Muted)
                                }
                            }
                        }
                    }
                } else {
                    val item = selected!!
                    IconButton(onClick = { selected = null }) { Icon(Icons.Default.ArrowBack, null, tint = Violet) }
                    Text(if (english) item.titleEn else item.titleFa, color = Color.White,
                        fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text("${item.year} • ${item.kind} • ${item.genre}", color = Muted)
                    Spacer(Modifier.height(14.dp))
                    Text(item.description, color = Color.White, fontSize = 15.sp)
                    Spacer(Modifier.height(22.dp))
                    Button(onClick = { showDownload = true }, colors = ButtonDefaults.buttonColors(containerColor = Violet)) {
                        Icon(Icons.Default.Download, null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (english) "Download options" else "گزینه‌های دانلود")
                    }
                    Text(if (english) "Downloads are enabled for authorized sources only."
                         else "دانلود از منابعی که اجازه ارائه محتوا دارند فعال می‌شود.",
                        color = Muted, fontSize = 12.sp)
                }
                Spacer(Modifier.weight(1f))
                Text("Created by Behnam MehrAfza", color = Muted, fontSize = 11.sp,
                    modifier = Modifier.align(Alignment.CenterHorizontally))
            }
        }
        if (showDownload) {
            AlertDialog(
                onDismissRequest = { showDownload = false },
                title = { Text(if (english) "Choose quality" else "انتخاب کیفیت") },
                text = {
                    Column {
                        listOf("240p", "360p", "480p", "720p", "1080p", "1440p", "4K").forEach { q ->
                            Row(Modifier.fillMaxWidth().clickable { quality = q }.padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = quality == q, onClick = { quality = q })
                                Text(q, color = Color.White)
                            }
                        }
                        Text(if (english) "Connect a licensed content provider to enable downloads."
                             else "برای فعال شدن دانلود، باید منبع دارای مجوز به برنامه متصل شود.",
                            color = Muted, fontSize = 12.sp)
                    }
                },
                confirmButton = { TextButton(onClick = { showDownload = false }) { Text(if (english) "OK" else "تأیید") } },
                containerColor = Panel, titleContentColor = Color.White
            )
        }
    }
}
