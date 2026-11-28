package com.pixel9.masterai.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val PrismBorderBrush = Brush.linearGradient(
    colors = listOf(
        Color(0xFFEA4335),
        Color(0xFFF59E0B),
        Color(0xFF10B981),
        Color(0xFF06B6D4),
        Color(0xFF2563EB),
        Color(0xFF7C3AED)
    )
)

/**
 * Multiplatform vector Canvas rendering the prism neural cube emblem and framing chevrons.
 */
@Composable
fun MasterAiBrandEmblem(
    modifier: Modifier = Modifier,
    showSparkle: Boolean = true
) {
    Canvas(modifier = modifier) {
        val unit = size.minDimension / 108f
        val leftX = 38.85f * unit
        val rightX = 69.15f * unit
        val topY = 36.5f * unit
        val upperY = 45.25f * unit
        val lowerY = 62.75f * unit
        val bottomY = 71.5f * unit
        val center = Offset(54f * unit, 54f * unit)

        val vTop = Offset(54f * unit, topY)
        val vTopRight = Offset(rightX, upperY)
        val vBottomRight = Offset(rightX, lowerY)
        val vBottom = Offset(54f * unit, bottomY)
        val vBottomLeft = Offset(leftX, lowerY)
        val vTopLeft = Offset(leftX, upperY)

        // Translucent 3D isometric prism faces
        drawPath(
            path = Path().apply {
                moveTo(vTop.x, vTop.y)
                lineTo(vTopRight.x, vTopRight.y)
                lineTo(center.x, center.y)
                lineTo(vTopLeft.x, vTopLeft.y)
                close()
            },
            brush = Brush.linearGradient(
                colors = listOf(Color(0x4038BDF8), Color(0x362563EB)),
                start = vTopLeft,
                end = vTopRight
            )
        )
        drawPath(
            path = Path().apply {
                moveTo(vTopLeft.x, vTopLeft.y)
                lineTo(center.x, center.y)
                lineTo(vBottom.x, vBottom.y)
                lineTo(vBottomLeft.x, vBottomLeft.y)
                close()
            },
            brush = Brush.linearGradient(
                colors = listOf(Color(0x38EA4335), Color(0x3E7C3AED)),
                start = vTopLeft,
                end = vBottom
            )
        )
        drawPath(
            path = Path().apply {
                moveTo(center.x, center.y)
                lineTo(vTopRight.x, vTopRight.y)
                lineTo(vBottomRight.x, vBottomRight.y)
                lineTo(vBottom.x, vBottom.y)
                close()
            },
            brush = Brush.linearGradient(
                colors = listOf(Color(0x3806B6D4), Color(0x3E10B981)),
                start = vTopRight,
                end = vBottom
            )
        )

        // Framing '<' and '>' chevrons
        drawPath(
            path = Path().apply {
                moveTo(32.5f * unit, 42f * unit)
                lineTo(24f * unit, 54f * unit)
                lineTo(32.5f * unit, 66f * unit)
            },
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFEA4335), Color(0xFFF59E0B)),
                start = Offset(24f * unit, 42f * unit),
                end = Offset(32.5f * unit, 66f * unit)
            ),
            style = Stroke(width = 4.6f * unit, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawPath(
            path = Path().apply {
                moveTo(75.5f * unit, 42f * unit)
                lineTo(84f * unit, 54f * unit)
                lineTo(75.5f * unit, 66f * unit)
            },
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF06B6D4), Color(0xFF2563EB), Color(0xFF10B981)),
                start = Offset(84f * unit, 42f * unit),
                end = Offset(75.5f * unit, 66f * unit)
            ),
            style = Stroke(width = 4.6f * unit, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Rainbow prism outer wireframe & internal neural spokes
        val hexPath = Path().apply {
            moveTo(vTop.x, vTop.y)
            lineTo(vTopRight.x, vTopRight.y)
            lineTo(vBottomRight.x, vBottomRight.y)
            lineTo(vBottom.x, vBottom.y)
            lineTo(vBottomLeft.x, vBottomLeft.y)
            lineTo(vTopLeft.x, vTopLeft.y)
            close()
        }
        drawPath(
            path = hexPath,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFFEA4335),
                    Color(0xFFF59E0B),
                    Color(0xFF10B981),
                    Color(0xFF06B6D4),
                    Color(0xFF7C3AED)
                ),
                start = vTopLeft,
                end = vBottomRight
            ),
            style = Stroke(width = 2.8f * unit, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        val spokeBrush = Brush.linearGradient(
            colors = listOf(Color(0xFFF59E0B), Color(0xFF2563EB), Color(0xFF10B981)),
            start = vTopLeft,
            end = vBottomRight
        )
        val spokeStroke = Stroke(width = 2.2f * unit, cap = StrokeCap.Round, join = StrokeJoin.Round)
        listOf(vTop, vTopRight, vBottomRight, vBottom, vBottomLeft, vTopLeft).forEach { vertex ->
            drawLine(
                brush = spokeBrush,
                start = center,
                end = vertex,
                strokeWidth = spokeStroke.width,
                cap = StrokeCap.Round
            )
        }

        // Colored vertex nodes with crisp white specular dot
        val vertices = listOf(
            vTop to Color(0xFFF59E0B),
            vTopRight to Color(0xFF06B6D4),
            vBottomRight to Color(0xFF10B981),
            vBottom to Color(0xFF2563EB),
            vBottomLeft to Color(0xFF7C3AED),
            vTopLeft to Color(0xFFEA4335)
        )
        vertices.forEach { (point, color) ->
            drawCircle(color = color, radius = 3.5f * unit, center = point)
            drawCircle(
                color = Color.White.copy(alpha = 0.9f),
                radius = 1.25f * unit,
                center = Offset(point.x - 0.7f * unit, point.y - 0.7f * unit)
            )
        }

        // Central core node + 4-point AI star
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF1D4ED8), Color(0xFF7C3AED), Color(0xFF06B6D4)),
                start = Offset(48f * unit, 48f * unit),
                end = Offset(60f * unit, 60f * unit)
            ),
            radius = 6.7f * unit,
            center = center
        )
        drawSparkle(
            center = center,
            outerRadius = 4.2f * unit,
            innerRadius = 1.25f * unit,
            color = Color.White
        )

        if (showSparkle) {
            val sparklePos = Offset(68.5f * unit, 31f * unit)
            drawSparkle(
                center = sparklePos,
                outerRadius = 5.5f * unit,
                innerRadius = 1.6f * unit,
                color = Color(0xFFF59E0B)
            )
            drawSparkle(
                center = sparklePos,
                outerRadius = 3.0f * unit,
                innerRadius = 0.85f * unit,
                color = Color.White
            )
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSparkle(
    center: Offset,
    outerRadius: Float,
    innerRadius: Float,
    color: Color
) {
    val path = Path().apply {
        moveTo(center.x, center.y - outerRadius)
        lineTo(center.x + innerRadius, center.y - innerRadius)
        lineTo(center.x + outerRadius, center.y)
        lineTo(center.x + innerRadius, center.y + innerRadius)
        lineTo(center.x, center.y + outerRadius)
        lineTo(center.x - innerRadius, center.y + innerRadius)
        lineTo(center.x - outerRadius, center.y)
        lineTo(center.x - innerRadius, center.y - innerRadius)
        close()
    }
    drawPath(path = path, color = color)
}

/**
 * Elevated light studio squircle badge matching the Play Store icon container.
 */
@Composable
fun MasterAiBrandBadge(
    size: Dp,
    modifier: Modifier = Modifier,
    borderWidth: Dp = 1.5.dp,
    showSparkle: Boolean = true
) {
    val cornerRadius = (size.value * 0.25f).dp
    Surface(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(cornerRadius),
        color = Color.White,
        border = BorderStroke(borderWidth, PrismBorderBrush),
        shadowElevation = if (size >= 72.dp) 10.dp else 2.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFFFFFFFF), Color(0xFFF8FAFC), Color(0xFFEAF1FA))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            MasterAiBrandEmblem(
                modifier = Modifier.size(size * 1.08f),
                showSparkle = showSparkle
            )
        }
    }
}

