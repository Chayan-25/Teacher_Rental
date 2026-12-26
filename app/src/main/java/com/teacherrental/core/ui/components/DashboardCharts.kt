package com.teacherrental.core.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.teacherrental.core.ui.theme.PrimaryBlue
import com.teacherrental.core.ui.theme.PrimaryIndigo
import com.teacherrental.core.ui.theme.SecondaryCyan

@Composable
fun SyllabusProgressRing(
    percent: Int,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(96.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(96.dp)) {
            val stroke = 10.dp.toPx()
            drawArc(
                color = Color(0xFFE2E8F0),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(PrimaryIndigo, SecondaryCyan, PrimaryBlue)
                ),
                startAngle = -90f,
                sweepAngle = 360f * (percent.coerceIn(0, 100) / 100f),
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Text(
            text = "$percent%",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun PerformanceLineChart(
    points: List<Pair<String, Float>>,
    lineColors: List<Color> = listOf(PrimaryIndigo, SecondaryCyan),
    gridColor: Color = Color(0xFFE2E8F0),
    labelColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    modifier: Modifier = Modifier
) {
    if (points.isEmpty()) return
    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
        ) {
            val w = size.width
            val h = size.height
            val paddingH = 18.dp.toPx()
            val usableW = (w - paddingH * 2).coerceAtLeast(1f)
            val usableH = (h - 24.dp.toPx()).coerceAtLeast(1f)

            val maxVal = (points.maxOfOrNull { it.second } ?: 1f).coerceAtLeast(1f)
            val minVal = (points.minOfOrNull { it.second } ?: 0f).coerceAtMost(maxVal - 1f)
            val range = (maxVal - minVal).coerceAtLeast(1f)

            val stepX = if (points.size > 1) usableW / (points.size - 1) else 0f
            val coords = points.mapIndexed { index, pair ->
                val x = paddingH + index * stepX
                val normalized = (pair.second - minVal) / range
                val y = 12.dp.toPx() + usableH * (1f - normalized)
                Offset(x, y)
            }

            // Vertical subtle guide lines
            coords.forEach { pt ->
                drawLine(
                    color = gridColor,
                    start = Offset(pt.x, pt.y),
                    end = Offset(pt.x, h),
                    strokeWidth = 1.dp.toPx()
                )
            }

            if (coords.size > 1) {
                val path = Path().apply {
                    moveTo(coords.first().x, coords.first().y)
                    for (i in 1 until coords.size) {
                        lineTo(coords[i].x, coords[i].y)
                    }
                }
                drawPath(
                    path = path,
                    brush = Brush.horizontalGradient(lineColors),
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            coords.forEach { pt ->
                drawCircle(color = Color.White, radius = 5.dp.toPx(), center = pt)
                drawCircle(
                    color = lineColors.first(),
                    radius = 5.dp.toPx(),
                    center = pt,
                    style = Stroke(width = 2.5.dp.toPx())
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            points.forEach { (label, _) ->
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = labelColor
                )
            }
        }
    }
}

data class DualSeriesPoint(val label: String, val primary: Float, val secondary: Float)

@Composable
fun DualActivityLineChart(
    data: List<DualSeriesPoint>,
    primaryColor: Color,
    secondaryColor: Color,
    gridColor: Color,
    labelColor: Color,
    modifier: Modifier = Modifier
) {
    if (data.isEmpty()) return
    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
        ) {
            val w = size.width
            val h = size.height
            val leftPad = 12.dp.toPx()
            val usableW = (w - leftPad * 2).coerceAtLeast(1f)
            val usableH = (h - 20.dp.toPx()).coerceAtLeast(1f)
            val maxVal = data.maxOf { maxOf(it.primary, it.secondary) }.coerceAtLeast(10f)

            // Horizontal dashed-feel grid lines
            for (i in 0..4) {
                val y = 10.dp.toPx() + usableH * (i / 4f)
                drawLine(
                    color = gridColor,
                    start = Offset(leftPad, y),
                    end = Offset(w - leftPad, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            val stepX = if (data.size > 1) usableW / (data.size - 1) else 0f

            fun buildCoords(selector: (DualSeriesPoint) -> Float): List<Offset> {
                return data.mapIndexed { idx, pt ->
                    val x = leftPad + idx * stepX
                    val y = 10.dp.toPx() + usableH * (1f - (selector(pt) / maxVal))
                    Offset(x, y)
                }
            }

            fun drawSeries(coords: List<Offset>, color: Color) {
                if (coords.size > 1) {
                    val path = Path().apply {
                        moveTo(coords.first().x, coords.first().y)
                        for (i in 1 until coords.size) {
                            val prev = coords[i - 1]
                            val curr = coords[i]
                            val midX = (prev.x + curr.x) / 2f
                            cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                        }
                    }
                    drawPath(
                        path = path,
                        color = color,
                        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                coords.forEach { pt ->
                    drawCircle(color = color, radius = 3.5.dp.toPx(), center = pt)
                }
            }

            drawSeries(buildCoords { it.secondary }, secondaryColor)
            drawSeries(buildCoords { it.primary }, primaryColor)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            data.forEach {
                Text(
                    text = it.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = labelColor
                )
            }
        }
    }
}

data class PieSlice(val label: String, val percent: Float, val color: Color)

@Composable
fun DistributionPieChart(
    slices: List<PieSlice>,
    modifier: Modifier = Modifier
) {
    val total = slices.sumOf { it.percent.toDouble() }.toFloat().coerceAtLeast(1f)
    Canvas(modifier = modifier.size(140.dp)) {
        val diameter = size.minDimension
        val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
        var startAngle = -90f
        slices.forEach { slice ->
            val sweep = 360f * (slice.percent / total)
            drawArc(
                color = slice.color,
                startAngle = startAngle,
                sweepAngle = sweep,
                useCenter = true,
                topLeft = topLeft,
                size = Size(diameter, diameter)
            )
            drawArc(
                color = Color(0xFF151E30),
                startAngle = startAngle,
                sweepAngle = sweep,
                useCenter = true,
                topLeft = topLeft,
                size = Size(diameter, diameter),
                style = Stroke(width = 2.dp.toPx())
            )
            startAngle += sweep
        }
    }
}
