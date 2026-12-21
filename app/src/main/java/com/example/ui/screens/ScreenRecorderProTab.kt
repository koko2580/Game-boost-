package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FiberManualRecord
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameTurboSettings
import com.example.data.RecorderBitrate
import com.example.data.RecorderCountdown
import com.example.data.RecorderFps
import com.example.data.RecorderOrientationLock
import com.example.data.RecorderQuality
import com.example.data.RecorderSupportBadge
import com.example.data.RecorderVideoCodec
import com.example.data.SavedRecordingItem
import com.example.data.ScreenRecorderProUtils
import com.example.data.ScreenRecorderUiState
import com.example.ui.components.CyberToggleSwitch
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonTurbo
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberElevated
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

data class ScreenRecorderProActions(
    val onUpdateConfig: (RecorderQuality?, RecorderFps?, RecorderBitrate?) -> Unit,
    val onUpdateCodec: (RecorderVideoCodec) -> Unit = {},
    val onUpdateOrientation: (RecorderOrientationLock) -> Unit = {},
    val onUpdateCountdown: (RecorderCountdown) -> Unit = {},
    val onToggleFloatingPill: (Boolean) -> Unit = {},
    val onToggleRecording: () -> Unit,
    val onTogglePauseResume: () -> Unit = {},
    val onAddBookmark: () -> Unit = {},
    val onOpenGallery: () -> Unit = {},
    val onRefreshRecordings: () -> Unit = {},
    val onPlayRecording: (SavedRecordingItem) -> Unit = {},
    val onShareRecording: (SavedRecordingItem) -> Unit = {},
    val onRenameRecording: (SavedRecordingItem, String) -> Unit = { _, _ -> },
    val onDeleteRecording: (SavedRecordingItem) -> Unit = {}
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScreenRecorderProTab(
    settings: GameTurboSettings,
    recorderState: ScreenRecorderUiState,
    recordings: List<SavedRecordingItem>,
    actions: ScreenRecorderProActions,
    supportProbe: ((RecorderQuality, Int, RecorderOrientationLock, RecorderVideoCodec) -> RecorderSupportBadge)? = null
) {
    val context = LocalContext.current
    val hevcSupported by produceState(initialValue = false, key1 = supportProbe) {
        value = if (supportProbe != null) {
            ScreenRecorderProUtils.isHevcEncoderSupported()
        } else {
            withContext(Dispatchers.Default) {
                ScreenRecorderProUtils.isHevcEncoderSupported()
            }
        }
    }
    val (displayW, displayH) = remember(context) {
        val dm = context.resources.displayMetrics
        dm.widthPixels.coerceAtLeast(720) to dm.heightPixels.coerceAtLeast(720)
    }
    val syncQualityBadges = remember(
        displayW,
        displayH,
        settings.v14RecorderFps,
        settings.v14RecorderOrientation,
        settings.v14RecorderCodec,
        supportProbe
    ) {
        if (supportProbe == null) {
            null
        } else {
            RecorderQuality.entries.associateWith { q ->
                supportProbe.invoke(q, settings.v14RecorderFps.fps, settings.v14RecorderOrientation, settings.v14RecorderCodec)
            }
        }
    }
    val asyncQualityBadges by produceState(
        initialValue = emptyMap<RecorderQuality, RecorderSupportBadge>(),
        displayW,
        displayH,
        settings.v14RecorderFps,
        settings.v14RecorderOrientation,
        settings.v14RecorderCodec,
        supportProbe
    ) {
        if (supportProbe != null) {
            value = emptyMap()
            return@produceState
        }
        value = withContext(Dispatchers.Default) {
            RecorderQuality.entries.associateWith { q ->
                ScreenRecorderProUtils.probeQualitySupport(
                    rawWidth = displayW,
                    rawHeight = displayH,
                    quality = q,
                    fps = settings.v14RecorderFps.fps,
                    orientation = settings.v14RecorderOrientation,
                    preferredCodec = settings.v14RecorderCodec
                )
            }
        }
    }
    val qualityBadges = syncQualityBadges ?: asyncQualityBadges

    val syncFpsBadges = remember(
        displayW,
        displayH,
        settings.v14RecorderQuality,
        settings.v14RecorderOrientation,
        settings.v14RecorderCodec,
        supportProbe
    ) {
        if (supportProbe == null) {
            null
        } else {
            RecorderFps.entries.associateWith { f ->
                supportProbe.invoke(settings.v14RecorderQuality, f.fps, settings.v14RecorderOrientation, settings.v14RecorderCodec)
            }
        }
    }
    val asyncFpsBadges by produceState(
        initialValue = emptyMap<RecorderFps, RecorderSupportBadge>(),
        displayW,
        displayH,
        settings.v14RecorderQuality,
        settings.v14RecorderOrientation,
        settings.v14RecorderCodec,
        supportProbe
    ) {
        if (supportProbe != null) {
            value = emptyMap()
            return@produceState
        }
        value = withContext(Dispatchers.Default) {
            RecorderFps.entries.associateWith { f ->
                ScreenRecorderProUtils.probeQualitySupport(
                    rawWidth = displayW,
                    rawHeight = displayH,
                    quality = settings.v14RecorderQuality,
                    fps = f.fps,
                    orientation = settings.v14RecorderOrientation,
                    preferredCodec = settings.v14RecorderCodec
                )
            }
        }
    }
    val fpsBadges = syncFpsBadges ?: asyncFpsBadges
    val recommendedMbps = remember(settings.v14RecorderQuality, settings.v14RecorderFps) {
        (ScreenRecorderProUtils.recommendedBitrateBps(
            settings.v14RecorderQuality,
            settings.v14RecorderFps.fps
        ) / 1_000_000).coerceAtLeast(4)
    }
    var renameTarget by remember { mutableStateOf<SavedRecordingItem?>(null) }
    var renameText by remember { mutableStateOf("") }
    var deleteTarget by remember { mutableStateOf<SavedRecordingItem?>(null) }

    val isCountingDown = recorderState.countdownSeconds > 0
    val isBusy = recorderState.isRecording || isCountingDown
    val selectedQualityBadge = qualityBadges[settings.v14RecorderQuality]
    val selectedConfigRestricted = (ScreenRecorderProUtils.isHighRes(settings.v14RecorderQuality) || settings.v14RecorderFps.fps > 60)
    val selectedConfigUnsupported = !isBusy && selectedConfigRestricted && (selectedQualityBadge?.supported != true)

    StudioCard(
        title = when {
            isCountingDown -> "COUNTDOWN STARTING"
            recorderState.isRecording && recorderState.isPaused -> "RECORDING PAUSED"
            recorderState.isRecording -> "RECORDING LIVE"
            else -> "PRO NO-ROOT SCREEN RECORDER"
        },
        accent = when {
            isCountingDown -> CyberAmber
            recorderState.isPaused -> ElectricCyan
            recorderState.isRecording -> CrimsonBright
            else -> ElectricCyan
        }
    ) {
        Text(
            text = "Video-only hardware MP4 recorder via MediaProjection. Supports Pause/Resume, Countdown, Floating Pill, Orientation Lock, H.264/HEVC, Highlight Marks & Rich Notifications. NO Root, NO Shizuku, NO microphone, NO storage permission.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isCountingDown -> CyberAmber
                                recorderState.isPaused -> ElectricCyan
                                recorderState.isRecording -> CrimsonTurbo
                                else -> TextMuted
                            }
                        )
                )
                Text(
                    text = when {
                        isCountingDown -> "STARTS IN ${recorderState.countdownSeconds}s"
                        recorderState.isPaused -> "PAUSED ${recorderState.formattedDuration()}"
                        recorderState.isRecording -> "REC ${recorderState.formattedDuration()}"
                        else -> "READY TO RECORD"
                    },
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = when {
                        isCountingDown -> CyberAmber
                        recorderState.isPaused -> ElectricCyan
                        recorderState.isRecording -> CrimsonBright
                        else -> TextPrimary
                    }
                )
            }
            Text(
                text = if (recorderState.isRecording) {
                    "${recorderState.activeQualityLabel} • ${recorderState.activeFps} FPS • ${recorderState.activeCodecLabel}"
                } else {
                    "${settings.v14RecorderQuality.label} • ${settings.v14RecorderFps.label} • ${settings.v14RecorderCodec.label}"
                },
                style = MaterialTheme.typography.labelSmall,
                color = ElectricCyan,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (recorderState.isRecording && recorderState.bookmarksSec.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                recorderState.bookmarksSec.forEach { sec ->
                    Text(
                        text = "★ ${ScreenRecorderProUtils.formatElapsed(sec)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = CyberAmber,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(CyberAmber.copy(alpha = 0.14f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }

        recorderState.lastSavedPath?.let { path ->
            Text(
                text = "Last saved: $path",
                style = MaterialTheme.typography.labelSmall,
                color = EmeraldBright,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        recorderState.lastError?.let { err ->
            Text(
                text = "Notice: $err",
                style = MaterialTheme.typography.labelSmall,
                color = CyberAmber
            )
        }

        if (selectedConfigUnsupported) {
            Text(
                text = if (selectedQualityBadge?.requiresHevc == true) {
                    "${settings.v14RecorderQuality.label} ${settings.v14RecorderFps.label} requires H.265 (HEVC) on this device."
                } else {
                    "${settings.v14RecorderQuality.label} ${settings.v14RecorderFps.label} is not supported by this device's hardware encoder."
                },
                style = MaterialTheme.typography.labelSmall,
                color = CyberAmber
            )
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = actions.onToggleRecording,
                enabled = isBusy || !selectedConfigUnsupported,
                modifier = Modifier
                    .weight(1f)
                    .testTag("v14_recorder_toggle_btn"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isBusy) CrimsonTurbo else EmeraldBright,
                    contentColor = if (isBusy) Color.White else ObsidianVoid
                )
            ) {
                Icon(
                    imageVector = if (isBusy) Icons.Rounded.Stop else Icons.Rounded.FiberManualRecord,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = when {
                        isCountingDown -> "Cancel"
                        recorderState.isRecording -> "Stop & Save"
                        else -> "Start Recording"
                    },
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
            OutlinedButton(
                onClick = actions.onOpenGallery,
                modifier = Modifier.testTag("v14_open_recordings_btn")
            ) {
                Icon(Icons.Rounded.VideoLibrary, contentDescription = "Open Gallery", modifier = Modifier.size(18.dp))
            }
        }

        if (recorderState.isRecording) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = actions.onTogglePauseResume,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("rec_pause_resume_btn")
                ) {
                    Icon(
                        imageVector = if (recorderState.isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (recorderState.isPaused) "Resume" else "Pause", maxLines = 1)
                }
                OutlinedButton(
                    onClick = actions.onAddBookmark,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("rec_bookmark_btn")
                ) {
                    Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Mark (${recorderState.bookmarksSec.size})", maxLines = 1)
                }
            }
        }
    }

    StudioCard(title = "QUALITY, CODEC & PRO OPTIONS", accent = EmeraldBright) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Resolution", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            Text(
                text = "2K / 4K HW-supported only",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
        }
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RecorderQuality.entries.forEach { q ->
                val badge = qualityBadges[q]
                val isHighRes = ScreenRecorderProUtils.isHighRes(q)
                val chipEnabled = !isBusy && (!isHighRes || badge?.supported == true)
                ProOptionChip(
                    label = q.label,
                    badge = badge?.shortLabel(),
                    badgeColor = badgeColorFor(badge),
                    selected = settings.v14RecorderQuality == q,
                    accent = ElectricCyan,
                    enabled = chipEnabled,
                    modifier = Modifier.testTag("rec_quality_${q.name}"),
                    onClick = { actions.onUpdateConfig(q, null, null) }
                )
            }
        }
        Text("Frame Rate", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RecorderFps.entries.forEach { f ->
                val badge = fpsBadges[f]
                val chipEnabled = !isBusy && (f.fps <= 60 || badge?.supported == true)
                ProOptionChip(
                    label = f.label,
                    badge = badge?.shortLabel(),
                    badgeColor = badgeColorFor(badge),
                    selected = settings.v14RecorderFps == f,
                    accent = EmeraldBright,
                    enabled = chipEnabled,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("rec_fps_${f.fps}"),
                    onClick = { actions.onUpdateConfig(null, f, null) }
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Video Bitrate", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            Text(
                text = "Rec: $recommendedMbps Mbps",
                style = MaterialTheme.typography.labelSmall,
                color = CyberAmber
            )
        }
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RecorderBitrate.entries.forEach { b ->
                SelectableChip(
                    label = b.label,
                    selected = settings.v14RecorderBitrate == b,
                    accent = CyberAmber,
                    enabled = !isBusy,
                    modifier = Modifier.testTag("rec_bitrate_${b.bps}"),
                    onClick = { actions.onUpdateConfig(null, null, b) }
                )
            }
        }

        // #5 Codec Selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Video Codec", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            Text(
                text = if (hevcSupported) "HEVC HW Ready" else "H.264 Only on Device",
                style = MaterialTheme.typography.labelSmall,
                color = if (hevcSupported) EmeraldBright else CyberAmber
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RecorderVideoCodec.entries.forEach { codec ->
                SelectableChip(
                    label = codec.label,
                    selected = settings.v14RecorderCodec == codec,
                    accent = ElectricCyan,
                    enabled = !isBusy,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("rec_codec_${codec.name}"),
                    onClick = { actions.onUpdateCodec(codec) }
                )
            }
        }

        // #4 Orientation Lock
        Text("Orientation Lock", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RecorderOrientationLock.entries.forEach { ori ->
                SelectableChip(
                    label = ori.label,
                    selected = settings.v14RecorderOrientation == ori,
                    accent = EmeraldBright,
                    enabled = !isBusy,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("rec_orientation_${ori.name}"),
                    onClick = { actions.onUpdateOrientation(ori) }
                )
            }
        }

        // #2 Countdown Timer
        Text("Countdown Timer", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RecorderCountdown.entries.forEach { cd ->
                SelectableChip(
                    label = cd.label,
                    selected = settings.v14RecorderCountdown == cd,
                    accent = CyberAmber,
                    enabled = !isBusy,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("rec_countdown_${cd.seconds}"),
                    onClick = { actions.onUpdateCountdown(cd) }
                )
            }
        }

        // #3 Floating Mini Pill toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = !isBusy) { actions.onToggleFloatingPill(!settings.v14RecorderFloatingPill) }
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(
                    text = "Floating Mini Recording Pill",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary
                )
                Text(
                    text = "Draggable timer capsule with Pause, Bookmark & Stop (needs Overlay permission).",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            CyberToggleSwitch(
                checked = settings.v14RecorderFloatingPill,
                onCheckedChange = actions.onToggleFloatingPill,
                testTag = "rec_floating_pill_toggle"
            )
        }
    }

    // #7 Built-in Recordings Library
    StudioCard(title = "MOVIES/TURBOX LIBRARY (${recordings.size})", accent = ElectricCyan) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "App-owned recordings (zero storage permission).",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = actions.onRefreshRecordings,
                modifier = Modifier.testTag("rec_library_refresh_btn")
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Refresh recordings", tint = ElectricCyan)
            }
        }

        if (recordings.isEmpty()) {
            Text(
                text = "No recordings saved yet. Tap Start Recording above to capture your first clip.",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                recordings.forEach { item ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(CyberElevated)
                            .border(1.dp, CyberBorder, RoundedCornerShape(10.dp))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.displayName,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${item.resolutionLabel()} • ${item.formattedDuration()} • ${item.formattedSize()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ElectricCyan
                                )
                            }
                        }

                        if (item.bookmarksSec.isNotEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                item.bookmarksSec.forEach { sec ->
                                    Text(
                                        text = "★ ${ScreenRecorderProUtils.formatElapsed(sec)}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = CyberAmber,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(CyberAmber.copy(alpha = 0.14f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { actions.onPlayRecording(item) },
                                modifier = Modifier.testTag("rec_play_${item.displayName}")
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = "Play", tint = EmeraldBright)
                            }
                            IconButton(
                                onClick = { actions.onShareRecording(item) },
                                modifier = Modifier.testTag("rec_share_${item.displayName}")
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = "Share", tint = ElectricCyan)
                            }
                            IconButton(
                                onClick = {
                                    renameTarget = item
                                    renameText = item.displayName.removeSuffix(".mp4")
                                },
                                modifier = Modifier.testTag("rec_rename_${item.displayName}")
                            ) {
                                Icon(Icons.Rounded.Edit, contentDescription = "Rename", tint = CyberAmber)
                            }
                            IconButton(
                                onClick = { deleteTarget = item },
                                modifier = Modifier.testTag("rec_delete_${item.displayName}")
                            ) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = CrimsonBright)
                            }
                        }
                    }
                }
            }
        }
    }

    renameTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            title = { Text("Rename Recording") },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    label = { Text("File name (.mp4)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        actions.onRenameRecording(target, renameText)
                        renameTarget = null
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { renameTarget = null }) { Text("Cancel") }
            }
        )
    }

    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Delete Recording?") },
            text = { Text("Permanently remove ${target.displayName} from Movies/TurboX?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        actions.onDeleteRecording(target)
                        deleteTarget = null
                    }
                ) { Text("Delete", color = CrimsonBright) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text("Cancel") }
            }
        )
    }
}

private fun badgeColorFor(badge: RecorderSupportBadge?): Color = when {
    badge == null -> TextMuted
    badge.supported -> EmeraldBright
    badge.requiresHevc -> ElectricCyan
    else -> TextMuted
}

@Composable
private fun ProOptionChip(
    label: String,
    badge: String?,
    badgeColor: Color,
    selected: Boolean,
    accent: Color,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(8.dp))
            .background(
                when {
                    selected && enabled -> accent.copy(alpha = 0.22f)
                    !enabled -> CyberElevated.copy(alpha = 0.5f)
                    else -> CyberElevated
                }
            )
            .border(
                width = 1.dp,
                color = when {
                    selected && enabled -> accent
                    !enabled -> CyberBorder.copy(alpha = 0.45f)
                    else -> CyberBorder
                },
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = RajdhaniFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = when {
                !enabled -> TextMuted
                selected -> accent
                else -> TextPrimary
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (!badge.isNullOrBlank()) {
            Text(
                text = badge,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = badgeColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