/**
 * Branded multiplatform launch splash overlay featuring the studio squircle badge,
 * spectrum divider, and rotating amber-to-cyan arc loader.
 */
@Composable
fun MasterAiSplashOverlay(
    darkTheme: Boolean,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val entryProgress = remember { Animatable(0f) }
    val infiniteTransition = rememberInfiniteTransition(label = "splash_loader")
    val spinnerRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spinner_rotation"
    )

    LaunchedEffect(Unit) {
        entryProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing)
        )
        delay(1_850)
        onFinished()
    }

    val backdropBrush = remember(darkTheme) {
        if (darkTheme) {
            Brush.radialGradient(
                colors = listOf(Color(0xFF102046), Color(0xFF090F24), Color(0xFF060917))
            )
        } else {
            Brush.radialGradient(
                colors = listOf(Color(0xFFFFFFFF), Color(0xFFF4F7FC), Color(0xFFE7EFFA))
            )
        }
    }
    val titleColor = if (darkTheme) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val subtitleColor = if (darkTheme) Color(0xFF94A3B8) else Color(0xFF475569)

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("master_ai_splash")
            .background(backdropBrush)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onFinished
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.graphicsLayer {
                val t = entryProgress.value
                alpha = t
                val scale = 0.88f + (0.12f * t)
                scaleX = scale
                scaleY = scale
            }
        ) {
            MasterAiBrandBadge(
                size = 114.dp,
                borderWidth = 2.4.dp
            )
            Spacer(Modifier.height(26.dp))
            Text(
                text = "MASTER AI",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 5.sp,
                    fontSize = 26.sp
                ),
                color = titleColor
            )
            Spacer(Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .width(96.dp)
                    .height(3.5.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(PrismBorderBrush)
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "AI ENGINEER STUDIO \u2022 KMP",
                style = MaterialTheme.typography.labelMedium.copy(
                    letterSpacing = 1.6.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = subtitleColor
            )
            Spacer(Modifier.height(34.dp))
            Canvas(modifier = Modifier.size(34.dp)) {
                val strokePx = 3.dp.toPx()
                drawArc(
                    color = if (darkTheme) Color(0xFF1E293B) else Color(0xFFD8E2F0),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(strokePx / 2f, strokePx / 2f),
                    size = Size(size.width - strokePx, size.height - strokePx),
                    style = Stroke(width = strokePx)
                )
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            Color(0xFFF59E0B),
                            Color(0xFF06B6D4),
                            Color(0xFF2563EB),
                            Color(0xFFF59E0B)
                        )
                    ),
                    startAngle = spinnerRotation,
                    sweepAngle = 250f,
                    useCenter = false,
                    topLeft = Offset(strokePx / 2f, strokePx / 2f),
                    size = Size(size.width - strokePx, size.height - strokePx),
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }
    }
}
