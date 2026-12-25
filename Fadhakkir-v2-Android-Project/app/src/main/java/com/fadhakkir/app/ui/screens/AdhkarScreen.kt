package com.fadhakkir.app.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fadhakkir.app.data.AdhkarRepository
import com.fadhakkir.app.data.DhikrItem
import com.fadhakkir.app.ui.theme.FadhakkirPalette
import com.fadhakkir.app.ui.theme.LocalUthmanicFont

@Composable
fun AdhkarScreen(initialTab: Int = 0) {
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) } // 0 صباح، 1 مساء، 2 مسبحة
    val counters = remember { mutableStateMapOf<String, Int>() }

    Column(modifier = Modifier.fillMaxSize()) {
        // شريط تبويب حديث بنمط الكبسولات
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("أذكار الصباح", "أذكار المساء", "مسبحة حرة").forEachIndexed { idx, label ->
                    val isSelected = selectedTab == idx
                    Surface(
                        onClick = { selectedTab = idx },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    }
                }
            }
        }

        if (selectedTab == 2) {
            FreeTasbihView()
        } else {
            val itemsList = if (selectedTab == 0) AdhkarRepository.morningAdhkar else AdhkarRepository.eveningAdhkar
            val completedCount = itemsList.count { (counters[it.id] ?: 0) >= it.targetCount }
            val overallProgress by animateFloatAsState(
                targetValue = if (itemsList.isEmpty()) 0f else completedCount.toFloat() / itemsList.size,
                label = "overall_adhkar_progress"
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "الإنجاز: $completedCount من ${itemsList.size} أذكار",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (completedCount > 0) {
                        TextButton(
                            onClick = { itemsList.forEach { counters[it.id] = 0 } },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                        ) {
                            Text("تصفير الكل", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                LinearProgressIndicator(
                    progress = { overallProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(CircleShape),
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(itemsList, key = { it.id }) { dhikr ->
                    val count = counters[dhikr.id] ?: 0
                    DhikrCounterCard(
                        item = dhikr,
                        currentCount = count,
                        onIncrement = {
                            if (count < dhikr.targetCount) {
                                counters[dhikr.id] = count + 1
                            }
                        },
                        onReset = { counters[dhikr.id] = 0 }
                    )
                }
            }
        }
    }
}

@Composable
private fun DhikrCounterCard(
    item: DhikrItem,
    currentCount: Int,
    onIncrement: () -> Unit,
    onReset: () -> Unit
) {
    val uthmanicFont = LocalUthmanicFont.current
    val haptic = LocalHapticFeedback.current
    val isDone = currentCount >= item.targetCount
    val animatedProgress by animateFloatAsState(
        targetValue = (currentCount.toFloat() / item.targetCount.toFloat()).coerceIn(0f, 1f),
        label = "dhikr_ring"
    )

    Surface(
        onClick = {
            if (!isDone) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onIncrement()
            }
        },
        shape = RoundedCornerShape(22.dp),
        color = if (isDone) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isDone) 1.5.dp else 1.dp,
            color = if (isDone) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
        ),
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                IconButton(onClick = onReset, modifier = Modifier.size(34.dp)) {
                    Icon(
                        Icons.Rounded.Refresh,
                        contentDescription = "إعادة العداد",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            if (item.isQuranic) {
                Text(
                    text = item.text,
                    fontFamily = uthmanicFont,
                    fontSize = 22.sp,
                    lineHeight = 40.sp,
                    textAlign = TextAlign.Justify,
                    color = MaterialTheme.colorScheme.onSurface
                )
            } else {
                Text(
                    text = item.text,
                    style = MaterialTheme.typography.bodyLarge,
                    lineHeight = 30.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.reference,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )

                Spacer(Modifier.width(10.dp))

                // حلقة العداد الدائرية التفاعلية
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(54.dp)
                ) {
                    CircularProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier.fillMaxSize(),
                        strokeWidth = 4.5.dp,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        color = if (isDone) MaterialTheme.colorScheme.primary else FadhakkirPalette.GoldAccent
                    )
                    if (isDone) {
                        Icon(
                            Icons.Rounded.Check,
                            contentDescription = "مكتمل",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    } else {
                        Text(
                            text = "${item.targetCount - currentCount}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FreeTasbihView() {
    val haptic = LocalHapticFeedback.current
    var selectedDhikr by remember { mutableStateOf(AdhkarRepository.freeTasbihList.first()) }
    var count by remember { mutableIntStateOf(0) }
    var target by remember { mutableIntStateOf(33) }

    val progress by animateFloatAsState(
        targetValue = (count % target).toFloat() / target.toFloat(),
        label = "free_tasbih"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AdhkarRepository.freeTasbihList.forEach { dhikr ->
                FilterChip(
                    selected = selectedDhikr == dhikr,
                    onClick = { selectedDhikr = dhikr; count = 0 },
                    label = { Text(dhikr) },
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(
                text = selectedDhikr,
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.primary
            )

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(220.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                FadhakkirPalette.EmeraldMid,
                                FadhakkirPalette.EmeraldDeep
                            )
                        )
                    )
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        count++
                    }
            ) {
                CircularProgressIndicator(
                    progress = { if (count > 0 && count % target == 0) 1f else progress },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp),
                    strokeWidth = 7.dp,
                    color = FadhakkirPalette.GoldLight,
                    trackColor = Color.White.copy(alpha = 0.16f)
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$count",
                        fontSize = 52.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "اضغط للتسبيح",
                        style = MaterialTheme.typography.labelMedium,
                        color = FadhakkirPalette.GoldLight
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(33, 100, 1000).forEach { goal ->
                    FilterChip(
                        selected = target == goal,
                        onClick = { target = goal },
                        label = { Text("الهدف $goal") }
                    )
                }
            }
            FilledTonalButton(onClick = { count = 0 }, shape = RoundedCornerShape(12.dp)) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("تصفير")
            }
        }
    }
}
