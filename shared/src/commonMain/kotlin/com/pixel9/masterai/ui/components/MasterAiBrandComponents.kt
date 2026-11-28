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
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixel9.masterai.resources.Res
import com.pixel9.masterai.resources.master_ai_icon_3d
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource

private val PrismDividerBrush = Brush.linearGradient(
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
 * Elevated light studio squircle badge displaying the studio-rendered 3D Master AI icon.
 */
@Composable
fun MasterAiBrandBadge(
    size: Dp,
    modifier: Modifier = Modifier,
    borderWidth: Dp = 1.dp
) {
    val cornerRadius = (size.value * 0.24f).dp
    Surface(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(cornerRadius),
        color = Color.White,
        border = BorderStroke(borderWidth, Color(0xFFE2E8F0)),
        shadowElevation = if (size >= 72.dp) 12.dp else 2.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding((size.value * 0.06f).dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(Res.drawable.master_ai_icon_3d),
                contentDescription = "Master AI",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

/**
 * Branded multiplatform launch splash overlay featuring the 3D studio squircle icon,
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
                colors = listOf(Color(0xFFFFFFFF), Color(0xFFF6F8FC), Color(0xFFE8EEF8))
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
                size = 118.dp,
                borderWidth = 1.dp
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
                    .background(PrismDividerBrush)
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
