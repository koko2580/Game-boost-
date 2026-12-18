package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import com.example.ui.components.TurboXTopBar
import com.example.ui.theme.CrimsonTurbo
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberElevated
import com.example.ui.theme.CyberSlate
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.LocalTurboAccent
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.data.SoundboardCatalog
import com.example.voice.model.AudioDeviceRouteType
import com.example.voice.model.CompatibilitySummaryStatus
import com.example.voice.model.MicrophoneStatus
import com.example.voice.model.VoiceEngineStatus
import com.example.voice.model.VoiceEngineUiState
import com.example.voice.preset.VoicePreset
import java.util.Locale
import kotlin.math.abs

@Composable
fun VoiceChangerScreen(
    uiState: VoiceEngineUiState,
    presets: List<VoicePreset>,
    micPermanentlyDenied: Boolean,
    statusMessage: String?,
    onToggleEngine: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleBypassDry: () -> Unit,
    onToggleLivePreview: () -> Unit,
    onTogglePushToTalkEnabled: () -> Unit,
    onPushToTalkPressed: (Boolean) -> Unit,
    onSelectPreset: (String) -> Unit,
    onUpdatePitch: (Float) -> Unit,
    onUpdateFormant: (Float) -> Unit,
    onUpdateCharacterFx: (robot: Float?, monster: Float?, alien: Float?, radio: Float?, distortion: Float?) -> Unit,
    onUpdateSpatialFx: (echo: Float?, echoDelayMs: Float?, reverb: Float?, reverbRoomSize: Float?) -> Unit,
    onToggleNoiseReduction: () -> Unit,
    onToggleVoiceGate: () -> Unit,
    onUpdateVoiceGateThreshold: (Float) -> Unit,
    onUpdateGainAndMix: (inputGain: Float?, outputGain: Float?, wetDryMix: Float?) -> Unit,
    onUpdateEq: (lowDb: Float?, midDb: Float?, highDb: Float?) -> Unit,
    onResetAll: () -> Unit,
    onSaveCustomPreset: (name: String, editingId: String?) -> Unit,
    onDeleteCustomPreset: (String) -> Unit,
    onResetCustomPresets: () -> Unit,
    onSelectOutputDevice: (Int) -> Unit,
    onMicPermissionResult: (granted: Boolean, permanentlyDenied: Boolean) -> Unit,
    onOpenMicSettings: () -> Unit,
    onUpdate10BandEq: (bandIndex: Int, gainDb: Float) -> Unit = { _, _ -> },
    onApply10BandPreset: (gains: List<Float>, label: String) -> Unit = { _, _ -> },
    onUpdateDeEsser: (Float) -> Unit = {},
    onPlaySoundboardClip: (String) -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val activity = remember(context) { context.findVoiceActivity() }
    val accent = LocalTurboAccent.current.accent
    val params = uiState.params
    val engineActive = params.enabled

    var showSavePresetDialog by remember { mutableStateOf(false) }
    var editingPreset by remember { mutableStateOf<VoicePreset?>(null) }
    var presetNameInput by remember { mutableStateOf("") }

    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }

    val micLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val showRationale = activity?.let {
            ActivityCompat.shouldShowRequestPermissionRationale(it, Manifest.permission.RECORD_AUDIO)
        } ?: true
        onMicPermissionResult(granted, !granted && !showRationale)
        if (granted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            runCatching { notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }
        }
    }

    fun requestStartOrToggle() {
        if (!engineActive && !uiState.compatibility.voiceProcessingAvailable &&
            uiState.micStatus == MicrophoneStatus.PERMISSION_REQUIRED
        ) {
            if (micPermanentlyDenied) {
                onOpenMicSettings()
            } else {
                micLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        } else {
            onToggleEngine()
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        val isCompact = maxWidth < 400.dp

        Column(modifier = Modifier.fillMaxSize()) {
            TurboXTopBar(
                title = "TURBO X VOICE CHANGER",
                subtitle = "Real-Time Native PCM DSP Studio",
                compact = isCompact,
                onBack = onBack,
                backTestTag = "voice_changer_back_btn"
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (engineActive) EmeraldBright.copy(alpha = 0.16f)
                            else CyberElevated
                        )
                        .border(
                            1.dp,
                            if (engineActive) EmeraldBright else CyberBorder,
                            RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = uiState.engineStatus.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (engineActive) EmeraldBright else TextSecondary
                    )
                }
            }

            if (statusMessage != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(CyberElevated)
                        .border(1.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = statusMessage,
                        style = MaterialTheme.typography.labelMedium,
                        color = TextPrimary
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Live Waveform, Meters & Telemetry Card
                item(key = "monitor_card") {
                    VoiceStudioCard(
                        title = "LIVE AUDIO MONITOR",
                        accent = if (engineActive) EmeraldBright else accent,
                        modifier = Modifier.widthIn(max = 720.dp)
                    ) {
                        WaveformMonitorCanvas(
                            samples = uiState.monitor.waveformSamples,
                            isActive = engineActive,
                            isMuted = params.muted,
                            accent = if (params.bypassDry) CyberAmber else EmeraldBright
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            LevelMeterBar(
                                label = "INPUT MIC",
                                level = uiState.monitor.inputLevel,
                                color = ElectricCyan,
                                modifier = Modifier.weight(1f)
                            )
                            LevelMeterBar(
                                label = if (params.muted) "MUTED" else "DSP OUTPUT",
                                level = uiState.monitor.outputLevel,
                                color = if (uiState.monitor.clippingDetected) CrimsonTurbo else EmeraldBright,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TelemetryPill(
                                label = "LATENCY",
                                value = if (engineActive) "${uiState.monitor.measuredLatencyMs} ms" else "Idle",
                                color = if (uiState.monitor.measuredLatencyMs > 90) CyberAmber else ElectricCyan,
                                modifier = Modifier.weight(1f)
                            )
                            TelemetryPill(
                                label = "RATE",
                                value = "${uiState.monitor.sampleRateHz / 1000} kHz",
                                color = TextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            TelemetryPill(
                                label = "CLIP / DROP",
                                value = if (uiState.monitor.clippingDetected) "LIMITER" else "${uiState.monitor.underrunCount} drop",
                                color = if (uiState.monitor.clippingDetected) CrimsonTurbo else EmeraldBright,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // 2. Primary Controls + Mic Permission Banner
                item(key = "controls_card") {
                    VoiceStudioCard(
                        title = "ENGINE & TRANSPORT",
                        accent = accent,
                        modifier = Modifier.widthIn(max = 720.dp)
                    ) {
                        if (uiState.micStatus == MicrophoneStatus.PERMISSION_REQUIRED || micPermanentlyDenied) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(CrimsonTurbo.copy(alpha = 0.12f))
                                    .border(1.dp, CrimsonTurbo.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (micPermanentlyDenied) {
                                        "Microphone denied in Android Settings."
                                    } else {
                                        "Microphone access needed for real-time voice capture."
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextPrimary,
                                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                                )
                                TextButton(
                                    onClick = {
                                        if (micPermanentlyDenied) onOpenMicSettings()
                                        else micLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    },
                                    modifier = Modifier.testTag("voice_grant_mic_btn")
                                ) {
                                    Text(if (micPermanentlyDenied) "Settings" else "Grant Mic")
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                        }

                        if (uiState.autoThrottledBySystem) {
                            Text(
                                text = "Thermal/Memory Safety Guard: DSP temporarily paused until device cools.",
                                style = MaterialTheme.typography.labelMedium,
                                color = CyberAmber,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { requestStartOrToggle() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (engineActive) CrimsonTurbo else EmeraldBright,
                                    contentColor = Color(0xFF06090F)
                                ),
                                modifier = Modifier
                                    .weight(1.4f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("voice_power_btn")
                            ) {
                                Icon(
                                    imageVector = if (engineActive) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                    contentDescription = if (engineActive) "Stop Voice Engine" else "Start Voice Engine",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (engineActive) "STOP ENGINE" else "START ENGINE",
                                    fontFamily = RajdhaniFontFamily,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            OutlinedButton(
                                onClick = onToggleMute,
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("voice_mute_btn")
                            ) {
                                Icon(
                                    imageVector = if (params.muted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                                    contentDescription = "Mute Microphone",
                                    tint = if (params.muted) CrimsonTurbo else ElectricCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (params.muted) "MUTED" else "MIC ON",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ActionChipButton(
                                label = if (uiState.livePreviewEnabled) "Preview ON" else "Preview OFF",
                                active = uiState.livePreviewEnabled,
                                icon = if (uiState.livePreviewEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                                activeColor = ElectricCyan,
                                onClick = onToggleLivePreview,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("voice_preview_btn")
                            )
                            ActionChipButton(
                                label = if (params.bypassDry) "Bypass DRY" else "FX Active",
                                active = params.bypassDry,
                                icon = Icons.Rounded.Tune,
                                activeColor = CyberAmber,
                                onClick = onToggleBypassDry,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("voice_bypass_btn")
                            )
                            ActionChipButton(
                                label = "Reset FX",
                                active = false,
                                icon = Icons.Rounded.Refresh,
                                activeColor = accent,
                                onClick = onResetAll,
                                modifier = Modifier
                                    .weight(0.85f)
                                    .testTag("voice_reset_btn")
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Push-To-Talk Control Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(CyberSlate)
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Push-to-Talk Mode",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TextPrimary
                                )
                                Text(
                                    text = if (params.pushToTalkEnabled) "Hold button below to open mic" else "Open mic continuous capture",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                            Switch(
                                checked = params.pushToTalkEnabled,
                                onCheckedChange = { onTogglePushToTalkEnabled() },
                                colors = SwitchDefaults.colors(checkedThumbColor = EmeraldBright),
                                modifier = Modifier.testTag("voice_ptt_toggle")
                            )
                        }

                        if (params.pushToTalkEnabled) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (params.pushToTalkPressed) EmeraldBright.copy(alpha = 0.25f)
                                        else CrimsonTurbo.copy(alpha = 0.16f)
                                    )
                                    .border(
                                        1.dp,
                                        if (params.pushToTalkPressed) EmeraldBright else CrimsonTurbo,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .pointerInput(Unit) {
                                        detectTapGestures(
                                            onPress = {
                                                onPushToTalkPressed(true)
                                                tryAwaitRelease()
                                                onPushToTalkPressed(false)
                                            }
                                        )
                                    }
                                    .testTag("voice_ptt_hold_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (params.pushToTalkPressed) "TRANSMITTING — RELEASE TO MUTE" else "HOLD TO SPEAK (PTT)",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = RajdhaniFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = if (params.pushToTalkPressed) EmeraldBright else TextPrimary
                                )
                            }
                        }

                        if (uiState.feedbackGuardActive) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(CyberAmber.copy(alpha = 0.14f))
                                    .border(1.dp, CyberAmber.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WarningAmber,
                                    contentDescription = "Feedback guard warning",
                                    tint = CyberAmber,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Speaker preview attenuated by anti-feedback guard. Connect a wired/USB headset for full volume.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                }

                // 3. Presets & Custom Preset Vault
                item(key = "presets_card") {
                    VoiceStudioCard(
                        title = "VOICE PRESETS (${presets.size})",
                        accent = ElectricCyan,
                        modifier = Modifier.widthIn(max = 720.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            presets.forEach { preset ->
                                val selected = params.presetId == preset.id
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            if (selected) accent.copy(alpha = 0.22f) else CyberSlate
                                        )
                                        .border(
                                            1.dp,
                                            if (selected) accent else CyberBorder,
                                            RoundedCornerShape(10.dp)
                                        )
                                        .clickable { onSelectPreset(preset.id) }
                                        .padding(horizontal = 12.dp, vertical = 9.dp)
                                        .testTag("voice_preset_${preset.id}")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = preset.name,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontFamily = RajdhaniFontFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = if (selected) accent else TextPrimary
                                        )
                                        if (preset.isCustom) {
                                            Icon(
                                                imageVector = Icons.Rounded.Edit,
                                                contentDescription = "Edit custom preset",
                                                tint = ElectricCyan,
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .size(16.dp)
                                                    .clickable {
                                                        editingPreset = preset
                                                        presetNameInput = preset.name
                                                        showSavePresetDialog = true
                                                    }
                                            )
                                            Icon(
                                                imageVector = Icons.Rounded.Delete,
                                                contentDescription = "Delete custom preset",
                                                tint = CrimsonTurbo,
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .size(16.dp)
                                                    .clickable { onDeleteCustomPreset(preset.id) }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        val activePreset = presets.firstOrNull { it.id == params.presetId }
                        if (activePreset != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = activePreset.description,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    editingPreset = null
                                    presetNameInput = ""
                                    showSavePresetDialog = true
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("voice_save_preset_btn")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Save Custom Preset", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Save Custom")
                            }
                            if (presets.any { it.isCustom }) {
                                OutlinedButton(
                                    onClick = onResetCustomPresets,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("voice_reset_presets_btn")
                                ) {
                                    Text("Clear Custom")
                                }
                            }
                        }

                        if (showSavePresetDialog) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(CyberSlate)
                                    .border(1.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = if (editingPreset != null) "Rename Custom Preset" else "Save Custom Voice Preset",
                                    color = TextPrimary,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = RajdhaniFontFamily,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                OutlinedTextField(
                                    value = presetNameInput,
                                    onValueChange = { presetNameInput = it.take(24) },
                                    label = { Text("Preset Name") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("voice_custom_preset_name_input")
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TextButton(
                                        onClick = { showSavePresetDialog = false },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Text("Cancel")
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Button(
                                        onClick = {
                                            onSaveCustomPreset(presetNameInput, editingPreset?.id)
                                            showSavePresetDialog = false
                                        },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("voice_custom_preset_confirm_btn")
                                    ) {
                                        Text("Save")
                                    }
                                }
                            }
                        }
                    }
                }

                // 4. Pitch, Formant & Character DSP Sliders
                item(key = "dsp_pitch_fx") {
                    VoiceStudioCard(
                        title = "PITCH, FORMANT & CHARACTER FX",
                        accent = accent,
                        modifier = Modifier.widthIn(max = 720.dp)
                    ) {
                        DspSliderRow(
                            label = "Pitch Shift",
                            valueText = String.format(Locale.US, "%+.1f st", params.pitchSemitones),
                            value = params.pitchSemitones,
                            valueRange = -12f..12f,
                            accent = ElectricCyan,
                            testTag = "voice_slider_pitch",
                            onValueChange = onUpdatePitch
                        )
                        DspSliderRow(
                            label = "Formant Shift",
                            valueText = String.format(Locale.US, "%+.2f", params.formantShift),
                            value = params.formantShift,
                            valueRange = -1f..1f,
                            accent = ElectricCyan,
                            testTag = "voice_slider_formant",
                            onValueChange = onUpdateFormant
                        )
                        DspSliderRow(
                            label = "Robot Ring-Mod",
                            valueText = "${(params.robotIntensity * 100).toInt()}%",
                            value = params.robotIntensity,
                            valueRange = 0f..1f,
                            accent = accent,
                            testTag = "voice_slider_robot",
                            onValueChange = { onUpdateCharacterFx(it, null, null, null, null) }
                        )
                        DspSliderRow(
                            label = "Monster Sub-Bass",
                            valueText = "${(params.monsterIntensity * 100).toInt()}%",
                            value = params.monsterIntensity,
                            valueRange = 0f..1f,
                            accent = accent,
                            testTag = "voice_slider_monster",
                            onValueChange = { onUpdateCharacterFx(null, it, null, null, null) }
                        )
                        DspSliderRow(
                            label = "Alien Phaser",
                            valueText = "${(params.alienIntensity * 100).toInt()}%",
                            value = params.alienIntensity,
                            valueRange = 0f..1f,
                            accent = accent,
                            testTag = "voice_slider_alien",
                            onValueChange = { onUpdateCharacterFx(null, null, it, null, null) }
                        )
                        DspSliderRow(
                            label = "Radio Comms",
                            valueText = "${(params.radioIntensity * 100).toInt()}%",
                            value = params.radioIntensity,
                            valueRange = 0f..1f,
                            accent = CyberAmber,
                            testTag = "voice_slider_radio",
                            onValueChange = { onUpdateCharacterFx(null, null, null, it, null) }
                        )
                        DspSliderRow(
                            label = "Drive / Distortion",
                            valueText = "${(params.distortionAmount * 100).toInt()}%",
                            value = params.distortionAmount,
                            valueRange = 0f..1f,
                            accent = CrimsonTurbo,
                            testTag = "voice_slider_distortion",
                            onValueChange = { onUpdateCharacterFx(null, null, null, null, it) }
                        )
                    }
                }

                // 5. Spatial Echo, Reverb & Cleanup EQ
                item(key = "dsp_spatial_cleanup") {
                    VoiceStudioCard(
                        title = "ECHO, REVERB, NOISE & 3-BAND EQ",
                        accent = EmeraldBright,
                        modifier = Modifier.widthIn(max = 720.dp)
                    ) {
                        DspSliderRow(
                            label = "Echo Mix",
                            valueText = "${(params.echoAmount * 100).toInt()}%",
                            value = params.echoAmount,
                            valueRange = 0f..1f,
                            accent = ElectricCyan,
                            testTag = "voice_slider_echo",
                            onValueChange = { onUpdateSpatialFx(it, null, null, null) }
                        )
                        DspSliderRow(
                            label = "Echo Delay",
                            valueText = "${params.echoDelayMs.toInt()} ms",
                            value = params.echoDelayMs,
                            valueRange = 50f..550f,
                            accent = ElectricCyan,
                            testTag = "voice_slider_echo_delay",
                            onValueChange = { onUpdateSpatialFx(null, it, null, null) }
                        )
                        DspSliderRow(
                            label = "Reverb Mix",
                            valueText = "${(params.reverbAmount * 100).toInt()}%",
                            value = params.reverbAmount,
                            valueRange = 0f..1f,
                            accent = EmeraldBright,
                            testTag = "voice_slider_reverb",
                            onValueChange = { onUpdateSpatialFx(null, null, it, null) }
                        )

                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Noise & Fan Reduction", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                                Text("85Hz rumble filter + adaptive floor suppression", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            }
                            Switch(
                                checked = params.noiseReductionEnabled,
                                onCheckedChange = { onToggleNoiseReduction() },
                                modifier = Modifier.testTag("voice_noise_reduction_toggle")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Voice Activity Gate", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                                Text(
                                    text = if (params.voiceGateEnabled) "Open above ${params.voiceGateThresholdDb.toInt()} dB" else "Disabled",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                            Switch(
                                checked = params.voiceGateEnabled,
                                onCheckedChange = { onToggleVoiceGate() },
                                modifier = Modifier.testTag("voice_gate_toggle")
                            )
                        }

                        if (params.voiceGateEnabled) {
                            DspSliderRow(
                                label = "Gate Threshold",
                                valueText = "${params.voiceGateThresholdDb.toInt()} dB",
                                value = params.voiceGateThresholdDb,
                                valueRange = -60f..-18f,
                                accent = CyberAmber,
                                testTag = "voice_slider_gate_thresh",
                                onValueChange = onUpdateVoiceGateThreshold
                            )
                        }

                        DspSliderRow(
                            label = "Input Gain",
                            valueText = String.format(Locale.US, "%.2fx", params.inputGain),
                            value = params.inputGain,
                            valueRange = 0.2f..2.5f,
                            accent = ElectricCyan,
                            testTag = "voice_slider_in_gain",
                            onValueChange = { onUpdateGainAndMix(it, null, null) }
                        )
                        DspSliderRow(
                            label = "Output Gain",
                            valueText = String.format(Locale.US, "%.2fx", params.outputGain),
                            value = params.outputGain,
                            valueRange = 0.1f..2.0f,
                            accent = EmeraldBright,
                            testTag = "voice_slider_out_gain",
                            onValueChange = { onUpdateGainAndMix(null, it, null) }
                        )
                        DspSliderRow(
                            label = "Wet / Dry Mix",
                            valueText = "${(params.wetDryMix * 100).toInt()}%",
                            value = params.wetDryMix,
                            valueRange = 0f..1f,
                            accent = accent,
                            testTag = "voice_slider_wet_dry",
                            onValueChange = { onUpdateGainAndMix(null, null, it) }
                        )
                        DspSliderRow(
                            label = "EQ Low (180Hz)",
                            valueText = String.format(Locale.US, "%+.1f dB", params.eqLowDb),
                            value = params.eqLowDb,
                            valueRange = -12f..12f,
                            accent = CyberAmber,
                            testTag = "voice_slider_eq_low",
                            onValueChange = { onUpdateEq(it, null, null) }
                        )
                        DspSliderRow(
                            label = "EQ Mid (1.2kHz)",
                            valueText = String.format(Locale.US, "%+.1f dB", params.eqMidDb),
                            value = params.eqMidDb,
                            valueRange = -12f..12f,
                            accent = CyberAmber,
                            testTag = "voice_slider_eq_mid",
                            onValueChange = { onUpdateEq(null, it, null) }
                        )
                        DspSliderRow(
                            label = "EQ High (4.5kHz)",
                            valueText = String.format(Locale.US, "%+.1f dB", params.eqHighDb),
                            value = params.eqHighDb,
                            valueRange = -12f..12f,
                            accent = CyberAmber,
                            testTag = "voice_slider_eq_high",
                            onValueChange = { onUpdateEq(null, null, it) }
                        )
                        DspSliderRow(
                            label = "Adaptive De-Esser (${String.format(Locale.US, "-%.1f dB", uiState.monitor.noiseAttenuationDb)})",
                            valueText = "${(params.deEsserAmount * 100).toInt()}%",
                            value = params.deEsserAmount,
                            valueRange = 0f..1f,
                            accent = ElectricCyan,
                            testTag = "voice_slider_deesser",
                            onValueChange = onUpdateDeEsser
                        )
                    }
                }

                // 5B. Update 1.3 #16: 10-Band Voice Studio EQ (31Hz..16kHz)
                item(key = "dsp_10band_eq_studio") {
                    VoiceStudioCard(
                        title = "10-BAND VOICE STUDIO EQ (31Hz – 16kHz)",
                        accent = ElectricCyan,
                        modifier = Modifier.widthIn(max = 720.dp)
                    ) {
                        val bands = if (params.band10EqDb.size == 10) params.band10EqDb else List(10) { 0f }
                        val labels = listOf("31", "62", "125", "250", "500", "1k", "2k", "4k", "8k", "16k")
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                "Flat" to List(10) { 0f },
                                "Warm" to listOf(4f, 3f, 2f, 1f, 0f, -1f, -1.5f, -2f, -2.5f, -3f),
                                "Crisp" to listOf(-2f, -1f, 0f, 0.5f, 1.5f, 2.5f, 3.5f, 4.5f, 3f, 2f),
                                "Comms" to listOf(-8f, -6f, -3f, 2f, 4f, 5f, 4f, -2f, -5f, -8f)
                            ).forEach { (presetLabel, presetGains) ->
                                OutlinedButton(
                                    onClick = { onApply10BandPreset(presetGains, presetLabel) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("voice_10eq_preset_$presetLabel")
                                ) {
                                    Text(presetLabel, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF070C16))
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            val midY = size.height / 2f
                            drawLine(CyberBorder.copy(alpha = 0.5f), Offset(0f, midY), Offset(size.width, midY), 1f)
                            val stepW = size.width / bands.size
                            bands.forEachIndexed { idx, g ->
                                val hNorm = (g / 12f).coerceIn(-1f, 1f)
                                val x = idx * stepW + stepW / 2f
                                val y = midY - hNorm * (size.height * 0.44f)
                                drawCircle(color = if (g >= 0f) ElectricCyan else CyberAmber, radius = 3.5.dp.toPx(), center = Offset(x, y))
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            bands.forEachIndexed { idx, gDb ->
                                Column(
                                    modifier = Modifier
                                        .width(96.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(CyberSlate)
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "${labels[idx]}: ${String.format(Locale.US, "%+.0f", gDb)}dB",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (abs(gDb) > 0.2f) ElectricCyan else TextSecondary
                                    )
                                    Slider(
                                        value = gDb,
                                        onValueChange = { onUpdate10BandEq(idx, it) },
                                        valueRange = -12f..12f,
                                        colors = SliderDefaults.colors(thumbColor = ElectricCyan, activeTrackColor = ElectricCyan),
                                        modifier = Modifier.testTag("voice_10eq_slider_$idx")
                                    )
                                }
                            }
                        }
                    }
                }

                // 5C. Update 1.3 #17: In-Game Quick Soundboard SFX Deck
                item(key = "voice_soundboard_deck") {
                    VoiceStudioCard(
                        title = "IN-GAME SOUNDBOARD SFX DECK (#17)",
                        accent = CyberAmber,
                        modifier = Modifier.widthIn(max = 720.dp)
                    ) {
                        Text(
                            text = "Trigger real-time synthesized tactical SFX clips directly during squad comms.",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SoundboardCatalog.clips.forEach { clip ->
                                val cColor = Color(clip.accentHex)
                                Column(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .width(88.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(cColor.copy(alpha = 0.14f))
                                        .border(1.dp, cColor.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                                        .clickable { onPlaySoundboardClip(clip.id) }
                                        .padding(vertical = 10.dp, horizontal = 6.dp)
                                        .testTag("soundboard_clip_${clip.id}"),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = clip.badge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = cColor
                                    )
                                    Text(
                                        text = clip.label,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = RajdhaniFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = TextPrimary,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                // 6. Output Device Routing & Honest Game Audio Compatibility Card
                item(key = "routing_compatibility") {
                    VoiceStudioCard(
                        title = "AUDIO ROUTING & GAME COMPATIBILITY",
                        accent = CyberAmber,
                        modifier = Modifier.widthIn(max = 720.dp)
                    ) {
                        Text(
                            text = "Active Route: ${uiState.compatibility.activeRouteLabel}",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (uiState.compatibility.headsetRecommendedWarning) CyberAmber else EmeraldBright
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            uiState.availableOutputDevices.forEach { dev ->
                                val isSelected = uiState.activeOutputDevice.id == dev.id &&
                                    uiState.activeOutputDevice.routeType == dev.routeType
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isSelected) ElectricCyan.copy(alpha = 0.2f) else CyberSlate)
                                        .border(
                                            1.dp,
                                            if (isSelected) ElectricCyan else CyberBorder,
                                            RoundedCornerShape(10.dp)
                                        )
                                        .clickable { onSelectOutputDevice(dev.id) }
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = if (dev.isHeadsetOrExternal) Icons.Rounded.Headphones else Icons.Rounded.Speaker,
                                        contentDescription = dev.name,
                                        tint = if (isSelected) ElectricCyan else TextSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = dev.name,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isSelected) TextPrimary else TextSecondary
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        val compat = uiState.compatibility
                        CompatibilityStatusRow(
                            label = "On-Device PCM DSP",
                            statusText = if (compat.voiceProcessingAvailable) "Voice Processing Ready" else "Device Compatibility Limited",
                            ok = compat.voiceProcessingAvailable
                        )
                        CompatibilityStatusRow(
                            label = "Live Monitoring",
                            statusText = if (compat.liveMonitoringAvailable) "Live Preview Ready" else "Live Monitoring Unavailable",
                            ok = compat.liveMonitoringAvailable
                        )
                        CompatibilityStatusRow(
                            label = "External Headset Route",
                            statusText = if (compat.supportedExternalAudioRouting) "Headset/USB/BT Available" else "External Routing Not Available",
                            ok = compat.supportedExternalAudioRouting
                        )
                        CompatibilityStatusRow(
                            label = "Third-Party Game Mic Injection",
                            statusText = if (compat.inGameMicReplacementSupported) "Official SDK Active" else CompatibilitySummaryStatus.GAME_VOICE_INTEGRATION_UNSUPPORTED.label,
                            ok = compat.inGameMicReplacementSupported
                        )

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = compat.honestLimitationSummary,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VoiceStudioCard(
    title: String,
    accent: Color,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val shape = CutCornerShape(topStart = 12.dp, bottomEnd = 12.dp, topEnd = 6.dp, bottomStart = 6.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MidnightSurface)
            .border(1.dp, accent.copy(alpha = 0.45f), shape)
            .padding(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.GraphicEq,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                ),
                color = accent
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        content()
    }
}

@Composable
private fun WaveformMonitorCanvas(
    samples: List<Float>,
    isActive: Boolean,
    isMuted: Boolean,
    accent: Color
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(68.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF070A12))
            .border(1.dp, CyberBorder, RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val midY = size.height / 2f
            drawLine(
                color = Color(0xFF1E293B),
                start = Offset(0f, midY),
                end = Offset(size.width, midY),
                strokeWidth = 1.5f
            )
            val count = samples.size.coerceAtLeast(1)
            val barStep = size.width / count
            val barColor = when {
                isMuted -> CrimsonTurbo.copy(alpha = 0.45f)
                isActive -> accent
                else -> TextMuted
            }
            for (i in 0 until count) {
                val amp = abs(samples.getOrElse(i) { 0f }).coerceIn(0.03f, 1f)
                val halfBar = amp * (size.height * 0.46f)
                val x = i * barStep + barStep * 0.5f
                drawLine(
                    color = barColor,
                    start = Offset(x, midY - halfBar),
                    end = Offset(x, midY + halfBar),
                    strokeWidth = (barStep * 0.55f).coerceAtLeast(2f)
                )
            }
        }
    }
}

@Composable
private fun LevelMeterBar(
    label: String,
    level: Float,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Text("${(level.coerceIn(0f, 1f) * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = color)
        }
        LinearProgressIndicator(
            progress = { level.coerceIn(0f, 1f) },
            color = color,
            trackColor = CyberSlate,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
        )
    }
}

@Composable
private fun TelemetryPill(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(CyberSlate)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary, maxLines = 1)
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = RajdhaniFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ActionChipButton(
    label: String,
    active: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    activeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .background(if (active) activeColor.copy(alpha = 0.2f) else CyberSlate)
            .border(1.dp, if (active) activeColor else CyberBorder, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (active) activeColor else TextSecondary,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = if (active) activeColor else TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DspSliderRow(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    accent: Color,
    testTag: String,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = accent
            )
        }
        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
                inactiveTrackColor = CyberSlate
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag)
        )
    }
}

@Composable
private fun CompatibilityStatusRow(
    label: String,
    statusText: String,
    ok: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = if (ok) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = if (ok) EmeraldBright else CyberAmber,
                modifier = Modifier.size(16.dp)
            )
            Text(label, style = MaterialTheme.typography.labelMedium, color = TextPrimary)
        }
        Text(
            text = statusText,
            style = MaterialTheme.typography.labelSmall,
            color = if (ok) EmeraldBright else CyberAmber,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private tailrec fun Context.findVoiceActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findVoiceActivity()
    else -> null
}
