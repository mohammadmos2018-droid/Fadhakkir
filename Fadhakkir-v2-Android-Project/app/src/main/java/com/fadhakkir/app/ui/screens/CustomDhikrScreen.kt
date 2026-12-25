package com.fadhakkir.app.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.fadhakkir.app.alarm.DhikrAlarmScheduler
import com.fadhakkir.app.data.AdhkarRepository
import com.fadhakkir.app.data.UserSettings
import com.fadhakkir.app.ui.components.ElegantSurfaceCard
import com.fadhakkir.app.ui.components.FadhakkirGradientHeaderCard
import com.fadhakkir.app.ui.components.FlexibleIntervalSelector
import com.fadhakkir.app.ui.components.formatArabicInterval
import com.fadhakkir.app.ui.theme.FadhakkirPalette
import java.time.LocalDate

@Composable
fun CustomDhikrScreen(
    settings: UserSettings,
    onSaveCustom: (enabled: Boolean, text: String, intervalMinutes: Int, singleDayIso: String) -> Unit
) {
    val context = LocalContext.current
    var enabled by remember(settings.customReminderEnabled) { mutableStateOf(settings.customReminderEnabled) }
    var text by remember(settings.customDhikrText) { mutableStateOf(settings.customDhikrText) }
    var interval by remember(settings.customIntervalMinutes) { mutableIntStateOf(settings.customIntervalMinutes) }
    val todayIso = LocalDate.now().toString()
    var onlyForToday by remember(settings.singleDayOnlyDateIso) {
        mutableStateOf(settings.singleDayOnlyDateIso == todayIso)
    }
    var savedFeedback by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        FadhakkirGradientHeaderCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = FadhakkirPalette.GoldLight)
                Text("الذكر المخصص المميز", style = MaterialTheme.typography.titleLarge, color = Color.White)
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "قناة إشعارات مستقلة بنغمة صوتية واهتزاز مختلفين عن الأذكار الدورية، ويمكنك ضبطها بدءًا من دقيقة واحدة.",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.88f)
            )
        }

        ElegantSurfaceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("تفعيل إشعار الذكر المخصص", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = if (enabled) "مفعّل (${formatArabicInterval(interval)})" else "متوقف حاليًا",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Switch(checked = enabled, onCheckedChange = { enabled = it; savedFeedback = false })
            }

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = text,
                onValueChange = { text = it; savedFeedback = false },
                label = { Text("نص الذكر المخصص") },
                placeholder = { Text("اكتب ذِكرك أو دعاءك هنا...") },
                minLines = 3,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(10.dp))
            Text("اقتراحات سريعة:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AdhkarRepository.customDhikrSuggestions.forEach { suggestion ->
                    SuggestionChip(
                        onClick = { text = suggestion; savedFeedback = false },
                        label = { Text(suggestion.take(28) + if (suggestion.length > 28) "..." else "") }
                    )
                }
            }
        }

        ElegantSurfaceCard {
            Text("الفاصل الزمني للتكرار (بدءًا من دقيقة واحدة)", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(10.dp))
            FlexibleIntervalSelector(
                selectedMinutes = interval,
                onMinutesSelected = { interval = it; savedFeedback = false }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp), color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("ذكر واحد فقط لهذا اليوم", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "يُوقف الأذكار الدورية اليوم ويُبقي هذا الذكر وحده طوال اليوم.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Switch(checked = onlyForToday, onCheckedChange = { onlyForToday = it; savedFeedback = false })
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = {
                    onSaveCustom(enabled, text.trim(), interval, if (onlyForToday) todayIso else "")
                    savedFeedback = true
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
            ) {
                Text("حفظ وجدولة الذكر")
            }

            FilledTonalButton(
                onClick = {
                    DhikrAlarmScheduler.sendTestNotificationNow(
                        context = context,
                        isCustom = true,
                        customText = text.trim()
                    )
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.height(52.dp)
            ) {
                Icon(Icons.Rounded.VolumeUp, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("تجربة")
            }
        }

        if (savedFeedback) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        text = "تم الحفظ وجدولة المنبه الدقيق (${formatArabicInterval(interval)}).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    }
}
