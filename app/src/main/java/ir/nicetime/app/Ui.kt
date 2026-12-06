@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package ir.nicetime.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.random.Random

val BLUE = Color(0xFF1F6BFF)

data class Pal(
    val dark: Boolean, val bg: Color, val dot: Color, val card: Color,
    val text: Color, val sub: Color, val icBg: Color
)

val LightPal = Pal(
    false, Color(0xFFEAF2FF), Color.White.copy(alpha = 0.7f), Color.White,
    Color(0xFF14203A), Color(0xFF6B7A95), Color(0xFFE3EEFF)
)
val DarkPal = Pal(
    true, Color(0xFF0B1220), Color(0xFF1E2D47), Color(0xFF14203A),
    Color(0xFFE6EDF5), Color(0xFF9FB0C4), Color(0xFF1B2F57)
)

fun Modifier.pattern(p: Pal): Modifier = this.drawBehind {
    drawRect(p.bg)
    val step = 64.dp.toPx()
    var y = 0f
    while (y <= size.height + step) {
        var x = 0f
        while (x <= size.width + step) {
            drawCircle(p.dot, 15.dp.toPx(), Offset(x + step / 2, y + step / 2), style = Stroke(2.dp.toPx()))
            drawCircle(p.dot, 8.dp.toPx(), Offset(x, y))
            x += step
        }
        y += step
    }
}

fun catIcon(c: String): ImageVector = when (c) {
    "قسط" -> Icons.Filled.Payments
    "کار" -> Icons.Filled.Work
    "شخصی" -> Icons.Filled.Person
    else -> Icons.Filled.Star
}

private val repeats = listOf(
    "once" to "یک‌بار", "daily" to "روزانه", "weekly" to "هفتگی", "monthly" to "ماهانه", "yearly" to "سالانه"
)

private fun redColors(p: Pal) =
    if (p.dark) Color(0xFF4A1F1F) to Color(0xFFFFB4B4) else Color(0xFFFDE8E8) to Color(0xFFC0392B)

private fun amberColors(p: Pal) =
    if (p.dark) Color(0xFF3F3214) to Color(0xFFFFE7A8) else Color(0xFFFFF3D6) to Color(0xFF8A5A00)

@Composable
fun Pill(text: String, selected: Boolean, pal: Pal, onClick: () -> Unit) {
    Box(
        Modifier.clip(RoundedCornerShape(999.dp)).background(if (selected) BLUE else pal.card)
            .clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Text(text, fontSize = 13.sp, color = if (selected) Color.White else pal.sub)
    }
}

@Composable
fun Header(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth()
            .background(BLUE, RoundedCornerShape(bottomStart = 26.dp, bottomEnd = 26.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        content = content
    )
}

@Composable
fun ThemeToggle(dark: Boolean, onToggle: (Boolean) -> Unit) {
    Row(
        Modifier.clip(RoundedCornerShape(999.dp)).background(Color.White.copy(alpha = 0.2f)).padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Filled.LightMode, "روشن", tint = Color.White, modifier = Modifier.size(18.dp))
        Switch(
            checked = dark, onCheckedChange = onToggle, modifier = Modifier.scale(0.75f),
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White, checkedTrackColor = Color(0xFF0F4FCC),
                uncheckedThumbColor = BLUE, uncheckedTrackColor = Color.White,
                checkedBorderColor = Color.Transparent, uncheckedBorderColor = Color.Transparent
            )
        )
        Icon(Icons.Filled.DarkMode, "تاریک", tint = Color.White, modifier = Modifier.size(18.dp))
    }
}

@Composable
fun HomeScreen(
    pal: Pal, tasks: List<Task>, cats: List<String>, dark: Boolean, onToggle: (Boolean) -> Unit,
    onAdd: () -> Unit, onOpen: (Task) -> Unit, onDone: (Task) -> Unit
) {
    var filter by remember { mutableStateOf<String?>(null) }
    val today = LocalDate.now()
    val shown = tasks.filter { filter == null || it.category == filter }
        .sortedWith(compareBy({ it.done }, { it.date }, { it.hour }, { it.minute }))
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            Header {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("nicetime", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Medium)
                    ThemeToggle(dark, onToggle)
                }
                Spacer(Modifier.height(6.dp))
                Text("${fa(tasks.count { !it.done }.toString())} برنامه پیش‌رو", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
            }
            Row(
                Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Pill("همه", filter == null, pal) { filter = null }
                cats.forEach { c -> Pill(c, filter == c, pal) { filter = c } }
            }
            if (shown.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("هنوز برنامه‌ای نداری.\nبا دکمه + شروع کن.", color = pal.sub, textAlign = TextAlign.Center)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(shown, key = { it.id }) { t -> TaskCard(t, pal, today, { onOpen(t) }, { onDone(t) }) }
                }
            }
        }
        Box(
            Modifier.align(Alignment.BottomStart).padding(20.dp).size(54.dp)
                .clip(RoundedCornerShape(18.dp)).background(BLUE).clickable(onClick = onAdd),
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Filled.Add, "برنامه جدید", tint = Color.White) }
    }
}

