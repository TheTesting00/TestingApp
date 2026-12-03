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
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        extras.orbPrimary.copy(alpha = if (extras.isGlassTheme) 0.48f else 0.16f),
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
                        extras.orbSecondary.copy(alpha = if (extras.isGlassTheme) 0.36f else 0.14f),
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
                        extras.start.copy(alpha = if (extras.isGlassTheme) 0.40f else 0.12f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.25f, h * 0.88f),
                    radius = w * 0.75f
                ),
                radius = w * 0.75f,
                center = Offset(w * 0.25f, h * 0.88f)
            )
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
        extras.isGlassTheme && highlighted -> Color.White.copy(alpha = 0.28f)
        extras.isGlassTheme -> Color.White.copy(alpha = 0.15f)
        highlighted -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.48f)
        else -> MaterialTheme.colorScheme.surface
    }

    val border = when {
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
        extras.isGlassTheme -> Color.White.copy(alpha = 0.22f)
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
    }
    val border = if (extras.isGlassTheme && !strong) {
        BorderStroke(1.dp, Color.White.copy(alpha = 0.30f))
    } else null

    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = bg,
        border = border,
        content = content
    )
}
