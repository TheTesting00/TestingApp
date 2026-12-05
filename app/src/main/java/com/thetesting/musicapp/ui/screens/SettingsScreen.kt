package com.thetesting.musicapp.ui.screens

import android.provider.Settings
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.FilterAlt
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.thetesting.musicapp.model.AppAppearanceSettings
import com.thetesting.musicapp.model.AudioFilterSettings
import com.thetesting.musicapp.model.AudioQualityMode
import com.thetesting.musicapp.model.EarphoneSettings
import com.thetesting.musicapp.model.Song
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    allSongs: List<Song>,
    audioFilter: AudioFilterSettings,
    earphoneSettings: EarphoneSettings,
    appearance: AppAppearanceSettings,
    hiddenCount: Int,
    totalCount: Int,
    onBack: () -> Unit,
    onUpdateAudioFilter: (AudioFilterSettings) -> Unit,
    onToggleHideSong: (String) -> Unit,
    onUnhideAllSongs: () -> Unit,
    onUpdateEarphoneSettings: (EarphoneSettings) -> Unit,
    onToggleLockscreenOverlay: (Boolean) -> Unit,
    onToggleDynamicIslandOverlay: (Boolean) -> Unit,
    onPreviewLockscreen: () -> Unit,
    onOpenOverlayPermission: () -> Unit,
    onOpenEarphoneStudio: () -> Unit,
    onOpenTheme: () -> Unit,
    onOpenTimer: () -> Unit,
    onOpenPrivateVault: () -> Unit,
    onRefreshSongs: () -> Unit,
    bottomPadding: PaddingValues = PaddingValues(bottom = 90.dp)
) {
    val context = LocalContext.current
    val canDrawOverlays = Settings.canDrawOverlays(context)
    var showHiddenSongsDialog by remember { mutableStateOf(false) }

    var customSizeKbText by remember(audioFilter.minFileSizeKb) {
        mutableStateOf(audioFilter.minFileSizeKb.toString())
    }

    val sizePresetsKb = listOf(
        100 to "100 KB",
        300 to "300 KB",
        500 to "500 KB",
        1024 to "1 MB",
        2048 to "2 MB",
        5120 to "5 MB"
    )

    val durationPresetsSec = listOf(
        0 to "Bebas",
        15 to "15 dtk",
        30 to "30 dtk",
        60 to "60 dtk"
    )

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                ),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                },
                title = {
                    Column {
                        Text(
                            text = "Pengaturan",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Saring audio, layar kunci, & preferensi MySmile",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = bottomPadding.calculateBottomPadding() + 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Audio Quality Mode Section
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Kualitas Audio Pemutaran",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        AudioQualityMode.entries.forEach { mode ->
                            FilterChip(
                                selected = earphoneSettings.qualityMode == mode,
                                onClick = {
                                    onUpdateEarphoneSettings(
                                        earphoneSettings.copy(qualityMode = mode, enabled = true)
                                    )
                                },
                                label = { Text(mode.displayName) }
                            )
                        }
                    }
                    Text(
                        text = earphoneSettings.qualityMode.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Lockscreen, Dynamic Island & Widget Section
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.PhoneAndroid,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Layar Kunci, Dynamic Island & Widget",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = "Kontrol pemutar di layar kunci & Dynamic Island bawaan HyperOS/Android aktif otomatis saat lagu diputar.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Pemutar Layar Kunci Penuh",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "Tampilkan tampilan layar penuh MySmile saat layar HP mati & terkunci",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = appearance.lockscreenOverlayEnabled,
                            onCheckedChange = onToggleLockscreenOverlay
                        )
                    }

                    OutlinedButton(
                        onClick = onPreviewLockscreen,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Buka Pratinjau Pemutar Layar Kunci")
                    }

                    HorizontalDivider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Dynamic Island Mini Melayang",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "Muncul di bagian atas layar HP (Xiaomi/Android) saat aplikasi diminimalkan",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = appearance.dynamicIslandOverlayEnabled,
                            onCheckedChange = onToggleDynamicIslandOverlay
                        )
                    }

                    if (!canDrawOverlays) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Agar Dynamic Island melayang tampil saat MySmile diminimalkan di Xiaomi, izinkan \"Tampilkan di atas aplikasi lain\".",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Button(onClick = onOpenOverlayPermission) {
                                    Text("Izinkan Tampil di Atas Aplikasi")
                                }
                            }
                        }
                    }

                    HorizontalDivider()

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Widgets,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Widget Musik Layar Depan HP",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Tekan tahan layar beranda HP → pilih Widget → tambahkan \"MySmile Music Widget\".",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Filter Small Audio + Manual Hide Section
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.FilterAlt,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Saring & Sembunyikan Berkas Audio",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Manual Song Hide Section
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.VisibilityOff,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Pilih Audio Disembunyikan Sendiri (${audioFilter.hiddenSongIds.size})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Text(
                                text = "Pilih file audio mana saja yang ingin kamu sembunyikan secara manual dari daftar lagu.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilledTonalButton(
                                    onClick = { showHiddenSongsDialog = true },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Pilih Lagu")
                                }
                                if (audioFilter.hiddenSongIds.isNotEmpty()) {
                                    OutlinedButton(
                                        onClick = onUnhideAllSongs,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Tampilkan Semua")
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Sembunyikan berkas audio kecil",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "Saring pesan suara, nada dering, atau klip audio pendek secara otomatis",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = audioFilter.hideSmallAudio,
                            onCheckedChange = { enabled ->
                                onUpdateAudioFilter(audioFilter.copy(hideSmallAudio = enabled))
                            }
                        )
                    }

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Total disembunyikan: $hiddenCount dari $totalCount berkas audio (ukuran < ${formatKbLabel(audioFilter.minFileSizeKb)} & manual ${audioFilter.hiddenSongIds.size})",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Ukuran Berkas Minimum",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = formatKbLabel(audioFilter.minFileSizeKb),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        sizePresetsKb.forEach { (kb, label) ->
                            FilterChip(
                                selected = audioFilter.minFileSizeKb == kb,
                                onClick = {
                                    customSizeKbText = kb.toString()
                                    onUpdateAudioFilter(
                                        audioFilter.copy(
                                            hideSmallAudio = true,
                                            minFileSizeKb = kb
                                        )
                                    )
                                },
                                label = { Text(label) }
                            )
                        }
                    }

                    Slider(
                        value = audioFilter.minFileSizeKb.coerceIn(50, 5120).toFloat(),
                        onValueChange = { value ->
                            val rounded = ((value.toInt() + 25) / 50) * 50
                            val clamped = rounded.coerceIn(50, 5120)
                            customSizeKbText = clamped.toString()
                            onUpdateAudioFilter(audioFilter.copy(minFileSizeKb = clamped))
                        },
                        valueRange = 50f..5120f
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = customSizeKbText,
                            onValueChange = { input ->
                                customSizeKbText = input.filter { it.isDigit() }.take(5)
                            },
                            label = { Text("Ukuran kustom (KB)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                val kb = (customSizeKbText.toIntOrNull() ?: 500).coerceIn(10, 51200)
                                customSizeKbText = kb.toString()
                                onUpdateAudioFilter(
                                    audioFilter.copy(
                                        hideSmallAudio = true,
                                        minFileSizeKb = kb
                                    )
                                )
                            },
                            modifier = Modifier.height(52.dp)
                        ) {
                            Text("Terapkan")
                        }
                    }

                    HorizontalDivider()

                    Text(
                        text = "Saring Durasi Pendek (Opsional)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        durationPresetsSec.forEach { (sec, label) ->
                            FilterChip(
                                selected = audioFilter.minDurationSeconds == sec,
                                onClick = {
                                    onUpdateAudioFilter(
                                        audioFilter.copy(
                                            hideSmallAudio = if (sec > 0) true else audioFilter.hideSmallAudio,
                                            minDurationSeconds = sec
                                        )
                                    )
                                },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            }

            // Shortcut Settings Hub
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    Text(
                        text = "Pengaturan Lainnya",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                    SettingsMenuRow(
                        icon = Icons.Rounded.Headphones,
                        title = "Studio Earphone",
                        subtitle = "Equalizer, Bass Boost, & deteksi headset",
                        onClick = onOpenEarphoneStudio
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsMenuRow(
                        icon = Icons.Rounded.Palette,
                        title = "Tema & Tampilan",
                        subtitle = "Pilih warna tema MySmile",
                        onClick = onOpenTheme
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsMenuRow(
                        icon = Icons.Rounded.Timer,
                        title = "Timer Pemutar Musik",
                        subtitle = "Hentikan musik otomatis sesuai waktu",
                        onClick = onOpenTimer
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsMenuRow(
                        icon = Icons.Rounded.Lock,
                        title = "Private File & Video",
                        subtitle = "Brankas file & video terkunci PIN",
                        onClick = onOpenPrivateVault
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsMenuRow(
                        icon = Icons.Rounded.Refresh,
                        title = "Pindai Ulang Lagu",
                        subtitle = "Muat ulang daftar musik dari penyimpanan HP",
                        onClick = onRefreshSongs
                    )
                }
            }
        }
    }

    if (showHiddenSongsDialog) {
        HiddenSongsPickerDialog(
            songs = allSongs,
            hiddenIds = audioFilter.hiddenSongIds,
            onToggleHideSong = onToggleHideSong,
            onDismiss = { showHiddenSongsDialog = false }
        )
    }
}

@Composable
private fun HiddenSongsPickerDialog(
    songs: List<Song>,
    hiddenIds: Set<String>,
    onToggleHideSong: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var filterQuery by remember { mutableStateOf("") }
    val filtered = remember(songs, filterQuery) {
        val q = filterQuery.trim()
        if (q.isEmpty()) songs
        else songs.filter {
            it.title.contains(q, ignoreCase = true) || it.artist.contains(q, ignoreCase = true)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Pilih Audio Disembunyikan",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = filterQuery,
                    onValueChange = { filterQuery = it },
                    placeholder = { Text("Cari lagu...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (filtered.isEmpty()) {
                    Text(
                        text = "Tidak ada lagu yang cocok.",
                        style = MaterialTheme.typography.bodySmall
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.height(320.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(filtered, key = { it.id }) { song ->
                            val isHidden = song.id in hiddenIds
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onToggleHideSong(song.id) }
                                    .padding(horizontal = 4.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = isHidden,
                                    onCheckedChange = { onToggleHideSong(song.id) }
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = song.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val kbText = if (song.sizeBytes > 0L) {
                                        "${formatKbLabel((song.sizeBytes / 1024L).toInt().coerceAtLeast(1))} • "
                                    } else ""
                                    Text(
                                        text = "$kbText${song.artist}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Selesai")
            }
        }
    )
}

@Composable
private fun SettingsMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

fun formatKbLabel(kb: Int): String {
    return if (kb >= 1024) {
        val mb = kb / 1024.0
        if (kb % 1024 == 0) "${kb / 1024} MB"
        else String.format(Locale.US, "%.1f MB", mb)
    } else {
        "$kb KB"
    }
}
