package com.example.data

import androidx.compose.runtime.Immutable

enum class CpuMode(
    val label: String,
    val description: String,
    val shortLabel: String = label,
    val compactChipLabel: String = label,
    val requiresTurboTime: Boolean = false
) {
    ENERGY_SAVING(
        label = "Battery Save",
        description = "Battery Save mode: lowers frame target and scheduler demand for cooler, longer play.",
        shortLabel = "Battery Save",
        compactChipLabel = "SAVE",
        requiresTurboTime = false
    ),
    BALANCED(
        label = "Balanced",
        description = "Balanced mode: smooth adaptive frame pacing with steady thermal headroom.",
        shortLabel = "Balanced",
        compactChipLabel = "BAL",
        requiresTurboTime = false
    ),
    ACCELERATION(
        label = "Performance",
        description = "Performance mode: engages ADPF CPU/GPU boost, unbuffered touch & high refresh pacing.",
        shortLabel = "Performance",
        compactChipLabel = "PERF",
        requiresTurboTime = false
    ),
    MAX_PERFORMANCE(
        label = "Max Performance",
        description = "Max Performance (Turbo Time): unlocks peak non-root SoC CPU/GPU ADPF priority, max panel Hz & thermal anti-drop FPS guard.",
        shortLabel = "Max Perf",
        compactChipLabel = "MAX",
        requiresTurboTime = true
    )
}

enum class CpuUnitFormat {
    GHZ,
    MHZ
}

enum class ControlPanelLayout(val title: String, val subtitle: String) {
    LEFT_EDGE_SWIPE("Left Edge Handle", "Drag right from left screen edge to open Game Mode"),
    RIGHT_EDGE_MENU("Right Edge Menu", "Compact vertical bar: Hide, Open Game Mode, Settings, Close"),
    LEFT_EDGE_MINIMAL("Left Edge Slim", "Minimal edge indicator bar for distraction-free play"),
    TOP_G_HANDLE("Top 'G' Handle", "Floating top 'G' tab — tap or swipe down to open Game Mode")
}

enum class GamePanelStyle(val label: String, val tagline: String) {
    TURBO_X_PANEL_1_0("Turbo X Panel 1.0", "Split chevron wings • Vortex gauges & pro tools"),
    TURBO_X_GAME_GENIE_1_0("Turbo X Game Genie 1.0", "Animated ROG trapezoid HUD • Live MHz & RAM rails")
}

enum class FloatingPillStyle(val label: String, val tagline: String) {
    DYNAMIC_PILL("Dynamic Telemetry Pill", "Live FPS, temperature & radial trigger capsule"),
    DUAL_SPEEDOMETER("Dual Speedo Chip", "Compact FPS + MHz readout badge"),
    EDGE_BLADE("Edge Blade Tab", "Chamfered glowing side blade"),
    DOT_RING("Minimal Reactor Ring", "Ultra-clean breathing reactor dot")
}

@Immutable
data class TelemetryHistorySample(
    val cpuFreqMHz: Int,
    val batteryTempCelsius: Float,
    val actualFps: Int,
    val frameTimeMs: Float
)

enum class WallpaperTheme(val label: String) {
    OBSIDIAN_CRIMSON("Obsidian Crimson"),
    CYBER_AMBER("Cyber Amber"),
    ELECTRIC_CYAN("Electric Cyan"),
    STEALTH_CARBON("Stealth Carbon"),
    CUSTOM("Custom Photo")
}

enum class CrosshairStyle(val label: String) {
    NONE("Off"),
    DOT("Red Dot"),
    RETICLE("Cyber Reticle"),
    SNIPER("Precision Cross"),
    DIAMOND_OPTIC("Diamond Optic"),
    TACTICAL_V("Tactical V-Chevron"),
    CIRCLE_CROSS("Hollow Circle+"),
    DYNAMIC_RECOIL("Dynamic Recoil"),
    TRIANGLE_APEX("ROG Apex"),
    DUAL_BRACKET("Dual Bracket")
}

enum class ScreenColorMode(val label: String) {
    DEFAULT("Standard"),
    VIVID("Vivid Boost"),
    NIGHT_VISION("Night Contrast"),
    WARM_EYE("Warm Shield")
}

