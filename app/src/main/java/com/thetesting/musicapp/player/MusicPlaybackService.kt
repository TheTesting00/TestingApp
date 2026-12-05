package com.thetesting.musicapp.player

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.AudioAttributes
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.media.audiofx.BassBoost
import android.media.audiofx.DynamicsProcessing
import android.media.audiofx.Equalizer
import android.media.audiofx.LoudnessEnhancer
import android.media.audiofx.Virtualizer
import android.net.Uri
import android.os.Binder
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.SystemClock
import android.support.v4.media.MediaMetadataCompat
import android.support.v4.media.session.MediaSessionCompat
import android.support.v4.media.session.PlaybackStateCompat
import android.view.KeyEvent
import androidx.core.app.NotificationCompat
import androidx.media.app.NotificationCompat as MediaNotificationCompat
import com.thetesting.musicapp.LockscreenPlayerActivity
import com.thetesting.musicapp.MainActivity
import com.thetesting.musicapp.R
import com.thetesting.musicapp.data.MusicRepository
import com.thetesting.musicapp.widget.MusicAppWidgetProvider
import com.thetesting.musicapp.model.AudioQualityMode
import com.thetesting.musicapp.model.EarphoneConnectionType
import com.thetesting.musicapp.model.EarphoneSettings
import com.thetesting.musicapp.model.EarphoneStatus
import com.thetesting.musicapp.model.RepeatMode
import com.thetesting.musicapp.model.Song
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

data class PlaybackState(
    val currentSong: Song? = null,
    val queue: List<Song> = emptyList(),
    val currentIndex: Int = -1,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val isShuffle: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val sleepTimerActive: Boolean = false,
    val sleepTimerRemainingMs: Long = 0L,
    val sleepTimerUntilTrackEnd: Boolean = false,
    val audioQualityLabel: String = "",
    val errorMessage: String? = null
)

class MusicPlaybackService : Service() {

    companion object {
        private const val CHANNEL_ID = "musikku_playback_channel"
        private const val NOTIFICATION_ID = 1001
        const val ACTION_PLAY_PAUSE = "com.thetesting.musicapp.ACTION_PLAY_PAUSE"
        const val ACTION_NEXT = "com.thetesting.musicapp.ACTION_NEXT"
        const val ACTION_PREV = "com.thetesting.musicapp.ACTION_PREV"
        const val ACTION_STOP = "com.thetesting.musicapp.ACTION_STOP"
    }

    inner class MusicBinder : Binder() {
        fun getService(): MusicPlaybackService = this@MusicPlaybackService
    }

    private val binder = MusicBinder()
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null
    private var sleepTimerJob: Job? = null
    private var sleepTimerEndRealtimeMs: Long = 0L
    private var currentCoverBitmap: Bitmap? = null
    private var defaultCoverBitmap: Bitmap? = null
    private lateinit var repository: MusicRepository
    private lateinit var audioManager: AudioManager
    private var mediaSession: MediaSessionCompat? = null
    private lateinit var dynamicIslandOverlay: DynamicIslandOverlay
    private var isAppInForeground = true
    private var lockscreenOverlayEnabled = false
    private var dynamicIslandOverlayEnabled = true
    private var islandDismissedByUser = false

    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var virtualizer: Virtualizer? = null
    private var loudnessEnhancer: LoudnessEnhancer? = null
    private var dynamicsProcessing: DynamicsProcessing? = null
    private var attachedSessionId: Int = -1

    private var audioFocusRequest: AudioFocusRequest? = null
    private var resumeOnAudioFocusGain = false

    private val audioFocusListener = AudioManager.OnAudioFocusChangeListener { focusChange ->
        when (focusChange) {
            AudioManager.AUDIOFOCUS_GAIN -> {
                try {
                    mediaPlayer?.setVolume(1f, 1f)
                } catch (_: Exception) {
                }
                if (resumeOnAudioFocusGain && !_playbackState.value.isPlaying) {
                    resumeOnAudioFocusGain = false
                    togglePlayPause()
                }
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                if (_playbackState.value.isPlaying) {
                    resumeOnAudioFocusGain = true
                    pauseFromExternal()
                }
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                try {
                    mediaPlayer?.setVolume(0.25f, 0.25f)
                } catch (_: Exception) {
                }
            }
            AudioManager.AUDIOFOCUS_LOSS -> {
                resumeOnAudioFocusGain = false
                pauseFromExternal()
            }
        }
    }

    private var lastHeadsetClickTimeMs = 0L

    private val _playbackState = MutableStateFlow(PlaybackState())
    val playbackState: StateFlow<PlaybackState> = _playbackState.asStateFlow()

    private val _earphoneStatus = MutableStateFlow(EarphoneStatus())
    val earphoneStatus: StateFlow<EarphoneStatus> = _earphoneStatus.asStateFlow()

    private val _earphoneSettings = MutableStateFlow(EarphoneSettings())
    val earphoneSettings: StateFlow<EarphoneSettings> = _earphoneSettings.asStateFlow()

