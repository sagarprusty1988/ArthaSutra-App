package com.arthasutra.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.arthasutra.app.data.AiApp
import kotlin.math.cos
import kotlin.math.sin

private val ClaudeTerracotta = Color(0xFFD97757)
private val ClaudeContainer = Color(0xFFFAF0EB)
private val GeminiBlue = Color(0xFF4285F4)
private val GeminiPurple = Color(0xFF9B72CB)
private val GeminiCoral = Color(0xFFD96570)
private val GeminiContainer = Color(0xFFEDF2FD)
private val ChatGptEmerald = Color(0xFF10A37F)

/**
 * Crisp vector brand badge for Claude, Gemini, and ChatGPT.
 * Optionally displays a small live green dot when the tool is connected.
 */
@Composable
fun AiBrandBadge(
    app: AiApp,
    size: Dp = 46.dp,
    showConnectedDot: Boolean = false,
) {
    val bgColor = when (app) {
        AiApp.CLAUDE -> ClaudeContainer
        AiApp.GEMINI -> GeminiContainer
        AiApp.CHATGPT -> ChatGptEmerald
    }
    val colors = semanticColors()

    Box(modifier = Modifier.size(size)) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(size * 0.30f))
                .background(bgColor),
            contentAlignment = Alignment.Center,
        ) {
            AiBrandGlyph(
                app = app,
                size = size * 0.60f,
                onSolidBrandBackground = (app == AiApp.CHATGPT),
            )
        }
        if (showConnectedDot) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 2.dp, y = 2.dp)
                    .size(13.dp)
                    .clip(CircleShape)
                    .background(colors.green)
                    .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape),
            )
        }
    }
}

/**
 * Clean standalone vector glyph for Gemini, Claude, and ChatGPT.
 * Reusable in cards, bottom sheet headers, and provider chips.
 */
@Composable
fun AiBrandGlyph(
    app: AiApp,
    size: Dp = 20.dp,
    onSolidBrandBackground: Boolean = false,
) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val r = minOf(w, h) / 2f

        when (app) {
            AiApp.GEMINI -> {
                // Official 4-point concave sparkle star with Gemini blue->purple->coral gradient
                val star = Path().apply {
                    moveTo(cx, cy - r)
                    cubicTo(cx + r * 0.08f, cy - r * 0.16f, cx + r * 0.16f, cy - r * 0.08f, cx + r, cy)
                    cubicTo(cx + r * 0.16f, cy + r * 0.08f, cx + r * 0.08f, cy + r * 0.16f, cx, cy + r)
                    cubicTo(cx - r * 0.08f, cy + r * 0.16f, cx - r * 0.16f, cy + r * 0.08f, cx - r, cy)
                    cubicTo(cx - r * 0.16f, cy - r * 0.08f, cx - r * 0.08f, cy - r * 0.16f, cx, cy - r)
                    close()
                }
                val brush = Brush.linearGradient(
                    colors = listOf(GeminiBlue, GeminiPurple, GeminiCoral),
                    start = Offset(0f, h),
                    end = Offset(w, 0f),
                )
                drawPath(path = star, brush = brush)
            }

            AiApp.CLAUDE -> {
                // Anthropic Claude terracotta radial starburst mark
                val rayCount = 12
                val innerR = r * 0.16f
                val strokeW = r * 0.19f
                val offsets = floatArrayOf(0f, 31f, 59f, 92f, 121f, 148f, 181f, 209f, 240f, 272f, 300f, 329f)
                val lengths = floatArrayOf(0.95f, 0.80f, 0.94f, 0.78f, 0.96f, 0.82f, 0.95f, 0.79f, 0.94f, 0.81f, 0.93f, 0.78f)
                for (i in 0 until rayCount) {
                    val rad = Math.toRadians(offsets[i].toDouble())
                    val outerR = r * lengths[i]
                    val start = Offset(
                        x = cx + (cos(rad) * innerR).toFloat(),
                        y = cy + (sin(rad) * innerR).toFloat(),
                    )
                    val end = Offset(
                        x = cx + (cos(rad) * outerR).toFloat(),
                        y = cy + (sin(rad) * outerR).toFloat(),
                    )
                    drawLine(
                        color = ClaudeTerracotta,
                        start = start,
                        end = end,
                        strokeWidth = strokeW,
                        cap = StrokeCap.Round,
                    )
                }
                drawCircle(color = ClaudeTerracotta, radius = r * 0.22f, center = Offset(cx, cy))
            }

            AiApp.CHATGPT -> {
                // OpenAI hexagonal swirling blossom knot
                val knotColor = if (onSolidBrandBackground) Color.White else ChatGptEmerald
                val stroke = Stroke(
                    width = r * 0.145f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                )
                val petalWidth = r * 0.56f
                val petalHeight = r * 0.44f
                val loopCenterOffset = r * 0.40f
                val petalPath = Path().apply {
                    val topY = cy - loopCenterOffset - petalHeight * 0.42f
                    moveTo(cx - petalWidth * 0.18f, cy + r * 0.12f)
                    lineTo(cx - petalWidth * 0.50f, cy - r * 0.20f)
                    cubicTo(
                        cx - petalWidth * 0.52f, topY - petalHeight * 0.22f,
                        cx + petalWidth * 0.36f, topY - petalHeight * 0.28f,
                        cx + petalWidth * 0.46f, cy - loopCenterOffset + petalHeight * 0.12f,
                    )
                }
                for (i in 0 until 6) {
                    rotate(degrees = i * 60f, pivot = Offset(cx, cy)) {
                        drawPath(path = petalPath, color = knotColor, style = stroke)
                    }
                }
            }
        }
    }
}
