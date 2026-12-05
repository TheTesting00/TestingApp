package com.thetesting.musicapp.model

enum class AppThemeId(
    val displayName: String,
    val subtitle: String,
    val isLight: Boolean = false
) {
    DREAMY_GLASS("Dreamy Glass", "Gradasi lavender estetik dengan kartu kaca buram"),
    MIDNIGHT_EMERALD("Midnight Emerald", "Gelap elegan dengan aksen zamrud"),
    CYBER_VIOLET("Neon Cyber", "Ungu futuristik dengan cahaya neon"),
    GLASS_AURORA("Glass Aurora", "Gradasi malam biru-ungu estetik"),
    SUNSET_BOLD("Sunset Bold", "Hangat oranye-pink penuh energi"),
    ROSE_VELVET("Rose Velvet", "Mewah gelap dengan sentuhan rose gold"),
    Y2K_CHROME("Y2K Chrome", "Hitam obsidian, kilau hologram & efek kaca futuristik"),
    MINIMAL_LIGHT("Minimal Clean", "Putih bersih cerah dan fokus", isLight = true)
}

enum class NavBarStyleId(
    val number: String,
    val displayName: String,
    val description: String
) {
    FLOATING_DETACHED("03", "Floating (Detached)", "Melayang terpisah dengan sudut membulat"),
    GLASSMORPHISM("02", "Glassmorphism", "Efek kaca transparan modern"),
    PILL_HIGHLIGHT("05", "Pill Highlight", "Sorotan kapsul lembut pada tab aktif"),
    CENTER_FAB("06", "Center FAB", "Tombol tambah (+) menonjol di tengah"),
    GRADIENT_BOLD("07", "Gradient Bold", "Latar gradasi cerah penuh karakter"),
    TAB_INDICATOR("09", "Tab Indicator", "Garis indikator tegas di atas tab aktif"),
    CURVED_PILL("10", "Curved Background", "Kapsul melengkung penuh warna"),
    IOS_DOCK("11", "Dock Style (iOS)", "Dock melayang ala iOS yang halus"),
    MINIMAL_CLEAN("01", "Minimal Clean", "Bersih, sederhana, dan fokus")
}

enum class EqPreset(
    val displayName: String,
    val bandLevels: List<Int> // 5 bands in normalized -100..100 scale
) {
    NORMAL("Normal", listOf(0, 0, 0, 0, 0)),
    BASS_BOOST("Bass Mantap", listOf(80, 55, 10, 0, 15)),
    VOCAL_CLEAR("Vokal Jernih", listOf(-15, 0, 50, 65, 35)),
    POP("Pop", listOf(20, 45, 25, 35, 45)),
    ROCK("Rock", listOf(65, 35, -10, 40, 65)),
    LOFI("Lo-Fi Chill", listOf(45, 25, 0, -25, -40)),
    CUSTOM("Custom", listOf(0, 0, 0, 0, 0))
}

enum class EarphoneConnectionType(val label: String) {
    SPEAKER("Speaker HP"),
    WIRED("Earphone Kabel"),
    BLUETOOTH("Earphone / TWS Bluetooth")
}

data class EarphoneStatus(
    val isConnected: Boolean = false,
    val type: EarphoneConnectionType = EarphoneConnectionType.SPEAKER,
    val deviceName: String = "Speaker HP"
)

enum class AudioQualityMode(
    val displayName: String,
    val description: String
) {
    STUDIO_HIFI("Studio Hi-Fi", "Suara jernih, seimbang, dengan Limiter anti-pecah"),
    PURE_LOSSLESS("Pure Direct", "Audio murni tanpa efek DSP (cocok untuk FLAC/WAV)"),
    DEEP_BASS("Deep Bass HD", "Bass dalam bertenaga dengan vokal tetap bersih"),
    CUSTOM("Custom Studio", "Atur manual Equalizer, Bass, Surround & Gain")
}

data class EarphoneSettings(
    val enabled: Boolean = true,
    val qualityMode: AudioQualityMode = AudioQualityMode.STUDIO_HIFI,
    val antiClippingLimiter: Boolean = true,
    val autoActivateOnConnect: Boolean = false,
    val autoPauseOnDisconnect: Boolean = true,
    val autoPlayOnConnect: Boolean = false,
    val preset: EqPreset = EqPreset.BASS_BOOST,
    val bandValues: List<Int> = EqPreset.BASS_BOOST.bandLevels, // 5 bands, each -100..100
    val bassBoostPercent: Int = 30,
    val virtualizerPercent: Int = 25,
    val loudnessGainPercent: Int = 15,
    val doubleTapNextTrack: Boolean = true
)

enum class CoverShapeStyle(
    val displayName: String
) {
    ROUNDED_SQUARE("Kotak Membulat"),
    CIRCLE("Bulat Penuh"),
    VINYL_DISC("Piringan Vinyl"),
    HEXAGON("Segi Enam"),
    ARCH("Kubah / Arch"),
    DIAMOND("Belah Ketupat")
}

data class AppAppearanceSettings(
    val themeId: AppThemeId = AppThemeId.DREAMY_GLASS,
    val navBarStyleId: NavBarStyleId = NavBarStyleId.FLOATING_DETACHED,
    val lockscreenOverlayEnabled: Boolean = false,
    val dynamicIslandOverlayEnabled: Boolean = true,
    val coverShapeStyle: CoverShapeStyle = CoverShapeStyle.ROUNDED_SQUARE
)

data class AudioFilterSettings(
    val hideSmallAudio: Boolean = false,
    val minFileSizeKb: Int = 500,
    val minDurationSeconds: Int = 0,
    val hiddenSongIds: Set<String> = emptySet()
)

data class Playlist(
    val id: String,
    val name: String,
    val songIds: List<String> = emptyList()
)

data class CollectionsData(
    val favoriteIds: Set<String> = emptySet(),
    val playlists: List<Playlist> = emptyList()
)