@Composable
fun TaskCard(t: Task, pal: Pal, today: LocalDate, onOpen: () -> Unit, onDone: () -> Unit) {
    val days = ChronoUnit.DAYS.between(today, t.date).toInt()
    val red = redColors(pal)
    val amber = amberColors(pal)
    val blueFg = if (pal.dark) Color(0xFF90B8FF) else BLUE
    val pill: Triple<String, Color, Color> = when {
        t.done -> Triple("انجام شد", pal.icBg, pal.sub)
        days < 0 -> Triple("${fa((-days).toString())} روز گذشته", red.first, red.second)
        days == 0 -> Triple("امروز", red.first, red.second)
        days == 1 -> Triple("فردا", amber.first, amber.second)
        else -> Triple("${fa(days.toString())} روز", pal.icBg, blueFg)
    }
    val urgent = !t.done && days <= 0
    val sub = Jalali.format(t.date) + " · " + fa("%02d:%02d".format(t.hour, t.minute)) +
        (if (t.note.isNotBlank()) " · " + fa(t.note) else "")
    Row(
        Modifier.fillMaxWidth().alpha(if (t.done) 0.55f else 1f).clip(RoundedCornerShape(16.dp))
            .background(pal.card).clickable(onClick = onOpen).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(if (urgent) red.first else pal.icBg),
            contentAlignment = Alignment.Center
        ) { Icon(catIcon(t.category), null, tint = if (urgent) red.second else blueFg, modifier = Modifier.size(20.dp)) }
        Column(Modifier.weight(1f)) {
            Text(
                t.title, color = pal.text, fontSize = 15.sp, fontWeight = FontWeight.Medium,
                textDecoration = if (t.done) TextDecoration.LineThrough else null
            )
            Text(sub, color = pal.sub, fontSize = 12.sp)
        }
        Box(Modifier.clip(RoundedCornerShape(999.dp)).background(pill.second).padding(horizontal = 8.dp, vertical = 3.dp)) {
            Text(pill.first, color = pill.third, fontSize = 11.sp)
        }
        if (!t.done) IconButton(onDone, Modifier.size(32.dp)) { Icon(Icons.Filled.Check, "انجام شد", tint = BLUE) }
    }
}

@Composable
private fun Input(value: String, onChange: (String) -> Unit, hint: String, pal: Pal, isError: Boolean = false) {
    TextField(
        value, onChange, Modifier.fillMaxWidth(),
        placeholder = { Text(hint, color = pal.sub) }, singleLine = true,
        shape = RoundedCornerShape(12.dp), isError = isError,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = pal.card, unfocusedContainerColor = pal.card, errorContainerColor = pal.card,
            focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
            errorIndicatorColor = Color(0xFFC0392B),
            focusedTextColor = pal.text, unfocusedTextColor = pal.text, errorTextColor = pal.text, cursorColor = BLUE
        )
    )
}

@Composable
private fun IconField(icon: ImageVector, text: String, pal: Pal, modifier: Modifier, onClick: () -> Unit) {
    Row(
        modifier.clip(RoundedCornerShape(12.dp)).background(pal.card).clickable(onClick = onClick).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(icon, null, tint = BLUE, modifier = Modifier.size(20.dp))
        Text(text, color = pal.text, fontSize = 14.sp)
    }
}

