package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SpeedometerGauge(
    currentSpeedKmh: Int,
    maxSpeedKmh: Int = 160,
    accentColor: Color,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val animatedSpeed by animateFloatAsState(
        targetValue = currentSpeedKmh.toFloat(),
        animationSpec = tween(durationMillis = 350),
        label = "speedometer_anim"
    )

    val sweepFraction = (animatedSpeed / maxSpeedKmh).coerceIn(0f, 1f)
    val trackBgColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)
    val gaugeWidth: Dp = if (compact) 180.dp else 230.dp
    val gaugeHeight: Dp = if (compact) 128.dp else 160.dp
    val canvasSize: Dp = if (compact) 172.dp else 220.dp

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxWidth()
            .testTag("speedometer_gauge")
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(gaugeWidth, gaugeHeight)
        ) {
            Canvas(modifier = Modifier.size(canvasSize, canvasSize)) {
                val canvasWidth = size.width
                val strokeWidth = (if (compact) 11.dp else 14.dp).toPx()
                val radius = (canvasWidth - strokeWidth) / 2

                val startAngle = 150f
                val totalSweepAngle = 240f

                // Inactive Track
                drawArc(
                    color = trackBgColor,
                    startAngle = startAngle,
                    sweepAngle = totalSweepAngle,
                    useCenter = false,
                    topLeft = Offset(strokeWidth / 2, strokeWidth / 2),
                    size = Size(radius * 2, radius * 2),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )

                // Active Gradient Track
                if (sweepFraction > 0.01f) {
                    drawArc(
                        brush = Brush.sweepGradient(
                            listOf(
                                accentColor.copy(alpha = 0.6f),
                                accentColor,
                                accentColor
                            )
                        ),
                        startAngle = startAngle,
                        sweepAngle = totalSweepAngle * sweepFraction,
                        useCenter = false,
                        topLeft = Offset(strokeWidth / 2, strokeWidth / 2),
                        size = Size(radius * 2, radius * 2),
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
            }

            // Digital Readout
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = if (compact) 10.dp else 16.dp)
            ) {
                Text(
                    text = "VELOCIDAD GPS",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 1.6.sp,
                    fontSize = if (compact) 9.sp else 11.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(if (compact) 0.dp else 2.dp))

                Text(
                    text = "$currentSpeedKmh",
                    fontSize = if (compact) 46.sp else 62.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.SansSerif,
                    color = MaterialTheme.colorScheme.onBackground,
                    letterSpacing = (-1).sp
                )

                Text(
                    text = "km/h",
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = if (compact) 13.sp else 16.sp,
                    color = accentColor,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
