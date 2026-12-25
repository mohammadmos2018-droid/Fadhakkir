package com.fadhakkir.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.fadhakkir.app.ui.theme.FadhakkirPalette
import kotlin.math.cos
import kotlin.math.sin

/**
 * خلفية زخرفية إسلامية ناعمة تُرسم هندسيًا بـ Canvas دون استهلاك ذاكرة صور إضافية.
 */
@Composable
fun IslamicGeometricOverlay(
    modifier: Modifier = Modifier,
    lineColor: Color = Color.White.copy(alpha = 0.08f)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.14f
        val cy = h * 0.28f
        val outerR = minOf(w, h) * 0.58f
        val innerR = outerR * 0.48f

        // نجمة ثمانية هندسية هادئة
        val path = Path()
        val points = 16
        for (i in 0 until points) {
            val angle = Math.toRadians(i * (360.0 / points))
            val r = if (i % 2 == 0) outerR else innerR
            val x = cx + (r * cos(angle)).toFloat()
            val y = cy + (r * sin(angle)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        drawPath(path = path, color = lineColor, style = Stroke(width = 2f))
        drawCircle(color = lineColor, radius = outerR * 0.72f, center = Offset(cx, cy), style = Stroke(width = 1.5f))
        drawCircle(color = lineColor.copy(alpha = 0.05f), radius = outerR * 1.05f, center = Offset(w * 0.92f, h * 0.85f), style = Stroke(width = 2f))
    }
}

@Composable
fun FadhakkirGradientHeaderCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val gradient = Brush.linearGradient(
        colors = listOf(
            FadhakkirPalette.EmeraldDeep,
            FadhakkirPalette.EmeraldMid,
            FadhakkirPalette.SlateBlue
        )
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(gradient)
    ) {
        IslamicGeometricOverlay(modifier = Modifier.matchParentSize())
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            content = content
        )
    }
}

@Composable
fun ElegantSurfaceCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            content = content
        )
    }
}

/**
 * منتقي الفاصل الزمني المرن: يبدأ من دقيقة واحدة (1 دقيقة) ويدعم الإدخال اليدوي لأي رقم.
 */
@Composable
fun FlexibleIntervalSelector(
    selectedMinutes: Int,
    onMinutesSelected: (Int) -> Unit
) {
    val quickOptions = listOf(1, 2, 3, 5, 10, 15, 30, 60, 120)
    var manualInput by remember(selectedMinutes) { mutableStateOf(selectedMinutes.toString()) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            quickOptions.forEach { mins ->
                val label = when {
                    mins == 1 -> "كل دقيقة"
                    mins == 2 -> "دقيقتان"
                    mins < 60 -> "$mins د"
                    mins == 60 -> "ساعة"
                    else -> "${mins / 60} ساعات"
                }
                FilterChip(
                    selected = selectedMinutes == mins,
                    onClick = {
                        manualInput = mins.toString()
                        onMinutesSelected(mins)
                    },
                    label = { Text(label) },
                    shape = RoundedCornerShape(12.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = manualInput,
                onValueChange = { raw ->
                    val filtered = raw.filter { it.isDigit() }.take(4)
                    manualInput = filtered
                    val parsed = filtered.toIntOrNull()
                    if (parsed != null && parsed in 1..1440) {
                        onMinutesSelected(parsed)
                    }
                },
                label = { Text("أو أدخل أي عدد دقائق (من ١ إلى ١٤٤٠)") },
                leadingIcon = { Icon(Icons.Rounded.Timer, contentDescription = null) },
                suffix = { Text("دقيقة") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

fun formatArabicInterval(minutes: Int): String {
    return when {
        minutes <= 1 -> "كل دقيقة واحدة"
        minutes == 2 -> "كل دقيقتين"
        minutes in 3..10 -> "كل $minutes دقائق"
        minutes == 60 -> "كل ساعة"
        minutes == 120 -> "كل ساعتين"
        else -> "كل $minutes دقيقة"
    }
}

@Composable
fun StatusPill(
    text: String,
    active: Boolean
) {
    Surface(
        shape = CircleShape,
        color = if (active) Color(0xFF1F7A54).copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(if (active) Color(0xFF1F7A54) else MaterialTheme.colorScheme.onSurfaceVariant)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = if (active) Color(0xFF1A6A49) else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
