package com.thetesting.musicapp

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import com.thetesting.musicapp.data.PrivateVaultRepository
import com.thetesting.musicapp.model.Song
import com.thetesting.musicapp.ui.MusicViewModel
import com.thetesting.musicapp.ui.components.AddToPlaylistDialog
import com.thetesting.musicapp.ui.components.DreamyBackgroundBox
import com.thetesting.musicapp.ui.components.GlassSurface
import com.thetesting.musicapp.ui.components.SleepTimerDialog
import com.thetesting.musicapp.ui.components.SplashLoadingOverlay
import com.thetesting.musicapp.ui.screens.CollectionsScreen
import com.thetesting.musicapp.ui.screens.EarphoneScreen
import com.thetesting.musicapp.ui.screens.EditHubScreen
import com.thetesting.musicapp.ui.screens.EditSongSheet
import com.thetesting.musicapp.ui.screens.LibraryScreen
import com.thetesting.musicapp.ui.screens.MiniPlayerBar
import com.thetesting.musicapp.ui.screens.NowPlayingContent
import com.thetesting.musicapp.ui.screens.NowPlayingScreen
import com.thetesting.musicapp.ui.screens.PrivateVaultScreen
import com.thetesting.musicapp.ui.screens.SettingsScreen
import com.thetesting.musicapp.ui.screens.ThemeScreen
import com.thetesting.musicapp.ui.theme.MusikKuTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class AppScreen {
    LIBRARY,
    EDIT_HUB,
    EARPHONE,
    THEME,
    PRIVATE_VAULT,
    SETTINGS,
    COLLECTIONS
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val vaultRepository = PrivateVaultRepository(applicationContext)

        setContent {
            val vm: MusicViewModel = viewModel()
            val appearance by vm.appearance.collectAsState()

            MusikKuTheme(themeId = appearance.themeId) {
                val allSongs by vm.songs.collectAsState()
                val visibleSongs by vm.visibleLibrarySongs.collectAsState()
                val songs by vm.filteredSongs.collectAsState()
                val searchQuery by vm.searchQuery.collectAsState()
                val selectedFilter by vm.selectedFilter.collectAsState()
                val audioFilter by vm.audioFilter.collectAsState()
                val hiddenSmallAudioCount by vm.hiddenSmallAudioCount.collectAsState()
                val favoriteIds by vm.favoriteIds.collectAsState()
                val playlists by vm.playlists.collectAsState()
                val hasAudioPermission by vm.hasAudioPermission.collectAsState()
                val isLoading by vm.isLoading.collectAsState()
                val playbackState by vm.playbackState.collectAsState()
                val earphoneStatus by vm.earphoneStatus.collectAsState()
                val earphoneSettings by vm.earphoneSettings.collectAsState()
                val eqBandLabels by vm.eqBandLabels.collectAsState()
                val statusMessage by vm.statusMessage.collectAsState()

                var currentScreen by rememberSaveable { mutableStateOf(AppScreen.LIBRARY) }
                var collectionsInitialTab by rememberSaveable { mutableIntStateOf(0) }
                var splashDone by rememberSaveable { mutableStateOf(false) }

                var showNowPlaying by remember { mutableStateOf(false) }
                var showSleepTimerDialog by remember { mutableStateOf(false) }
                var editingSong by remember { mutableStateOf<Song?>(null) }
                var playlistTargetSong by remember { mutableStateOf<Song?>(null) }
                var pendingCoverUri by remember { mutableStateOf<Uri?>(null) }
                var importedLyricsText by remember { mutableStateOf<String?>(null) }

                val scope = rememberCoroutineScope()
                val lifecycleOwner = LocalLifecycleOwner.current
                val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

                LaunchedEffect(Unit) {
                    if (!splashDone) {
                        delay(1350L)
                        splashDone = true
                    }
                }

                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        when (event) {
                            Lifecycle.Event.ON_START -> vm.setAppInForeground(true)
                            Lifecycle.Event.ON_STOP -> vm.setAppInForeground(false)
                            else -> Unit
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose {
                        lifecycleOwner.lifecycle.removeObserver(observer)
                    }
                }

                BackHandler(enabled = currentScreen != AppScreen.LIBRARY) {
                    currentScreen = AppScreen.LIBRARY
                }

                val audioPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    Manifest.permission.READ_MEDIA_AUDIO
                } else {
                    Manifest.permission.READ_EXTERNAL_STORAGE
                }

                val permissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestMultiplePermissions()
                ) { results ->
                    val audioGranted = results[audioPermission] == true || hasPermission(audioPermission)
                    vm.setAudioPermissionGranted(audioGranted)
                }

                val addMusicLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.OpenMultipleDocuments()
                ) { uris ->
                    if (uris.isNotEmpty()) {
                        uris.forEach { uri ->
                            try {
                                contentResolver.takePersistableUriPermission(
                                    uri,
                                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                                )
                            } catch (_: Exception) {
                            }
                        }
                        vm.addCustomAudioUris(uris)
                    }
                }

                val pickCoverLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.PickVisualMedia()
                ) { uri ->
                    if (uri != null) {
                        pendingCoverUri = uri
                    }
                }

                val importLyricsLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.OpenDocument()
                ) { uri ->
                    if (uri != null) {
                        scope.launch {
                            val text = vm.readLyricsFromUri(uri)
                            if (text.isNotBlank()) {
                                importedLyricsText = text
                            } else {
                                Toast.makeText(this@MainActivity, "File lirik kosong", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }

                val pickVaultVideoLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.GetContent()
                ) { uri ->
                    if (uri != null) {
                        scope.launch {
                            val res = vaultRepository.importItem(uri, isVideo = true)
                            if (res != null) {
                                Toast.makeText(this@MainActivity, "Video berhasil disimpan ke Brankas", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(this@MainActivity, "Gagal menambahkan video", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }

                val pickVaultFileLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.GetContent()
                ) { uri ->
                    if (uri != null) {
                        scope.launch {
                            val res = vaultRepository.importItem(uri, isVideo = false)
                            if (res != null) {
                                Toast.makeText(this@MainActivity, "File berhasil disimpan ke Brankas", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(this@MainActivity, "Gagal menambahkan file", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }

                LaunchedEffect(Unit) {
                    val alreadyGranted = hasPermission(audioPermission)
                    vm.setAudioPermissionGranted(alreadyGranted)
                    if (!alreadyGranted) {
                        val toRequest = buildList {
                            add(audioPermission)
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                !hasPermission(Manifest.permission.POST_NOTIFICATIONS)
                            ) {
                                add(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        }
                        permissionLauncher.launch(toRequest.toTypedArray())
                    }
                }

                LaunchedEffect(statusMessage) {
                    statusMessage?.let { msg ->
                        Toast.makeText(this@MainActivity, msg, Toast.LENGTH_SHORT).show()
                        vm.clearStatusMessage()
                    }
                }

                LaunchedEffect(playbackState.errorMessage) {
                    playbackState.errorMessage?.let { err ->
                        Toast.makeText(this@MainActivity, err, Toast.LENGTH_LONG).show()
                        vm.clearPlaybackError()
                    }
                }

                val bottomContentPadding = PaddingValues(
                    bottom = if (!isLandscape && playbackState.currentSong != null) 96.dp else 24.dp
                )

                val screenRenderer: @Composable () -> Unit = {
                    when (currentScreen) {
                        AppScreen.LIBRARY -> {
                            LibraryScreen(
                                songs = songs,
                                searchQuery = searchQuery,
                                selectedFilter = selectedFilter,
                                audioFilter = audioFilter,
                                hiddenSmallAudioCount = hiddenSmallAudioCount,
                                favoriteIds = favoriteIds,
                                hasAudioPermission = hasAudioPermission,
                                isLoading = isLoading,
                                playbackState = playbackState,
                                earphoneStatus = earphoneStatus,
                                onSearchQueryChange = vm::updateSearchQuery,
                                onFilterSelect = vm::selectFilter,
                                onRequestPermission = {
                                    val toRequest = buildList {
                                        add(audioPermission)
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                            add(Manifest.permission.POST_NOTIFICATIONS)
                                        }
                                    }
                                    permissionLauncher.launch(toRequest.toTypedArray())
                                },
                                onRefreshSongs = vm::refreshSongs,
                                onAddMusicFiles = { addMusicLauncher.launch(arrayOf("audio/*")) },
                                onOpenEditHub = { currentScreen = AppScreen.EDIT_HUB },
                                onOpenEarphoneStudio = { currentScreen = AppScreen.EARPHONE },
                                onOpenTheme = { currentScreen = AppScreen.THEME },
                                onOpenTimer = { showSleepTimerDialog = true },
                                onOpenPrivateVault = { currentScreen = AppScreen.PRIVATE_VAULT },
                                onOpenPlaylists = {
                                    collectionsInitialTab = 0
                                    currentScreen = AppScreen.COLLECTIONS
                                },
                                onOpenFavorites = {
                                    collectionsInitialTab = 1
                                    currentScreen = AppScreen.COLLECTIONS
                                },
                                onOpenSettings = { currentScreen = AppScreen.SETTINGS },
                                onSongClick = { song -> vm.playSong(song) },
                                onToggleFavorite = vm::toggleFavorite,
                                onAddToPlaylist = { song -> playlistTargetSong = song },
                                onEditSong = { song ->
                                    pendingCoverUri = null
                                    importedLyricsText = null
                                    editingSong = song
                                },
                                onHideSong = vm::toggleHideSong,
                                loadCoverBitmap = vm::loadCoverBitmap,
                                bottomSpacerHeight = bottomContentPadding
                            )
                        }

                        AppScreen.EDIT_HUB -> {
                            EditHubScreen(
                                songs = visibleSongs,
                                currentSong = playbackState.currentSong,
                                onBack = { currentScreen = AppScreen.LIBRARY },
                                onEditSong = { song ->
                                    pendingCoverUri = null
                                    importedLyricsText = null
                                    editingSong = song
                                },
                                onAddMusicFiles = { addMusicLauncher.launch(arrayOf("audio/*")) },
                                loadCoverBitmap = vm::loadCoverBitmap,
                                bottomPadding = bottomContentPadding
                            )
                        }

                        AppScreen.EARPHONE -> {
                            EarphoneScreen(
                                status = earphoneStatus,
                                settings = earphoneSettings,
                                bandLabels = eqBandLabels,
                                onBack = { currentScreen = AppScreen.LIBRARY },
                                onRefreshStatus = vm::refreshEarphoneStatus,
                                onUpdateSettings = vm::updateEarphoneSettings,
                                onSelectPreset = vm::selectEqPreset,
                                onBandChange = vm::updateEqBand,
                                bottomPadding = bottomContentPadding
                            )
                        }

                        AppScreen.THEME -> {
                            ThemeScreen(
                                appearance = appearance,
                                onBack = { currentScreen = AppScreen.LIBRARY },
                                onSelectTheme = vm::selectTheme,
                                bottomPadding = bottomContentPadding
                            )
                        }

                        AppScreen.PRIVATE_VAULT -> {
                            PrivateVaultScreen(
                                onBack = { currentScreen = AppScreen.LIBRARY },
                                onPickVideo = { pickVaultVideoLauncher.launch("video/*") },
                                onPickFile = { pickVaultFileLauncher.launch("*/*") }
                            )
                        }

                        AppScreen.SETTINGS -> {
                            SettingsScreen(
                                allSongs = allSongs,
                                audioFilter = audioFilter,
                                earphoneSettings = earphoneSettings,
                                appearance = appearance,
                                hiddenCount = hiddenSmallAudioCount,
                                totalCount = allSongs.size,
                                onBack = { currentScreen = AppScreen.LIBRARY },
                                onUpdateAudioFilter = vm::updateAudioFilter,
                                onToggleHideSong = vm::toggleHideSong,
                                onUnhideAllSongs = vm::unhideAllSongs,
                                onUpdateEarphoneSettings = vm::updateEarphoneSettings,
                                onToggleLockscreenOverlay = vm::setLockscreenOverlayEnabled,
                                onToggleDynamicIslandOverlay = { enabled ->
                                    vm.setDynamicIslandOverlayEnabled(enabled)
                                    if (enabled && !Settings.canDrawOverlays(this@MainActivity)) {
                                        openOverlayPermissionSettings()
                                    }
                                },
                                onPreviewLockscreen = {
                                    startActivity(Intent(this@MainActivity, LockscreenPlayerActivity::class.java))
                                },
                                onOpenOverlayPermission = { openOverlayPermissionSettings() },
                                onOpenEarphoneStudio = { currentScreen = AppScreen.EARPHONE },
                                onOpenTheme = { currentScreen = AppScreen.THEME },
                                onOpenTimer = { showSleepTimerDialog = true },
                                onOpenPrivateVault = { currentScreen = AppScreen.PRIVATE_VAULT },
                                onRefreshSongs = vm::refreshSongs,
                                bottomPadding = bottomContentPadding
                            )
                        }

                        AppScreen.COLLECTIONS -> {
                            CollectionsScreen(
                                initialTab = collectionsInitialTab,
                                allSongs = allSongs,
                                favoriteIds = favoriteIds,
                                playlists = playlists,
                                currentSongId = playbackState.currentSong?.id,
                                onBack = { currentScreen = AppScreen.LIBRARY },
                                onPlayQueue = vm::playQueue,
                                onToggleFavorite = vm::toggleFavorite,
                                onCreatePlaylist = { name -> vm.createPlaylist(name) },
                                onRenamePlaylist = vm::renamePlaylist,
                                onDeletePlaylist = vm::deletePlaylist,
                                onToggleSongInPlaylist = vm::toggleSongInPlaylist,
                                loadCoverBitmap = vm::loadCoverBitmap,
                                bottomPadding = bottomContentPadding
                            )
                        }
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    DreamyBackgroundBox(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                    ) {
                        if (isLandscape) {
                            // Two-Pane Landscape Layout: Left = Player, Right = Music List / Menus
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .navigationBarsPadding()
                            ) {
                                GlassSurface(
                                    modifier = Modifier
                                        .weight(0.44f)
                                        .fillMaxHeight()
                                        .padding(start = 12.dp, top = 8.dp, bottom = 12.dp),
                                    cornerRadius = 24.dp
                                ) {
                                    val activeSong = playbackState.currentSong
                                    if (activeSong != null) {
                                        NowPlayingContent(
                                            playbackState = playbackState,
                                            isFavorite = activeSong.id in favoriteIds,
                                            coverShapeStyle = appearance.coverShapeStyle,
                                            onSelectCoverShape = vm::selectCoverShape,
                                            showDismissButton = false,
                                            onDismiss = {},
                                            onTogglePlayPause = vm::togglePlayPause,
                                            onSeekTo = vm::seekTo,
                                            onSkipPrevious = vm::skipPrevious,
                                            onSkipNext = vm::skipNext,
                                            onToggleShuffle = vm::toggleShuffle,
                                            onCycleRepeat = vm::cycleRepeatMode,
                                            onToggleFavorite = vm::toggleFavorite,
                                            onAddToPlaylist = { song -> playlistTargetSong = song },
                                            onEditSong = { song ->
                                                pendingCoverUri = null
                                                importedLyricsText = null
                                                editingSong = song
                                            },
                                            onOpenTimer = { showSleepTimerDialog = true },
                                            loadCoverBitmap = vm::loadCoverBitmap,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(14.dp)
                                        )
                                    } else {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(20.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.MusicNote,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(52.dp)
                                            )
                                            Spacer(modifier = Modifier.height(12.dp))
                                            Text(
                                                text = "Belum Ada Lagu Diputar",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                textAlign = TextAlign.Center
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = "Pilih lagu di sebelah kanan untuk memutar",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color.White.copy(alpha = 0.8f),
                                                textAlign = TextAlign.Center
                                            )
                                            if (songs.isNotEmpty()) {
                                                Spacer(modifier = Modifier.height(14.dp))
                                                Button(onClick = { vm.playSong(songs.first()) }) {
                                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text("Putar Lagu Pertama")
                                                }
                                            }
                                        }
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(0.56f)
                                        .fillMaxHeight()
                                ) {
                                    screenRenderer()
                                }
                            }
                        } else {
                            // Portrait Layout + Floating Mini Player Popup
                            Box(modifier = Modifier.fillMaxSize()) {
                                screenRenderer()

                                val currentSong = playbackState.currentSong
                                if (currentSong != null) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .fillMaxWidth()
                                            .navigationBarsPadding()
                                            .padding(bottom = 8.dp)
                                    ) {
                                        MiniPlayerBar(
                                            song = currentSong,
                                            isPlaying = playbackState.isPlaying,
                                            positionMs = playbackState.positionMs,
                                            durationMs = playbackState.durationMs,
                                            onClick = { showNowPlaying = true },
                                            onTogglePlayPause = vm::togglePlayPause,
                                            onSkipNext = vm::skipNext,
                                            loadCoverBitmap = vm::loadCoverBitmap
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Splash Loading Animation when opening the app
                    AnimatedVisibility(
                        visible = !splashDone,
                        exit = fadeOut(animationSpec = tween(durationMillis = 450))
                    ) {
                        SplashLoadingOverlay()
                    }
                }

                if (!isLandscape && showNowPlaying && playbackState.currentSong != null) {
                    val activeSong = playbackState.currentSong!!
                    NowPlayingScreen(
                        playbackState = playbackState,
                        isFavorite = activeSong.id in favoriteIds,
                        coverShapeStyle = appearance.coverShapeStyle,
                        onSelectCoverShape = vm::selectCoverShape,
                        onDismiss = { showNowPlaying = false },
                        onTogglePlayPause = vm::togglePlayPause,
                        onSeekTo = vm::seekTo,
                        onSkipPrevious = vm::skipPrevious,
                        onSkipNext = vm::skipNext,
                        onToggleShuffle = vm::toggleShuffle,
                        onCycleRepeat = vm::cycleRepeatMode,
                        onToggleFavorite = vm::toggleFavorite,
                        onAddToPlaylist = { song -> playlistTargetSong = song },
                        onEditSong = { song ->
                            pendingCoverUri = null
                            importedLyricsText = null
                            editingSong = song
                        },
                        onOpenTimer = { showSleepTimerDialog = true },
                        loadCoverBitmap = vm::loadCoverBitmap
                    )
                }

                playlistTargetSong?.let { target ->
                    AddToPlaylistDialog(
                        song = target,
                        playlists = playlists,
                        onToggleSongInPlaylist = vm::toggleSongInPlaylist,
                        onCreatePlaylistWithSong = { name, songId ->
                            vm.createPlaylist(name, initialSongId = songId)
                        },
                        onDismiss = { playlistTargetSong = null }
                    )
                }

                if (showSleepTimerDialog) {
                    SleepTimerDialog(
                        playbackState = playbackState,
                        onDismiss = { showSleepTimerDialog = false },
                        onStartMinutes = vm::startSleepTimer,
                        onStartUntilTrackEnd = vm::startSleepTimerUntilTrackEnd,
                        onExtendFiveMinutes = { vm.extendSleepTimer(5) },
                        onCancelTimer = vm::cancelSleepTimer
                    )
                }

                editingSong?.let { targetSong ->
                    EditSongSheet(
                        song = targetSong,
                        pendingCoverUri = pendingCoverUri,
                        importedLyricsText = importedLyricsText,
                        onConsumeImportedLyrics = { importedLyricsText = null },
                        onPickCoverPhoto = {
                            pickCoverLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onImportLyricsFile = {
                            importLyricsLauncher.launch(arrayOf("text/*", "application/octet-stream"))
                        },
                        onDismiss = {
                            pendingCoverUri = null
                            editingSong = null
                        },
                        onSave = { title, artist, album, lyrics, trimStartMs, trimEndMs, speed, pitch, removeCover ->
                            vm.saveSongEdit(
                                song = targetSong,
                                title = title,
                                artist = artist,
                                album = album,
                                lyrics = lyrics,
                                trimStartMs = trimStartMs,
                                trimEndMs = trimEndMs,
                                playbackSpeed = speed,
                                playbackPitch = pitch,
                                newCoverUri = pendingCoverUri,
                                removeCover = removeCover
                            )
                            pendingCoverUri = null
                            editingSong = null
                        },
                        onResetToOriginal = {
                            vm.resetSongEdit(targetSong)
                            pendingCoverUri = null
                            editingSong = null
                        },
                        loadCoverBitmap = vm::loadCoverBitmap
                    )
                }
            }
        }
    }

    private fun openOverlayPermissionSettings() {
        try {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(this, "Buka Setelan HP > Tampilkan di atas aplikasi lain untuk MySmile", Toast.LENGTH_LONG).show()
        }
    }

    private fun hasPermission(permission: String): Boolean {
        return ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED
    }
}
