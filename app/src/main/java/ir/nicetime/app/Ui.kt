@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)

package ir.nicetime.app

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.random.Random

val BLUE = Color(0xFF1F6BFF)
val DELETE_RED = Color(0xFFE53935)

data class Pal(
    val dark: Boolean, val bg: Color, val dot: Color, val card: Color,
    val text: Color, val sub: Color, val icBg: Color
)

val LightPal = Pal(
    false, Color(0xFFEAF2FF), Color.White.copy(alpha = 0.9f), Color(0xFFE3E7ED),
    Color(0xFF14203A), Color(0xFF6B7A95), Color(0xFFE3EEFF)
)
val DarkPal = Pal(
    true, Color(0xFF0B1220), Color(0xFF1E2D47), Color(0xFF263247),
    Color(0xFFE6EDF5), Color(0xFF9FB0C4), Color(0xFF1B2F57)
)

fun Modifier.pattern(p: Pal): Modifier = this.drawBehind {
    drawRect(p.bg)
    val step = 36.dp.toPx()
    var y = step / 2
    while (y <= size.height) {
        var x = step / 2
        while (x <= size.width) {
            drawCircle(p.dot, 1.5.dp.toPx(), Offset(x, y))
            x += step
        }
        y += step
    }
}

@Composable
fun rememberTick(): () -> Unit {
    val c = LocalContext.current
    return remember(c) { { Haptic.tick(c) } }
}

@Composable
fun tap(onClick: () -> Unit): () -> Unit {
    val t = rememberTick()
    return { t(); onClick() }
}

fun catIcon(c: String): ImageVector = when (c) {
    "قسط" -> Icons.Filled.Payments
    "کار" -> Icons.Filled.Work
    "شخصی" -> Icons.Filled.Person
    else -> Icons.Filled.Star
}

private fun repeats(s: S) = listOf(
    "once" to s.once, "daily" to s.daily, "weekly" to s.weekly, "monthly" to s.monthly, "yearly" to s.yearly
)

private fun redColors(p: Pal) =
    if (p.dark) Color(0xFF4A1F1F) to Color(0xFFFFB4B4) else Color(0xFFFDE8E8) to Color(0xFFC0392B)

private fun amberColors(p: Pal) =
    if (p.dark) Color(0xFF3F3214) to Color(0xFFFFE7A8) else Color(0xFFFFF3D6) to Color(0xFF8A5A00)

