package com.thetesting.musicapp.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Article
import androidx.compose.material.icons.rounded.BluetoothAudio
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FilterAlt
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.thetesting.musicapp.model.AudioFilterSettings
import com.thetesting.musicapp.model.EarphoneConnectionType
import com.thetesting.musicapp.model.EarphoneStatus
import com.thetesting.musicapp.model.Song
import com.thetesting.musicapp.model.formatDuration
import com.thetesting.musicapp.player.PlaybackState
import com.thetesting.musicapp.ui.LibraryFilter
import com.thetesting.musicapp.ui.components.AlbumArtImage
import com.thetesting.musicapp.ui.components.GlassCircleSurface
import com.thetesting.musicapp.ui.components.GlassSurface
import com.thetesting.musicapp.ui.theme.LocalThemeExtras

@Composable
fun LibraryScreen(
    songs: List<Song>,
    searchQuery: String,
    selectedFilter: LibraryFilter,
    audioFilter: AudioFilterSettings,
    hiddenSmallAudioCount: Int,
    favoriteIds: Set<String>,
    hasAudioPermission: Boolean,
    isLoading: Boolean,
    playbackState: PlaybackState,
    earphoneStatus: EarphoneStatus,
    onSearchQueryChange: (String) -> Unit,
    onFilterSelect: (LibraryFilter) -> Unit,
    onRequestPermission: () -> Unit,
    onRefreshSongs: () -> Unit,
    onAddMusicFiles: () -> Unit,
    onOpenEditHub: () -> Unit,
    onOpenEarphoneStudio: () -> Unit,
    onOpenTheme: () -> Unit,
    onOpenTimer: () -> Unit,
    onOpenPrivateVault: () -> Unit,
    onOpenPlaylists: () -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenSettings: () -> Unit,
    onSongClick: (Song) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onAddToPlaylist: (Song) -> Unit,
    onEditSong: (Song) -> Unit,
    onHideSong: (String) -> Unit,
    loadCoverBitmap: suspend (Song, Int) -> Bitmap?,
    bottomSpacerHeight: PaddingValues = PaddingValues(bottom = 90.dp)
) {
    var showMenu by remember { mutableStateOf(false) }
    var actionTargetSong by remember { mutableStateOf<Song?>(null) }
    val extras = LocalThemeExtras.current

    Column(modifier = Modifier.fillMaxSize()) {
        // Top Header (Greeting + Status Badges + 3-Dots Settings Menu)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Selamat Mendengarkan",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "MySmile 👋",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (earphoneStatus.isConnected) {
                    GlassCircleSurface(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onOpenEarphoneStudio)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (earphoneStatus.type == EarphoneConnectionType.BLUETOOTH) {
                                    Icons.Rounded.BluetoothAudio
                                } else {
                                    Icons.Rounded.Headphones
                                },
                                contentDescription = "Earphone aktif",
                                tint = Color(0xFF4ADE80),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                if (playbackState.sleepTimerActive) {
                    GlassSurface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .clickable(onClick = onOpenTimer),
                        cornerRadius = 20.dp,
                        highlighted = true
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = "Timer aktif",
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (playbackState.sleepTimerUntilTrackEnd) "Akhir"
                                else formatDuration(playbackState.sleepTimerRemainingMs),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Box {
                    GlassCircleSurface(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .clickable { showMenu = true }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.MoreVert,
                                contentDescription = "Pengaturan MySmile",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Playlist") },
                            leadingIcon = {
                                Icon(Icons.AutoMirrored.Rounded.QueueMusic, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            },
                            onClick = {
                                showMenu = false
                                onOpenPlaylists()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Favorit (${favoriteIds.size})") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Favorite, contentDescription = null, tint = Color(0xFFFB7185))
                            },
                            onClick = {
                                showMenu = false
                                onOpenFavorites()
                            }
                        )
                        HorizontalDivider()
                        DropdownMenuItem(
                            text = { Text("Tambah File Musik") },
                            leadingIcon = {
                                Icon(Icons.Rounded.FolderOpen, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            },
                            onClick = {
                                showMenu = false
                                onAddMusicFiles()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Edit Musik & Cover") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Edit, contentDescription = null)
                            },
                            onClick = {
                                showMenu = false
                                onOpenEditHub()
                            }
                        )
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Studio Earphone")
                                    if (earphoneStatus.isConnected) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFF22C55E))
                                        )
                                    }
                                }
                            },
                            leadingIcon = {
                                Icon(Icons.Rounded.Headphones, contentDescription = null)
                            },
                            onClick = {
                                showMenu = false
                                onOpenEarphoneStudio()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Tema & Tampilan") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Palette, contentDescription = null)
                            },
                            onClick = {
                                showMenu = false
                                onOpenTheme()
                            }
                        )
                        DropdownMenuItem(
                            text = {
                                Text(
                                    if (playbackState.sleepTimerActive) "Timer Musik (Aktif)"
                                    else "Timer Musik"
                                )
                            },
                            leadingIcon = {
                                Icon(Icons.Rounded.Timer, contentDescription = null)
                            },
                            onClick = {
                                showMenu = false
                                onOpenTimer()
                            }
                        )
                        HorizontalDivider()
                        DropdownMenuItem(
                            text = { Text("Private File & Video") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            },
                            onClick = {
                                showMenu = false
                                onOpenPrivateVault()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Pengaturan") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Settings, contentDescription = null)
                            },
                            onClick = {
                                showMenu = false
                                onOpenSettings()
                            }
                        )
                        HorizontalDivider()
                        DropdownMenuItem(
                            text = { Text("Muat Ulang Lagu") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Refresh, contentDescription = null)
                            },
                            onClick = {
                                showMenu = false
                                onRefreshSongs()
                            }
                        )
                    }
                }
            }
        }

        // Glass Search Bar + Filter Button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = {
                    Text(
                        text = "Cari lagu, artis...",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Hapus pencarian")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = if (extras.isGlassTheme) Color.White.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = if (extras.isGlassTheme) Color.White.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
                    focusedBorderColor = if (extras.isGlassTheme) Color.White.copy(alpha = 0.45f) else MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = if (extras.isGlassTheme) Color.White.copy(alpha = 0.24f) else MaterialTheme.colorScheme.surfaceVariant
                ),
                modifier = Modifier.weight(1f)
            )

            GlassSurface(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onOpenSettings),
                cornerRadius = 16.dp,
                highlighted = audioFilter.hideSmallAudio
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = "Saring audio di Pengaturan",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }

        if (isLoading) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                color = Color.White,
                trackColor = Color.White.copy(alpha = 0.2f)
            )
        }

        if (!hasAudioPermission) {
            PermissionCard(
                onRequestPermission = onRequestPermission,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        if (songs.isEmpty() && !isLoading) {
            EmptyLibraryState(
                hasPermission = hasAudioPermission,
                onAddMusicFiles = onAddMusicFiles,
                modifier = Modifier.weight(1f)
            )
        } else {
            val heroSong = playbackState.currentSong ?: songs.firstOrNull()
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 14.dp,
                    bottom = bottomSpacerHeight.calculateBottomPadding()
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (heroSong != null && searchQuery.isBlank()) {
                    item(key = "hero_pick") {
                        TodayPickHeroCard(
                            song = heroSong,
                            totalSongs = songs.size,
                            isPlaying = playbackState.currentSong?.id == heroSong.id && playbackState.isPlaying,
                            onPlayClick = { onSongClick(heroSong) },
                            loadCoverBitmap = loadCoverBitmap
                        )
                    }
                }

                // Circular Glass Categories Row (matching screenshot)
                item(key = "categories_row") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Kategori",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${songs.size} Lagu",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            CategoryCircleItem(
                                label = "Semua",
                                icon = Icons.Rounded.MusicNote,
                                selected = selectedFilter == LibraryFilter.ALL,
                                onClick = { onFilterSelect(LibraryFilter.ALL) }
                            )
                            CategoryCircleItem(
                                label = "Favorit",
                                icon = Icons.Rounded.Favorite,
                                selected = false,
                                onClick = onOpenFavorites
                            )
                            CategoryCircleItem(
                                label = "Diedit",
                                icon = Icons.Rounded.Edit,
                                selected = selectedFilter == LibraryFilter.EDITED,
                                onClick = { onFilterSelect(LibraryFilter.EDITED) }
                            )
                            CategoryCircleItem(
                                label = "Berlirik",
                                icon = Icons.Rounded.Article,
                                selected = selectedFilter == LibraryFilter.WITH_LYRICS,
                                onClick = { onFilterSelect(LibraryFilter.WITH_LYRICS) }
                            )
                            CategoryCircleItem(
                                label = "Playlist",
                                icon = Icons.AutoMirrored.Rounded.QueueMusic,
                                selected = false,
                                onClick = onOpenPlaylists
                            )
                        }
                    }
                }

                if (hiddenSmallAudioCount > 0) {
                    item(key = "hidden_filter_banner") {
                        GlassSurface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = onOpenSettings),
                            cornerRadius = 12.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FilterAlt,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "$hiddenSmallAudioCount lagu disembunyikan • Atur di Pengaturan",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                item(key = "songs_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = when (selectedFilter) {
                                LibraryFilter.ALL -> "Semua Lagu"
                                LibraryFilter.EDITED -> "Lagu Diedit"
                                LibraryFilter.WITH_LYRICS -> "Lagu Berlirik"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Tahan lagu untuk opsi",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                items(songs, key = { it.id }) { song ->
                    val isCurrent = playbackState.currentSong?.id == song.id
                    CleanSongRowCard(
                        song = song,
                        isCurrent = isCurrent,
                        isPlaying = isCurrent && playbackState.isPlaying,
                        onClick = { onSongClick(song) },
                        onLongClick = { actionTargetSong = song },
                        loadCoverBitmap = loadCoverBitmap
                    )
                }
            }
        }
    }

    actionTargetSong?.let { target ->
        val isFav = target.id in favoriteIds
        AlertDialog(
            onDismissRequest = { actionTargetSong = null },
            title = {
                Text(
                    text = target.title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    QuickActionRow(
                        icon = Icons.Rounded.PlayArrow,
                        label = "Putar Lagu",
                        tint = MaterialTheme.colorScheme.primary,
                        onClick = {
                            actionTargetSong = null
                            onSongClick(target)
                        }
                    )
                    QuickActionRow(
                        icon = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        label = if (isFav) "Hapus dari Favorit" else "Tambah ke Favorit",
                        tint = Color(0xFFFB7185),
                        onClick = {
                            actionTargetSong = null
                            onToggleFavorite(target.id)
                        }
                    )
                    QuickActionRow(
                        icon = Icons.AutoMirrored.Rounded.PlaylistAdd,
                        label = "Tambah ke Playlist",
                        tint = MaterialTheme.colorScheme.onSurface,
                        onClick = {
                            actionTargetSong = null
                            onAddToPlaylist(target)
                        }
                    )
                    QuickActionRow(
                        icon = Icons.Rounded.Edit,
                        label = "Edit Lagu, Cover & Lirik",
                        tint = MaterialTheme.colorScheme.onSurface,
                        onClick = {
                            actionTargetSong = null
                            onEditSong(target)
                        }
                    )
                    QuickActionRow(
                        icon = Icons.Rounded.VisibilityOff,
                        label = "Sembunyikan Lagu Ini",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        onClick = {
                            actionTargetSong = null
                            onHideSong(target.id)
                        }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { actionTargetSong = null }) {
                    Text("Tutup")
                }
            }
        )
    }
}

