package ir.classboard.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class StrokeData(val points: List<Offset>, val color: Color, val width: Float)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ClassBoardApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClassBoardApp() {
    var strokes by remember { mutableStateOf(listOf<StrokeData>()) }
    var redo by remember { mutableStateOf(listOf<StrokeData>()) }
    var currentPoints by remember { mutableStateOf(listOf<Offset>()) }
    var selectedColor by remember { mutableStateOf(Color(0xFF174EA6)) }
    var eraser by remember { mutableStateOf(false) }
    var width by remember { mutableFloatStateOf(5f) }
    var page by remember { mutableIntStateOf(1) }
    var dialog by remember { mutableStateOf<String?>(null) }
    var classCode by remember { mutableStateOf("CB-4821") }
    val colors = listOf(Color(0xFF174EA6), Color(0xFFD93025), Color(0xFF188038), Color(0xFF202124), Color(0xFFFF8F00), Color(0xFF8E24AA))

    MaterialTheme(colorScheme = lightColorScheme(primary = Color(0xFF173B59), secondary = Color(0xFF1E88E5))) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Column { Text("ClassBoard", fontWeight = FontWeight.Bold); Text("کلاس هوشمند، آموزش بدون مرز", fontSize = 11.sp) } },
                    actions = {
                        IconButton(onClick = { dialog = "کد کلاس: $classCode\nاین کد نمایشی است؛ اتصال آنلاین هنوز فعال نشده است." }) { Icon(Icons.Default.VideoCall, "کلاس") }
                        IconButton(onClick = { dialog = "ذخیره‌سازی محلی در نسخه بعدی اضافه می‌شود. فعلاً از صفحه اسکرین‌شات بگیرید." }) { Icon(Icons.Default.Save, "ذخیره") }
                    }
                )
            },
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(selected = true, onClick = {}, icon = { Icon(Icons.Default.Draw, null) }, label = { Text("تخته") })
                    NavigationBarItem(selected = false, onClick = { dialog = "مدیریت کلاس و فهرست دانش‌آموزان در مرحله اتصال سرور فعال می‌شود." }, icon = { Icon(Icons.Default.Groups, null) }, label = { Text("کلاس") })
                    NavigationBarItem(selected = false, onClick = { dialog = "کتابخانه درس‌ها در نسخه بعدی اضافه می‌شود." }, icon = { Icon(Icons.Default.MenuBook, null) }, label = { Text("درس‌ها") })
                    NavigationBarItem(selected = false, onClick = { dialog = "اشتراک رایگان و حرفه‌ای در مرحله پرداخت فعال می‌شود." }, icon = { Icon(Icons.Default.WorkspacePremium, null) }, label = { Text("اشتراک") })
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).background(Color(0xFFF3F6FA))) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("کلاس ریاضی", fontWeight = FontWeight.Bold, color = Color(0xFF173B59))
                        Text("تخته آموزشی · صفحه $page", fontSize = 12.sp, color = Color.Gray)
                    }
                    AssistChip(onClick = { dialog = "وضعیت: آفلاین\nبرای کلاس زنده باید سرور، ورود کاربران و WebRTC راه‌اندازی شود." }, label = { Text("آفلاین") }, leadingIcon = { Icon(Icons.Default.Circle, null, tint = Color(0xFF9E9E9E), modifier = Modifier.size(10.dp)) })
                }
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { if (strokes.isNotEmpty()) { redo = redo + strokes.last(); strokes = strokes.dropLast(1) } }) { Icon(Icons.Default.Undo, "واگرد") }
                    IconButton(onClick = { if (redo.isNotEmpty()) { strokes = strokes + redo.last(); redo = redo.dropLast(1) } }) { Icon(Icons.Default.Redo, "از نو") }
                    IconButton(onClick = { eraser = !eraser }) { Icon(Icons.Default.AutoFixNormal, "پاک‌کن", tint = if (eraser) Color.Red else Color.DarkGray) }
                    colors.forEach { c ->
                        IconButton(onClick = { selectedColor = c; eraser = false }) {
                            Box(Modifier.size(25.dp).background(c, CircleShape), contentAlignment = Alignment.Center) {
                                if (selectedColor == c && !eraser) Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                    IconButton(onClick = { width = if (width >= 10f) 3f else width + 2f }) { Icon(Icons.Default.LineWeight, "ضخامت") }
                    IconButton(onClick = { dialog = "ابزار شکل‌ها، متن و واردکردن PDF در نسخه‌های بعدی اضافه می‌شود." }) { Icon(Icons.Default.Category, "ابزارها") }
                    IconButton(onClick = { strokes = emptyList(); redo = emptyList() }) { Icon(Icons.Default.DeleteSweep, "پاک کردن همه") }
                }
                Text("ضخامت قلم: ${width.toInt()}", modifier = Modifier.padding(start = 16.dp), fontSize = 11.sp, color = Color.Gray)
                Card(Modifier.fillMaxWidth().weight(1f).padding(10.dp), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(2.dp)) {
                    Canvas(
                        Modifier.fillMaxSize().pointerInput(selectedColor, eraser, width, strokes, currentPoints) {
                            detectDragGestures(
                                onDragStart = { currentPoints = listOf(it) },
                                onDrag = { change, _ -> currentPoints = currentPoints + change.position },
                                onDragEnd = {
                                    if (currentPoints.size > 1) {
                                        val c = if (eraser) Color.White else selectedColor
                                        strokes = strokes + StrokeData(currentPoints, c, if (eraser) 28f else width)
                                        redo = emptyList()
                                    }
                                    currentPoints = emptyList()
                                }
                            )
                        }
                    ) {
                        drawRect(Color.White)
                        val all = strokes + if (currentPoints.size > 1) listOf(StrokeData(currentPoints, if (eraser) Color.White else selectedColor, if (eraser) 28f else width)) else emptyList()
                        all.forEach { s ->
                            val path = Path().apply {
                                moveTo(s.points.first().x, s.points.first().y)
                                s.points.drop(1).forEach { lineTo(it.x, it.y) }
                            }
                            drawPath(path, s.color, style = Stroke(width = s.width, cap = StrokeCap.Round))
                        }
                    }
                }
                Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("صفحه $page", fontSize = 12.sp, color = Color.Gray)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(onClick = { if (page > 1) page-- }) { Text("قبلی") }
                        Spacer(Modifier.width(8.dp))
                        Button(onClick = { page++; strokes = emptyList(); redo = emptyList() }) { Icon(Icons.Default.Add, null); Text("صفحه جدید") }
                    }
                }
            }
        }
        if (dialog != null) {
            AlertDialog(onDismissRequest = { dialog = null }, confirmButton = { TextButton(onClick = { dialog = null }) { Text("متوجه شدم") } }, title = { Text("ClassBoard") }, text = { Text(dialog ?: "") })
        }
    }
}
