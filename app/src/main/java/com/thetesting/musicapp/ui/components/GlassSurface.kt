package com.thetesting.musicapp.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.thetesting.musicapp.ui.theme.LocalThemeExtras

@Composable
fun DreamyBackgroundBox(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val extras = LocalThemeExtras.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(extras.bgTop, extras.bgMid, extras.bgBottom)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (extras.isY2kHolographic) {
                // Subtle futuristic Y2K wireframe grid
                val gridStep = 48.dp.toPx()
                val gridColor = Color(0x1494A3B8)
                var x = gridStep
                while (x < w) {
                    drawLine(gridColor, Offset(x, 0f), Offset(x, h), strokeWidth = 0.75f)
                    x += gridStep
                }
                var y = gridStep
                while (y < h) {
                    drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 0.75f)
                    y += gridStep
                }
            }
            val primaryOrbAlpha = when {
                extras.isY2kHolographic -> 0.24f
                extras.isGlassTheme -> 0.48f
                else -> 0.16f
            }
            val secondaryOrbAlpha = when {
                extras.isY2kHolographic -> 0.22f
                extras.isGlassTheme -> 0.36f
                else -> 0.14f
            }
            val bottomOrbAlpha = when {
                extras.isY2kHolographic -> 0.24f
                extras.isGlassTheme -> 0.40f
                else -> 0.12f
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        extras.orbPrimary.copy(alpha = primaryOrbAlpha),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.18f, h * 0.14f),
                    radius = w * 0.85f
                ),
                radius = w * 0.85f,
                center = Offset(w * 0.18f, h * 0.14f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        extras.orbSecondary.copy(alpha = secondaryOrbAlpha),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.86f, h * 0.48f),
                    radius = w * 0.8f
                ),
                radius = w * 0.8f,
                center = Offset(w * 0.86f, h * 0.48f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        extras.start.copy(alpha = bottomOrbAlpha),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.25f, h * 0.88f),
                    radius = w * 0.75f
                ),
                radius = w * 0.75f,
                center = Offset(w * 0.25f, h * 0.88f)
            )
            if (extras.isY2kHolographic) {
                // Crisp 4-point Y2K lens flares
                val flares = listOf(
                    Triple(Offset(w * 0.84f, h * 0.16f), 26.dp.toPx(), Color(0xFF67E8F9)),
                    Triple(Offset(w * 0.14f, h * 0.62f), 20.dp.toPx(), Color(0xFFF472B6))
                )
                flares.forEach { (center, arm, tint) ->
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(tint.copy(alpha = 0.28f), Color.Transparent),
                            center = center,
                            radius = arm * 1.4f
                        ),
                        radius = arm * 1.4f,
                        center = center
                    )
                    drawLine(
                        color = Color.White.copy(alpha = 0.65f),
                        start = Offset(center.x - arm, center.y),
                        end = Offset(center.x + arm, center.y),
                        strokeWidth = 1.4f
                    )
                    drawLine(
                        color = Color.White.copy(alpha = 0.65f),
                        start = Offset(center.x, center.y - arm),
                        end = Offset(center.x, center.y + arm),
                        strokeWidth = 1.4f
                    )
                }
            }
        }
        content()
    }
}

@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(18.dp),
    highlighted: Boolean = false,
    cornerRadius: Dp = 18.dp,
    content: @Composable () -> Unit
) {
    val extras = LocalThemeExtras.current
    val resolvedShape = if (cornerRadius != 18.dp) RoundedCornerShape(cornerRadius) else shape

    val fillColor = when {
        extras.isY2kHolographic && highlighted -> Color(0xCC121726)
        extras.isY2kHolographic -> Color(0xB3090C15)
        extras.isGlassTheme && highlighted -> Color.White.copy(alpha = 0.28f)
        extras.isGlassTheme -> Color.White.copy(alpha = 0.15f)
        highlighted -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.48f)
        else -> MaterialTheme.colorScheme.surface
    }

    val border = when {
        extras.isY2kHolographic && highlighted -> BorderStroke(
            1.3.dp,
            Brush.linearGradient(
                listOf(
                    Color(0xFFF8FAFC).copy(alpha = 0.85f),
                    Color(0xFF67E8F9).copy(alpha = 0.75f),
                    Color(0xFFA78BFA).copy(alpha = 0.75f),
                    Color(0xFFF472B6).copy(alpha = 0.70f)
                )
            )
        )
        extras.isY2kHolographic -> BorderStroke(
            1.dp,
            Brush.linearGradient(
                listOf(
                    Color(0xFFE2E8F0).copy(alpha = 0.42f),
                    Color(0xFF67E8F9).copy(alpha = 0.30f),
                    Color(0xFFA78BFA).copy(alpha = 0.30f),
                    Color(0xFFE2E8F0).copy(alpha = 0.26f)
                )
            )
        )
        extras.isGlassTheme && highlighted -> BorderStroke(1.2.dp, Color.White.copy(alpha = 0.45f))
        extras.isGlassTheme -> BorderStroke(1.dp, Color.White.copy(alpha = 0.24f))
        highlighted -> BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
        else -> BorderStroke(0.5.dp, MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
    }

    Surface(
        modifier = modifier,
        shape = resolvedShape,
        color = fillColor,
        border = border,
        content = content
    )
}

@Composable
fun GlassCircleSurface(
    modifier: Modifier = Modifier,
    strong: Boolean = false,
    content: @Composable () -> Unit
) {
    val extras = LocalThemeExtras.current
    val bg = when {
        strong -> Color.White
        extras.isY2kHolographic -> Color(0xCC111625)
        extras.isGlassTheme -> Color.White.copy(alpha = 0.22f)
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
    }
    val border = when {
        extras.isY2kHolographic && !strong -> BorderStroke(
            1.dp,
            Brush.linearGradient(
                listOf(
                    Color(0xFFE2E8F0).copy(alpha = 0.55f),
                    Color(0xFF67E8F9).copy(alpha = 0.42f),
                    Color(0xFFA78BFA).copy(alpha = 0.42f)
                )
            )
        )
        extras.isGlassTheme && !strong -> BorderStroke(1.dp, Color.White.copy(alpha = 0.30f))
        else -> null
    }

    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = bg,
        border = border,
        content = content
    )
}
