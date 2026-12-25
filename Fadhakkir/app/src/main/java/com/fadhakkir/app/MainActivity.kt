package com.fadhakkir.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.fadhakkir.app.data.local.DhikrCategory
import com.fadhakkir.app.data.local.DhikrEntity
import com.fadhakkir.app.data.local.UserSettings
import com.fadhakkir.app.notification.FadhakkirNotificationManager
import com.fadhakkir.app.ui.theme.FadhakkirTheme
import com.fadhakkir.app.ui.theme.rememberQuranicFontFamily
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Locale.setDefault(Locale("ar"))
        val app = application as FadhakkirApp
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                FadhakkirTheme {
                    FadhakkirMainScreen(app)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FadhakkirMainScreen(app: FadhakkirApp) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val settings by app.prefsRepo.settingsFlow.collectAsState(initial = UserSettings())
    val allAdhkar by app.database.dhikrDao().observeAll().collectAsState(initial = emptyList())

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "فَذَكِّر",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = null) },
                    label = { Text("الرئيسية") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.AutoAwesome, contentDescription = null) },
                    label = { Text("الأذكار") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.AccessTime, contentDescription = null) },
                    label = { Text("الصلاة") }
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                    label = { Text("الإعدادات") }
                )
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (selectedTab) {
                0 -> HomeTab(app, settings, allAdhkar)
                1 -> AdhkarTab(app, settings, allAdhkar)
                2 -> PrayerTab(app, settings)
                3 -> SettingsTab(app, settings)
            }
        }
    }
}