@Composable
fun EditScreen(
    pal: Pal, init: Task?, cats: List<String>, onAddCat: (String) -> Unit,
    onBack: () -> Unit, onSave: (Task) -> Unit, onDelete: (() -> Unit)?
) {
    var title by remember { mutableStateOf(init?.title ?: "") }
    var cat by remember { mutableStateOf(init?.category ?: cats.firstOrNull() ?: "شخصی") }
    var date by remember { mutableStateOf(init?.date ?: LocalDate.now().plusDays(1)) }
    var hour by remember { mutableIntStateOf(init?.hour ?: 9) }
    var minute by remember { mutableIntStateOf(init?.minute ?: 0) }
    var repeat by remember { mutableStateOf(init?.repeat ?: "once") }
    var note by remember { mutableStateOf(init?.note ?: "") }
    var showDate by remember { mutableStateOf(false) }
    var showTime by remember { mutableStateOf(false) }
    var showCat by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        Header {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "بازگشت", tint = Color.White) }
                Text(
                    if (init == null) "برنامه جدید" else "ویرایش برنامه", color = Color.White,
                    fontSize = 17.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f)
                )
                if (onDelete != null) IconButton(onDelete) { Icon(Icons.Filled.Delete, "حذف", tint = Color.White) }
            }
        }
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Input(title, { title = it; error = false }, "عنوان برنامه", pal, error)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                cats.forEach { c -> Pill(c, cat == c, pal) { cat = c } }
                Pill("+ جدید", false, pal) { showCat = true }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconField(Icons.Filled.CalendarMonth, Jalali.format(date), pal, Modifier.weight(1f)) { showDate = true }
                IconField(Icons.Filled.AccessTime, fa("%02d:%02d".format(hour, minute)), pal, Modifier.weight(1f)) { showTime = true }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                repeats.forEach { (k, l) -> Pill(l, repeat == k, pal) { repeat = k } }
            }
            Input(note, { note = it }, "یادداشت یا مبلغ، اختیاری", pal)
        }
        Button(
            onClick = {
                if (title.isBlank()) { error = true; return@Button }
                onSave(
                    Task(
                        init?.id ?: Random.nextInt(1, 20_000_000).toLong(), title.trim(), cat,
                        date, hour, minute, repeat, note.trim(), false
                    )
                )
            },
            modifier = Modifier.fillMaxWidth().padding(16.dp).height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BLUE, contentColor = Color.White)
        ) { Text("ذخیره", fontSize = 15.sp, fontWeight = FontWeight.Medium) }
    }

    if (showDate) JalaliDialog(pal, date, { date = it; showDate = false }) { showDate = false }
    if (showTime) TimeDialog(pal, hour, minute, { h, m -> hour = h; minute = m; showTime = false }) { showTime = false }
    if (showCat) CategoryDialog(pal, { name -> onAddCat(name); cat = name; showCat = false }) { showCat = false }
}

@Composable
private fun Stepper(text: String, pal: Pal, onUp: () -> Unit, onDown: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(onUp) { Icon(Icons.Filled.KeyboardArrowUp, null, tint = BLUE) }
        Text(text, color = pal.text, fontSize = 16.sp, fontWeight = FontWeight.Medium, modifier = Modifier.widthIn(min = 56.dp), textAlign = TextAlign.Center)
        IconButton(onDown) { Icon(Icons.Filled.KeyboardArrowDown, null, tint = BLUE) }
    }
}

@Composable
fun JalaliDialog(pal: Pal, initial: LocalDate, onOk: (LocalDate) -> Unit, onDismiss: () -> Unit) {
    val (y0, m0, d0) = Jalali.fromGregorian(initial)
    var y by remember { mutableIntStateOf(y0) }
    var m by remember { mutableIntStateOf(m0) }
    var d by remember { mutableIntStateOf(d0) }
    AlertDialog(
        onDismissRequest = onDismiss, containerColor = pal.card,
        title = { Text("تاریخ", color = pal.text) },
        text = {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Stepper(fa(d.toString()), pal, { d = if (d >= 31) 1 else d + 1 }, { d = if (d <= 1) 31 else d - 1 })
                Stepper(Jalali.months[m - 1], pal, { m = if (m == 12) 1 else m + 1 }, { m = if (m == 1) 12 else m - 1 })
                Stepper(fa(y.toString()), pal, { y++ }, { y-- })
            }
        },
        confirmButton = {
            TextButton({ onOk(Jalali.toGregorian(y, m, minOf(d, Jalali.monthLen(y, m)))) }) { Text("تأیید", color = BLUE) }
        },
        dismissButton = { TextButton(onDismiss) { Text("لغو", color = pal.sub) } }
    )
}

@Composable
fun TimeDialog(pal: Pal, h0: Int, m0: Int, onOk: (Int, Int) -> Unit, onDismiss: () -> Unit) {
    var h by remember { mutableIntStateOf(h0) }
    var m by remember { mutableIntStateOf(m0) }
    AlertDialog(
        onDismissRequest = onDismiss, containerColor = pal.card,
        title = { Text("ساعت", color = pal.text) },
        text = {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Stepper(fa("%02d".format(m)), pal, { m = (m + 5) % 60 }, { m = (m + 55) % 60 })
                Stepper(fa("%02d".format(h)), pal, { h = (h + 1) % 24 }, { h = (h + 23) % 24 })
            }
        },
        confirmButton = { TextButton({ onOk(h, m) }) { Text("تأیید", color = BLUE) } },
        dismissButton = { TextButton(onDismiss) { Text("لغو", color = pal.sub) } }
    )
}

@Composable
fun CategoryDialog(pal: Pal, onOk: (String) -> Unit, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss, containerColor = pal.card,
        title = { Text("گروه جدید", color = pal.text) },
        text = { Input(name, { name = it }, "مثلاً خانواده", pal) },
        confirmButton = { TextButton({ if (name.isNotBlank()) onOk(name.trim()) }) { Text("افزودن", color = BLUE) } },
        dismissButton = { TextButton(onDismiss) { Text("لغو", color = pal.sub) } }
    )
}
