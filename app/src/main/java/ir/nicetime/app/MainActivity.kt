package ir.nicetime.app

import android.Manifest
import android.app.AlarmManager
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val refreshTick = mutableIntStateOf(0)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { App() }
    }

    override fun onResume() {
        super.onResume()
        refreshTick.intValue++
    }
}

class AlertActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        }
        val id = intent.getLongExtra("id", 0)
        val title = intent.getStringExtra("title") ?: ""
        val note = intent.getStringExtra("note") ?: ""
        val lang = Store.lang(this)
        curLang = lang
        val s = sFor(lang)
        setContent {
            MaterialTheme(typography = vazirTypography()) {
            CompositionLocalProvider(
                LocalLayoutDirection provides (if (lang == "fa") LayoutDirection.Rtl else LayoutDirection.Ltr),
                LocalS provides sFor(lang),
                LocalLang provides lang,
                LocalTextStyle provides LocalTextStyle.current.copy(fontFamily = Vazir)
            ) {
                Column(
                    Modifier.fillMaxSize().pattern(DarkPal).padding(24.dp),
                    verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(s.alertHeader, color = DarkPal.sub, fontSize = 14.sp)
                    Spacer(Modifier.height(16.dp))
                    Text(title, color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        if (note.isBlank()) s.dueNow else "${s.dueNow} · ${fa(note)}",
                        color = Color(0xFFC9D6EA), fontSize = 18.sp, textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(40.dp))
                    Button(
                        onClick = { Haptic.tick(this@AlertActivity); Actions.done(this@AlertActivity, id); finish() },
                        Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BLUE, contentColor = Color.White)
                    ) { Text(s.done, fontSize = 17.sp) }
                    Spacer(Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = { Haptic.tick(this@AlertActivity); Actions.snooze(this@AlertActivity, id); finish() },
                        Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(16.dp)
                    ) { Text(s.snooze, fontSize = 17.sp, color = Color.White) }
                }
            }
            }
        }
    }
}

@Composable
fun App() {
    val ctx = LocalContext.current
    var dark by remember { mutableStateOf(Store.dark(ctx)) }
    var cats by remember { mutableStateOf(Store.categories(ctx)) }
    var lang by remember { mutableStateOf(Store.lang(ctx)) }
    curLang = lang
    val tasks = remember { mutableStateListOf<Task>() }
    var screen by remember { mutableStateOf("home") }
    var editing by remember { mutableStateOf<Task?>(null) }

    fun reload() {
        tasks.clear()
        tasks.addAll(Store.load(ctx))
    }

    LaunchedEffect(refreshTick.intValue) { reload() }

    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33) permLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        Scheduler.scheduleAll(ctx, Store.load(ctx))
        if (Build.VERSION.SDK_INT >= 31) {
            val am = ctx.getSystemService(AlarmManager::class.java)
            if (!am.canScheduleExactAlarms() && !Store.askedExact(ctx)) {
                Store.setAskedExact(ctx)
                ctx.startActivity(
                    Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${ctx.packageName}"))
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
        }
    }

    BackHandler(enabled = screen != "home") { screen = "home" }

    val pal = if (dark) DarkPal else LightPal
    MaterialTheme(
        colorScheme = if (dark) darkColorScheme(primary = BLUE) else lightColorScheme(primary = BLUE),
        typography = vazirTypography()
    ) {
        CompositionLocalProvider(
            LocalLayoutDirection provides (if (lang == "fa") LayoutDirection.Rtl else LayoutDirection.Ltr),
                LocalS provides sFor(lang),
                LocalLang provides lang,
            LocalTextStyle provides LocalTextStyle.current.copy(fontFamily = Vazir)
        ) {
            Box(Modifier.fillMaxSize().pattern(pal)) {
                if (screen == "edit") {
                    EditScreen(
                        pal = pal, init = editing, cats = cats,
                        onAddCat = { n ->
                            if (n !in cats) { cats = cats + n; Store.setCategories(ctx, cats) }
                        },
                        onBack = { screen = "home" },
                        onSave = { t ->
                            tasks.firstOrNull { it.id == t.id }?.let { Scheduler.cancel(ctx, it) }
                            Store.save(ctx, Store.load(ctx).filter { it.id != t.id } + t)
                            Scheduler.schedule(ctx, t)
                            reload(); screen = "home"
                        },
                        onDelete = editing?.let { e ->
                            {
                                Scheduler.cancel(ctx, e)
                                Store.save(ctx, Store.load(ctx).filter { it.id != e.id })
                                reload(); screen = "home"
                            }
                        }
                    )
                } else {
                    HomeScreen(
                        pal = pal, tasks = tasks, cats = cats, dark = dark,
                        onToggle = { dark = it; Store.setDark(ctx, it) },
                        lang = lang, onLang = { lang = it; Store.setLang(ctx, it) },
                        onAdd = { editing = null; screen = "edit" },
                        onOpen = { editing = it; screen = "edit" },
                        onDone = { Actions.done(ctx, it.id); reload() }
                    )
                }
            }
        }
    }
}
