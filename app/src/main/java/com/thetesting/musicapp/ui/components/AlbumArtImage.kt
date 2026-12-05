package com.thetesting.musicapp.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.thetesting.musicapp.R
import com.thetesting.musicapp.model.CoverShapeStyle
import com.thetesting.musicapp.model.Song

fun shapeForCoverStyle(style: CoverShapeStyle, defaultCornerRadius: Dp = 24.dp): Shape {
    return when (style) {
        CoverShapeStyle.ROUNDED_SQUARE -> RoundedCornerShape(defaultCornerRadius)
        CoverShapeStyle.CIRCLE, CoverShapeStyle.VINYL_DISC -> CircleShape
        CoverShapeStyle.ARCH -> RoundedCornerShape(
            topStartPercent = 50,
            topEndPercent = 50,
            bottomStartPercent = 12,
            bottomEndPercent = 12
        )
        CoverShapeStyle.HEXAGON -> GenericShape { size, _ ->
            val w = size.width
            val h = size.height
            moveTo(w * 0.5f, 0f)
            lineTo(w * 0.95f, h * 0.25f)
            lineTo(w * 0.95f, h * 0.75f)
            lineTo(w * 0.5f, h)
            lineTo(w * 0.05f, h * 0.75f)
            lineTo(w * 0.05f, h * 0.25f)
            close()
        }
        CoverShapeStyle.DIAMOND -> GenericShape { size, _ ->
            val w = size.width
            val h = size.height
            moveTo(w * 0.5f, 0f)
            lineTo(w, h * 0.5f)
            lineTo(w * 0.5f, h)
            lineTo(0f, h * 0.5f)
            close()
        }
    }
}

@Composable
fun AlbumArtImage(
    song: Song,
    loadBitmap: suspend (Song, Int) -> Bitmap?,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 12.dp,
    maxSizePx: Int = 512,
    iconSize: Dp = 28.dp,
    coverShapeStyle: CoverShapeStyle = CoverShapeStyle.ROUNDED_SQUARE,
    isSpinning: Boolean = false
) {
    val bitmap by produceState<Bitmap?>(
        initialValue = null,
        key1 = song.id,
        key2 = song.customCoverPath,
        key3 = song.uri
    ) {
        value = loadBitmap(song, maxSizePx)
    }

    val shape = shapeForCoverStyle(coverShapeStyle, cornerRadius)

    val spinAngle = if (coverShapeStyle == CoverShapeStyle.VINYL_DISC && isSpinning) {
        val infiniteTransition = rememberInfiniteTransition(label = "vinylSpin")
        val angle by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 9000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "vinylAngle"
        )
        angle
    } else {
        0f
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(Color(0xFF0B101C)),
        contentAlignment = Alignment.Center
    ) {
        val loaded = bitmap
        val imgModifier = Modifier
            .fillMaxSize()
            .then(if (spinAngle != 0f) Modifier.rotate(spinAngle) else Modifier)

        if (loaded != null) {
            Image(
                bitmap = loaded.asImageBitmap(),
                contentDescription = song.title,
                contentScale = ContentScale.Crop,
                modifier = imgModifier
            )
        } else {
            Image(
                painter = painterResource(id = R.drawable.default_music_cover),
                contentDescription = song.title,
                contentScale = ContentScale.Crop,
                modifier = imgModifier
            )
        }

        if (coverShapeStyle == CoverShapeStyle.VINYL_DISC) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .border(3.dp, Color.Black.copy(alpha = 0.45f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(Color(0xDD111827))
                        .border(1.5.dp, Color.White.copy(alpha = 0.4f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                    )
                }
            }
        }
    }
}
