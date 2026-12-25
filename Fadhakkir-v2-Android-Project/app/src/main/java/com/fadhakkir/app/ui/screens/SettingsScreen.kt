package com.fadhakkir.app.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.fadhakkir.app.alarm.DhikrAlarmScheduler
import com.fadhakkir.app.data.UserSettings
import com.fadhakkir.app.domain.HijriCalendarManager
import com.fadhakkir.app.ui.components.ElegantSurfaceCard
import com.fadhakkir.app.ui.components.FlexibleIntervalSelector
import com.fadhakkir.app.ui.components.StatusPill
import com.fadhakkir.app.ui.components.formatArabicInterval

@Composable
fun SettingsScreen(
    settings: UserSettings,
    onDarkModeChange: (Int) -> Unit,
    onHijriOffsetChange: (Int) -> Unit,
    onGeneralReminderChange: (Boolean, Int) -> Unit
) {
    val context = LocalContext.current
    val dayInfo = remember(settings.hijriOffset) {
        HijriCalendarManager.getTodayInfo(settings.hijriOffset)
    }
    val canExact = DhikrAlarmScheduler.canScheduleExact(context)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. إعدادات التذكير الدوري (تبدأ من دقيقة واحدة!)
        ElegantSurfaceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("التذكير الدوري بالأذكار", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = if (settings.generalReminderEnabled) formatArabicInterval(settings.generalIntervalMinutes) else "متوقف",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Switch(
                    checked = settings.generalReminderEnabled,
                    onCheckedChange = { onGeneralReminderChange(it, settings.generalIntervalMinutes) }
                )
            }

            Spacer(Modifier.height(12.dp))

            FlexibleIntervalSelector(
                selectedMinutes = settings.generalIntervalMinutes,
                onMinutesSelected = { mins ->
                    onGeneralReminderChange(settings.generalReminderEnabled, mins)
                }
            )

            Spacer(Modifier.height(10.dp))
            FilledTonalButton(
                onClick = { DhikrAlarmScheduler.sendTestNotificationNow(context, isCustom = false) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("تجربة الإشعار الدوري الآن")
            }
        }

        // 2. ضبط التقويم الهجري
        ElegantSurfaceCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("ضبط التقويم الهجري (أم القرى)", style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "التاريخ الحالي: ${dayInfo.arabicDayName}، ${dayInfo.formattedHijriDate}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("إزاحة اليوم (-٣ إلى +٣):", style = MaterialTheme.typography.bodyMedium)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onHijriOffsetChange((settings.hijriOffset - 1).coerceIn(-3, 3)) }
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = "إنقاص يوم")
                        }
                        Text("${settings.hijriOffset} يوم", style = MaterialTheme.typography.titleSmall)
                        IconButton(
                            onClick = { onHijriOffsetChange((settings.hijriOffset + 1).coerceIn(-3, 3)) }
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "زيادة يوم")
                        }
                    }
                }
            }
        }

        // 3. المظهر والوضع الليلي
        ElegantSurfaceCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("المظهر والوضع الليلي", style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(0 to "تلقائي", 1 to "نهاري", 2 to "ليلي").forEach { (mode, label) ->
                    FilterChip(
                        selected = settings.darkModeOverride == mode,
                        onClick = { onDarkModeChange(mode) },
                        label = { Text(label) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 4. أذونات العمل في الخلفية
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ElegantSurfaceCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("إذن المنبهات الدقيقة", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "ضروري لعمل التذكيرات كل دقيقة أو بانتظام في الخلفية.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    StatusPill(text = if (canExact) "مفعل" else "مطلوب", active = canExact)
                }
                if (!canExact) {
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            context.startActivity(
                                Intent(
                                    Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                    Uri.parse("package:${context.packageName}")
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("فتح إعدادات المنبه الدقيق")
                    }
                }
            }
        }

        // 5. عن التطبيق
        ElegantSurfaceCard(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)) {
            Text("تطبيق فَذَكِّر — الإصدار ٢.٠", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(4.dp))
            Text(
                text = "مرجعية الأذكار: السنة النبوية الصحيحة (الدرر السنية). يعمل التطبيق محليًا ويدعم هواتف 32 بت و 64 بت معًا.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
