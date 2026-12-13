package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.PhoneDisabled
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AudioFxEngineStatus
import com.example.data.EqPreset
import com.example.data.GameTurboSettings
import com.example.data.ScreenColorMode
import com.example.ui.theme.RajdhaniFontFamily

internal enum class ModeBActiveSheet {
    NONE,
    AUDIO_PRO,
    COLOR_FX,
    NO_CALLS_DND,
    FIX_120HZ
}

@Composable
internal fun ModeBTouchLockBadge(
    onUnlock: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .testTag("overlay_touch_lock_unlock")
            .clip(RoundedCornerShape(999.dp))
            .background(ModeBColors.Background.copy(alpha = 0.90f))
            .border(1.2.dp, ModeBColors.SecondaryBlue, RoundedCornerShape(999.dp))
            .clickable { onUnlock() }
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.LockOpen,
            contentDescription = "Unlock Touch Guard",
            tint = ModeBColors.SecondaryBlue,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = "TOUCH GUARD ON • TAP TO UNLOCK",
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = RajdhaniFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 9.5.sp
            ),
            color = ModeBColors.TextPrimary
        )
    }
}

@Composable
internal fun ModeBAudioProSheet(
    settings: GameTurboSettings,
    audioFxStatus: AudioFxEngineStatus,
    callbacks: OverlayCallbacks,
    onDismiss: () -> Unit
) {
    val shape = CutCornerShape(topStart = 14.dp, bottomEnd = 14.dp, topEnd = 6.dp, bottomStart = 6.dp)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("modeb_audio_pro_sheet")
            .background(Color.Black.copy(alpha = 0.56f))
            .safeDrawingPadding()
            .padding(14.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .heightIn(max = 320.dp)
                .clip(shape)
                .background(ModeBColors.PanelBackground)
                .border(1.3.dp, ModeBColors.PrimaryRed, shape)
                .padding(14.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = ModeBColors.PrimaryRed, modifier = Modifier.size(18.dp))
                    Text(
                        text = "AUDIO PRO • ${audioFxStatus.engineType}",
                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold),
                        color = ModeBColors.TextPrimary
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_audio_pro_sheet")) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close Audio Pro", tint = ModeBColors.TextPrimary)
                }
            }

            Text(
                text = "Non-root Android Equalizer & LoudnessEnhancer apply to Turbo X session; external games vary by OS audio policy.",
                style = MaterialTheme.typography.labelSmall,
                color = ModeBColors.TextSecondary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                EqPreset.entries.forEach { preset ->
                    val selected = settings.eqPreset == preset
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("audio_preset_${preset.name}")
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) ModeBColors.PrimaryRed.copy(alpha = 0.24f) else ModeBColors.CardBackground)
                            .border(1.dp, if (selected) ModeBColors.PrimaryRed else ModeBColors.SubtleBorder, RoundedCornerShape(8.dp))
                            .clickable {
                                callbacks.onApplyAudioPro(
                                    preset != EqPreset.OFF,
                                    preset,
                                    settings.footstepsBoostDb,
                                    settings.audioLimiterEnabled
                                )
                            }
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = preset.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                            color = if (selected) ModeBColors.TextPrimary else ModeBColors.TextSecondary,
                            maxLines = 1
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = callbacks.onPlayAudioTestTone,
                    colors = ButtonDefaults.buttonColors(containerColor = ModeBColors.PrimaryRed),
                    modifier = Modifier.weight(1f).testTag("audio_pro_test_tone")
                ) {
                    Text("Test Tone", fontSize = 11.sp)
                }
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        callbacks.onOpenSoundSettings()
                    },
                    modifier = Modifier.weight(1f).testTag("audio_pro_sound_settings")
                ) {
                    Text("Sound Settings", fontSize = 11.sp, color = ModeBColors.TextPrimary)
                }
            }
        }
    }
}

