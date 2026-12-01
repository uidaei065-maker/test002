package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.R
import com.example.ui.theme.LocalSeniorPalette

@Composable
fun WaterCupGauge(
    cups: Int,
    goalCups: Int = 8,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSeniorPalette.current
    val targetFraction = (cups.toFloat() / goalCups.toFloat()).coerceIn(0f, 1f)
    val animatedFill by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "water_fill_fraction",
    )
    val cupDescription = stringResource(R.string.cd_water_cup, cups)

    Canvas(
        modifier = modifier.semantics {
            contentDescription = cupDescription
        },
    ) {
        val w = size.width
        val h = size.height
        val strokeWidth = w * 0.065f
        val topLeftX = w * 0.14f
        val topRightX = w * 0.86f
        val bottomLeftX = w * 0.22f
        val bottomRightX = w * 0.78f
        val topY = h * 0.10f
        val bottomY = h * 0.90f
        val cornerRadius = w * 0.10f

        val glassPath = Path().apply {
            moveTo(topLeftX, topY)
            lineTo(topRightX, topY)
            lineTo(bottomRightX, bottomY - cornerRadius)
            arcTo(
                rect = Rect(
                    left = bottomRightX - cornerRadius * 2f,
                    top = bottomY - cornerRadius * 2f,
                    right = bottomRightX,
                    bottom = bottomY,
                ),
                startAngleDegrees = 0f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false,
            )
            lineTo(bottomLeftX + cornerRadius, bottomY)
            arcTo(
                rect = Rect(
                    left = bottomLeftX,
                    top = bottomY - cornerRadius * 2f,
                    right = bottomLeftX + cornerRadius * 2f,
                    bottom = bottomY,
                ),
                startAngleDegrees = 90f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false,
            )
            close()
        }

        // Empty glass background
        drawPath(
            path = glassPath,
            color = palette.waterGlassEmptyBg,
        )

        // Animated water fill clipped inside the glass silhouette
        if (animatedFill > 0.01f) {
            clipPath(glassPath) {
                val usableHeight = (bottomY - topY) * 0.92f
                val waterHeight = usableHeight * animatedFill
                val waterTopY = bottomY - waterHeight

                val waterPath = Path().apply {
                    moveTo(0f, waterTopY)
                    quadraticTo(
                        w * 0.28f,
                        waterTopY - h * 0.03f,
                        w * 0.50f,
                        waterTopY,
                    )
                    quadraticTo(
                        w * 0.72f,
                        waterTopY + h * 0.03f,
                        w,
                        waterTopY,
                    )
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }

                drawPath(
                    path = waterPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(palette.waterBlueLight, palette.waterBlue),
                        startY = waterTopY,
                        endY = bottomY,
                    ),
                )

                // Top meniscus highlight line
                drawLine(
                    color = Color.White.copy(alpha = 0.55f),
                    start = Offset(w * 0.22f, waterTopY + h * 0.025f),
                    end = Offset(w * 0.45f, waterTopY + h * 0.015f),
                    strokeWidth = strokeWidth * 0.5f,
                    cap = StrokeCap.Round,
                )

                // Subtle bubbles when filled
                if (animatedFill > 0.15f) {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.45f),
                        radius = w * 0.035f,
                        center = Offset(w * 0.38f, bottomY - waterHeight * 0.45f),
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.35f),
                        radius = w * 0.025f,
                        center = Offset(w * 0.60f, bottomY - waterHeight * 0.65f),
                    )
                }
            }
        }

        // Subtle measurement tick lines on the side of the glass
        for (i in 1..3) {
            val tickY = bottomY - ((bottomY - topY) * 0.23f * i)
            drawLine(
                color = palette.waterGlassOutline.copy(alpha = 0.35f),
                start = Offset(w * 0.25f, tickY),
                end = Offset(w * 0.34f, tickY),
                strokeWidth = strokeWidth * 0.45f,
                cap = StrokeCap.Round,
            )
        }

        // Crisp glass rim & outline
        drawPath(
            path = glassPath,
            color = palette.waterGlassOutline,
            style = Stroke(
                width = strokeWidth,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )

        // Top glass rim highlight
        drawRoundRect(
            color = palette.waterGlassOutline,
            topLeft = Offset(topLeftX - strokeWidth * 0.25f, topY - strokeWidth * 0.35f),
            size = Size((topRightX - topLeftX) + strokeWidth * 0.5f, strokeWidth * 0.7f),
            cornerRadius = CornerRadius(strokeWidth, strokeWidth),
        )
    }
}
