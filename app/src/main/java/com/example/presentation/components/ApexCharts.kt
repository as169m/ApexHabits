package com.example.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import kotlin.math.max

@Composable
fun BarChartCanvas(
    values: List<Float>,
    labels: List<String>,
    barColor: Color = MaterialTheme.colorScheme.primary,
    secondaryColor: Color = ApexTheme.extended.success,
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .height(170.dp)
) {
    val maxVal = max(1f, values.maxOrNull() ?: 1f)
    val trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant

    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            if (values.isEmpty()) return@Canvas
            val count = values.size
            val gap = size.width * 0.03f
            val barWidth = ((size.width - gap * (count + 1)) / count).coerceAtLeast(8f)
            values.forEachIndexed { idx, raw ->
                val ratio = (raw / maxVal).coerceIn(0f, 1f)
                val x = gap + idx * (barWidth + gap)
                // Background track
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset(x, 0f),
                    size = Size(barWidth, size.height),
                    cornerRadius = CornerRadius(10f, 10f)
                )
                // Value bar
                val h = size.height * ratio
                if (h > 2f) {
                    drawRoundRect(
                        brush = Brush.verticalGradient(listOf(secondaryColor, barColor)),
                        topLeft = Offset(x, size.height - h),
                        size = Size(barWidth, h),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            labels.forEach { lbl ->
                Text(
                    text = lbl,
                    style = MaterialTheme.typography.labelSmall,
                    color = labelColor,
                    maxLines = 1,
                    overflow = TextOverflow.Clip
                )
            }
        }
    }
}

@Composable
fun LineChartCanvas(
    values: List<Float>, // 0..1
    lineColor: Color = MaterialTheme.colorScheme.primary,
    fillColor: Color = lineColor.copy(alpha = 0.22f),
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .height(160.dp)
) {
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
    Canvas(modifier = modifier) {
        // Horizontal guides
        for (i in 0..3) {
            val y = size.height * (i / 3f)
            drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
        }
        if (values.size < 2) return@Canvas
        val stepX = size.width / (values.size - 1).coerceAtLeast(1)
        val path = Path()
        val fillPath = Path()
        values.forEachIndexed { idx, v ->
            val x = idx * stepX
            val y = size.height * (1f - v.coerceIn(0f, 1f))
            if (idx == 0) {
                path.moveTo(x, y)
                fillPath.moveTo(x, size.height)
                fillPath.lineTo(x, y)
            } else {
                path.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
        }
        fillPath.lineTo(size.width, size.height)
        fillPath.close()
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(listOf(fillColor, Color.Transparent))
        )
        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        values.forEachIndexed { idx, v ->
            if (values.size <= 14 || idx == values.lastIndex) {
                val x = idx * stepX
                val y = size.height * (1f - v.coerceIn(0f, 1f))
                drawCircle(color = lineColor, radius = 4.dp.toPx(), center = Offset(x, y))
            }
        }
    }
}

data class DonutSlice(val label: String, val value: Float, val color: Color)

@Composable
fun DonutChartCanvas(
    slices: List<DonutSlice>,
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .height(170.dp)
) {
    val total = slices.sumOf { it.value.toDouble() }.toFloat().coerceAtLeast(1f)
    val track = MaterialTheme.colorScheme.outline
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(144.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                val stroke = 20.dp.toPx()
                if (slices.isEmpty() || slices.all { it.value <= 0f }) {
                    drawArc(track, 0f, 360f, false, style = Stroke(stroke))
                } else {
                    var start = -90f
                    slices.filter { it.value > 0f }.forEach { s ->
                        val sweep = (s.value / total) * 360f
                        drawArc(
                            color = s.color,
                            startAngle = start,
                            sweepAngle = (sweep - 2f).coerceAtLeast(1f),
                            useCenter = false,
                            style = Stroke(stroke, cap = StrokeCap.Butt)
                        )
                        start += sweep
                    }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "${slices.size}",
                    style = ApexMonoStyle.copy(fontSize = 20.sp),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text("Cats", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            slices.take(5).forEach { s ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(10.dp).clip(RoundedCornerShape(3.dp)).background(s.color))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        s.label,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "${((s.value / total) * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun ContributionHeatmap(
    levels: List<Int>, // 0..4, newest last
    columns: Int = 18,
    accentColor: Color = ApexTheme.extended.success,
    modifier: Modifier = Modifier.fillMaxWidth()
) {
    val rows = 7
    val padded = if (levels.size >= rows * columns) {
        levels.takeLast(rows * columns)
    } else {
        List(rows * columns - levels.size) { 0 } + levels
    }
    val emptyColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
    Canvas(
        modifier = modifier.height(114.dp)
    ) {
        val gap = 4.dp.toPx()
        val cellW = (size.width - gap * (columns - 1)) / columns
        val cellH = (size.height - gap * (rows - 1)) / rows
        val cell = minOf(cellW, cellH).coerceAtLeast(4f)
        for (c in 0 until columns) {
            for (r in 0 until rows) {
                val idx = c * rows + r
                val lvl = padded.getOrNull(idx) ?: 0
                val col = when (lvl) {
                    0 -> emptyColor
                    1 -> accentColor.copy(alpha = 0.28f)
                    2 -> accentColor.copy(alpha = 0.52f)
                    3 -> accentColor.copy(alpha = 0.78f)
                    else -> accentColor
                }
                drawRoundRect(
                    color = col,
                    topLeft = Offset(c * (cell + gap), r * (cell + gap)),
                    size = Size(cell, cell),
                    cornerRadius = CornerRadius(4f, 4f)
                )
            }
        }
    }
}

@Composable
fun ComparisonProgressRow(
    label: String,
    ratio: Float,
    color: Color,
    trailing: String
) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onBackground, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            Text(trailing, style = MaterialTheme.typography.labelSmall, color = color)
        }
        Spacer(Modifier.height(5.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(ratio.coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(999.dp))
                    .background(color)
            )
        }
    }
}