@Composable
fun HomeTab(app: FadhakkirApp, settings: UserSettings, allAdhkar: List<DhikrEntity>) {
    val hijri = remember(settings.hijriOffsetDays) {
        app.hijriManager.getCurrentHijriDate(offsetDays = settings.hijriOffsetDays)
    }
    val specialDay = remember(settings.hijriOffsetDays) {
        app.hijriManager.detectSpecialDay(offsetDays = settings.hijriOffsetDays)
    }
    val todayEpoch = LocalDate.now().toEpochDay()
    val focusDhikr = if (settings.focusDhikrId != null && settings.focusDateEpochDay == todayEpoch) {
        allAdhkar.firstOrNull { it.id == settings.focusDhikrId }
    } else null

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Vision Verse Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                val quranicFont = rememberQuranicFontFamily()
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "﴿إِلَّا أَن يَشَاءَ اللَّهُ ۚ وَاذْكُر رَّبَّكَ إِذَا نَسِيتَ وَقُلْ عَسَىٰ أَن يَهْدِيَنِ رَبِّي لِأَقْرَبَ مِنْ هَٰذَا رَشَدًا﴾",
                        fontFamily = quranicFont,
                        fontSize = 22.sp,
                        lineHeight = 36.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "سورة الكهف — الآية 24",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Hijri Date Card
        item {
            Card(shape = RoundedCornerShape(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("التاريخ الهجري (أم القرى)", style = MaterialTheme.typography.labelMedium)
                        Text(
                            text = "${hijri.day} ${hijri.monthNameArabic} ${hijri.year} هـ",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (settings.hijriOffsetDays != 0) {
                        AssistChip(
                            onClick = {},
                            label = { Text("تعديل: ${if (settings.hijriOffsetDays > 0) "+" else ""}${settings.hijriOffsetDays} يوم") }
                        )
                    }
                }
            }
        }

        // Friday / Arafah Special Banner
        if (specialDay != null) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = specialDay.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(text = specialDay.dhikrText, style = MaterialTheme.typography.bodyLarge)
                        Spacer(Modifier.height(4.dp))
                        Text(text = specialDay.source, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        // Single-Dhikr Focus Banner
        if (focusDhikr != null) {
            item {
                val scope = rememberCoroutineScope()
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("ذكر اليوم المخصص فقط", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            TextButton(onClick = {
                                scope.launch { app.prefsRepo.setFocusDhikrForToday(null, -1L) }
                            }) {
                                Text("إلغاء التخصيص")
                            }
                        }
                        Text(focusDhikr.arabicText, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
}

@Composable
fun AdhkarTab(app: FadhakkirApp, settings: UserSettings, allAdhkar: List<DhikrEntity>) {
    val scope = rememberCoroutineScope()
    var selectedCategory by remember { mutableStateOf(DhikrCategory.PERIODIC) }
    var showAddDialog by remember { mutableStateOf(false) }
    val counters = remember { mutableStateMapOf<Long, Int>() }
    val todayEpoch = LocalDate.now().toEpochDay()

    val filtered = remember(allAdhkar, selectedCategory) {
        when (selectedCategory) {
            DhikrCategory.CUSTOM -> allAdhkar.filter { it.isCustom }
            else -> allAdhkar.filter { it.category == selectedCategory }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            val categories = listOf(
                DhikrCategory.PERIODIC to "دورية",
                DhikrCategory.MORNING to "الصباح",
                DhikrCategory.EVENING to "المساء",
                DhikrCategory.CUSTOM to "أذكاري"
            )
            TabRow(selectedTabIndex = categories.indexOfFirst { it.first == selectedCategory }.coerceAtLeast(0)) {
                categories.forEach { (cat, label) ->
                    Tab(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        text = { Text(label) }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered, key = { it.id }) { dhikr ->
                    val currentCount = counters[dhikr.id] ?: 0
                    val isPinnedToday = settings.focusDhikrId == dhikr.id && settings.focusDateEpochDay == todayEpoch

                    Card(
                        onClick = {
                            if (currentCount < dhikr.targetCount) {
                                counters[dhikr.id] = currentCount + 1
                            }
                        },
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = dhikr.arabicText,
                                style = MaterialTheme.typography.titleMedium,
                                lineHeight = MaterialTheme.typography.titleMedium.lineHeight
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = dhikr.source,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AssistChip(
                                    onClick = { counters[dhikr.id] = 0 },
                                    label = { Text("$currentCount / ${dhikr.targetCount}") }
                                )
                                FilterChip(
                                    selected = isPinnedToday,
                                    onClick = {
                                        scope.launch {
                                            if (isPinnedToday) {
                                                app.prefsRepo.setFocusDhikrForToday(null, -1L)
                                            } else {
                                                app.prefsRepo.setFocusDhikrForToday(dhikr.id, todayEpoch)
                                            }
                                        }
                                    },
                                    label = { Text(if (isPinnedToday) "مثبّت لليوم" else "تثبيت لليوم فقط") }
                                )
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "إضافة ذكر")
        }
    }

    if (showAddDialog) {
        var newText by remember { mutableStateOf("") }
        var newTarget by remember { mutableStateOf("33") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("إضافة ذكر خاص") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newText,
                        onValueChange = { newText = it },
                        label = { Text("نص الذكر") }
                    )
                    OutlinedTextField(
                        value = newTarget,
                        onValueChange = { newTarget = it.filter { ch -> ch.isDigit() } },
                        label = { Text("العدد المستهدف") }
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (newText.isNotBlank()) {
                        scope.launch {
                            app.database.dhikrDao().insert(
                                DhikrEntity(
                                    arabicText = newText.trim(),
                                    category = DhikrCategory.CUSTOM,
                                    targetCount = newTarget.toIntOrNull()?.coerceAtLeast(1) ?: 1,
                                    source = "ذكر مضاف بواسطة المستخدم",
                                    isCustom = true
                                )
                            )
                        }
                        showAddDialog = false
                    }
                }) { Text("حفظ") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("إلغاء") }
            }
        )
    }
}

@Composable
fun PrayerTab(app: FadhakkirApp, settings: UserSettings) {
    val scope = rememberCoroutineScope()
    val schedule = remember(settings.latitude, settings.longitude, settings.prayerOffsets) {
        app.prayerCalculator.calculateForDate(
            latitude = settings.latitude,
            longitude = settings.longitude,
            offsets = settings.prayerOffsets
        )
    }
    val formatter = remember { SimpleDateFormat("hh:mm a", Locale("ar")) }

    val prayers = listOf(
        Triple("الفجر", "fajr", Pair(schedule.fajr, settings.prayerOffsets.fajr)),
        Triple("الظهر", "dhuhr", Pair(schedule.dhuhr, settings.prayerOffsets.dhuhr)),
        Triple("العصر", "asr", Pair(schedule.asr, settings.prayerOffsets.asr)),
        Triple("المغرب", "maghrib", Pair(schedule.maghrib, settings.prayerOffsets.maghrib)),
        Triple("العشاء", "isha", Pair(schedule.isha, settings.prayerOffsets.isha))
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "التعديلات تُضاف تلقائياً فوق الحساب الفلكي طوال العام (صيفاً وشتاءً).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
            )
        }
        items(prayers) { (label, key, data) ->
            val (timeDate, offsetMin) = data
            Card(shape = RoundedCornerShape(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = formatter.format(timeDate),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FilledTonalIconButton(onClick = {
                            scope.launch { app.prefsRepo.updatePrayerOffset(key, -1) }
                        }) {
                            Icon(Icons.Default.Remove, contentDescription = "-1")
                        }
                        Text(
                            text = "${if (offsetMin > 0) "+" else ""}$offsetMin د",
                            modifier = Modifier.padding(horizontal = 10.dp),
                            style = MaterialTheme.typography.labelLarge
                        )
                        FilledTonalIconButton(onClick = {
                            scope.launch { app.prefsRepo.updatePrayerOffset(key, +1) }
                        }) {
                            Icon(Icons.Default.Add, contentDescription = "+1")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsTab(app: FadhakkirApp, settings: UserSettings) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Periodic Reminders Toggle
        item {
            Card(shape = RoundedCornerShape(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("تفعيل تنبيهات الأذكار الدورية", style = MaterialTheme.typography.titleMedium)
                        Text("بصوت واهتزاز مميز عبر قناة فَذَكِّر", style = MaterialTheme.typography.bodySmall)
                    }
                    Switch(
                        checked = settings.remindersEnabled,
                        onCheckedChange = { enabled ->
                            scope.launch {
                                app.prefsRepo.setRemindersEnabled(enabled)
                                if (enabled) {
                                    app.scheduler.scheduleNextPeriodicDhikr(settings.intervalMinutes)
                                } else {
                                    app.scheduler.cancelPeriodicDhikr()
                                }
                            }
                        }
                    )
                }
            }
        }

        // Interval Picker
        item {
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("الفاصل الزمني بين التنبيهات: كل ${settings.intervalMinutes} دقيقة", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(15L, 30L, 60L, 120L).forEach { mins ->
                            FilterChip(
                                selected = settings.intervalMinutes == mins,
                                onClick = {
                                    scope.launch {
                                        app.prefsRepo.setIntervalMinutes(mins)
                                        if (settings.remindersEnabled) {
                                            app.scheduler.scheduleNextPeriodicDhikr(mins)
                                        }
                                    }
                                },
                                label = { Text("$mins د") }
                            )
                        }
                    }
                }
            }
        }

        // Hijri Offset Slider (-3..+3)
        item {
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("تعديل التاريخ الهجري (لرؤية الهلال ويوم عرفة): ${settings.hijriOffsetDays} يوم", style = MaterialTheme.typography.titleSmall)
                    Slider(
                        value = settings.hijriOffsetDays.toFloat(),
                        onValueChange = { v ->
                            scope.launch { app.prefsRepo.setHijriOffsetDays(v.toInt()) }
                        },
                        valueRange = -3f..3f,
                        steps = 5
                    )
                }
            }
        }

        // Permissions & Test Notification
        item {
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("الأذونات واختبار التنبيه", style = MaterialTheme.typography.titleSmall)

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                    ) {
                        Button(
                            onClick = { notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("منح إذن الإشعارات")
                        }
                    }

                    if (!app.scheduler.canScheduleExact()) {
                        OutlinedButton(
                            onClick = {
                                app.scheduler.buildExactAlarmSettingsIntent()?.let { context.startActivity(it) }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("منح إذن التنبيهات الدقيقة (SCHEDULE_EXACT_ALARM)")
                        }
                    }

                    Button(
                        onClick = {
                            app.notifier.showDhikrNotification(
                                notificationId = 9999,
                                channelId = FadhakkirNotificationManager.CHANNEL_DHIKR,
                                title = "فَذَكِّر — اختبار التنبيه",
                                dhikrText = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ",
                                reference = "متفق عليه"
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("تجربة إشعار فَذَكِّر الآن")
                    }
                }
            }
        }
    }
}