@Composable
fun Pill(text: String, selected: Boolean, pal: Pal, onClick: () -> Unit) {
    Box(
        Modifier.clip(RoundedCornerShape(999.dp)).background(if (selected) BLUE else pal.card)
            .clickable(onClick = tap(onClick)).padding(horizontal = 14.dp, vertical = 6.dp)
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
    val tick = rememberTick()
    Row(
        Modifier.clip(RoundedCornerShape(999.dp)).background(Color.White.copy(alpha = 0.2f)).padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Filled.LightMode, "روشن", tint = Color.White, modifier = Modifier.size(18.dp))
        Switch(
            checked = dark, onCheckedChange = { tick(); onToggle(it) }, modifier = Modifier.scale(0.75f),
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
    lang: String, onLang: (String) -> Unit, onAdd: () -> Unit, onOpen: (Task) -> Unit, onDone: (Task) -> Unit
) {
    val s = LocalS.current
    var filter by remember { mutableStateOf<String?>(null) }
    var showLang by remember { mutableStateOf(false) }
    val today = LocalDate.now()
    val shown = tasks.filter { filter == null || it.category == filter }
        .sortedWith(compareBy({ it.done }, { it.date }, { it.hour }, { it.minute }))
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            Header {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Nicetime", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        LangButton { showLang = true }
                        ThemeToggle(dark, onToggle)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(s.upcoming(tasks.count { !it.done }), color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
            }
            Row(
                Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Pill(s.all, filter == null, pal) { filter = null }
                cats.forEach { c -> Pill(s.cat(c), filter == c, pal) { filter = c } }
            }
            if (shown.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(s.empty, color = pal.sub, textAlign = TextAlign.Center)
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
            Modifier.align(if (LocalLayoutDirection.current == LayoutDirection.Rtl) Alignment.BottomStart else Alignment.BottomEnd).padding(20.dp).size(54.dp)
                .clip(RoundedCornerShape(18.dp)).background(BLUE).clickable(onClick = tap(onAdd)),
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Filled.Add, s.newTask, tint = Color.White) }
        if (showLang) LangSheet(pal, lang, { onLang(it); showLang = false }) { showLang = false }
    }
}

@Composable
fun TaskCard(t: Task, pal: Pal, today: LocalDate, onOpen: () -> Unit, onDone: () -> Unit) {
    val s = LocalS.current
    val lang = LocalLang.current
    val days = ChronoUnit.DAYS.between(today, t.date).toInt()
    val red = redColors(pal)
    val amber = amberColors(pal)
    val blueFg = if (pal.dark) Color(0xFF90B8FF) else BLUE
    val pill: Triple<String, Color, Color> = when {
        t.done -> Triple(s.done, pal.icBg, pal.sub)
        days < 0 -> Triple(s.overdue(-days), red.first, red.second)
        days == 0 -> Triple(s.today, red.first, red.second)
        days == 1 -> Triple(s.tomorrow, amber.first, amber.second)
        else -> Triple(s.days(days), pal.icBg, blueFg)
    }
    val urgent = !t.done && days <= 0
    val sub = Fmt.date(t.date, lang, false) + " · " + fa("%02d:%02d".format(t.hour, t.minute)) +
        (if (t.note.isNotBlank()) " · " + fa(t.note) else "")
    Row(
        Modifier.fillMaxWidth().alpha(if (t.done) 0.55f else 1f).clip(RoundedCornerShape(16.dp))
            .background(pal.card).clickable(onClick = tap(onOpen)).padding(10.dp),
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
        if (!t.done) IconButton(tap(onDone), Modifier.size(32.dp)) { Icon(Icons.Filled.Check, s.done, tint = BLUE) }
    }
}

@Composable
private fun Input(
    value: String, onChange: (String) -> Unit, hint: String, pal: Pal, isError: Boolean = false,
    singleLine: Boolean = true, modifier: Modifier = Modifier
) {
    TextField(
        value, onChange, modifier.fillMaxWidth(),
        placeholder = { Text(hint, color = pal.sub) }, singleLine = singleLine,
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
        modifier.clip(RoundedCornerShape(16.dp)).background(pal.card).clickable(onClick = tap(onClick))
            .padding(horizontal = 14.dp, vertical = 22.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(icon, null, tint = BLUE, modifier = Modifier.size(26.dp))
        Text(text, color = pal.text, fontSize = 18.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun EditScreen(
    pal: Pal, init: Task?, cats: List<String>, onAddCat: (String) -> Unit,
    onBack: () -> Unit, onSave: (Task) -> Unit, onDelete: (() -> Unit)?
) {
    val s = LocalS.current
    val lang = LocalLang.current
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
                IconButton(tap(onBack)) { Icon(Icons.AutoMirrored.Filled.ArrowBack, s.back, tint = Color.White) }
                Text(
                    if (init == null) s.newTask else s.editTask, color = Color.White,
                    fontSize = 17.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f)
                )
                if (onDelete != null) {
                    Box(
                        Modifier.size(38.dp).clip(CircleShape).background(Color.White).clickable(onClick = tap(onDelete)),
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Filled.Delete, s.delete, tint = DELETE_RED, modifier = Modifier.size(22.dp)) }
                }
            }
        }
        Column(
            Modifier.weight(1f).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            Input(title, { title = it; error = false }, s.titleHint, pal, error)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                cats.forEach { c -> Pill(s.cat(c), cat == c, pal) { cat = c } }
                Pill(s.plusNew, false, pal) { showCat = true }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                IconField(Icons.Filled.CalendarMonth, Fmt.date(date, lang), pal, Modifier.weight(1f)) { showDate = true }
                IconField(Icons.Filled.AccessTime, fa("%02d:%02d".format(hour, minute)), pal, Modifier.weight(1f)) { showTime = true }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                repeats(s).forEach { (k, l) -> Pill(l, repeat == k, pal) { repeat = k } }
            }
            Input(
                note, { note = it }, s.noteHint, pal, singleLine = false,
                modifier = Modifier.weight(1f).heightIn(min = 120.dp)
            )
        }
        Button(
            onClick = tap {
                if (title.isBlank()) { error = true; return@tap }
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
        ) { Text(s.save, fontSize = 15.sp, fontWeight = FontWeight.Medium) }
    }

    if (showDate) DateDialog(pal, date, { date = it; showDate = false; showTime = true }) { showDate = false }
    if (showTime) TimeDialog(pal, hour, minute, { h, m -> hour = h; minute = m; showTime = false }) { showTime = false }
    if (showCat) CategoryDialog(pal, { name -> onAddCat(name); cat = name; showCat = false }) { showCat = false }
}