@Composable
private fun TodayPickHeroCard(
    song: Song,
    totalSongs: Int,
    isPlaying: Boolean,
    onPlayClick: () -> Unit,
    loadCoverBitmap: suspend (Song, Int) -> Bitmap?
) {
    val extras = LocalThemeExtras.current
    GlassSurface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onPlayClick),
        cornerRadius = 24.dp,
        highlighted = true
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            extras.start.copy(alpha = 0.55f),
                            extras.end.copy(alpha = 0.35f)
                        )
                    )
                )
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isPlaying) "Sedang Diputar" else "Pilihan Hari Ini",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${song.artist} • $totalSongs Lagu",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    GlassCircleSurface(
                        strong = true,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onPlayClick)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = "Putar",
                                tint = extras.start,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.width(14.dp))
                AlbumArtImage(
                    song = song,
                    loadBitmap = loadCoverBitmap,
                    modifier = Modifier.size(116.dp),
                    cornerRadius = 20.dp,
                    maxSizePx = 360,
                    iconSize = 42.dp
                )
            }
        }
    }
}

@Composable
private fun CategoryCircleItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 4.dp)
    ) {
        GlassCircleSurface(
            strong = selected,
            modifier = Modifier.size(52.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (selected) LocalThemeExtras.current.start else Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun QuickActionRow(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = tint)
            Spacer(modifier = Modifier.width(12.dp))
            Text(label)
        }
    }
}

