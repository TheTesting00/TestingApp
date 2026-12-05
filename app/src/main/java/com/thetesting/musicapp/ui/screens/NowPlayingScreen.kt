package com.thetesting.musicapp.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.media.AudioManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.VolumeMute
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Article
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.thetesting.musicapp.model.CoverShapeStyle
import com.thetesting.musicapp.model.RepeatMode
import com.thetesting.musicapp.model.Song
import com.thetesting.musicapp.model.formatDuration
import com.thetesting.musicapp.model.parseLrcLyrics
import com.thetesting.musicapp.player.PlaybackState
import com.thetesting.musicapp.ui.components.AlbumArtImage
import com.thetesting.musicapp.ui.components.DreamyBackgroundBox
import com.thetesting.musicapp.ui.components.GlassSurface

@Composable
fun NowPlayingScreen(
    playbackState: PlaybackState,
    isFavorite: Boolean,
    coverShapeStyle: CoverShapeStyle,
    onSelectCoverShape: (CoverShapeStyle) -> Unit,
    onDismiss: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onSkipPrevious: () -> Unit,
    onSkipNext: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onAddToPlaylist: (Song) -> Unit,
    onEditSong: (Song) -> Unit,
    onOpenTimer: () -> Unit,
    loadCoverBitmap: suspend (Song, Int) -> Bitmap?
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        DreamyBackgroundBox {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF4C3575).copy(alpha = 0.55f),
                                Color(0xFF9D4EDD).copy(alpha = 0.25f),
                                Color(0xFF2B1D4A).copy(alpha = 0.65f)
                            )
                        )
                    )
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(32.dp),
                    color = Color.White.copy(alpha = 0.15f),
                    border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.42f))
                ) {
                    NowPlayingContent(
                        playbackState = playbackState,
                        isFavorite = isFavorite,
                        coverShapeStyle = coverShapeStyle,
                        onSelectCoverShape = onSelectCoverShape,
                        showDismissButton = true,
                        onDismiss = onDismiss,
                        onTogglePlayPause = onTogglePlayPause,
                        onSeekTo = onSeekTo,
                        onSkipPrevious = onSkipPrevious,
                        onSkipNext = onSkipNext,
                        onToggleShuffle = onToggleShuffle,
                        onCycleRepeat = onCycleRepeat,
                        onToggleFavorite = onToggleFavorite,
                        onAddToPlaylist = onAddToPlaylist,
                        onEditSong = onEditSong,
                        onOpenTimer = onOpenTimer,
                        loadCoverBitmap = loadCoverBitmap,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp, vertical = 14.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NowPlayingContent(
    playbackState: PlaybackState,
    isFavorite: Boolean,
    coverShapeStyle: CoverShapeStyle,
    onSelectCoverShape: (CoverShapeStyle) -> Unit,
    showDismissButton: Boolean,
    onDismiss: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onSkipPrevious: () -> Unit,
    onSkipNext: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onAddToPlaylist: (Song) -> Unit,
    onEditSong: (Song) -> Unit,
    onOpenTimer: () -> Unit,
    loadCoverBitmap: suspend (Song, Int) -> Bitmap?,
    modifier: Modifier = Modifier
) {
    val song = playbackState.currentSong ?: return
    val context = LocalContext.current
    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    val maxVol = remember { audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1) }
    var volumeFraction by remember {
        mutableFloatStateOf(audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() / maxVol.toFloat())
    }

    var showLyrics by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }
    var showShapePicker by remember { mutableStateOf(false) }
    var isDraggingSlider by remember { mutableStateOf(false) }
    var dragValue by remember { mutableFloatStateOf(0f) }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header Row (Down chevron, "Now Playing", Horizontal 3-dots)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (showDismissButton) {
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Tutup layar putar",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            } else {
                Spacer(modifier = Modifier.size(40.dp))
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = if (showLyrics) "Lirik Lagu" else "Now Playing",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    color = Color.White
                )
                if (playbackState.audioQualityLabel.isNotBlank()) {
                    Text(
                        text = playbackState.audioQualityLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.72f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Box {
                IconButton(onClick = { showMoreMenu = true }) {
                    Icon(
                        imageVector = Icons.Rounded.MoreHoriz,
                        contentDescription = "Opsi lagu",
                        tint = Color.White
                    )
                }
                DropdownMenu(
                    expanded = showMoreMenu,
                    onDismissRequest = { showMoreMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Ubah Bentuk Cover") },
                        leadingIcon = { Icon(Icons.Rounded.Category, contentDescription = null) },
                        onClick = {
                            showMoreMenu = false
                            showShapePicker = true
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(if (showLyrics) "Lihat Cover Album" else "Lihat Lirik") },
                        leadingIcon = {
                            Icon(
                                imageVector = if (showLyrics) Icons.Rounded.Album else Icons.Rounded.Article,
                                contentDescription = null
                            )
                        },
                        onClick = {
                            showMoreMenu = false
                            showLyrics = !showLyrics
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Tambah ke Playlist") },
                        leadingIcon = { Icon(Icons.AutoMirrored.Rounded.PlaylistAdd, contentDescription = null) },
                        onClick = {
                            showMoreMenu = false
                            onAddToPlaylist(song)
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Edit Lagu, Cover & Lirik") },
                        leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null) },
                        onClick = {
                            showMoreMenu = false
                            onEditSong(song)
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Timer Pemutar Musik") },
                        leadingIcon = { Icon(Icons.Rounded.Timer, contentDescription = null) },
                        onClick = {
                            showMoreMenu = false
                            onOpenTimer()
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Centered Cover Art with Selectable Shape + Floating Heart Badge
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            if (!showLyrics) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(if (showDismissButton) 0.86f else 0.72f)
                        .aspectRatio(1f),
                    contentAlignment = Alignment.Center
                ) {
                    AlbumArtImage(
                        song = song,
                        loadBitmap = loadCoverBitmap,
                        modifier = Modifier
                            .fillMaxSize()
                            .shadow(20.dp, com.thetesting.musicapp.ui.components.shapeForCoverStyle(coverShapeStyle, 24.dp))
                            .clickable { showShapePicker = true },
                        cornerRadius = 24.dp,
                        maxSizePx = 900,
                        iconSize = 80.dp,
                        coverShapeStyle = coverShapeStyle,
                        isSpinning = playbackState.isPlaying
                    )

                    // Floating Dark-Frosted Circular Heart Badge at bottom-right
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp)
                            .size(38.dp)
                            .clip(CircleShape)
                            .clickable { onToggleFavorite(song.id) },
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.38f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.32f))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = if (isFavorite) "Hapus dari Favorit" else "Tambah ke Favorit",
                                tint = if (isFavorite) Color(0xFFFB7185) else Color.White,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            } else {
                LyricsViewer(
                    song = song,
                    positionMs = playbackState.positionMs,
                    onEditClick = { onEditSong(song) }
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Centered Song Title & Artist
        Text(
            text = song.title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = song.artist,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.80f),
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Crisp White Progress Slider
        val duration = playbackState.durationMs.coerceAtLeast(1L).toFloat()
        val currentPos = if (isDraggingSlider) dragValue else playbackState.positionMs.toFloat()

        Slider(
            value = currentPos.coerceIn(0f, duration),
            onValueChange = {
                isDraggingSlider = true
                dragValue = it
            },
            onValueChangeFinished = {
                isDraggingSlider = false
                onSeekTo(dragValue.toLong())
            },
            valueRange = 0f..duration,
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = Color.White,
                inactiveTrackColor = Color.White.copy(alpha = 0.28f)
            )
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = formatDuration(currentPos.toLong()),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.82f)
            )
            Text(
                text = formatDuration(playbackState.durationMs),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.82f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Main Playback Controls with Frosted Glass Circular Play/Pause Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onToggleShuffle) {
                Icon(
                    imageVector = Icons.Rounded.Shuffle,
                    contentDescription = "Acak",
                    tint = if (playbackState.isShuffle) Color.White else Color.White.copy(alpha = 0.62f)
                )
            }
            IconButton(
                onClick = onSkipPrevious,
                modifier = Modifier.size(44.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.SkipPrevious,
                    contentDescription = "Sebelumnya",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
            Surface(
                modifier = Modifier
                    .size(if (showDismissButton) 68.dp else 58.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onTogglePlayPause),
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.22f),
                border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.65f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (playbackState.isPlaying) "Jeda" else "Putar",
                        tint = Color.White,
                        modifier = Modifier.size(if (showDismissButton) 34.dp else 28.dp)
                    )
                }
            }
            IconButton(
                onClick = onSkipNext,
                modifier = Modifier.size(44.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.SkipNext,
                    contentDescription = "Berikutnya",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
            IconButton(onClick = onCycleRepeat) {
                Icon(
                    imageVector = if (playbackState.repeatMode == RepeatMode.ONE) {
                        Icons.Rounded.RepeatOne
                    } else {
                        Icons.Rounded.Repeat
                    },
                    contentDescription = "Ulangi",
                    tint = if (playbackState.repeatMode != RepeatMode.OFF) Color.White else Color.White.copy(alpha = 0.62f)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Capsule Glass Action Dock
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(50),
            color = Color.White.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.30f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { showLyrics = !showLyrics }) {
                    Icon(
                        imageVector = if (showLyrics) Icons.Rounded.Album else Icons.Rounded.Article,
                        contentDescription = "Lirik",
                        tint = if (showLyrics) Color(0xFFF472B6) else Color.White
                    )
                }
                IconButton(onClick = { showShapePicker = true }) {
                    Icon(
                        imageVector = Icons.Rounded.Category,
                        contentDescription = "Bentuk Cover",
                        tint = Color.White
                    )
                }
                IconButton(onClick = onOpenTimer) {
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = "Timer",
                        tint = if (playbackState.sleepTimerActive) Color(0xFFF472B6) else Color.White
                    )
                }
                IconButton(onClick = { onEditSong(song) }) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Edit Lagu",
                        tint = Color.White
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Bottom Volume Slider Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.VolumeMute,
                contentDescription = "Volume minimum",
                tint = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.size(20.dp)
            )
            Slider(
                value = volumeFraction,
                onValueChange = { frac ->
                    volumeFraction = frac
                    val targetVol = (frac * maxVol).toInt().coerceIn(0, maxVol)
                    try {
                        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, targetVol, 0)
                    } catch (_: Exception) {
                    }
                },
                valueRange = 0f..1f,
                colors = SliderDefaults.colors(
                    thumbColor = Color.White,
                    activeTrackColor = Color.White,
                    inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                ),
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 6.dp)
            )
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = "Volume maksimum",
                tint = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.size(20.dp)
            )
        }
    }

    if (showShapePicker) {
        AlertDialog(
            onDismissRequest = { showShapePicker = false },
            title = {
                Text(
                    text = "Pilih Bentuk Cover Album",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CoverShapeStyle.entries.forEach { style ->
                        FilterChip(
                            selected = coverShapeStyle == style,
                            onClick = {
                                onSelectCoverShape(style)
                                showShapePicker = false
                            },
                            label = { Text(style.displayName) }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showShapePicker = false }) {
                    Text("Tutup")
                }
            }
        )
    }
}

