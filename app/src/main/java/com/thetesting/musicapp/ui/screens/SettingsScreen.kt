package com.thetesting.musicapp.ui.screens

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
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.thetesting.musicapp.model.AudioFilterSettings
import com.thetesting.musicapp.model.AudioQualityMode
import com.thetesting.musicapp.model.EarphoneSettings
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    audioFilter: AudioFilterSettings,
    earphoneSettings: EarphoneSettings,
    hiddenCount: Int,
    totalCount: Int,
    onBack: () -> Unit,
    onUpdateAudioFilter: (AudioFilterSettings) -> Unit,
    onUpdateEarphoneSettings: (EarphoneSettings) -> Unit,
    onOpenEarphoneStudio: () -> Unit,
    onOpenTheme: () -> Unit,
    onOpenTimer: () -> Unit,
    onOpenPrivateVault: () -> Unit,
    onRefreshSongs: () -> Unit,
    bottomPadding: PaddingValues = PaddingValues(bottom = 90.dp)
) {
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
                            text = "Saring audio kecil & preferensi MySmile",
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

            // Filter Small Audio Section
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
                            text = "Saring Berkas Audio Kecil",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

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
                                text = "Saring pesan suara, nada dering, atau klip audio pendek agar daftar lagu tetap rapi",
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
                            containerColor = if (audioFilter.hideSmallAudio) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            }
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (audioFilter.hideSmallAudio) {
                                "Aktif: $hiddenCount dari $totalCount berkas audio disembunyikan (di bawah ${formatKbLabel(audioFilter.minFileSizeKb)})"
                            } else {
                                "Nonaktif: semua $totalCount berkas audio ditampilkan"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    HorizontalDivider()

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