enum class EqPreset(val label: String) {
    OFF("Standard"),
    FPS_FOOTSTEPS("FPS Footsteps"),
    MOBA_CLARITY("MOBA Voice"),
    BASS_BOOST("Turbo Bass")
}

enum class XSpacePreset(val label: String, val tagline: String) {
    ESPORTS("ESPORTS", "Max FPS • GPU • DND"),
    COOL("COOL", "Balanced • Low Heat"),
    MAX_120("MAX 120", "120Hz Lock • ADPF")
}

enum class CrosshairColorOption(val label: String, val hexArgb: Long) {
    NEON_RED("Crimson", 0xFFFF2438L),
    ELECTRIC_CYAN("Cyan", 0xFF00E5FFL),
    EMERALD("Emerald", 0xFF00E676L),
    CYBER_AMBER("Amber", 0xFFFFB300L),
    PURE_WHITE("White", 0xFFFFFFFFL)
}

@Immutable
data class AudioFxEngineStatus(
    val engineType: String = "Standby",
    val activePreset: EqPreset = EqPreset.FPS_FOOTSTEPS,
    val footstepsBoostDb: Float = 4.5f,
    val limiterEnabled: Boolean = true,
    val bandGainsDb: List<Float> = listOf(-1.5f, 0.5f, 2.0f, 4.5f, 3.0f),
    val bandFreqLabels: List<String> = listOf("60Hz", "230Hz", "910Hz", "3.6kHz", "14kHz"),
    val hardwareApplied: Boolean = false
)

enum class StoragePressureLevel(val label: String) {
    HEALTHY("OPTIMAL"),
    MODERATE("MODERATE"),
    THROTTLE_RISK("THROTTLE RISK")
}

@Immutable
data class StorageRamHealthSnapshot(
    val storageTotalGb: Float = 0f,
    val storageFreeGb: Float = 0f,
    val storageUsedPercent: Int = 0,
    val appCacheKb: Long = 0L,
    val externalCacheKb: Long = 0L,
    val ramTotalMb: Long = 0L,
    val ramAvailableMb: Long = 0L,
    val ramUsedPercent: Int = 0,
    val zramTotalMb: Long = 0L,
    val pressureLevel: StoragePressureLevel = StoragePressureLevel.HEALTHY,
    val advice: String = "Storage & memory headroom ready for launch."
)

enum class StorageCleanPhase(val label: String) {
    IDLE("Ready to Scan"),
    SCANNING("Inspecting Storage & I/O Headroom"),
    CLEANING_CACHE("Purging App & Shader Caches"),
    TRIMMING_RAM("Reclaiming Background Memory"),
    VERIFYING("Verifying Launch Readiness"),
    COMPLETED("Pre-Launch Cleanup Complete")
}

@Immutable
data class StorageCleanUiState(
    val isVisible: Boolean = false,
    val phase: StorageCleanPhase = StorageCleanPhase.IDLE,
    val progress: Float = 0f,
    val beforeSnapshot: StorageRamHealthSnapshot? = null,
    val afterSnapshot: StorageRamHealthSnapshot? = null,
    val freedStorageKb: Long = 0L,
    val freedRamMb: Int = 0,
    val trimmedApps: Int = 0
)

@Immutable
data class InstalledAppInfo(
    val packageName: String,
    val appName: String,
    val versionName: String,
    val isSystemApp: Boolean
)

@Immutable
data class GameSessionRecord(
    val packageName: String,
    val appName: String,
    val timestampMillis: Long,
    val cpuMode: CpuMode
)

@Immutable
data class HardwareTelemetry(
    val cpuFreqMHz: Int = 1334,
    val cpuMaxFreqMHz: Int = 0,
    val cpuCoreCount: Int = Runtime.getRuntime().availableProcessors(),
    val cpuCoreFreqsMHz: List<Int> = emptyList(),
    val ramUsedPercent: Int = 58,
    val ramAvailableMb: Long = 3400L,
    val ramTotalMb: Long = 8192L,
    val batteryPercent: Int = 80,
    val batteryTempCelsius: Float = 32.5f,
    val batteryVoltageMv: Int = 3950,
    val isCharging: Boolean = false,
    val displayRefreshRateHz: Int = 60,
    val supportedRefreshRates: List<Int> = listOf(60),
    val actualFps: Int = 60,
    val frameTimeMs: Float = 16.6f,
    val gpuRenderer: String = "OpenGL ES / Vulkan Ready",
    val deviceModel: String = android.os.Build.MODEL,
    val androidVersion: String = android.os.Build.VERSION.RELEASE ?: "14",
    val pingMs: Int? = null,
    val pingJitterMs: Int? = null,
    val networkType: String = "Offline",
    val wifiLinkMbps: Int? = null,
    val wifiRssiDbm: Int? = null
)