@Composable
private fun LyricsViewer(
    song: Song,
    positionMs: Long,
    onEditClick: () -> Unit
) {
    GlassSurface(
        modifier = Modifier.fillMaxSize(),
        cornerRadius = 24.dp
    ) {
        if (song.lyrics.isBlank()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Belum ada lirik untuk lagu ini",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Tambahkan lirik biasa atau format .lrc langsung dari menu Edit Lagu.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.78f),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(14.dp))
                FilledTonalButton(onClick = onEditClick) {
                    Icon(Icons.Rounded.Edit, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Tambah Lirik Sekarang")
                }
            }
        } else {
            val lrcLines = remember(song.lyrics) { parseLrcLyrics(song.lyrics) }
            val scrollState = rememberScrollState()
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (lrcLines.isNotEmpty()) {
                    val activeIdx = lrcLines.indexOfLast { it.timeMs <= positionMs }
                    lrcLines.forEachIndexed { index, line ->
                        val isActive = index == activeIdx
                        Text(
                            text = line.text,
                            style = if (isActive) {
                                MaterialTheme.typography.titleLarge
                            } else {
                                MaterialTheme.typography.bodyLarge
                            },
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                            color = if (isActive) Color.White else Color.White.copy(alpha = 0.65f)
                        )
                    }
                } else {
                    Text(
                        text = song.lyrics,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White,
                        lineHeight = MaterialTheme.typography.bodyLarge.lineHeight * 1.35f
                    )
                }
            }
        }
    }
}
