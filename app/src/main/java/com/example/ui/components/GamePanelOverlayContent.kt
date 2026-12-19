package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.data.AudioFxEngineStatus
import com.example.data.CpuMode
import com.example.data.CrosshairStyle
import com.example.data.EqPreset
import com.example.data.GamePanelStyle
import com.example.data.GameTurboSettings
import com.example.data.GamingOverlayPerfUiState
import com.example.data.HardwareTelemetry
import com.example.data.AudioRouteLatencyMode
import com.example.data.CrosshairSlotProfile
import com.example.data.NetworkRadarSnapshot
import com.example.data.PerformanceEngineStatus
import com.example.data.ScreenColorMode
import com.example.data.StorageRamHealthSnapshot
import com.example.data.SystemRefreshLockState
import com.example.data.TacticalTimerCatalog
import com.example.data.TacticalTimerItem
import com.example.data.ThermalPredictionSnapshot
import com.example.ui.theme.ElectricCyan
import com.example.voice.model.VoiceEngineUiState
import com.example.voice.preset.VoicePreset
import com.example.voice.preset.VoicePresetCatalog
import kotlin.math.roundToInt

data class OverlayCallbacks(
    val onHomeClick: () -> Unit,
    val onSettingsClick: () -> Unit,
    val onGamesClick: () -> Unit,
    val onPowerExitClick: () -> Unit,
    val onMinimizeClick: () -> Unit,
    val onSelectCpuMode: (CpuMode) -> Unit,
    val onCycleFrameRate: () -> Unit,
    val onBoostRam: () -> Unit,
    val onClearCache: () -> Unit,
    val onPingTest: () -> Unit,
    val onToggleStopwatch: () -> Unit,
    val onResetStopwatch: () -> Unit,
    val onToggleActiveInfo: () -> Unit,
    val onToggleTurboX: () -> Unit,
    val onToggleDataPanel: () -> Unit,
    val onCycleCrosshair: () -> Unit,
    val onCycleScreenColor: () -> Unit,
    val onToggleScreenZoom: () -> Unit,
    val onToggleBackgroundControl: () -> Unit,
    val onToggleEffectSound: () -> Unit,
    val onToggleScreenScaling: () -> Unit,
    val onToggleKeyMap: () -> Unit,
    val onBrightnessChange: (Float) -> Unit,
    val onVolumeChange: (Float) -> Unit,
    val onToggleAutoRotate: () -> Unit,
    val onToggleAutoBrightness: () -> Unit,
    val onToggleNoNotifications: () -> Unit,
    val onToggleDnd: () -> Unit,
    val onOpenWifi: () -> Unit,
    val onScreenshotInfo: () -> Unit,
    val onQuickApp: (List<String>, String) -> Unit,
    val onToggleCoolingEngine: (Boolean) -> Unit = {},
    val onApplyCoolingPrep: () -> Unit = {},
    val onToggleEsportsMode: (Boolean) -> Unit = {},
    val onToggle60FpsStable: (Boolean) -> Unit = {},
    val onTogglePerformanceBoost: (Boolean) -> Unit = {},
    val onToggleFrameDropProtection: (Boolean) -> Unit = {},
    val onSnoozeFrameDropWarning: () -> Unit = {},
    val onApplyFrameDropMitigation: () -> Unit = {},
    val onSelectFpsOptTarget: (Int) -> Unit = {},
    val onSetFpsOptDisplayConsent: (Boolean) -> Unit = {},
    val onConfigureHighFps: (Boolean, Int) -> Unit = { _, _ -> },
    val onOpenDisplaySettings: () -> Unit = {},
    val onOpenBatterySaverSettings: () -> Unit = {},
    val onOpenSoundSettings: () -> Unit = {},
    val onOpenAppSettings: () -> Unit = {},
    val onSelectCrosshairStyle: (CrosshairStyle) -> Unit = {},
    val onUpdateCrosshairConfig: (Int?, Float?, Float?, Int?, Int?) -> Unit = { _, _, _, _, _ -> },
    val onResetCrosshair: () -> Unit = {},
    val onToggleEdgeMistouchGuard: (Boolean) -> Unit = {},
    val onSetAfkDimmerActive: (Boolean) -> Unit = {},
    val onApplyAudioPro: (Boolean, EqPreset, Float, Boolean) -> Unit = { _, _, _, _ -> },
    val onPlayAudioTestTone: () -> Unit = {},
    val onRefreshStorageHealth: () -> Unit = {},
    val onRunPreLaunchStorageClean: () -> Unit = {},
    val onOneTapCooling: (() -> Unit)? = null,
    val onOneTapDropGuard: (() -> Unit)? = null,
    val onOneTapStorageClean: (() -> Unit)? = null,
    val onOneTapCycleFpsOpt: (() -> Unit)? = null,
    val onToggleSystemRefreshLock: (Boolean) -> Unit = {},
    val onToggleOverlaySurfaceVote: (Boolean) -> Unit = {},
    val onToggleAdpfContinuousGuard: (Boolean) -> Unit = {},
    val onToggleGameChecklistStep: (String, String) -> Unit = { _, _ -> },
    val onOpenXiaomiRefreshSettings: () -> Unit = {},
    val onOpenGameBatterySettings: (String?) -> Unit = {},
    // Turbo X v1.3 Real-Time Voice Changer Overlay Callbacks
    val onToggleVoiceEngine: () -> Unit = {},
    val onToggleVoiceMute: () -> Unit = {},
    val onToggleVoiceBypassDry: () -> Unit = {},
    val onToggleVoiceLivePreview: () -> Unit = {},
    val onToggleVoiceNoiseReduction: () -> Unit = {},
    val onToggleVoicePttEnabled: () -> Unit = {},
    val onVoicePttPressed: (Boolean) -> Unit = {},
    val onOpenVoiceStudio: () -> Unit = {},
    val onSelectVoicePreset: (String) -> Unit = {},
    val onUpdateVoicePitch: (Float) -> Unit = {},
    val onUpdateVoiceFormant: (Float) -> Unit = {},
    val onUpdateVoiceEcho: (Float) -> Unit = {},
    val onUpdateVoiceReverb: (Float) -> Unit = {},
    // Update 1.3 Pro Overlay Extensions
    val onPlaySoundboardClip: (String) -> Unit = {},
    val onUpdateVoiceDeEsser: (Float) -> Unit = {},
    val onApplyCrosshairSlot: (Int) -> Unit = {},
    val onSaveCrosshairSlot: (Int) -> Unit = {},
    val onToggleMobaTimerBubble: () -> Unit = {},
    val onToggleTacticalTimer: (String) -> Unit = {},
    val onResetTacticalTimer: (String) -> Unit = {},
    val onSelectAudioLatencyMode: (AudioRouteLatencyMode) -> Unit = {}
)

