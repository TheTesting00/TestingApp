package com.thetesting.musicapp

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.thetesting.musicapp.data.MusicRepository
import com.thetesting.musicapp.model.AppThemeId
import com.thetesting.musicapp.model.formatDuration
import com.thetesting.musicapp.player.MusicPlaybackService
import com.thetesting.musicapp.player.PlaybackState
import com.thetesting.musicapp.ui.components.AlbumArtImage
import com.thetesting.musicapp.ui.components.DreamyBackgroundBox
import com.thetesting.musicapp.ui.components.GlassCircleSurface
import com.thetesting.musicapp.ui.theme.LocalThemeExtras
import com.thetesting.musicapp.ui.theme.MusikKuTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import androidx.lifecycle.lifecycleScope
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LockscreenPlayerActivity : ComponentActivity() {

    private val playbackFlow = MutableStateFlow(PlaybackState())
    private var playbackService: MusicPlaybackService? = null
    private var isBound = false

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as? MusicPlaybackService.MusicBinder ?: return
            val svc = binder.getService()
            playbackService = svc
            isBound = true
            lifecycleScope.launch {
                svc.playbackState.collect { playbackFlow.value = it }
            }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            playbackService = null
            isBound = false
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED)
        }

        val repository = MusicRepository(applicationContext)
        bindService(Intent(this, MusicPlaybackService::class.java), connection, Context.BIND_AUTO_CREATE)

        setContent {
            var themeId by remember { mutableStateOf(AppThemeId.DREAMY_GLASS) }
            val state by playbackFlow.collectAsState()

            androidx.compose.runtime.LaunchedEffect(Unit) {
                themeId = repository.loadAppearanceSettings().themeId
            }

            MusikKuTheme(themeId = themeId) {
                val extras = LocalThemeExtras.current
                val song = state.currentSong

                DreamyBackgroundBox(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 24.dp, vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "MySmile Layar Kunci",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            IconButton(onClick = { finish() }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Tutup",
                                    tint = Color.White
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        val timeStr = remember(state.positionMs / 5000L) {
                            SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
                        }
                        Text(
                            text = timeStr,
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        Spacer(modifier = Modifier.weight(1f))

                        if (song != null) {
                            AlbumArtImage(
                                song = song,
                                loadBitmap = { s, size -> repository.loadCoverBitmap(s, size) },
                                modifier = Modifier
                                    .fillMaxWidth(0.76f)
                                    .aspectRatio(1f)
                                    .shadow(16.dp, RoundedCornerShape(28.dp)),
                                cornerRadius = 28.dp,
                                maxSizePx = 720,
                                iconSize = 72.dp
                            )

                            Spacer(modifier = Modifier.height(22.dp))

                            Text(
                                text = song.title,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = song.artist,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.82f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            val duration = state.durationMs.coerceAtLeast(1L).toFloat()
                            Slider(
                                value = state.positionMs.toFloat().coerceIn(0f, duration),
                                onValueChange = { playbackService?.seekTo(it.toLong()) },
                                valueRange = 0f..duration,
                                colors = SliderDefaults.colors(
                                    thumbColor = Color(0xFFF472B6),
                                    activeTrackColor = Color(0xFFF472B6),
                                    inactiveTrackColor = Color.White.copy(alpha = 0.28f)
                                )
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = formatDuration(state.positionMs),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                                Text(
                                    text = formatDuration(state.durationMs),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { playbackService?.skipPrevious() },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.SkipPrevious,
                                        contentDescription = "Sebelumnya",
                                        tint = Color.White,
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                                GlassCircleSurface(
                                    strong = true,
                                    modifier = Modifier
                                        .size(72.dp)
                                        .shadow(12.dp, CircleShape)
                                        .clip(CircleShape)
                                        .clickable { playbackService?.togglePlayPause() }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = "Putar atau Jeda",
                                            tint = extras.start,
                                            modifier = Modifier.size(38.dp)
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { playbackService?.skipNext() },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.SkipNext,
                                        contentDescription = "Berikutnya",
                                        tint = Color.White,
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        FilledTonalButton(onClick = { finish() }) {
                            Icon(Icons.Rounded.LockOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Tutup Layar Pemutar")
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        if (isBound) {
            try { unbindService(connection) } catch (_: Exception) {}
            isBound = false
        }
        super.onDestroy()
    }
}