@Immutable
data class PermissionStatus(
    val dndGranted: Boolean = false,
    val overlayGranted: Boolean = false,
    val writeSettingsGranted: Boolean = false,
    val usageStatsGranted: Boolean = false,
    val notificationsGranted: Boolean = true,
    val secureSettingsGranted: Boolean = false
) {
    val grantedCount: Int
        get() = listOf(
            overlayGranted,
            dndGranted,
            writeSettingsGranted,
            usageStatsGranted,
            notificationsGranted
        ).count { it }

    val totalCount: Int
        get() = 5

    val allGranted: Boolean
        get() = grantedCount == totalCount
}

@Immutable
data class BoostResult(
    val freedMb: Int,
    val trimmedPackages: Int,
    val clearedCacheKb: Long
)

@Immutable
data class GameTurboSettings(
    // Disturbance Settings
    val autoDndOnEnter: Boolean = true,
    val muteNotificationsInGame: Boolean = false,
    // Protection Settings
    val preventMemoryLeaks: Boolean = true,
    val disableThreeFingerScreenshot: Boolean = false,
    // CPU Settings
    val cpuUnitFormat: CpuUnitFormat = CpuUnitFormat.MHZ,
    val cpuMode: CpuMode = CpuMode.ACCELERATION,
    // Performance Settings
    val fpsGameTarget: Int = 0, // 0 = OFF, 90, 120, 144
    val frameRateTarget: Int = 60, // 60, 90, 120, 144
    val slidingFrictionIndex: Int = 0, // 0=OFF, 1=2.0, 2=1.0, 3=0.8, 4=0.5, 5=0.1, 6=0.05, 7=0.01
    val scrollingSensitivity: Int = 0, // -7..+7
    val enhanceTouchSensitivity: Boolean = false,
    val reduceTouchLatency: Boolean = false,
    val increaseCpuPerformance: Boolean = false,
    val increaseGpuPerformance: Boolean = false,
    val forceGpuOpenGl: Boolean = false,
    val enableSkiaVulkan: Boolean = false,
    val highPerfFpsControl: Boolean = false,
    // New Performance Engine Controls
    val optimizeFramePacing: Boolean = true,
    val enableAdpfHints: Boolean = true,
    val disablePowerSavingInGame: Boolean = true,
    val smartBackgroundControl: Boolean = true,
    val displayResolutionOpt: Boolean = false,
    val preferredDisplayModeId: Int = 0,
    val sustainedPerformanceMode: Boolean = false,
    val autoPerformanceOptimization: Boolean = false,
    // RAM Settings
    val backgroundLimitIndex: Int = 0, // 0=Default, 1=No background, 2=At most 1, 3=At most 2, 4=At most 3
    val cacheLimitIndex: Int = 0, // 0=Default, 1=Minimal, 2=Strict
    // Wallpaper & Visuals
    val wallpaperTheme: WallpaperTheme = WallpaperTheme.OBSIDIAN_CRIMSON,
    val customWallpaperUri: String? = null,
    // Control Panel & Game Panel
    val controlPanelLayout: ControlPanelLayout = ControlPanelLayout.RIGHT_EDGE_MENU,
    val gamePanelStyle: GamePanelStyle = GamePanelStyle.TURBO_X_GAME_GENIE_1_0,
    val floatingPillStyle: FloatingPillStyle = FloatingPillStyle.DYNAMIC_PILL,
    val radialOverlayWheelEnabled: Boolean = false,
    val gyroParallaxEnabled: Boolean = true,
    // Other Options
    val notificationMuteMode: Boolean = false,
    val dndMode: Boolean = false,
    val lockBrightness: Boolean = false,
    val lockedBrightnessValue: Float = 0.75f,
    val rotationLock: Boolean = false,
    val openingAnimation: Boolean = true,
    val homeAnimation: Boolean = true,
    val xSpaceIntroEnabled: Boolean = true,
    val xSpaceIntroSoundEnabled: Boolean = true,
    val xSpaceUiSoundEnabled: Boolean = true,
    val lowRamOverlayMode: Boolean = false,
    val autoDetectGameLaunch: Boolean = true,
    // In-Game HUD active toggles
    val crosshairStyle: CrosshairStyle = CrosshairStyle.NONE,
    val screenColorMode: ScreenColorMode = ScreenColorMode.DEFAULT,
    val screenZoomEnabled: Boolean = false,
    val zoomScale: Float = 2.0f,
    val activeInfoHud: Boolean = false,
    val turboXMode: Boolean = false,
    val effectSoundEnabled: Boolean = true,
    val eqPreset: EqPreset = EqPreset.FPS_FOOTSTEPS,
    val screenScalingWide: Boolean = false,
    val keyMapTriggerVisible: Boolean = false,
    val dataPanelVisible: Boolean = false,
    val reducePingEnabled: Boolean = false,
    val backgroundControlEnabled: Boolean = true,
    // Selected Games & Stats
    val addedGamePackages: Set<String> = emptySet(),
    val selectedGamePackage: String? = null,
    val totalBoostCount: Int = 0,
    val lastFreedMb: Int = 0,
    val totalUsageMinutes: Int = 0,
    // Turbo Time Credit (Rewarded Ad Gate)
    val turboTimeExpiresAtMs: Long = 0L,
    val adsWatchedCount: Int = 0,
    val hasCompletedPermissionSetup: Boolean = false,
    val hasCompletedAccountOnboarding: Boolean = false,
    // Super High Performance Mode (Selected Game Only)
    val superPerfSelectedGamePackage: String? = null,
    val superPerfAd1Watched: Boolean = false,
    val superPerfAd2Watched: Boolean = false,
    val superPerfUnlocked: Boolean = false,
    val superPerfUnlockedAtMs: Long = 0L,
    val superPerfWarningAccepted: Boolean = false,
    val superPerfAutoStartOnLaunch: Boolean = true,
    val superPerfPreset: String = "COMPETITIVE",
    // Gaming Overlay Performance Suite (Persisted Toggles + Restore Snapshots)
    val esportsModeEnabled: Boolean = false,
    val esportsRestoreSnapshot: String = "",
    val fps60StableEnabled: Boolean = false,
    val fpsRestoreSnapshot: String = "",
    val performanceBoostActive: Boolean = false,
    val perfBoostRestoreSnapshot: String = "",
    val lastPerfBoostSummary: String = "",
    val frameDropProtectionEnabled: Boolean = true,
    val frameDropAlertSnoozedUntilMs: Long = 0L,
    val fpsOptimizationTarget: Int = 0, // 0=OFF, 30, 60, 90, 120
    val fpsOptDisplayConsent: Boolean = false,
    val highFpsModeEnabled: Boolean = false,
    val highFpsTargetHz: Int = 60,
    // Pro Features 7, 8, 9: Crosshair Studio, Mistouch/AFK Dimmer, Footsteps Audio Pro, Storage Cleaner
    val crosshairColorIndex: Int = 0,
    val crosshairSizeDp: Float = 48f,
    val crosshairOpacity: Float = 0.92f,
    val crosshairOffsetX: Int = 0,
    val crosshairOffsetY: Int = 0,
    val edgeMistouchGuard: Boolean = false,
    val afkDimmerActive: Boolean = false,
    val footstepsBoostDb: Float = 4.5f,
    val audioLimiterEnabled: Boolean = true,
    val lastStorageFreedKb: Long = 0L,
    val lastStorageCleanedAtMs: Long = 0L,
    // Update 1.2: 10 New Hyper-Performance Features
    val perGameProfilesJson: String = "",
    val wifiLowLatencyLockEnabled: Boolean = false,
    val preferredDnsServer: String = "1.1.1.1",
    val bandwidthGuardEnabled: Boolean = true,
    val chargeHeatBalancerEnabled: Boolean = true,
    val selfThrottleInGameEnabled: Boolean = true,
    val oledThermalSaverEnabled: Boolean = false,
    val oledDimStrength: Float = 0.14f,
    val touchEdgeDeadzonePx: Int = 12,
    val touchAimCurveGain: Float = 1.15f,
    val autoShaderWarmupOnLaunch: Boolean = true,
    // 120Hz Anti-Drop Suite (Features 1, 3, 6, 7)
    val systemRefreshLockEnabled: Boolean = false,
    val systemRefreshLockAutoOnGame: Boolean = true,
    val systemRefreshTargetHz: Int = 120,
    val systemRefreshRestoreSnapshot: String = "",
    val overlaySurfaceVoteEnabled: Boolean = true,
    val adpfContinuousGuardEnabled: Boolean = true,
    val game120HzChecklistJson: String = "",
    // Bilingual Tutorial System (Features 1, 4, 5, 7, 8, 9, 10)
    val tutorialLanguage: TutorialLanguage = TutorialLanguage.MYANMAR,
    val hasCompletedWelcomeTutorial: Boolean = false,
    val hasCompletedHomeSpotlight: Boolean = false,
    val hasCompletedXSpaceTour: Boolean = false,
    val hasVisitedXGameSpace: Boolean = false,
    val hasTestedFloatingHud: Boolean = false,
    val showStarterMissionsCard: Boolean = true,
    // Simple 1-Tap Plugins Hub (User-Friendly Modular Add-ons)
    val enabledPluginIds: Set<String> = TurboPluginId.DEFAULT_ENABLED_IDS,
    // Update 1.3 BIG UPDATE: Theme Studio, Game Library Layouts, Automation, Reports & Vault
    val v13AccentPreset: Update13AccentPreset = Update13AccentPreset.CRIMSON,
    val v13CustomAccentHex: Long = 0xFFFF2438L,
    val v13CardGlassAlpha: Float = 0.86f,
    val v13GlowIntensity: Float = 0.85f,
    val v13GameLibraryLayout: GameLibraryLayoutMode = GameLibraryLayoutMode.CAROUSEL_3D,
    val v13HapticsEnabled: Boolean = true,
    val v13SoundPackEnabled: Boolean = true,
    val v13UltraLiteUi: Boolean = false,
    val v13FloatingPillLocked: Boolean = false,
    val v13FloatingPillOpacity: Float = 0.88f,
    val v13MiniTelemetryPillEnabled: Boolean = false,
    val v13AudioLatencyMode: AudioRouteLatencyMode = AudioRouteLatencyMode.STANDARD,
    val v13CrosshairSlotsJson: String = "",
    val v13PerGameAutoRulesJson: String = "",
    val v13PerGameCustomMetaJson: String = "",
    val v13MatchReportsJson: String = "",
    val v13ScreenshotVaultJson: String = "",
    val v13MobaBubbleVisible: Boolean = false,
    // Update 1.4 (No Root / No Shizuku): Downscale Helper, Screen Recorder, DNS, Visual Filter
    val v14DownscaleProfilesJson: String = "",
    val v14RecorderQuality: RecorderQuality = RecorderQuality.HD_720P,
    val v14RecorderFps: RecorderFps = RecorderFps.FPS_30,
    val v14RecorderBitrate: RecorderBitrate = RecorderBitrate.MBPS_10,
    val v14RecorderCodec: RecorderVideoCodec = RecorderVideoCodec.H264,
    val v14RecorderOrientation: RecorderOrientationLock = RecorderOrientationLock.AUTO,
    val v14RecorderCountdown: RecorderCountdown = RecorderCountdown.OFF,
    val v14RecorderFloatingPill: Boolean = true,
    val v14RecorderBookmarksJson: String = "",
    val v14PrivateDnsPreset: PrivateDnsPreset = PrivateDnsPreset.CLOUDFLARE,
    val v14VisualFilterPreset: GameVisualFilterPreset = GameVisualFilterPreset.OFF,
    val v14FilterWarmth: Float = 0.35f,
    val v14FilterDimmer: Float = 0.0f,
    val v14FilterOpacity: Float = 0.16f,
    // Performance Settings Suite (#1, #3, #4, #5, #6, #8, #10 — reuses wifiLowLatencyLockEnabled, selfThrottleInGameEnabled, chargeHeatBalancerEnabled)
    val perfAutoRestoreOnExit: Boolean = true,
    val perfExitRestoreSnapshot: String = "",
    val perfThermalThresholdC: Int = 42,
    val perfChargeDimPercent: Int = 20,
    val perfPreLaunchPipelineEnabled: Boolean = true,
    val perfLastPipelineSummary: String = "",
    val perfKeepScreenAwake: Boolean = false,
    val perfIdleDimEnabled: Boolean = true,
    val perfIdleDimMinutes: Int = 3,
    val perfSessionLogJson: String = "",
    // User Profile & Weekly Game Screen Time
    val profileDisplayName: String = "",
    val profileGamerTitle: String = "Tactical Striker",
    val profileDailyGoalMinutes: Int = 120,
    val profileAvatarPreset: Int = 0,
    val profileAvatarUri: String? = null,
    val profileWeeklyPlayJson: String = "",
    // Rewarded Ad Pro Feature Unlocks (24h per ad)
    val proRefreshLockUnlockUntilMs: Long = 0L,
    val proAdpfGuardUnlockUntilMs: Long = 0L,
    // Per-game custom X Game Space card background videos (JSON map)
    val gameCardVideosJson: String = "",
    // v1.5 Daily Free Check-in & cached Admin/Promo VIP No-Ads Pass state
    val lastDailyFreeClaimDateKey: String = "",
    val vipActiveCached: Boolean = false,
    val vipExpiresAtMs: Long = 0L,
    val vipLifetime: Boolean = false,
    val vipLabel: String = "",
    // Turbo Coins Wallet (Never expires while idle!)
    val turboCoins: Int = 0,
    val totalCoinsEarned: Int = 0,
    val lastDailyCoinClaimDateKey: String = "",
    val coinMigrationDone: Boolean = false,
    val maxPerfUnlockUntilMs: Long = 0L,
    val coinVipUntilMs: Long = 0L,
    val coinHistoryJson: String = "",
    val googleSignInBonusClaimedUids: Set<String> = emptySet(),
    val firstCoinRedeemClaimedUids: Set<String> = emptySet(),
    val starterPackClaimedUids: Set<String> = emptySet()
) {
    fun isVipCurrentlyActive(nowMs: Long = System.currentTimeMillis()): Boolean {
        if (coinVipUntilMs > nowMs) return true
        if (!vipActiveCached) return false
        return vipLifetime || vipExpiresAtMs > nowMs
    }

    fun isMaxPerfUnlocked(nowMs: Long = System.currentTimeMillis()): Boolean {
        return isVipCurrentlyActive(nowMs) ||
            maxPerfUnlockUntilMs > nowMs ||
            turboTimeExpiresAtMs > nowMs
    }
}

