package com.fadhakkir.app.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fadhakkir.app.alarm.DhikrAlarmScheduler
import com.fadhakkir.app.data.AdhkarRepository
import com.fadhakkir.app.data.UserSettings
import com.fadhakkir.app.domain.HijriCalendarManager
import com.fadhakkir.app.domain.PrayerTimesManager
import com.fadhakkir.app.ui.components.ElegantSurfaceCard
import com.fadhakkir.app.ui.components.FadhakkirGradientHeaderCard
import com.fadhakkir.app.ui.components.StatusPill
import com.fadhakkir.app.ui.components.formatArabicInterval
import com.fadhakkir.app.ui.theme.FadhakkirPalette
import com.fadhakkir.app.ui.theme.LocalUthmanicFont
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime

@Composable
fun HomeScreen(
    settings: UserSettings,
    onOpenMorningAdhkar: () -> Unit,
    onOpenEveningAdhkar: () -> Unit,
    onOpenPrayers: () -> Unit,
    onOpenCustom: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val uthmanicFont = LocalUthmanicFont.current

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            nowMillis = System.currentTimeMillis()
        }
    }

    val dayInfo = remember(settings.hijriOffset) {
        HijriCalendarManager.getTodayInfo(settings.hijriOffset)
    }
    val nextPrayer = remember(
        nowMillis,
        settings.latitude,
        settings.longitude,
        settings.prayerOffsets,
        settings.prayerMethodName
    ) {
        PrayerTimesManager.getNextPrayerSummary(
            settings.latitude,
            settings.longitude,
            settings.prayerOffsets,
            settings.prayerMethodName,
            nowMillis
        )
    }

    val currentHour = remember { LocalTime.now().hour }
    val greeting = when (currentHour) {
        in 4..11 -> "صباح الذكر والطمأنينة"
        in 12..16 -> "طاب يومك بذكر الله"
        else -> "مساء السكينة والذكر"
    }

    var quickTasbihCount by remember { mutableIntStateOf(0) }
    var quickDhikrIdx by remember { mutableIntStateOf(0) }
    val canExactAlarm = DhikrAlarmScheduler.canScheduleExact(context)
    val todayIso = LocalDate.now().toString()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. بطاقة الهيرو العلوية (التاريخ الهجري + العد التنازلي المباشر للصلاة القادمة)
        FadhakkirGradientHeaderCard(
            modifier = Modifier.clickable { onOpenPrayers() }
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = greeting,
                        style = MaterialTheme.typography.labelMedium,
                        color = FadhakkirPalette.GoldLight
                    )
                    Text(
                        text = "${dayInfo.arabicDayName}، ${dayInfo.formattedHijriDate}",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.14f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = FadhakkirPalette.GoldLight,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = settings.cityName,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.14f))
            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "الصلاة القادمة",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.78f)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "صلاة ${nextPrayer.arabicName}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = FadhakkirPalette.GoldAccent.copy(alpha = 0.25f)
                        ) {
                            Text(
                                text = nextPrayer.formattedTime,
                                style = MaterialTheme.typography.labelMedium,
                                color = FadhakkirPalette.GoldLight,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "المتبقي للأذان",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.75f)
                    )
                    Text(
                        text = nextPrayer.remainingText,
                        style = MaterialTheme.typography.titleLarge,
                        color = FadhakkirPalette.GoldLight,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // تنبيه إذن المنبه الدقيق (أندرويد 12+)
        if (!canExactAlarm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ElegantSurfaceCard(
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                borderColor = FadhakkirPalette.GoldAccent.copy(alpha = 0.5f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.AlarmOn, contentDescription = null, tint = MaterialTheme.colorScheme.onTertiaryContainer)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "فعّل إذن التنبيه الدقيق",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        Text(
                            text = "ليصلك التذكير في موعده بالثانية حتى عند قفل الشاشة.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f)
                        )
                    }
                    FilledTonalButton(
                        onClick = {
                            context.startActivity(
                                Intent(
                                    Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                    Uri.parse("package:${context.packageName}")
                                )
                            )
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("تفعيل")
                    }
                }
            }
        }

        // 2. بطاقة الآية القرآنية بإطار ذهبي هادئ وخط المصحف العثماني
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.2.dp, FadhakkirPalette.GoldAccent.copy(alpha = 0.45f)),
            tonalElevation = 1.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.tertiaryContainer
                ) {
                    Text(
                        text = "﴿ وَاذْكُر رَّبَّكَ إِذَا نَسِيتَ ﴾",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }

                Text(
                    text = AdhkarRepository.SURAH_AL_KAHF_24,
                    fontFamily = uthmanicFont,
                    fontSize = 23.sp,
                    lineHeight = 42.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = AdhkarRepository.SURAH_AL_KAHF_REF,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }

        // 3. بطاقة مناسبة اليوم التلقائية (الجمعة / عرفة)
        if (dayInfo.specialOccasionTitle != null && dayInfo.specialDhikr != null) {
            ElegantSurfaceCard(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = FadhakkirPalette.GoldAccent)
                    Text(
                        text = dayInfo.specialOccasionTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = dayInfo.specialDhikr,
                    style = MaterialTheme.typography.bodyLarge,
                    lineHeight = 28.sp,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }

        // 4. أزرار سريعة لأذكار الصباح والمساء بتصميم بطاقات متقابلة
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickAdhkarTile(
                title = "أذكار الصباح",
                subtitle = "٧ أذكار ثابتة",
                icon = Icons.Rounded.WbSunny,
                tint = Color(0xFFB97D2B),
                bg = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                onClick = onOpenMorningAdhkar,
                modifier = Modifier.weight(1f)
            )
            QuickAdhkarTile(
                title = "أذكار المساء",
                subtitle = "٧ أذكار ثابتة",
                icon = Icons.Rounded.NightsStay,
                tint = MaterialTheme.colorScheme.secondary,
                bg = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                onClick = onOpenEveningAdhkar,
                modifier = Modifier.weight(1f)
            )
        }

        // 5. مسبحة سريعة مباشرة في الرئيسية
        ElegantSurfaceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("تسبيح سريع", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                Row {
                    IconButton(
                        onClick = {
                            quickDhikrIdx = (quickDhikrIdx + 1) % AdhkarRepository.freeTasbihList.size
                            quickTasbihCount = 0
                        },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(Icons.Rounded.SwapHoriz, contentDescription = "تبديل الذكر", modifier = Modifier.size(20.dp))
                    }
                    IconButton(
                        onClick = { quickTasbihCount = 0 },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "تصفير", modifier = Modifier.size(18.dp))
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f))
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        quickTasbihCount++
                    }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = AdhkarRepository.freeTasbihList[quickDhikrIdx],
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "اضغط هنا للتسبيح",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(52.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "$quickTasbihCount",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }

        // 6. لوحة حالة التذكيرات النشطة (الدورية والمخصصة) مع اختبار فوري
        ElegantSurfaceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("حالة التذكيرات", style = MaterialTheme.typography.titleSmall)
                TextButton(onClick = onOpenSettings) {
                    Text("تعديل التوقيت")
                }
            }

            Spacer(Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("الأذكار الدورية", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                    Text(
                        text = if (settings.generalReminderEnabled) formatArabicInterval(settings.generalIntervalMinutes) else "متوقفة حاليًا",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusPill(
                    text = if (settings.generalReminderEnabled) "نشط" else "متوقف",
                    active = settings.generalReminderEnabled
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenCustom() },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("الذكر المخصص", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                    Text(
                        text = when {
                            !settings.customReminderEnabled || settings.customDhikrText.isBlank() -> "اضغط لإضافة ذكر مخصص بنغمة مميزة"
                            settings.singleDayOnlyDateIso == todayIso -> "مخصص لليوم فقط — ${formatArabicInterval(settings.customIntervalMinutes)}"
                            else -> formatArabicInterval(settings.customIntervalMinutes)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusPill(
                    text = if (settings.customReminderEnabled && settings.customDhikrText.isNotBlank()) "نشط" else "غير مفعل",
                    active = settings.customReminderEnabled && settings.customDhikrText.isNotBlank()
                )
            }
        }

        Spacer(Modifier.height(6.dp))
    }
}

@Composable
private fun QuickAdhkarTile(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    bg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = bg,
        border = BorderStroke(1.dp, tint.copy(alpha = 0.22f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = tint.copy(alpha = 0.16f),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
                }
            }
            Column {
                Text(text = title, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