@Composable
private fun PermissionCard(
    onRequestPermission: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassSurface(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 18.dp,
        highlighted = true
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "Izinkan Akses Musik HP",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Berikan izin audio agar MySmile otomatis memindai lagu bawaan & MP3 di HP kamu, atau pilih manual lewat menu titik 3 di atas.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
            Button(onClick = onRequestPermission) {
                Text("Izinkan Akses Musik")
            }
        }
    }
}

@Composable
private fun EmptyLibraryState(
    hasPermission: Boolean,
    onAddMusicFiles: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        GlassCircleSurface(modifier = Modifier.size(72.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(36.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = if (hasPermission) "Belum ada lagu ditemukan" else "Belum ada lagu yang dimuat",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Ketuk tombol di bawah untuk memilih file musik langsung dari penyimpanan HP.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onAddMusicFiles) {
            Icon(Icons.Rounded.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Pilih File Musik")
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CleanSongRowCard(
    song: Song,
    isCurrent: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {},
    loadCoverBitmap: suspend (Song, Int) -> Bitmap?
) {
    GlassSurface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        cornerRadius = 18.dp,
        highlighted = isCurrent
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AlbumArtImage(
                song = song,
                loadBitmap = loadCoverBitmap,
                modifier = Modifier.size(52.dp),
                cornerRadius = 12.dp,
                maxSizePx = 180,
                iconSize = 24.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = song.artist,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            GlassCircleSurface(
                strong = isCurrent,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (isPlaying) "Jeda" else "Putar",
                        tint = if (isCurrent) LocalThemeExtras.current.start else Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun SongRowCard(
    song: Song,
    isCurrent: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onEditClick: () -> Unit,
    loadCoverBitmap: suspend (Song, Int) -> Bitmap?
) {
    GlassSurface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        cornerRadius = 16.dp,
        highlighted = isCurrent
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AlbumArtImage(
                song = song,
                loadBitmap = loadCoverBitmap,
                modifier = Modifier.size(52.dp),
                cornerRadius = 12.dp,
                maxSizePx = 180,
                iconSize = 24.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${song.artist} • ${song.album}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onEditClick) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = "Edit lagu",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun MiniPlayerBar(
    song: Song,
    isPlaying: Boolean,
    positionMs: Long,
    durationMs: Long,
    onClick: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    loadCoverBitmap: suspend (Song, Int) -> Bitmap?,
    modifier: Modifier = Modifier
) {
    val extras = LocalThemeExtras.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick),
        color = if (extras.isGlassTheme) Color.White.copy(alpha = 0.24f) else MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(22.dp),
        border = if (extras.isGlassTheme) BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)) else null,
        tonalElevation = 8.dp
    ) {
        Column {
            val progress = if (durationMs > 0L) {
                (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
            } else 0f
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp),
                color = if (extras.isGlassTheme) Color(0xFFF472B6) else MaterialTheme.colorScheme.primary,
                trackColor = Color.White.copy(alpha = 0.22f)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AlbumArtImage(
                    song = song,
                    loadBitmap = loadCoverBitmap,
                    modifier = Modifier.size(44.dp),
                    cornerRadius = 10.dp,
                    maxSizePx = 150,
                    iconSize = 20.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = song.artist,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                GlassCircleSurface(
                    strong = true,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onTogglePlayPause)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isPlaying) "Jeda" else "Putar",
                            tint = extras.start,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                IconButton(onClick = onSkipNext) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Berikutnya",
                        tint = Color.White
                    )
                }
            }
        }
    }
}