enum class ProFeatureId(
    val title: String,
    val badge: String,
    val shortBenefit: String
) {
    HIGH_REFRESH_LOCK(
        title = "90Hz / 120Hz Refresh Rate Lock",
        badge = "PRO #1",
        shortBenefit = "ဂိမ်းကစားနေချိန် 90Hz / 120Hz မကျသွားအောင် ထိန်းပေးပါတယ်"
    ),
    ADPF_THERMAL_GUARD(
        title = "ADPF Thermal & Frame Guard",
        badge = "PRO #2",
        shortBenefit = "ဖုန်းပူလာချိန် Frame Pacing တည်ငြိမ်အောင် 85ms Guard နဲ့ စောင့်ထိန်းပေးပါတယ်"
    )
}

const val AD_REWARD_DURATION_MS: Long = 10_800_000L // 3 hours per ad (v1.5)
const val DAILY_FREE_TURBO_DURATION_MS: Long = 7_200_000L // 2 hours daily free check-in (v1.5)
const val PRO_FEATURE_UNLOCK_DURATION_MS: Long = 24L * 3_600_000L // 24 hours per ad

val SLIDING_FRICTION_LABELS = listOf("OFF", "2.0", "1.0", "0.8", "0.5", "0.1", "0.05", "0.01")
val SLIDING_FRICTION_FACTORS = listOf(1.0f, 1.08f, 1.15f, 1.25f, 1.38f, 1.55f, 1.75f, 2.0f)
val BACKGROUND_LIMIT_LABELS = listOf("Default", "No background", "At most 1", "At most 2", "At most 3")
val CACHE_LIMIT_LABELS = listOf("Default", "Minimal", "Strict")
val FPS_GAME_OPTIONS = listOf(0, 90, 120, 144)
val FRAME_RATE_OPTIONS = listOf(60, 90, 120, 144)
val SCROLLING_SENSITIVITY_TICKS = listOf(-7, -5, -4, -2, 0, 2, 4, 5, 7)