@Composable
fun GamePanelOverlayContent(
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    brightnessFraction: Float,
    volumeFraction: Float,
    autoBrightness: Boolean,
    autoRotate: Boolean,
    stopwatchSeconds: Long,
    isStopwatchRunning: Boolean,
    statusMessage: String?,
    callbacks: OverlayCallbacks,
    modifier: Modifier = Modifier,
    performanceStatus: PerformanceEngineStatus = PerformanceEngineStatus(),
    overlayPerfState: GamingOverlayPerfUiState = GamingOverlayPerfUiState(),
    audioFxStatus: AudioFxEngineStatus = AudioFxEngineStatus(),
    storageHealth: StorageRamHealthSnapshot = StorageRamHealthSnapshot(),
    refreshLockState: SystemRefreshLockState = SystemRefreshLockState(),
    voiceState: VoiceEngineUiState = VoiceEngineUiState(),
    voicePresets: List<VoicePreset> = VoicePresetCatalog.builtInPresets,
    crosshairSlots: List<CrosshairSlotProfile> = CrosshairSlotProfile.defaultSlots(),
    tacticalTimers: List<TacticalTimerItem> = TacticalTimerCatalog.defaults(),
    thermalPrediction: ThermalPredictionSnapshot = ThermalPredictionSnapshot(),
    networkRadar: NetworkRadarSnapshot = NetworkRadarSnapshot(),
    activeGamePackage: String? = null,
    activeGameLabel: String? = null,
    compactWindowMode: Boolean = false,
    forceWideLandscape: Boolean? = null,
    onModalVisibilityChanged: (Boolean) -> Unit = {}
) {
    val haptics = LocalHapticFeedback.current
    val panelAccent = ModeBColors.PrimaryRed

    var keyL1X by remember { mutableFloatStateOf(-70f) }
    var keyL1Y by remember { mutableFloatStateOf(0f) }
    var keyR1X by remember { mutableFloatStateOf(70f) }
    var keyR1Y by remember { mutableFloatStateOf(0f) }

    val hasFullScreenModal = settings.keyMapTriggerVisible
    LaunchedEffect(hasFullScreenModal) {
        onModalVisibilityChanged(hasFullScreenModal)
    }

    val useCompactBottomWindow = compactWindowMode &&
        !hasFullScreenModal &&
        settings.gamePanelStyle != GamePanelStyle.TURBO_X_PANEL_1_0 &&
        settings.gamePanelStyle != GamePanelStyle.TURBO_X_GAME_GENIE_1_0

    if (useCompactBottomWindow) {
        val wideLayout = forceWideLandscape ?: true
        Box(modifier = modifier.fillMaxWidth().wrapContentHeight()) {
            when (settings.gamePanelStyle) {
                GamePanelStyle.ROG_1_2_NEW -> {
                    Rog12NewGameOverlay(
                        isWideLandscape = wideLayout,
                        settings = settings,
                        telemetry = telemetry,
                        overlayPerfState = overlayPerfState,
                        showFrameDropBanner = overlayPerfState.frameDropRisk.bannerVisible,
                        brightnessFraction = brightnessFraction,
                        volumeFraction = volumeFraction,
                        autoBrightness = autoBrightness,
                        autoRotate = autoRotate,
                        stopwatchSeconds = stopwatchSeconds,
                        isStopwatchRunning = isStopwatchRunning,
                        statusMessage = statusMessage,
                        callbacks = callbacks,
                        voiceState = voiceState,
                        voicePresets = voicePresets,
                        crosshairSlots = crosshairSlots,
                        tacticalTimers = tacticalTimers,
                        networkRadar = networkRadar,
                        compactWindowMode = true
                    )
                }
                GamePanelStyle.X_MODE_DOCK -> {
                    Update11TacticalDockOverlay(
                        isWideLandscape = wideLayout,
                        settings = settings,
                        telemetry = telemetry,
                        overlayPerfState = overlayPerfState,
                        showFrameDropBanner = overlayPerfState.frameDropRisk.bannerVisible,
                        brightnessFraction = brightnessFraction,
                        volumeFraction = volumeFraction,
                        autoBrightness = autoBrightness,
                        autoRotate = autoRotate,
                        stopwatchSeconds = stopwatchSeconds,
                        isStopwatchRunning = isStopwatchRunning,
                        statusMessage = statusMessage,
                        callbacks = callbacks,
                        voiceState = voiceState,
                        voicePresets = voicePresets,
                        crosshairSlots = crosshairSlots,
                        tacticalTimers = tacticalTimers,
                        networkRadar = networkRadar,
                        compactWindowMode = true
                    )
                }
                GamePanelStyle.TURBO_X_PANEL_1_0 -> {
                    TurboXPanel10Overlay(
                        isWideLandscape = wideLayout,
                        settings = settings,
                        telemetry = telemetry,
                        overlayPerfState = overlayPerfState,
                        showFrameDropBanner = overlayPerfState.frameDropRisk.bannerVisible,
                        brightnessFraction = brightnessFraction,
                        volumeFraction = volumeFraction,
                        autoBrightness = autoBrightness,
                        autoRotate = autoRotate,
                        stopwatchSeconds = stopwatchSeconds,
                        isStopwatchRunning = isStopwatchRunning,
                        statusMessage = statusMessage,
                        callbacks = callbacks,
                        voiceState = voiceState,
                        voicePresets = voicePresets,
                        crosshairSlots = crosshairSlots,
                        tacticalTimers = tacticalTimers,
                        networkRadar = networkRadar
                    )
                }
                GamePanelStyle.TURBO_X_GAME_GENIE_1_0 -> {
                    TurboXGameGenie10Overlay(
                        isWideLandscape = wideLayout,
                        settings = settings,
                        telemetry = telemetry,
                        overlayPerfState = overlayPerfState,
                        showFrameDropBanner = overlayPerfState.frameDropRisk.bannerVisible,
                        brightnessFraction = brightnessFraction,
                        volumeFraction = volumeFraction,
                        autoBrightness = autoBrightness,
                        autoRotate = autoRotate,
                        stopwatchSeconds = stopwatchSeconds,
                        isStopwatchRunning = isStopwatchRunning,
                        statusMessage = statusMessage,
                        callbacks = callbacks,
                        voiceState = voiceState,
                        voicePresets = voicePresets,
                        crosshairSlots = crosshairSlots,
                        tacticalTimers = tacticalTimers,
                        networkRadar = networkRadar,
                        compactWindowMode = true
                    )
                }
            }
        }
        return
    }

    val screenTintColor = when (settings.screenColorMode) {
        ScreenColorMode.DEFAULT -> Color.Transparent
        ScreenColorMode.VIVID -> Color(0x18FF2438)
        ScreenColorMode.NIGHT_VISION -> Color(0x2200E5FF)
        ScreenColorMode.WARM_EYE -> Color(0x24FFB300)
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(screenTintColor)
    ) {
        val isWideLandscape = forceWideLandscape ?: (maxWidth >= 500.dp)

        CrosshairOverlay(
            style = settings.crosshairStyle,
            colorIndex = settings.crosshairColorIndex,
            sizeDp = settings.crosshairSizeDp,
            opacity = settings.crosshairOpacity,
            offsetX = settings.crosshairOffsetX,
            offsetY = settings.crosshairOffsetY
        )

        EdgeMistouchGuardOverlay(
            enabled = settings.edgeMistouchGuard,
            accentColor = panelAccent
        )

        if (settings.screenZoomEnabled) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(118.dp)
                    .graphicsLayer(
                        scaleX = 1f + (settings.zoomScale - 1f) * 0.14f,
                        scaleY = 1f + (settings.zoomScale - 1f) * 0.14f
                    )
                    .border(2.dp, ModeBColors.SecondaryBlue.copy(alpha = 0.85f), CircleShape)
                    .background(ModeBColors.SecondaryBlue.copy(alpha = 0.10f), CircleShape),
                contentAlignment = Alignment.BottomCenter
            ) {
                Text(
                    text = "${settings.zoomScale}x SCOPE",
                    style = MaterialTheme.typography.labelSmall,
                    color = ModeBColors.SecondaryBlue,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
        }

        val showFrameDropBanner = overlayPerfState.frameDropRisk.bannerVisible

        when (settings.gamePanelStyle) {
            GamePanelStyle.ROG_1_2_NEW -> {
                Rog12NewGameOverlay(
                    isWideLandscape = isWideLandscape,
                    settings = settings,
                    telemetry = telemetry,
                    overlayPerfState = overlayPerfState,
                    showFrameDropBanner = showFrameDropBanner,
                    brightnessFraction = brightnessFraction,
                    volumeFraction = volumeFraction,
                    autoBrightness = autoBrightness,
                    autoRotate = autoRotate,
                    stopwatchSeconds = stopwatchSeconds,
                    isStopwatchRunning = isStopwatchRunning,
                    statusMessage = statusMessage,
                    callbacks = callbacks,
                    voiceState = voiceState,
                    voicePresets = voicePresets,
                    crosshairSlots = crosshairSlots,
                    tacticalTimers = tacticalTimers,
                    networkRadar = networkRadar
                )
            }
            GamePanelStyle.X_MODE_DOCK -> {
                Update11TacticalDockOverlay(
                    isWideLandscape = isWideLandscape,
                    settings = settings,
                    telemetry = telemetry,
                    overlayPerfState = overlayPerfState,
                    showFrameDropBanner = showFrameDropBanner,
                    brightnessFraction = brightnessFraction,
                    volumeFraction = volumeFraction,
                    autoBrightness = autoBrightness,
                    autoRotate = autoRotate,
                    stopwatchSeconds = stopwatchSeconds,
                    isStopwatchRunning = isStopwatchRunning,
                    statusMessage = statusMessage,
                    callbacks = callbacks,
                    voiceState = voiceState,
                    voicePresets = voicePresets,
                    crosshairSlots = crosshairSlots,
                    tacticalTimers = tacticalTimers,
                    networkRadar = networkRadar
                )
            }
            GamePanelStyle.TURBO_X_PANEL_1_0 -> {
                TurboXPanel10Overlay(
                    isWideLandscape = isWideLandscape,
                    settings = settings,
                    telemetry = telemetry,
                    overlayPerfState = overlayPerfState,
                    showFrameDropBanner = showFrameDropBanner,
                    brightnessFraction = brightnessFraction,
                    volumeFraction = volumeFraction,
                    autoBrightness = autoBrightness,
                    autoRotate = autoRotate,
                    stopwatchSeconds = stopwatchSeconds,
                    isStopwatchRunning = isStopwatchRunning,
                    statusMessage = statusMessage,
                    callbacks = callbacks,
                    voiceState = voiceState,
                    voicePresets = voicePresets,
                    crosshairSlots = crosshairSlots,
                    tacticalTimers = tacticalTimers,
                    networkRadar = networkRadar
                )
            }
            GamePanelStyle.TURBO_X_GAME_GENIE_1_0 -> {
                TurboXGameGenie10Overlay(
                    isWideLandscape = isWideLandscape,
                    settings = settings,
                    telemetry = telemetry,
                    overlayPerfState = overlayPerfState,
                    showFrameDropBanner = showFrameDropBanner,
                    brightnessFraction = brightnessFraction,
                    volumeFraction = volumeFraction,
                    autoBrightness = autoBrightness,
                    autoRotate = autoRotate,
                    stopwatchSeconds = stopwatchSeconds,
                    isStopwatchRunning = isStopwatchRunning,
                    statusMessage = statusMessage,
                    callbacks = callbacks,
                    voiceState = voiceState,
                    voicePresets = voicePresets,
                    crosshairSlots = crosshairSlots,
                    tacticalTimers = tacticalTimers,
                    networkRadar = networkRadar
                )
            }
        }

        if (settings.keyMapTriggerVisible) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset { IntOffset(keyL1X.roundToInt(), keyL1Y.roundToInt()) }
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(panelAccent.copy(alpha = 0.45f))
                    .border(2.dp, panelAccent, CircleShape)
                    .pointerInput(Unit) {
                        detectDragGestures { change, drag ->
                            change.consume()
                            keyL1X += drag.x
                            keyL1Y += drag.y
                        }
                    }
                    .clickable { haptics.performHapticFeedback(HapticFeedbackType.LongPress) },
                contentAlignment = Alignment.Center
            ) {
                Text("L1", style = MaterialTheme.typography.labelLarge, color = Color.White, fontWeight = FontWeight.Bold)
            }

            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset { IntOffset(keyR1X.roundToInt(), keyR1Y.roundToInt()) }
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(ElectricCyan.copy(alpha = 0.42f))
                    .border(2.dp, ElectricCyan, CircleShape)
                    .pointerInput(Unit) {
                        detectDragGestures { change, drag ->
                            change.consume()
                            keyR1X += drag.x
                            keyR1Y += drag.y
                        }
                    }
                    .clickable { haptics.performHapticFeedback(HapticFeedbackType.LongPress) },
                contentAlignment = Alignment.Center
            ) {
                Text("R1", style = MaterialTheme.typography.labelLarge, color = Color.White, fontWeight = FontWeight.Bold)
            }
        }

    }
}
