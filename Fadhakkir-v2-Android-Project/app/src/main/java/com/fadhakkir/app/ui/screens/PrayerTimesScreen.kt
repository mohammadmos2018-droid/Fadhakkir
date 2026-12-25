package com.fadhakkir.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fadhakkir.app.data.UserSettings
import com.fadhakkir.app.domain.PrayerDisplayItem
import com.fadhakkir.app.domain.PrayerOffsets
import com.fadhakkir.app.domain.PrayerTimesManager
import com.fadhakkir.app.ui.components.FadhakkirGradientHeaderCard
import com.fadhakkir.app.ui.theme.FadhakkirPalette
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerTimesScreen(
    settings: UserSettings,
    onCitySelected: (String, Double, Double, String) -> Unit,
    onOffsetsChanged: (PrayerOffsets) -> Unit
) {
    var showCitySheet by remember { mutableStateOf(false) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            nowMillis = System.currentTimeMillis()
        }
    }

    val prayers = remember(
        settings.latitude,
        settings.longitude,
        settings.prayerOffsets,
        settings.prayerMethodName
    ) {
        PrayerTimesManager.getDisplayList(
            settings.latitude,
            settings.longitude,
            settings.prayerOffsets,
            settings.prayerMethodName
        )
    }

    val nextSummary = remember(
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

    val hasAnyOffset = settings.prayerOffsets != PrayerOffsets()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            FadhakkirGradientHeaderCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("المدينة المختارة", style = MaterialTheme.typography.labelSmall, color = FadhakkirPalette.GoldLight)
                        Text(settings.cityName, style = MaterialTheme.typography.headlineSmall, color = Color.White)
                    }
                    Surface(
                        onClick = { showCitySheet = true },
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.16f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.LocationCity, contentDescription = null, tint = FadhakkirPalette.GoldLight, modifier = Modifier.size(18.dp))
                            Text("تغيير", style = MaterialTheme.typography.labelLarge, color = Color.White)
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "القادمة: صلاة ${nextSummary.arabicName} (${nextSummary.formattedTime})",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White
                    )
                    Text(
                        text = nextSummary.remainingText,
                        style = MaterialTheme.typography.titleMedium,
                        color = FadhakkirPalette.GoldLight,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "التعديل اليدوي (ينعكس فلكيًا طوال السنة)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
                if (hasAnyOffset) {
                    TextButton(onClick = { onOffsetsChanged(PrayerOffsets()) }) {
                        Text("تصفير الإزاحات", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        items(prayers, key = { it.key }) { prayer ->
            PrayerOffsetCard(
                item = prayer,
                onAdjust = { delta ->
                    val cur = settings.prayerOffsets
                    val updated = when (prayer.key) {
                        "fajr" -> cur.copy(fajr = (cur.fajr + delta).coerceIn(-30, 30))
                        "dhuhr" -> cur.copy(dhuhr = (cur.dhuhr + delta).coerceIn(-30, 30))
                        "asr" -> cur.copy(asr = (cur.asr + delta).coerceIn(-30, 30))
                        "maghrib" -> cur.copy(maghrib = (cur.maghrib + delta).coerceIn(-30, 30))
                        "isha" -> cur.copy(isha = (cur.isha + delta).coerceIn(-30, 30))
                        else -> cur
                    }
                    onOffsetsChanged(updated)
                }
            )
        }
    }

    if (showCitySheet) {
        ModalBottomSheet(onDismissRequest = { showCitySheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    text = "اختر مدينتك",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                LazyColumn(
                    modifier = Modifier.heightIn(max = 380.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(PrayerTimesManager.presetCities) { city ->
                        val selected = city.nameAr == settings.cityName
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onCitySelected(city.nameAr, city.latitude, city.longitude, city.methodName)
                                    showCitySheet = false
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(city.nameAr, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    city.countryAr,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun prayerIcon(key: String): ImageVector = when (key) {
    "fajr" -> Icons.Rounded.WbTwilight
    "dhuhr" -> Icons.Rounded.WbSunny
    "asr" -> Icons.Rounded.LightMode
    "maghrib" -> Icons.Rounded.Brightness4
    else -> Icons.Rounded.NightsStay
}

@Composable
private fun PrayerOffsetCard(
    item: PrayerDisplayItem,
    onAdjust: (Int) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (item.isNext) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (item.isNext) 1.5.dp else 1.dp,
            color = if (item.isNext) MaterialTheme.colorScheme.primary.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
        ),
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (item.isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = prayerIcon(item.key),
                            contentDescription = null,
                            tint = if (item.isNext) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(text = item.arabicName, style = MaterialTheme.typography.titleMedium)
                        if (item.isNext) {
                            Surface(
                                shape = CircleShape,
                                color = FadhakkirPalette.GoldAccent.copy(alpha = 0.25f)
                            ) {
                                Text(
                                    text = "التالية",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = item.formattedTime,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    IconButton(onClick = { onAdjust(-1) }, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Rounded.Remove, contentDescription = "إنقاص دقيقة", modifier = Modifier.size(18.dp))
                    }
                    Text(
                        text = "${if (item.offsetMinutes > 0) "+" else ""}${item.offsetMinutes} د",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                    IconButton(onClick = { onAdjust(1) }, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Rounded.Add, contentDescription = "زيادة دقيقة", modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}