@Composable
fun ConfirmButton(text: String, onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        Modifier.clip(shape).border(1.5.dp, BLUE, shape).clickable(onClick = tap(onClick))
            .padding(horizontal = 18.dp, vertical = 8.dp)
    ) { Text(text, color = BLUE, fontWeight = FontWeight.Medium) }
}

@Composable
private fun CancelButton(pal: Pal, onClick: () -> Unit) {
    TextButton(tap(onClick)) { Text(LocalS.current.cancel, color = pal.sub) }
}

@Composable
fun Wheel(items: List<String>, initial: Int, pal: Pal, modifier: Modifier = Modifier, onSelected: (Int) -> Unit) {
    val itemH = 44.dp
    val state = rememberLazyListState(initialFirstVisibleItemIndex = initial.coerceIn(0, items.lastIndex))
    val fling = rememberSnapFlingBehavior(state)
    val tick = rememberTick()
    val itemPx = with(LocalDensity.current) { itemH.toPx() }
    val selected by remember {
        derivedStateOf {
            (state.firstVisibleItemIndex + if (state.firstVisibleItemScrollOffset > itemPx / 2) 1 else 0)
                .coerceIn(0, items.lastIndex)
        }
    }
    var first by remember { mutableStateOf(true) }
    LaunchedEffect(selected) {
        onSelected(selected)
        if (first) first = false else tick()
    }
    val hi = if (pal.dark) Color(0xFF90B8FF) else BLUE
    Box(modifier.height(itemH * 5), contentAlignment = Alignment.Center) {
        Box(Modifier.fillMaxWidth().height(itemH).clip(RoundedCornerShape(12.dp)).background(pal.icBg))
        LazyColumn(
            state = state, flingBehavior = fling, modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = itemH * 2)
        ) {
            itemsIndexed(items) { i, s ->
                Box(Modifier.height(itemH).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        s, fontSize = if (i == selected) 18.sp else 15.sp,
                        fontWeight = if (i == selected) FontWeight.Medium else FontWeight.Normal,
                        color = if (i == selected) hi else pal.sub
                    )
                }
            }
        }
    }
}