@Composable
internal fun ModeBColorFxSheet(
    settings: GameTurboSettings,
    callbacks: OverlayCallbacks,
    onDismiss: () -> Unit
) {
    val shape = CutCornerShape(topStart = 14.dp, bottomEnd = 14.dp, topEnd = 6.dp, bottomStart = 6.dp)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("modeb_color_fx_sheet")
            .background(Color.Black.copy(alpha = 0.56f))
            .safeDrawingPadding()
            .padding(14.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .heightIn(max = 310.dp)
                .clip(shape)
                .background(ModeBColors.PanelBackground)
                .border(1.3.dp, ModeBColors.SecondaryBlue, shape)
                .padding(14.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.ColorLens, contentDescription = null, tint = ModeBColors.SecondaryBlue, modifier = Modifier.size(18.dp))
                    Text(
                        text = "COLOR FX • OVERLAY FILTER",
                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold),
                        color = ModeBColors.TextPrimary
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_color_fx_sheet")) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close Color FX", tint = ModeBColors.TextPrimary)
                }
            }

            Text(
                text = "Applies a non-root visual overlay tint only. Hardware panel color calibration & Night Light live in System Display Settings.",
                style = MaterialTheme.typography.labelSmall,
                color = ModeBColors.TextSecondary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ScreenColorMode.entries.forEach { mode ->
                    val selected = settings.screenColorMode == mode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("color_fx_mode_${mode.name}")
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) ModeBColors.SecondaryBlue.copy(alpha = 0.24f) else ModeBColors.CardBackground)
                            .border(1.dp, if (selected) ModeBColors.SecondaryBlue else ModeBColors.SubtleBorder, RoundedCornerShape(8.dp))
                            .clickable {
                                if (settings.screenColorMode != mode) {
                                    // Cycle until mode matches or call directly via cycle until reached
                                    val steps = (mode.ordinal - settings.screenColorMode.ordinal + ScreenColorMode.entries.size) % ScreenColorMode.entries.size
                                    repeat(steps) { callbacks.onCycleScreenColor() }
                                }
                            }
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                            color = if (selected) ModeBColors.TextPrimary else ModeBColors.TextSecondary,
                            maxLines = 1
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = callbacks.onCycleScreenColor,
                    colors = ButtonDefaults.buttonColors(containerColor = ModeBColors.SecondaryBlue),
                    modifier = Modifier.weight(1f).testTag("color_fx_cycle_btn")
                ) {
                    Text("Cycle Filter", fontSize = 11.sp, color = Color.Black)
                }
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        callbacks.onOpenDisplaySettings()
                    },
                    modifier = Modifier.weight(1f).testTag("color_fx_display_settings")
                ) {
                    Text("Display Settings", fontSize = 11.sp, color = ModeBColors.TextPrimary)
                }
            }
        }
    }
}

@Composable
internal fun ModeBNoCallsSheet(
    settings: GameTurboSettings,
    callbacks: OverlayCallbacks,
    onDismiss: () -> Unit
) {
    val shape = CutCornerShape(topStart = 14.dp, bottomEnd = 14.dp, topEnd = 6.dp, bottomStart = 6.dp)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("modeb_no_calls_sheet")
            .background(Color.Black.copy(alpha = 0.56f))
            .safeDrawingPadding()
            .padding(14.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .clip(shape)
                .background(ModeBColors.PanelBackground)
                .border(1.3.dp, ModeBColors.PrimaryRed, shape)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.PhoneDisabled, contentDescription = null, tint = ModeBColors.PrimaryRed, modifier = Modifier.size(18.dp))
                    Text(
                        text = "NO CALLS / DO NOT DISTURB",
                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold),
                        color = ModeBColors.TextPrimary
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_no_calls_sheet")) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close No Calls sheet", tint = ModeBColors.TextPrimary)
                }
            }

            Text(
                text = "Uses Android Do Not Disturb (ACCESS_NOTIFICATION_POLICY) to silence ringtones and call/message alerts during play. Rejecting carrier/VoIP calls requires the default Dialer role.",
                style = MaterialTheme.typography.labelSmall,
                color = ModeBColors.TextSecondary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        callbacks.onToggleDnd()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (settings.dndMode) ModeBColors.SecondaryBlue else ModeBColors.PrimaryRed
                    ),
                    modifier = Modifier.weight(1f).testTag("no_calls_toggle_dnd_btn")
                ) {
                    Text(
                        text = if (settings.dndMode) "Disable DND Alerts" else "Enable DND Silence",
                        fontSize = 11.sp,
                        color = if (settings.dndMode) Color.Black else Color.White
                    )
                }
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        callbacks.onOpenSoundSettings()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Sound & DND", fontSize = 11.sp, color = ModeBColors.TextPrimary)
                }
            }
        }
    }
}