    private val _eqBandLabels = MutableStateFlow(listOf("60Hz", "230Hz", "910Hz", "3.6kHz", "14kHz"))
    val eqBandLabels: StateFlow<List<String>> = _eqBandLabels.asStateFlow()

    private val audioDeviceCallback = object : AudioDeviceCallback() {
        override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>?) {
            val wasConnected = _earphoneStatus.value.isConnected
            refreshEarphoneStatus()
            val nowConnected = _earphoneStatus.value.isConnected
            if (!wasConnected && nowConnected) {
                applyAudioEffects()
                if (_earphoneSettings.value.autoPlayOnConnect &&
                    !_playbackState.value.isPlaying &&
                    _playbackState.value.currentSong != null
                ) {
                    togglePlayPause()
                }
            }
        }

        override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>?) {
            refreshEarphoneStatus()
            applyAudioEffects()
        }
    }

    private val noisyReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == AudioManager.ACTION_AUDIO_BECOMING_NOISY) {
                if (_earphoneSettings.value.autoPauseOnDisconnect && _playbackState.value.isPlaying) {
                    pauseFromExternal()
                }
                refreshEarphoneStatus()
                applyAudioEffects()
            }
        }
    }

    private val screenOffReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == Intent.ACTION_SCREEN_OFF) {
                if (lockscreenOverlayEnabled && _playbackState.value.isPlaying && _playbackState.value.currentSong != null) {
                    val lockIntent = Intent(applicationContext, LockscreenPlayerActivity::class.java).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    }
                    try {
                        startActivity(lockIntent)
                    } catch (_: Exception) {
                    }
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        repository = MusicRepository(applicationContext)
        defaultCoverBitmap = try {
            BitmapFactory.decodeResource(resources, R.drawable.default_music_cover)
        } catch (_: Exception) {
            null
        }
        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        _earphoneSettings.value = repository.loadEarphoneSettingsSync()

        dynamicIslandOverlay = DynamicIslandOverlay(
            context = applicationContext,
            onPlayPause = { togglePlayPause() },
            onPrevious = { skipPrevious() },
            onNext = { skipNext() },
            onDismissTemp = {
                islandDismissedByUser = true
                dynamicIslandOverlay.hide()
            }
        )

        serviceScope.launch {
            val appearance = repository.loadAppearanceSettings()
            lockscreenOverlayEnabled = appearance.lockscreenOverlayEnabled
            dynamicIslandOverlayEnabled = appearance.dynamicIslandOverlayEnabled
        }

        createNotificationChannel()
        initMediaSession()
        refreshEarphoneStatus()

        audioManager.registerAudioDeviceCallback(audioDeviceCallback, Handler(Looper.getMainLooper()))
        val filter = IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(noisyReceiver, filter, RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(noisyReceiver, filter)
        }

        val screenFilter = IntentFilter(Intent.ACTION_SCREEN_OFF)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(screenOffReceiver, screenFilter, RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(screenOffReceiver, screenFilter)
        }
    }

    override fun onBind(intent: Intent?): IBinder = binder

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PLAY_PAUSE -> togglePlayPause()
            ACTION_NEXT -> skipNext()
            ACTION_PREV -> skipPrevious()
            ACTION_STOP -> stopPlaybackAndSelf()
        }
        return START_NOT_STICKY
    }

    private fun initMediaSession() {
        val openAppPending = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        mediaSession = MediaSessionCompat(this, "MySmileMediaSession").apply {
            setSessionActivity(openAppPending)
            setCallback(object : MediaSessionCompat.Callback() {
                override fun onPlay() {
                    if (!_playbackState.value.isPlaying) togglePlayPause()
                }

                override fun onPause() {
                    if (_playbackState.value.isPlaying) togglePlayPause()
                }

                override fun onSkipToNext() {
                    skipNext()
                }

                override fun onSkipToPrevious() {
                    skipPrevious()
                }

                override fun onSeekTo(pos: Long) {
                    seekTo(pos)
                }

                override fun onMediaButtonEvent(mediaButtonEvent: Intent): Boolean {
                    val keyEvent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        mediaButtonEvent.getParcelableExtra(Intent.EXTRA_KEY_EVENT, KeyEvent::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        mediaButtonEvent.getParcelableExtra(Intent.EXTRA_KEY_EVENT)
                    }
                    if (keyEvent != null && keyEvent.action == KeyEvent.ACTION_DOWN) {
                        when (keyEvent.keyCode) {
                            KeyEvent.KEYCODE_HEADSETHOOK,
                            KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE -> {
                                val now = SystemClock.elapsedRealtime()
                                if (_earphoneSettings.value.doubleTapNextTrack && now - lastHeadsetClickTimeMs < 450L) {
                                    lastHeadsetClickTimeMs = 0L
                                    skipNext()
                                } else {
                                    lastHeadsetClickTimeMs = now
                                    togglePlayPause()
                                }
                                return true
                            }
                            KeyEvent.KEYCODE_MEDIA_NEXT -> {
                                skipNext()
                                return true
                            }
                            KeyEvent.KEYCODE_MEDIA_PREVIOUS -> {
                                skipPrevious()
                                return true
                            }
                        }
                    }
                    return super.onMediaButtonEvent(mediaButtonEvent)
                }
            })
            isActive = true
        }
    }

    fun setAppForeground(inForeground: Boolean) {
        isAppInForeground = inForeground
        if (inForeground) {
            islandDismissedByUser = false
            dynamicIslandOverlay.hide()
        } else {
            syncExternalSurfaces()
        }
    }

    fun updateOverlayFlags(lockscreenEnabled: Boolean, dynamicIslandEnabled: Boolean) {
        lockscreenOverlayEnabled = lockscreenEnabled
        dynamicIslandOverlayEnabled = dynamicIslandEnabled
        syncExternalSurfaces()
    }

    fun refreshEarphoneStatus() {
        val outputs = audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
        val bluetoothDevice = outputs.firstOrNull { device ->
            val isBleHeadset = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                device.type == AudioDeviceInfo.TYPE_BLE_HEADSET
            device.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP ||
                device.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO ||
                isBleHeadset
        }
        val wiredDevice = outputs.firstOrNull { device ->
            device.type == AudioDeviceInfo.TYPE_WIRED_HEADSET ||
                device.type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES ||
                device.type == AudioDeviceInfo.TYPE_USB_HEADSET ||
                device.type == AudioDeviceInfo.TYPE_USB_DEVICE
        }

        val status = when {
            bluetoothDevice != null -> {
                val rawName = bluetoothDevice.productName?.toString()?.trim()
                val label = if (!rawName.isNullOrEmpty()) "$rawName (Bluetooth)" else "Earphone / TWS Bluetooth"
                EarphoneStatus(
                    isConnected = true,
                    type = EarphoneConnectionType.BLUETOOTH,
                    deviceName = label
                )
            }
            wiredDevice != null -> {
                val rawName = wiredDevice.productName?.toString()?.trim()
                val label = if (!rawName.isNullOrEmpty()) "$rawName (Kabel)" else "Earphone Kabel"
                EarphoneStatus(
                    isConnected = true,
                    type = EarphoneConnectionType.WIRED,
                    deviceName = label
                )
            }
            else -> EarphoneStatus(
                isConnected = false,
                type = EarphoneConnectionType.SPEAKER,
                deviceName = "Speaker HP"
            )
        }
        _earphoneStatus.value = status
    }

    fun updateEarphoneSettings(newSettings: EarphoneSettings) {
        _earphoneSettings.value = newSettings
        serviceScope.launch {
            repository.saveEarphoneSettings(newSettings)
        }
        applyAudioEffects()
    }

    fun setQueueAndPlay(songs: List<Song>, startIndex: Int) {
        if (songs.isEmpty() || startIndex !in songs.indices) return
        _playbackState.update {
            it.copy(queue = songs, currentIndex = startIndex, errorMessage = null)
        }
        playIndex(startIndex)
    }

    fun updateQueueMetadata(updatedSongs: List<Song>) {
        val current = _playbackState.value.currentSong ?: return
        val newCurrent = updatedSongs.find { it.id == current.id } ?: current
        val newIndex = updatedSongs.indexOfFirst { it.id == current.id }.takeIf { it >= 0 }
            ?: _playbackState.value.currentIndex
        _playbackState.update {
            it.copy(
                queue = if (updatedSongs.isNotEmpty()) updatedSongs else it.queue,
                currentSong = newCurrent,
                currentIndex = newIndex
            )
        }
        applySongPlaybackParams(newCurrent)
        serviceScope.launch {
            currentCoverBitmap = repository.loadCoverBitmap(newCurrent, 256)
            updateMediaSessionMetadata()
            updateNotification()
        }
    }

    fun togglePlayPause() {
        val player = mediaPlayer
        val current = _playbackState.value.currentSong
        if (player == null) {
            if (current != null && _playbackState.value.currentIndex >= 0) {
                playIndex(_playbackState.value.currentIndex)
            }
            return
        }
        if (player.isPlaying) {
            player.pause()
            _playbackState.update { it.copy(isPlaying = false, positionMs = player.currentPosition.toLong()) }
            stopProgressTicker()
        } else {
            requestAudioFocus()
            try {
                player.setVolume(1f, 1f)
            } catch (_: Exception) {
            }
            player.start()
            _playbackState.update { it.copy(isPlaying = true) }
            startProgressTicker()
        }
        updateMediaSessionState()
        updateNotification()
        syncExternalSurfaces()
    }

    private fun pauseFromExternal() {
        val player = mediaPlayer ?: return
        if (player.isPlaying) {
            player.pause()
            _playbackState.update { it.copy(isPlaying = false, positionMs = player.currentPosition.toLong()) }
            stopProgressTicker()
            updateMediaSessionState()
            updateNotification()
            syncExternalSurfaces()
        }
    }

    fun seekTo(positionMs: Long) {
        val player = mediaPlayer ?: return
        val clamped = positionMs.coerceIn(0L, _playbackState.value.durationMs.coerceAtLeast(1L))
        try {
            player.seekTo(clamped.toInt())
            _playbackState.update { it.copy(positionMs = clamped) }
            updateMediaSessionState()
        } catch (_: Exception) {
        }
    }

    fun skipNext() {
        val state = _playbackState.value
        val queue = state.queue
        if (queue.isEmpty()) return

        val nextIndex = if (state.isShuffle && queue.size > 1) {
            val candidates = queue.indices.filter { it != state.currentIndex }
            candidates.random()
        } else {
            val candidate = state.currentIndex + 1
            if (candidate < queue.size) candidate else 0
        }
        playIndex(nextIndex)
    }

    fun skipPrevious() {
        val state = _playbackState.value
        val queue = state.queue
        if (queue.isEmpty()) return

        val startPoint = state.currentSong?.trimStartMs ?: 0L
        if (state.positionMs - startPoint > 3000L) {
            seekTo(startPoint)
            return
        }

        val prevIndex = if (state.isShuffle && queue.size > 1) {
            val candidates = queue.indices.filter { it != state.currentIndex }
            candidates.random()
        } else {
            if (state.currentIndex > 0) state.currentIndex - 1 else queue.lastIndex
        }
        playIndex(prevIndex)
    }

    fun toggleShuffle() {
        _playbackState.update { it.copy(isShuffle = !it.isShuffle) }
    }

    fun cycleRepeatMode() {
        _playbackState.update { state ->
            val next = when (state.repeatMode) {
                RepeatMode.OFF -> RepeatMode.ALL
                RepeatMode.ALL -> RepeatMode.ONE
                RepeatMode.ONE -> RepeatMode.OFF
            }
            state.copy(repeatMode = next)
        }
    }

    fun clearError() {
        _playbackState.update { it.copy(errorMessage = null) }
    }

    fun startSleepTimer(durationMinutes: Int, playIfPaused: Boolean) {
        val clampedMinutes = durationMinutes.coerceIn(1, 720)
        sleepTimerJob?.cancel()
        val totalMs = clampedMinutes * 60_000L
        sleepTimerEndRealtimeMs = SystemClock.elapsedRealtime() + totalMs

        if (playIfPaused && !_playbackState.value.isPlaying) {
            if (_playbackState.value.currentSong != null) {
                togglePlayPause()
            } else if (_playbackState.value.queue.isNotEmpty()) {
                playIndex(0)
            }
        }

        _playbackState.update {
            it.copy(
                sleepTimerActive = true,
                sleepTimerUntilTrackEnd = false,
                sleepTimerRemainingMs = totalMs
            )
        }
        updateNotification()

        sleepTimerJob = serviceScope.launch {
            while (true) {
                val remaining = (sleepTimerEndRealtimeMs - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
                _playbackState.update { it.copy(sleepTimerRemainingMs = remaining) }
                if (remaining <= 0L) {
                    fadeOutAndPause()
                    break
                }
                delay(500L)
            }
        }
    }

    fun startSleepTimerUntilTrackEnd(playIfPaused: Boolean) {
        sleepTimerJob?.cancel()
        sleepTimerJob = null
        sleepTimerEndRealtimeMs = 0L

        if (playIfPaused && !_playbackState.value.isPlaying) {
            if (_playbackState.value.currentSong != null) {
                togglePlayPause()
            } else if (_playbackState.value.queue.isNotEmpty()) {
                playIndex(0)
            }
        }

        _playbackState.update {
            it.copy(
                sleepTimerActive = true,
                sleepTimerUntilTrackEnd = true,
                sleepTimerRemainingMs = 0L
            )
        }
        updateNotification()
    }

    fun extendSleepTimer(extraMinutes: Int) {
        val state = _playbackState.value
        if (!state.sleepTimerActive || state.sleepTimerUntilTrackEnd) return
        val extraMs = extraMinutes.coerceAtLeast(1) * 60_000L
        sleepTimerEndRealtimeMs += extraMs
        val newRemaining = (sleepTimerEndRealtimeMs - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
        _playbackState.update { it.copy(sleepTimerRemainingMs = newRemaining) }
    }

    fun cancelSleepTimer() {
        sleepTimerJob?.cancel()
        sleepTimerJob = null
        sleepTimerEndRealtimeMs = 0L
        try {
            mediaPlayer?.setVolume(1f, 1f)
        } catch (_: Exception) {
        }
        _playbackState.update {
            it.copy(
                sleepTimerActive = false,
                sleepTimerUntilTrackEnd = false,
                sleepTimerRemainingMs = 0L
            )
        }
        updateNotification()
    }

    private suspend fun fadeOutAndPause() {
        val player = mediaPlayer
        if (player != null && player.isPlaying) {
            val steps = 8
            for (i in steps downTo 1) {
                val vol = i / steps.toFloat()
                try {
                    mediaPlayer?.setVolume(vol, vol)
                } catch (_: Exception) {
                }
                delay(150L)
            }
        }
        pauseFromExternal()
        try {
            mediaPlayer?.setVolume(1f, 1f)
        } catch (_: Exception) {
        }
        _playbackState.update {
            it.copy(
                sleepTimerActive = false,
                sleepTimerUntilTrackEnd = false,
                sleepTimerRemainingMs = 0L
            )
        }
        updateNotification()
    }

    private fun playIndex(index: Int) {
        val queue = _playbackState.value.queue
        if (index !in queue.indices) return
        val song = queue[index]

        releasePlayer()

        val player = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            setOnCompletionListener {
                handleTrackCompleted()
            }
            setOnErrorListener { _, _, _ ->
                _playbackState.update {
                    it.copy(isPlaying = false, errorMessage = "Gagal memutar lagu: ${song.title}")
                }
                stopProgressTicker()
                updateMediaSessionState()
                updateNotification()
                true
            }
        }

        try {
            player.setDataSource(applicationContext, Uri.parse(song.uri))
            player.prepare()

            val duration = player.duration.toLong().takeIf { it > 0L } ?: song.durationMs
            val startMs = if (song.trimStartMs in 1L until duration) song.trimStartMs else 0L
            if (startMs > 0L) {
                player.seekTo(startMs.toInt())
            }

            mediaPlayer = player
            attachAudioEffects(player.audioSessionId)
            applySongPlaybackParams(song)
            requestAudioFocus()
            player.start()
            applyAudioEffects()

            _playbackState.update {
                it.copy(
                    currentSong = song,
                    currentIndex = index,
                    isPlaying = true,
                    positionMs = startMs,
                    durationMs = duration,
                    audioQualityLabel = "",
                    errorMessage = null
                )
            }
            startProgressTicker()
            updateMediaSessionState()

            serviceScope.launch {
                val qualityLabel = extractAudioQualityLabel(Uri.parse(song.uri))
                currentCoverBitmap = repository.loadCoverBitmap(song, 256)
                _playbackState.update { state ->
                    if (state.currentSong?.id == song.id) state.copy(audioQualityLabel = qualityLabel)
                    else state
                }
                updateMediaSessionMetadata()
                showForegroundNotification()
                syncExternalSurfaces()
            }
            showForegroundNotification()
            syncExternalSurfaces()
        } catch (e: Exception) {
            player.release()
            _playbackState.update {
                it.copy(
                    currentSong = song,
                    currentIndex = index,
                    isPlaying = false,
                    errorMessage = "File audio tidak dapat dibuka: ${song.title}"
                )
            }
        }
    }

    private fun applySongPlaybackParams(song: Song) {
        val player = mediaPlayer ?: return
        val needsStretch = kotlin.math.abs(song.playbackSpeed - 1.0f) > 0.01f ||
            kotlin.math.abs(song.playbackPitch - 1.0f) > 0.01f
        if (!needsStretch) return
        try {
            val params = PlaybackParams()
                .setSpeed(song.playbackSpeed.coerceIn(0.5f, 2.0f))
                .setPitch(song.playbackPitch.coerceIn(0.75f, 1.5f))
            val wasPlaying = player.isPlaying
            player.playbackParams = params
            if (!wasPlaying && player.isPlaying) {
                player.pause()
            }
        } catch (_: Exception) {
        }
    }

    private fun attachAudioEffects(sessionId: Int) {
        if (sessionId <= 0 || sessionId == attachedSessionId) return
        releaseAudioEffects()
        attachedSessionId = sessionId

        try {
            equalizer = Equalizer(0, sessionId).apply {
                val count = numberOfBands.toInt().coerceAtMost(5)
                if (count > 0) {
                    val labels = (0 until count).map { idx ->
                        val hz = getCenterFreq(idx.toShort()) / 1000
                        if (hz >= 1000) "${hz / 1000}kHz" else "${hz}Hz"
                    }
                    _eqBandLabels.value = labels
                }
            }
        } catch (_: Exception) {
            equalizer = null
        }

        try {
            bassBoost = BassBoost(0, sessionId)
        } catch (_: Exception) {
            bassBoost = null
        }

        try {
            virtualizer = Virtualizer(0, sessionId)
        } catch (_: Exception) {
            virtualizer = null
        }

        try {
            loudnessEnhancer = LoudnessEnhancer(sessionId)
        } catch (_: Exception) {
            loudnessEnhancer = null
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                val configBuilder = DynamicsProcessing.Config.Builder(
                    DynamicsProcessing.VARIANT_FAVOR_FREQUENCY_RESOLUTION,
                    2,
                    false,
                    0,
                    false,
                    0,
                    false,
                    0,
                    true
                )
                val limiter = DynamicsProcessing.Limiter(
                    true,
                    true,
                    0,
                    1.0f,
                    60.0f,
                    10.0f,
                    -0.8f,
                    0.0f
                )
                configBuilder.setLimiterAllChannelsTo(limiter)
                dynamicsProcessing = DynamicsProcessing(0, sessionId, configBuilder.build())
            } catch (_: Exception) {
                dynamicsProcessing = null
            }
        }
    }

    private fun applyAudioEffects() {
        val settings = _earphoneSettings.value
        val connected = _earphoneStatus.value.isConnected
        val activeOutputAllowed = !settings.autoActivateOnConnect || connected
        val isPureDirect = settings.qualityMode == AudioQualityMode.PURE_LOSSLESS
        val shouldEnable = settings.enabled && activeOutputAllowed && !isPureDirect

        val effectiveBands: List<Int>
        val effectiveBass: Int
        val effectiveVirt: Int
        val effectiveLoudness: Int

        when (settings.qualityMode) {
            AudioQualityMode.STUDIO_HIFI -> {
                effectiveBands = listOf(18, 8, 12, 24, 30)
                effectiveBass = 22
                effectiveVirt = 18
                effectiveLoudness = 12
            }
            AudioQualityMode.DEEP_BASS -> {
                effectiveBands = listOf(72, 46, 8, 18, 28)
                effectiveBass = 55
                effectiveVirt = 25
                effectiveLoudness = 18
            }
            AudioQualityMode.PURE_LOSSLESS -> {
                effectiveBands = listOf(0, 0, 0, 0, 0)
                effectiveBass = 0
                effectiveVirt = 0
                effectiveLoudness = 0
            }
            AudioQualityMode.CUSTOM -> {
                effectiveBands = settings.bandValues
                effectiveBass = settings.bassBoostPercent
                effectiveVirt = settings.virtualizerPercent
                effectiveLoudness = settings.loudnessGainPercent
            }
        }

        try {
            equalizer?.let { eq ->
                eq.enabled = shouldEnable
                if (shouldEnable) {
                    val range = eq.bandLevelRange
                    val minLvl = range[0].toInt()
                    val maxLvl = range[1].toInt()
                    val bands = eq.numberOfBands.toInt()
                    for (i in 0 until bands) {
                        val normalized = effectiveBands.getOrElse(i) { 0 }.coerceIn(-100, 100)
                        val target = if (normalized >= 0) {
                            (normalized / 100f * maxLvl).toInt()
                        } else {
                            (-normalized / 100f * minLvl).toInt()
                        }
                        eq.setBandLevel(i.toShort(), target.coerceIn(minLvl, maxLvl).toShort())
                    }
                }
            }
        } catch (_: Exception) {
        }

        try {
            bassBoost?.let { bb ->
                bb.enabled = shouldEnable && effectiveBass > 0
                if (bb.enabled && bb.strengthSupported) {
                    val strength = (effectiveBass.coerceIn(0, 100) * 10).toShort()
                    bb.setStrength(strength)
                }
            }
        } catch (_: Exception) {
        }

        try {
            virtualizer?.let { virt ->
                virt.enabled = shouldEnable && effectiveVirt > 0
                if (virt.enabled && virt.strengthSupported) {
                    val strength = (effectiveVirt.coerceIn(0, 100) * 10).toShort()
                    virt.setStrength(strength)
                }
            }
        } catch (_: Exception) {
        }

        try {
            loudnessEnhancer?.let { le ->
                le.enabled = shouldEnable && effectiveLoudness > 0
                if (le.enabled) {
                    val gainMb = effectiveLoudness.coerceIn(0, 100) * 9 // up to +900 mB (9 dB clean boost)
                    le.setTargetGain(gainMb)
                }
            }
        } catch (_: Exception) {
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                dynamicsProcessing?.enabled = shouldEnable && settings.antiClippingLimiter
            } catch (_: Exception) {
            }
        }
    }

    private fun releaseAudioEffects() {
        try { equalizer?.release() } catch (_: Exception) {}
        try { bassBoost?.release() } catch (_: Exception) {}
        try { virtualizer?.release() } catch (_: Exception) {}
        try { loudnessEnhancer?.release() } catch (_: Exception) {}
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try { dynamicsProcessing?.release() } catch (_: Exception) {}
        }
        equalizer = null
        bassBoost = null
        virtualizer = null
        loudnessEnhancer = null
        dynamicsProcessing = null
        attachedSessionId = -1
    }

    private fun requestAudioFocus() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAcceptsDelayedFocusGain(true)
                    .setOnAudioFocusChangeListener(audioFocusListener)
                    .build()
                audioFocusRequest = req
                audioManager.requestAudioFocus(req)
            } else {
                @Suppress("DEPRECATION")
                audioManager.requestAudioFocus(
                    audioFocusListener,
                    AudioManager.STREAM_MUSIC,
                    AudioManager.AUDIOFOCUS_GAIN
                )
            }
        } catch (_: Exception) {
        }
    }

    private fun abandonAudioFocus() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                audioFocusRequest?.let { audioManager.abandonAudioFocusRequest(it) }
            } else {
                @Suppress("DEPRECATION")
                audioManager.abandonAudioFocus(audioFocusListener)
            }
        } catch (_: Exception) {
        }
    }

    private suspend fun extractAudioQualityLabel(uri: Uri): String = withContext(Dispatchers.IO) {
        val extractor = MediaExtractor()
        try {
            extractor.setDataSource(applicationContext, uri, null)
            for (i in 0 until extractor.trackCount) {
                val format = extractor.getTrackFormat(i)
                val mime = format.getString(MediaFormat.KEY_MIME) ?: continue
                if (mime.startsWith("audio/")) {
                    val codec = when {
                        mime.contains("flac") -> "FLAC"
                        mime.contains("mpeg") -> "MP3"
                        mime.contains("mp4a") -> "AAC/M4A"
                        mime.contains("vorbis") -> "OGG"
                        mime.contains("opus") -> "OPUS"
                        mime.contains("raw") -> "WAV"
                        else -> mime.substringAfter("audio/").uppercase(Locale.US)
                    }
                    val sampleRate = if (format.containsKey(MediaFormat.KEY_SAMPLE_RATE)) {
                        format.getInteger(MediaFormat.KEY_SAMPLE_RATE)
                    } else 0
                    val bitrate = if (format.containsKey(MediaFormat.KEY_BIT_RATE)) {
                        format.getInteger(MediaFormat.KEY_BIT_RATE)
                    } else 0

                    val parts = mutableListOf(codec)
                    if (bitrate > 0) parts.add("${bitrate / 1000} kbps")
                    if (sampleRate > 0) {
                        val khz = sampleRate / 1000.0
                        val khzText = if (sampleRate % 1000 == 0) "${sampleRate / 1000} kHz"
                        else String.format(Locale.US, "%.1f kHz", khz)
                        parts.add(khzText)
                    }
                    return@withContext parts.joinToString(" • ")
                }
            }
            ""
        } catch (_: Exception) {
            ""
        } finally {
            try {
                extractor.release()
            } catch (_: Exception) {
            }
        }
    }

    private fun handleTrackCompleted() {
        val state = _playbackState.value
        if (state.sleepTimerActive && state.sleepTimerUntilTrackEnd) {
            _playbackState.update {
                it.copy(
                    isPlaying = false,
                    positionMs = it.durationMs,
                    sleepTimerActive = false,
                    sleepTimerUntilTrackEnd = false,
                    sleepTimerRemainingMs = 0L
                )
            }
            stopProgressTicker()
            updateMediaSessionState()
            updateNotification()
            return
        }
        when (state.repeatMode) {
            RepeatMode.ONE -> playIndex(state.currentIndex)
            RepeatMode.ALL -> skipNext()
            RepeatMode.OFF -> {
                if (state.isShuffle || state.currentIndex < state.queue.lastIndex) {
                    skipNext()
                } else {
                    _playbackState.update {
                        it.copy(isPlaying = false, positionMs = it.durationMs)
                    }
                    stopProgressTicker()
                    updateMediaSessionState()
                    updateNotification()
                }
            }
        }
    }

    private fun startProgressTicker() {
        progressJob?.cancel()
        progressJob = serviceScope.launch {
            while (true) {
                val player = mediaPlayer
                if (player != null && player.isPlaying) {
                    val pos = player.currentPosition.toLong()
                    _playbackState.update { it.copy(positionMs = pos) }

                    val current = _playbackState.value.currentSong
                    if (current != null && current.trimEndMs > current.trimStartMs && pos >= current.trimEndMs) {
                        handleTrackCompleted()
                    }
                }
                delay(250L)
            }
        }
    }

    private fun stopProgressTicker() {
        progressJob?.cancel()
        progressJob = null
    }

    private fun stopPlaybackAndSelf() {
        stopProgressTicker()
        releasePlayer()
        _playbackState.update { it.copy(isPlaying = false, positionMs = 0L) }
        updateMediaSessionState()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun releasePlayer() {
        releaseAudioEffects()
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
    }

    private fun updateMediaSessionMetadata() {
        val song = _playbackState.value.currentSong ?: return
        val metadata = MediaMetadataCompat.Builder()
            .putString(MediaMetadataCompat.METADATA_KEY_TITLE, song.title)
            .putString(MediaMetadataCompat.METADATA_KEY_ARTIST, song.artist)
            .putString(MediaMetadataCompat.METADATA_KEY_ALBUM, song.album)
            .putLong(MediaMetadataCompat.METADATA_KEY_DURATION, _playbackState.value.durationMs)
            .apply {
                (currentCoverBitmap ?: defaultCoverBitmap)?.let {
                    putBitmap(MediaMetadataCompat.METADATA_KEY_ALBUM_ART, it)
                }
            }
            .build()
        mediaSession?.setMetadata(metadata)
    }

    private fun updateMediaSessionState() {
        val state = _playbackState.value
        val compatState = if (state.isPlaying) {
            PlaybackStateCompat.STATE_PLAYING
        } else {
            PlaybackStateCompat.STATE_PAUSED
        }
        val speed = state.currentSong?.playbackSpeed ?: 1.0f
        val actions = PlaybackStateCompat.ACTION_PLAY or
            PlaybackStateCompat.ACTION_PAUSE or
            PlaybackStateCompat.ACTION_PLAY_PAUSE or
            PlaybackStateCompat.ACTION_SKIP_TO_NEXT or
            PlaybackStateCompat.ACTION_SKIP_TO_PREVIOUS or
            PlaybackStateCompat.ACTION_SEEK_TO

        mediaSession?.setPlaybackState(
            PlaybackStateCompat.Builder()
                .setActions(actions)
                .setState(compatState, state.positionMs, speed)
                .build()
        )
    }

    private fun syncExternalSurfaces() {
        val state = _playbackState.value
        val cover = currentCoverBitmap
        MusicAppWidgetProvider.updateAllWidgets(applicationContext, state, cover)

        val song = state.currentSong
        if (!isAppInForeground && dynamicIslandOverlayEnabled && !islandDismissedByUser && song != null && state.isPlaying) {
            dynamicIslandOverlay.showOrUpdate(song, state.isPlaying, cover)
        } else if (isAppInForeground || !dynamicIslandOverlayEnabled || song == null) {
            dynamicIslandOverlay.hide()
        } else if (!isAppInForeground && dynamicIslandOverlayEnabled && !islandDismissedByUser) {
            dynamicIslandOverlay.showOrUpdate(song, state.isPlaying, cover)
        }
    }

    private fun showForegroundNotification() {
        val notification = buildNotification() ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun updateNotification() {
        val notification = buildNotification() ?: return
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIFICATION_ID, notification)
    }

    private fun buildNotification(): Notification? {
        val state = _playbackState.value
        val song = state.currentSong ?: return null

        val openAppIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val prevPending = serviceActionPendingIntent(ACTION_PREV, 1)
        val playPausePending = serviceActionPendingIntent(ACTION_PLAY_PAUSE, 2)
        val nextPending = serviceActionPendingIntent(ACTION_NEXT, 3)

        val playPauseLabel = if (state.isPlaying) "Jeda" else "Putar"
        val playPauseIcon = if (state.isPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play

        val timerBadge = when {
            state.sleepTimerActive && state.sleepTimerUntilTrackEnd -> " • ⏱ Akhir lagu"
            state.sleepTimerActive && state.sleepTimerRemainingMs > 0L ->
                " • ⏱ ${com.thetesting.musicapp.model.formatDuration(state.sleepTimerRemainingMs)}"
            else -> ""
        }
        val statusBadge = if (_earphoneStatus.value.isConnected) {
            "🎧 ${_earphoneStatus.value.deviceName}$timerBadge"
        } else {
            "${song.artist} • ${song.album}$timerBadge"
        }

        val mediaStyle = MediaNotificationCompat.MediaStyle()
            .setShowActionsInCompactView(0, 1, 2)
        mediaSession?.sessionToken?.let { token ->
            mediaStyle.setMediaSession(token)
        }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_music_note)
            .setContentTitle(song.title)
            .setContentText(statusBadge)
            .setSubText("MySmile")
            .setLargeIcon(currentCoverBitmap ?: defaultCoverBitmap)
            .setContentIntent(openAppIntent)
            .setOngoing(state.isPlaying)
            .setOnlyAlertOnce(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setStyle(mediaStyle)
            .addAction(android.R.drawable.ic_media_previous, "Sebelumnya", prevPending)
            .addAction(playPauseIcon, playPauseLabel, playPausePending)
            .addAction(android.R.drawable.ic_media_next, "Berikutnya", nextPending)
            .build()
    }

    private fun serviceActionPendingIntent(action: String, requestCode: Int): PendingIntent {
        val intent = Intent(this, MusicPlaybackService::class.java).apply { this.action = action }
        return PendingIntent.getService(
            this,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Pemutar Musik MySmile",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Kontrol pemutaran musik MySmile"
            }
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        try { audioManager.unregisterAudioDeviceCallback(audioDeviceCallback) } catch (_: Exception) {}
        try { unregisterReceiver(noisyReceiver) } catch (_: Exception) {}
        try { unregisterReceiver(screenOffReceiver) } catch (_: Exception) {}
        dynamicIslandOverlay.hide()
        abandonAudioFocus()
        sleepTimerJob?.cancel()
        mediaSession?.release()
        stopProgressTicker()
        releasePlayer()
        serviceScope.cancel()
        super.onDestroy()
    }
}
