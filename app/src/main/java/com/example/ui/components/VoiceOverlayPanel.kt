package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CrimsonTurbo
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.voice.model.MicrophoneStatus
import com.example.voice.model.VoiceEngineUiState
import com.example.voice.preset.VoicePreset
import java.util.Locale

/**
 * Compact ROG-themed inline Voice Changer drawer inside Update11TacticalDockOverlay.
 * Implements user-selected overlay features 1, 2, 3, 4, 5, 6, 7, 9, and 10 cleanly
 * without full-screen blocking modals.
 */
@Composable
internal fun VoiceOverlayPanel(
    voiceState: VoiceEngineUiState,
    presets: List<VoicePreset>,
    callbacks: OverlayCallbacks
) {
    val params = voiceState.params
    val active = params.enabled

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("overlay_voice_drawer")
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF0E111B))
            .border(0.9.dp, ElectricCyan.copy(alpha = 0.52f), RoundedCornerShape(10.dp))
            .padding(6.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        // Header + Feature #4 (Power, Quick Mute, Bypass) + Feature #5 (Live Preview) + Feature #10 (Open Studio)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            VoiceOverlayMiniChip(
                label = if (active) "VOICE ON" else "START FX",
                icon = if (active) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                active = active,
                accentColor = if (active) CrimsonTurbo else EmeraldBright,
                testTag = "overlay_voice_power_btn",
                onClick = callbacks.onToggleVoiceEngine
            )
            VoiceOverlayMiniChip(
                label = if (params.muted) "MUTED" else "MIC",
                icon = if (params.muted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                active = params.muted,
                accentColor = CrimsonTurbo,
                testTag = "overlay_voice_mute_btn",
                onClick = callbacks.onToggleVoiceMute
            )
            VoiceOverlayMiniChip(
                label = if (params.bypassDry) "DRY" else "FX",
                icon = Icons.Rounded.Tune,
                active = params.bypassDry,
                accentColor = CyberAmber,
                testTag = "overlay_voice_bypass_btn",
                onClick = callbacks.onToggleVoiceBypassDry
            )
            VoiceOverlayMiniChip(
                label = if (voiceState.livePreviewEnabled) "Preview ON" else "Preview",
                icon = if (voiceState.livePreviewEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                active = voiceState.livePreviewEnabled,
                accentColor = ElectricCyan,
                testTag = "overlay_voice_preview_btn",
                onClick = callbacks.onToggleVoiceLivePreview
            )
            VoiceOverlayMiniChip(
                label = if (params.noiseReductionEnabled) "NR ON" else "NR OFF",
                icon = Icons.Rounded.GraphicEq,
                active = params.noiseReductionEnabled,
                accentColor = EmeraldBright,
                testTag = "overlay_voice_nr_btn",
                onClick = callbacks.onToggleVoiceNoiseReduction
            )
            VoiceOverlayMiniChip(
                label = if (params.pushToTalkEnabled) "PTT ON" else "PTT",
                icon = Icons.Rounded.Mic,
                active = params.pushToTalkEnabled,
                accentColor = ElectricCyan,
                testTag = "overlay_voice_ptt_toggle",
                onClick = callbacks.onToggleVoicePttEnabled
            )
            VoiceOverlayMiniChip(
                label = "Studio",
                icon = Icons.Rounded.OpenInNew,
                active = false,
                accentColor = ElectricCyan,
                testTag = "overlay_voice_studio_btn",
                onClick = callbacks.onOpenVoiceStudio
            )
        }

        // Feature #7: Compact Mini Push-to-Talk Hold capsule when PTT enabled
        if (params.pushToTalkEnabled) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (params.pushToTalkPressed) EmeraldBright.copy(alpha = 0.25f) else CrimsonTurbo.copy(alpha = 0.16f))
                    .border(1.dp, if (params.pushToTalkPressed) EmeraldBright else CrimsonTurbo, RoundedCornerShape(8.dp))
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onPress = {
                                callbacks.onVoicePttPressed(true)
                                tryAwaitRelease()
                                callbacks.onVoicePttPressed(false)
                            }
                        )
                    }
                    .testTag("overlay_voice_ptt_hold"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (params.pushToTalkPressed) "PTT LIVE — RELEASE TO MUTE" else "HOLD TO TALK (PTT)",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.5.sp
                    ),
                    color = if (params.pushToTalkPressed) EmeraldBright else Color.White
                )
            }
        }

        // Feature #1 & #10: 1-Tap Quick Preset Bar (Built-in + Saved Custom Presets)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            presets.forEach { preset ->
                val selected = params.presetId == preset.id
                Box(
                    modifier = Modifier
                        .testTag("overlay_voice_preset_${preset.id}")
                        .clip(RoundedCornerShape(7.dp))
                        .background(if (selected) ElectricCyan.copy(alpha = 0.22f) else Color(0xFF161A26))
                        .border(
                            0.8.dp,
                            if (selected) ElectricCyan else CyberBorder.copy(alpha = 0.6f),
                            RoundedCornerShape(7.dp)
                        )
                        .clickable { callbacks.onSelectVoicePreset(preset.id) }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (preset.isCustom) "* ${preset.shortLabel}" else preset.shortLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.5.sp
                        ),
                        color = if (selected) ElectricCyan else TextPrimary,
                        maxLines = 1
                    )
                }
            }
        }

        // Feature #2 & #3: Compact Real DSP Micro-Sliders (Pitch, Formant, Echo, Reverb)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OverlayVoiceMiniSlider(
                label = "Pitch",
                valueText = String.format(Locale.US, "%+.0fst", params.pitchSemitones),
                value = params.pitchSemitones,
                range = -12f..12f,
                accent = ElectricCyan,
                testTag = "overlay_voice_pitch_slider",
                modifier = Modifier.weight(1f),
                onValueChange = callbacks.onUpdateVoicePitch
            )
            OverlayVoiceMiniSlider(
                label = "Formant",
                valueText = String.format(Locale.US, "%+.1f", params.formantShift),
                value = params.formantShift,
                range = -1f..1f,
                accent = ElectricCyan,
                testTag = "overlay_voice_formant_slider",
                modifier = Modifier.weight(1f),
                onValueChange = callbacks.onUpdateVoiceFormant
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OverlayVoiceMiniSlider(
                label = "Echo FX",
                valueText = "${(params.echoAmount * 100).toInt()}%",
                value = params.echoAmount,
                range = 0f..1f,
                accent = EmeraldBright,
                testTag = "overlay_voice_echo_slider",
                modifier = Modifier.weight(1f),
                onValueChange = callbacks.onUpdateVoiceEcho
            )
            OverlayVoiceMiniSlider(
                label = "Reverb",
                valueText = "${(params.reverbAmount * 100).toInt()}%",
                value = params.reverbAmount,
                range = 0f..1f,
                accent = CyberAmber,
                testTag = "overlay_voice_reverb_slider",
                modifier = Modifier.weight(1f),
                onValueChange = callbacks.onUpdateVoiceReverb
            )
        }

        // #17 In-Game Soundboard Quick SFX Trigger Strip
        OverlaySoundboardStrip(
            onPlayClip = callbacks.onPlaySoundboardClip
        )

        // Feature #5, #6, #9, #10 & #19: Honest Route + Anti-Feedback + Anti-Clip + De-Esser Attenuation
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(7.dp))
                .background(Color(0xFF131722))
                .padding(horizontal = 6.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = when {
                        voiceState.micStatus == MicrophoneStatus.PERMISSION_REQUIRED -> Icons.Rounded.WarningAmber
                        voiceState.feedbackGuardActive -> Icons.Rounded.WarningAmber
                        voiceState.compatibility.supportedExternalAudioRouting -> Icons.Rounded.Headphones
                        else -> Icons.Rounded.VerifiedUser
                    },
                    contentDescription = null,
                    tint = when {
                        voiceState.micStatus == MicrophoneStatus.PERMISSION_REQUIRED -> CrimsonTurbo
                        voiceState.feedbackGuardActive || voiceState.compatibility.bluetoothLatencyWarning -> CyberAmber
                        else -> EmeraldBright
                    },
                    modifier = Modifier.size(12.dp)
                )
                val statusSummary = when {
                    voiceState.autoThrottledBySystem -> "Thermal Safe Pause • Protecting FPS"
                    voiceState.micStatus == MicrophoneStatus.PERMISSION_REQUIRED -> "Tap Studio to grant Mic permission"
                    voiceState.feedbackGuardActive -> "Speaker Guard Active • Connect Headset"
                    else -> "${voiceState.compatibility.activeRouteLabel} • NR -${voiceState.monitor.noiseAttenuationDb}dB"
                }
                Text(
                    text = statusSummary,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val deEsserActive = params.deEsserAmount > 0.05f
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(5.dp))
                        .background(if (deEsserActive) ElectricCyan.copy(alpha = 0.2f) else Color(0xFF1A1E2B))
                        .clickable {
                            callbacks.onUpdateVoiceDeEsser(if (deEsserActive) 0f else 0.5f)
                        }
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                        .testTag("overlay_voice_deesser_btn")
                ) {
                    Text(
                        text = if (deEsserActive) "De-Ess ON" else "De-Ess",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 8.sp
                        ),
                        color = if (deEsserActive) ElectricCyan else TextSecondary
                    )
                }
                if (voiceState.monitor.clippingDetected) {
                    Text(
                        text = "CLIP GUARD",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 8.sp
                        ),
                        color = CyberAmber
                    )
                }
            }
        }
    }
}

@Composable
private fun VoiceOverlayMiniChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    active: Boolean,
    accentColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .testTag(testTag)
            .clip(RoundedCornerShape(7.dp))
            .background(if (active) accentColor.copy(alpha = 0.22f) else Color(0xFF161A26))
            .border(0.8.dp, if (active) accentColor else CyberBorder.copy(alpha = 0.65f), RoundedCornerShape(7.dp))
            .clickable { onClick() }
            .padding(horizontal = 7.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (active) accentColor else TextSecondary,
            modifier = Modifier.size(11.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = RajdhaniFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 8.5.sp
            ),
            color = if (active) Color.White else TextPrimary,
            maxLines = 1
        )
    }
}

@Composable
private fun OverlayVoiceMiniSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    accent: Color,
    testTag: String,
    modifier: Modifier = Modifier,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp), color = TextSecondary)
            Text(valueText, style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp, fontWeight = FontWeight.Bold), color = accent)
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
                inactiveTrackColor = Color(0xFF1B2030)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(22.dp)
                .testTag(testTag)
        )
    }
}