@Composable
fun DateDialog(pal: Pal, initial: LocalDate, onOk: (LocalDate) -> Unit, onDismiss: () -> Unit) {
    val s = LocalS.current
    val lang = LocalLang.current
    val isFa = lang == "fa"
    val (y0, m0, d0) = if (isFa) Jalali.fromGregorian(initial) else Triple(initial.year, initial.monthValue, initial.dayOfMonth)
    val years = (y0 - 3..y0 + 10).toList()
    var y by remember { mutableIntStateOf(y0) }
    var m by remember { mutableIntStateOf(m0) }
    var d by remember { mutableIntStateOf(d0) }
    val dayWheel: @Composable (Modifier) -> Unit = { mod ->
        Wheel((1..31).map { fa(it.toString()) }, d0 - 1, pal, mod) { d = it + 1 }
    }
    val monthWheel: @Composable (Modifier) -> Unit = { mod ->
        Wheel(if (isFa) Jalali.months else Fmt.monthNames(lang), m0 - 1, pal, mod) { m = it + 1 }
    }
    val yearWheel: @Composable (Modifier) -> Unit = { mod ->
        Wheel(years.map { fa(it.toString()) }, 3, pal, mod) { y = years[it] }
    }
    AlertDialog(
        onDismissRequest = onDismiss, containerColor = pal.card,
        title = { Text(s.dateTitle, color = pal.text) },
        text = {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (lang == "en") {
                    monthWheel(Modifier.weight(1.3f)); dayWheel(Modifier.weight(1f)); yearWheel(Modifier.weight(1.2f))
                } else {
                    dayWheel(Modifier.weight(1f)); monthWheel(Modifier.weight(1.4f)); yearWheel(Modifier.weight(1.2f))
                }
            }
        },
        confirmButton = {
            ConfirmButton(s.confirm) {
                if (isFa) onOk(Jalali.toGregorian(y, m, minOf(d, Jalali.monthLen(y, m))))
                else onOk(LocalDate.of(y, m, minOf(d, java.time.YearMonth.of(y, m).lengthOfMonth())))
            }
        },
        dismissButton = { CancelButton(pal, onDismiss) }
    )
}

@Composable
fun TimeDialog(pal: Pal, h0: Int, m0: Int, onOk: (Int, Int) -> Unit, onDismiss: () -> Unit) {
    val s = LocalS.current
    var h by remember { mutableIntStateOf(h0) }
    var m by remember { mutableIntStateOf(m0) }
    AlertDialog(
        onDismissRequest = onDismiss, containerColor = pal.card,
        title = { Text(s.timeTitle, color = pal.text) },
        text = {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Wheel((0..23).map { fa("%02d".format(it)) }, h0, pal, Modifier.weight(1f)) { h = it }
                    Text(":", color = pal.text, fontSize = 22.sp, fontWeight = FontWeight.Medium)
                    Wheel((0..59).map { fa("%02d".format(it)) }, m0, pal, Modifier.weight(1f)) { m = it }
                }
            }
        },
        confirmButton = { ConfirmButton(s.confirm) { onOk(h, m) } },
        dismissButton = { CancelButton(pal, onDismiss) }
    )
}

@Composable
fun CategoryDialog(pal: Pal, onOk: (String) -> Unit, onDismiss: () -> Unit) {
    val s = LocalS.current
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss, containerColor = pal.card,
        title = { Text(s.newGroup, color = pal.text) },
        text = { Input(name, { name = it }, s.groupHint, pal) },
        confirmButton = { ConfirmButton(s.add) { if (name.isNotBlank()) onOk(name.trim()) } },
        dismissButton = { CancelButton(pal, onDismiss) }
    )
}

@Composable
fun LangButton(onClick: () -> Unit) {
    Box(
        Modifier.clip(RoundedCornerShape(999.dp)).background(Color.White.copy(alpha = 0.2f))
            .clickable(onClick = tap(onClick)).padding(horizontal = 10.dp, vertical = 8.dp)
    ) { Icon(Icons.Filled.Language, "Language", tint = Color.White, modifier = Modifier.size(20.dp)) }
}

@Composable
fun LangSheet(pal: Pal, current: String, onPick: (String) -> Unit, onDismiss: () -> Unit) {
    val s = LocalS.current
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = pal.bg) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(s.language, color = pal.text, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            listOf("fa" to "فارسی", "en" to "English", "de" to "Deutsch").forEach { (code, name) ->
                val sel = code == current
                val shape = RoundedCornerShape(14.dp)
                Row(
                    Modifier.fillMaxWidth().clip(shape).background(if (sel) pal.icBg else pal.card)
                        .border(if (sel) 1.5.dp else 0.dp, if (sel) BLUE else Color.Transparent, shape)
                        .clickable(onClick = tap { onPick(code) }).padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(name, color = pal.text, fontSize = 15.sp)
                    if (sel) Icon(Icons.Filled.Check, null, tint = BLUE)
                }
            }
        }
    }
}
