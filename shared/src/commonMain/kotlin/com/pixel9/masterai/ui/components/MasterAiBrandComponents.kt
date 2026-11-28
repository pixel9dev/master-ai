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
import androidx.compose.ui.graphics.drawscope.DrawScope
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
 * Multiplatform 3D perspective Canvas rendering the translucent glass prism cube,
 * depth-sorted shaded vertex spheres, extruded chevrons, and cut-crystal AI sparkle.
 */
@Composable
fun MasterAiBrandEmblem(
    modifier: Modifier = Modifier,
    showSparkle: Boolean = true
) {
    Canvas(modifier = modifier) {
        val u = size.minDimension / 108f

        // Asymmetric 3/4 3D projected cube vertices matching Android adaptive & splash vectors
        val vBackCenter = Offset(52.15f * u, 57.23f * u)
        val vTopBack = Offset(53.57f * u, 39.28f * u)
        val vBottomRight = Offset(67.78f * u, 64.12f * u)
        val vBottomLeft = Offset(37.89f * u, 63.35f * u)
        val vTopRight = Offset(71.18f * u, 44.03f * u)
        val vTopLeft = Offset(37.95f * u, 42.21f * u)
        val vBottomFront = Offset(54.56f * u, 72.93f * u)
        val vFrontTop = Offset(56.98f * u, 48.80f * u)

        // Ambient elliptical floor shadow
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x2E0F172A), Color(0x121E3A8A), Color.Transparent),
                center = Offset(54f * u, 78.5f * u),
                radius = 24f * u
            ),
            topLeft = Offset(30f * u, 73.5f * u),
            size = Size(48f * u, 10f * u)
        )

        // Cast drop shadow under chevrons & cube
        drawPath(
            path = Path().apply {
                moveTo(34.1f * u, 44.8f * u)
                lineTo(25.6f * u, 56.8f * u)
                lineTo(34.1f * u, 68.8f * u)
            },
            color = Color(0x220F172A),
            style = Stroke(width = 5.4f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawPath(
            path = Path().apply {
                moveTo(77.1f * u, 44.8f * u)
                lineTo(85.6f * u, 56.8f * u)
                lineTo(77.1f * u, 68.8f * u)
            },
            color = Color(0x220F172A),
            style = Stroke(width = 5.4f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Rear internal depth ribs & dimmed back vertex visible through crystal glass
        listOf(vTopBack, vBottomLeft, vBottomRight).forEach { target ->
            drawLine(
                color = Color(0x5C4F46E5),
                start = vBackCenter,
                end = target,
                strokeWidth = 1.6f * u,
                cap = StrokeCap.Round
            )
        }
        drawCircle(color = Color(0x706366F1), radius = 2.4f * u, center = vBackCenter)

        // Levitating inner AI crystal star suspended inside the 3D glass cube
        val coreCenter = Offset(54.3f * u, 54.8f * u)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFA5F3FC), Color(0xFF7C3AED), Color.Transparent),
                center = Offset(52.0f * u, 52.5f * u),
                radius = 9.0f * u
            ),
            radius = 7.8f * u,
            center = coreCenter
        )
        drawSparkle(center = coreCenter, outerRadius = 6.0f * u, innerRadius = 1.5f * u, color = Color(0xFFE0F2FE))

        // Translucent 3D crystal cube faces
        drawPath(
            path = Path().apply {
                moveTo(vTopLeft.x, vTopLeft.y)
                lineTo(vFrontTop.x, vFrontTop.y)
                lineTo(vBottomFront.x, vBottomFront.y)
                lineTo(vBottomLeft.x, vBottomLeft.y)
                close()
            },
            brush = Brush.linearGradient(
                colors = listOf(Color(0x5CEA4335), Color(0x54EC4899), Color(0x647C3AED)),
                start = vTopLeft,
                end = vBottomFront
            )
        )
        drawPath(
            path = Path().apply {
                moveTo(vFrontTop.x, vFrontTop.y)
                lineTo(vTopRight.x, vTopRight.y)
                lineTo(vBottomRight.x, vBottomRight.y)
                lineTo(vBottomFront.x, vBottomFront.y)
                close()
            },
            brush = Brush.linearGradient(
                colors = listOf(Color(0x5806B6D4), Color(0x5410B981), Color(0x681D4ED8)),
                start = vTopRight,
                end = vBottomFront
            )
        )
        drawPath(
            path = Path().apply {
                moveTo(vTopBack.x, vTopBack.y)
                lineTo(vTopRight.x, vTopRight.y)
                lineTo(vFrontTop.x, vFrontTop.y)
                lineTo(vTopLeft.x, vTopLeft.y)
                close()
            },
            brush = Brush.linearGradient(
                colors = listOf(Color(0x8CE0F2FE), Color(0x7238BDF8), Color(0x6A2563EB)),
                start = vTopLeft,
                end = vTopRight
            )
        )
        // Specular diagonal glass gleam across top crystal facet
        drawPath(
            path = Path().apply {
                moveTo(45.0f * u, 41.6f * u)
                lineTo(55.5f * u, 40.0f * u)
                lineTo(62.0f * u, 45.8f * u)
                lineTo(51.8f * u, 46.8f * u)
                close()
            },
            color = Color(0x48FFFFFF)
        )

        // Wireframe silhouette + front lit ridges
        val outerWire = Path().apply {
            moveTo(vTopBack.x, vTopBack.y)
            lineTo(vTopRight.x, vTopRight.y)
            lineTo(vBottomRight.x, vBottomRight.y)
            lineTo(vBottomFront.x, vBottomFront.y)
            lineTo(vBottomLeft.x, vBottomLeft.y)
            lineTo(vTopLeft.x, vTopLeft.y)
            close()
        }
        drawPath(
            path = outerWire,
            color = Color(0x320F172A),
            style = Stroke(width = 3.5f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawPath(
            path = outerWire,
            brush = PrismBorderBrush,
            style = Stroke(width = 2.6f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        val frontRidges = Path().apply {
            moveTo(vTopLeft.x, vTopLeft.y)
            lineTo(vFrontTop.x, vFrontTop.y)
            lineTo(vTopRight.x, vTopRight.y)
            moveTo(vFrontTop.x, vFrontTop.y)
            lineTo(vBottomFront.x, vBottomFront.y)
        }
        drawPath(
            path = frontRidges,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFB923C), Color(0xFFE0F2FE), Color(0xFF2563EB)),
                start = vTopLeft,
                end = vBottomFront
            ),
            style = Stroke(width = 2.6f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawPath(
            path = frontRidges,
            color = Color(0xAAFFFFFF),
            style = Stroke(width = 0.95f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // 3D Extruded Left Chevron '<'
        drawPath(
            path = Path().apply {
                moveTo(34.0f * u, 44.1f * u)
                lineTo(25.5f * u, 56.1f * u)
                lineTo(34.0f * u, 68.1f * u)
            },
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF991B1B), Color(0xFFB45309)),
                start = Offset(25.5f * u, 44.1f * u),
                end = Offset(34.0f * u, 68.1f * u)
            ),
            style = Stroke(width = 4.8f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawPath(
            path = Path().apply {
                moveTo(32.4f * u, 42.0f * u)
                lineTo(23.9f * u, 54.0f * u)
                lineTo(32.4f * u, 66.0f * u)
            },
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFF5447), Color(0xFFEA4335), Color(0xFFFBBF24)),
                start = Offset(23.9f * u, 42.0f * u),
                end = Offset(32.4f * u, 66.0f * u)
            ),
            style = Stroke(width = 4.6f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawPath(
            path = Path().apply {
                moveTo(31.6f * u, 41.6f * u)
                lineTo(23.4f * u, 53.3f * u)
                lineTo(31.2f * u, 64.4f * u)
            },
            color = Color(0x99FFF7ED),
            style = Stroke(width = 1.0f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // 3D Extruded Right Chevron '>'
        drawPath(
            path = Path().apply {
                moveTo(77.1f * u, 44.1f * u)
                lineTo(85.6f * u, 56.1f * u)
                lineTo(77.1f * u, 68.1f * u)
            },
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF0E7490), Color(0xFF1E3A8A), Color(0xFF065F46)),
                start = Offset(85.6f * u, 44.1f * u),
                end = Offset(77.1f * u, 68.1f * u)
            ),
            style = Stroke(width = 4.8f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawPath(
            path = Path().apply {
                moveTo(75.6f * u, 42.0f * u)
                lineTo(84.1f * u, 54.0f * u)
                lineTo(75.6f * u, 66.0f * u)
            },
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF22D3EE), Color(0xFF2563EB), Color(0xFF10B981)),
                start = Offset(84.1f * u, 42.0f * u),
                end = Offset(75.6f * u, 66.0f * u)
            ),
            style = Stroke(width = 4.6f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawPath(
            path = Path().apply {
                moveTo(75.3f * u, 41.6f * u)
                lineTo(83.4f * u, 53.2f * u)
                lineTo(75.4f * u, 64.5f * u)
            },
            color = Color(0x99ECFEFF),
            style = Stroke(width = 1.0f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Depth-sorted 3D shaded glossy vertex spheres
        drawShaded3DSphere(vTopBack, 3.2f * u, Color(0xFFFEF3C7), Color(0xFFF59E0B), Color(0xFF92400E))
        drawShaded3DSphere(vBottomRight, 3.3f * u, Color(0xFFD1FAE5), Color(0xFF10B981), Color(0xFF064E3B))
        drawShaded3DSphere(vBottomLeft, 3.4f * u, Color(0xFFEDE9FE), Color(0xFF7C3AED), Color(0xFF4C1D95))
        drawShaded3DSphere(vTopRight, 3.5f * u, Color(0xFFECFEFF), Color(0xFF06B6D4), Color(0xFF155E75))
        drawShaded3DSphere(vTopLeft, 3.6f * u, Color(0xFFFEE2E2), Color(0xFFEA4335), Color(0xFF991B1B))
        drawShaded3DSphere(vBottomFront, 3.7f * u, Color(0xFFDBEAFE), Color(0xFF2563EB), Color(0xFF1E3A8A))

        // Closest front hero node + 4-point white AI glint
        drawShaded3DSphere(vFrontTop, 4.6f * u, Color(0xFFE0F2FE), Color(0xFF4F46E5), Color(0xFF1E1B4B))
        drawSparkle(center = vFrontTop, outerRadius = 3.0f * u, innerRadius = 0.92f * u, color = Color.White)

        // 3D Cut-Crystal Gold AI Sparkle at (70.5, 29.5)
        if (showSparkle) {
            val sx = 70.5f * u
            val sy = 29.5f * u
            val sOuter = 5.5f * u
            val sInner = 1.6f * u
            drawSparkle(
                center = Offset(71.5f * u, 30.7f * u),
                outerRadius = sOuter,
                innerRadius = sInner,
                color = Color(0x280F172A)
            )
            // Top-left lit gold facet
            drawPath(
                path = Path().apply {
                    moveTo(sx, sy - sOuter)
                    lineTo(sx, sy)
                    lineTo(sx - sOuter, sy)
                    lineTo(sx - sInner, sy - sInner)
                    close()
                },
                color = Color(0xFFFEF08A)
            )
            // Top-right warm gold facet
            drawPath(
                path = Path().apply {
                    moveTo(sx, sy - sOuter)
                    lineTo(sx + sInner, sy - sInner)
                    lineTo(sx + sOuter, sy)
                    lineTo(sx, sy)
                    close()
                },
                color = Color(0xFFFBBF24)
            )
            // Bottom-left rich amber facet
            drawPath(
                path = Path().apply {
                    moveTo(sx - sOuter, sy)
                    lineTo(sx, sy)
                    lineTo(sx, sy + sOuter)
                    lineTo(sx - sInner, sy + sInner)
                    close()
                },
                color = Color(0xFFF59E0B)
            )
            // Bottom-right bronze facet
            drawPath(
                path = Path().apply {
                    moveTo(sx, sy)
                    lineTo(sx + sOuter, sy)
                    lineTo(sx + sInner, sy + sInner)
                    lineTo(sx, sy + sOuter)
                    close()
                },
                color = Color(0xFFB45309)
            )
        }
    }
}

private fun DrawScope.drawShaded3DSphere(
    center: Offset,
    radius: Float,
    highlight: Color,
    mid: Color,
    shadow: Color
) {
    val lightOffset = Offset(center.x - radius * 0.36f, center.y - radius * 0.36f)
    drawCircle(
        brush = Brush.radialGradient(
            colorStops = arrayOf(
                0.0f to highlight,
                0.48f to mid,
                1.0f to shadow
            ),
            center = lightOffset,
            radius = radius * 1.4f
        ),
        radius = radius,
        center = center
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.92f),
        radius = radius * 0.28f,
        center = Offset(center.x - radius * 0.34f, center.y - radius * 0.34f)
    )
}

private fun DrawScope.drawSparkle(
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
                        colors = listOf(Color(0xFFFFFFFF), Color(0xFFF4F7FC), Color(0xFFE1E9F6))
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
 * Branded multiplatform launch splash overlay featuring the 3D studio squircle badge,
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
