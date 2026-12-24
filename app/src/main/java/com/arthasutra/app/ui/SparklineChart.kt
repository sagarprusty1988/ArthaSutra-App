package com.arthasutra.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject

fun JSONArray?.toDoubleList(): List<Double> {
    if (this == null) return emptyList()
    return (0 until length()).mapNotNull {
        val v = optDouble(it, Double.NaN)
        if (v.isNaN() || v.isInfinite()) null else v
    }
}

fun cleanItemDisplayName(item: JSONObject): String {
    val name = item.optString("name").trim()
    val schemeName = item.optString("schemeName").ifBlank { item.optString("scheme_name") }.trim()
    val tradingSym = item.optString("tradingsymbol").trim()
    val fundName = item.optString("fund").trim()
    val sym = item.optString("symbol").trim()
    return when {
        name.isNotBlank() && name != sym -> name
        schemeName.isNotBlank() -> schemeName
        fundName.isNotBlank() -> fundName
        name.isNotBlank() -> name
        tradingSym.isNotBlank() -> tradingSym
        else -> sym
    }
}

fun cleanAssetTypeLabel(item: JSONObject): String {
    val raw = item.optString("assetType", item.optString("asset_type", "")).trim().uppercase()
    val sym = item.optString("symbol").trim().uppercase()
    val exch = item.optString("exchange", "NSE").trim().uppercase()
    return when {
        raw == "MF" || raw == "MUTUAL_FUND" || sym.startsWith("INF") || sym.all { it.isDigit() } && sym.isNotEmpty() -> "Mutual Fund"
        raw == "ETF" -> "ETF • $exch"
        else -> exch.ifBlank { "Stock" }
    }
}

/**
 * Compact 1-month sparkline chart with soft gradient fill and optional reference line.
 */
@Composable
fun SparklineChart(
    points: List<Double>,
    lineColor: Color,
    modifier: Modifier = Modifier,
    referenceValue: Double? = null,
) {
    if (points.size < 2) {
        Surface(
            modifier = modifier.fillMaxWidth().height(56.dp),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    "Not enough price points for chart yet",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        return
    }

    val allVals = if (referenceValue != null && !referenceValue.isNaN()) points + referenceValue else points
    val minVal = allVals.minOrNull() ?: 0.0
    val maxVal = allVals.maxOrNull() ?: 1.0
    val span = (maxVal - minVal).takeIf { it > 0.0 } ?: 1.0

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(82.dp)
                .padding(vertical = 4.dp),
        ) {
            val w = size.width
            val h = size.height
            val stepX = w / (points.size - 1).coerceAtLeast(1)

            fun yFor(v: Double): Float = (h - ((v - minVal) / span).toFloat() * h).coerceIn(2f, h - 2f)

            if (referenceValue != null && !referenceValue.isNaN()) {
                val refY = yFor(referenceValue)
                drawLine(
                    color = lineColor.copy(alpha = 0.4f),
                    start = Offset(0f, refY),
                    end = Offset(w, refY),
                    strokeWidth = 2f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
                )
            }

            val linePath = Path()
            val fillPath = Path()
            points.forEachIndexed { idx, value ->
                val x = idx * stepX
                val y = yFor(value)
                if (idx == 0) {
                    linePath.moveTo(x, y)
                    fillPath.moveTo(x, h)
                    fillPath.lineTo(x, y)
                } else {
                    linePath.lineTo(x, y)
                    fillPath.lineTo(x, y)
                }
            }
            fillPath.lineTo((points.size - 1) * stepX, h)
            fillPath.close()

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(lineColor.copy(alpha = 0.28f), lineColor.copy(alpha = 0.02f)),
                    startY = 0f,
                    endY = h,
                ),
            )
            drawPath(
                path = linePath,
                color = lineColor,
                style = Stroke(width = 4f, cap = StrokeCap.Round, join = StrokeJoin.Round),
            )

            // Highlight latest point
            val lastX = (points.size - 1) * stepX
            val lastY = yFor(points.last())
            drawCircle(color = lineColor, radius = 7f, center = Offset(lastX, lastY))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                "1M Low: ${formatInr(points.minOrNull() ?: 0.0)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                "1M High: ${formatInr(points.maxOrNull() ?: 0.0)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * Simple horizontal range position bar (e.g. 52W Low ↔ High or Buy Target ↔ Sell Target).
 */
@Composable
fun RangePositionBar(
    current: Double,
    low: Double,
    high: Double,
    lowLabel: String,
    highLabel: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    if (high <= low || current.isNaN()) return
    val ratio = ((current - low) / (high - low)).toFloat().coerceIn(0f, 1f)
    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(modifier = Modifier.fillMaxWidth().height(16.dp)) {
            val cy = size.height / 2f
            val trackH = 8f
            drawRoundRect(
                color = color.copy(alpha = 0.18f),
                topLeft = Offset(0f, cy - trackH / 2f),
                size = Size(size.width, trackH),
                cornerRadius = CornerRadius(trackH, trackH),
            )
            val fillW = (size.width * ratio).coerceAtLeast(trackH)
            drawRoundRect(
                color = color,
                topLeft = Offset(0f, cy - trackH / 2f),
                size = Size(fillW, trackH),
                cornerRadius = CornerRadius(trackH, trackH),
            )
            drawCircle(
                color = color,
                radius = 10f,
                center = Offset(size.width * ratio, cy),
            )
        }
        Spacer(Modifier.height(2.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(lowLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(highLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun MetricCell(label: String, value: String, valueColor: Color = MaterialTheme.colorScheme.onSurface, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = valueColor)
    }
}
