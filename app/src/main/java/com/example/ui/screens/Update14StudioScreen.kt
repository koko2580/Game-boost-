package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.FiberManualRecord
import androidx.compose.material.icons.rounded.FilterBAndW
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DownscalePreset
import com.example.data.GameTurboSettings
import com.example.data.GameVisualFilterPreset
import com.example.data.InstalledAppInfo
import com.example.data.LiveNetworkMonitorSnapshot
import com.example.data.PrivateDnsPreset
import com.example.data.RecorderBitrate
import com.example.data.RecorderFps
import com.example.data.RecorderQuality
import com.example.data.ScreenRecorderUiState
import com.example.data.Update14DownscaleEngine
import com.example.ui.theme.CrimsonBright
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

private enum class Studio14Tab(val label: String, val icon: ImageVector, val tag: String) {
    DOWNSCALE("Downscale", Icons.Rounded.AspectRatio, "v14_tab_downscale"),
    RECORDER("Recorder", Icons.Rounded.FiberManualRecord, "v14_tab_recorder"),
    NETWORK("Net Graph", Icons.Rounded.NetworkCheck, "v14_tab_network"),
    TOUCH_GYRO("Touch & Gyro", Icons.Rounded.TouchApp, "v14_tab_touch"),
    VISUAL_FILTER("Eye Filter", Icons.Rounded.FilterBAndW, "v14_tab_filter")
}

@Composable
fun Update14StudioScreen(
    settings: GameTurboSettings,
    addedGames: List<InstalledAppInfo>,
    recorderState: ScreenRecorderUiState,
    liveNetSnapshot: LiveNetworkMonitorSnapshot,
    initialTabIndex: Int = 0,
    onSelectDownscalePreset: (String, DownscalePreset) -> Unit,
    onUpdateRecorderConfig: (RecorderQuality?, RecorderFps?, RecorderBitrate?) -> Unit,
    onToggleRecording: () -> Unit,
    onOpenRecordingsGallery: () -> Unit,
    onStartLivePingProbe: () -> Unit,
    onStopLivePingProbe: () -> Unit,
    onClearLivePingSamples: () -> Unit,
    onSelectPrivateDnsPreset: (PrivateDnsPreset) -> Unit,
    onOpenPrivateDnsSettings: () -> Unit,
    onOpenDeveloperOptions: () -> Unit,
    onOpenDisplaySettings: () -> Unit,
    onUpdateVisualFilter: (GameVisualFilterPreset?, Float?, Float?, Float?) -> Unit,
    onCopyText: (String, String) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalTurboAccent.current
    var activeTab by remember {
        mutableIntStateOf(initialTabIndex.coerceIn(0, Studio14Tab.entries.lastIndex))
    }

    // Stop continuous TCP ping probe automatically if user leaves the Studio screen
    DisposableEffect(Unit) {
        onDispose { onStopLivePingProbe() }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .safeDrawingPadding()
            .testTag("update14_studio_screen"),
        containerColor = ObsidianVoid,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(MidnightSurface, ObsidianVoid.copy(alpha = 0.92f))
                        )
                    )
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("v14_studio_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = TextPrimary
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "TURBO X 1.4 PRO STUDIO",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "NO ROOT • NO SHIZUKU • REAL TOOLS",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan,
                        maxLines = 1
                    )
                }
                if (recorderState.isRecording) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(CrimsonTurbo.copy(alpha = 0.22f))
                            .border(1.dp, CrimsonBright, RoundedCornerShape(999.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "REC ${recorderState.formattedDuration()}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = CrimsonBright
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Studio14Tab.entries.forEachIndexed { idx, tab ->
                    val selected = activeTab == idx
                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag(tab.tag)
                            .clip(CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp, topEnd = 3.dp, bottomStart = 3.dp))
                            .background(if (selected) palette.accent.copy(alpha = 0.20f) else CyberSlate)
                            .border(
                                1.dp,
                                if (selected) palette.accent else CyberBorder,
                                CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp, topEnd = 3.dp, bottomStart = 3.dp)
                            )
                            .clickable { activeTab = idx }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = if (selected) palette.accent else TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (selected) TextPrimary else TextSecondary,
                            maxLines = 1
                        )
                    }
                }
            }

            AnimatedContent(
                targetState = activeTab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "v14_tab_anim",
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { tabIndex ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        when (tabIndex) {
                            0 -> DownscaleHelperTab(
                                settings = settings,
                                addedGames = addedGames,
                                onSelectPreset = onSelectDownscalePreset,
                                onCopyText = onCopyText,
                                onOpenDeveloperOptions = onOpenDeveloperOptions,
                                onOpenDisplaySettings = onOpenDisplaySettings
                            )
                            1 -> ScreenRecorderTab(
                                settings = settings,
                                recorderState = recorderState,
                                onUpdateConfig = onUpdateRecorderConfig,
                                onToggleRecording = onToggleRecording,
                                onOpenGallery = onOpenRecordingsGallery
                            )
                            2 -> LiveNetworkDnsTab(
                                settings = settings,
                                snapshot = liveNetSnapshot,
                                onStartProbe = onStartLivePingProbe,
                                onStopProbe = onStopLivePingProbe,
                                onClearSamples = onClearLivePingSamples,
                                onSelectDnsPreset = onSelectPrivateDnsPreset,
                                onCopyText = onCopyText,
                                onOpenPrivateDnsSettings = onOpenPrivateDnsSettings
                            )
                            3 -> TouchGyroSensitivityTab(
                                onCopyText = onCopyText
                            )
                            else -> VisualFilterEyeShieldTab(
                                settings = settings,
                                onUpdateFilter = onUpdateVisualFilter
                            )
                        }
                        Spacer(modifier = Modifier.height(20.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun DownscaleHelperTab(
    settings: GameTurboSettings,
    addedGames: List<InstalledAppInfo>,
    onSelectPreset: (String, DownscalePreset) -> Unit,
    onCopyText: (String, String) -> Unit,
    onOpenDeveloperOptions: () -> Unit,
    onOpenDisplaySettings: () -> Unit
) {
    val context = LocalContext.current
    val (nativeW, nativeH) = remember { Update14DownscaleEngine.detectNativeResolution(context) }
    val savedMap = remember(settings.v14DownscaleProfilesJson) {
        Update14DownscaleEngine.decodeMap(settings.v14DownscaleProfilesJson)
    }
    var selectedPkg by remember(addedGames, settings.selectedGamePackage) {
        mutableStateOf(
            settings.selectedGamePackage?.takeIf { it.isNotBlank() }
                ?: addedGames.firstOrNull()?.packageName
                ?: "com.tencent.ig"
        )
    }
    val activePreset = savedMap[selectedPkg] ?: DownscalePreset.ESPORTS_75
    val plan = remember(selectedPkg, activePreset, nativeW, nativeH, settings.frameRateTarget) {
        Update14DownscaleEngine.buildPlan(
            packageName = selectedPkg,
            preset = activePreset,
            nativeWidthPx = nativeW,
            nativeHeightPx = nativeH,
            targetFps = settings.frameRateTarget.coerceIn(30, 120)
        )
    }

    StudioCard(title = "HONEST NO-ROOT / NO-SHIZUKU STATUS", accent = CyberAmber) {
        Text(
            text = "Android blocks regular apps from changing another game's internal resolution directly without Root or Shizuku. Use this calculator to compute exact pixel targets & GPU load savings, then copy the official ADB command (run once from PC or Wireless Debugging).",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
    }

    if (addedGames.isNotEmpty()) {
        StudioCard(title = "TARGET GAME", accent = ElectricCyan) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                addedGames.forEach { game ->
                    val chosen = game.packageName == selectedPkg
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (chosen) ElectricCyan.copy(alpha = 0.2f) else CyberElevated)
                            .border(1.dp, if (chosen) ElectricCyan else CyberBorder, RoundedCornerShape(8.dp))
                            .clickable { selectedPkg = game.packageName }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = game.appName,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (chosen) ElectricCyan else TextPrimary,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }

    StudioCard(title = "RESOLUTION SCALE PRESET", accent = EmeraldBright) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DownscalePreset.entries.forEach { preset ->
                val selected = preset == activePreset
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("v14_downscale_preset_${preset.percent}")
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) EmeraldBright.copy(alpha = 0.20f) else CyberElevated)
                        .border(1.dp, if (selected) EmeraldBright else CyberBorder, RoundedCornerShape(8.dp))
                        .clickable { onSelectPreset(selectedPkg, preset) }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = preset.shortLabel,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (selected) EmeraldBright else TextPrimary
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            MetricPill("Native", "${plan.nativeWidthPx}×${plan.nativeHeightPx}", TextSecondary)
            MetricPill("Target", "${plan.targetWidthPx}×${plan.targetHeightPx}", ElectricCyan)
            MetricPill("GPU Saved", "-${plan.pixelReductionPercent}%", EmeraldBright)
        }
        Text(
            text = activePreset.gpuSavingNote,
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted
        )
    }

    StudioCard(title = "PER-GAME ADB COMMAND (ANDROID 12+)", accent = ElectricCyan) {
        CodeBox(text = plan.perGameAdbCommand)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { onCopyText("Game Downscale ADB", plan.perGameAdbCommand) },
                modifier = Modifier.weight(1f).testTag("v14_copy_game_adb_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = ObsidianVoid)
            ) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Copy Apply", fontWeight = FontWeight.Bold, maxLines = 1)
            }
            OutlinedButton(
                onClick = { onCopyText("Game Reset ADB", plan.perGameResetCommand) },
                modifier = Modifier.weight(1f).testTag("v14_copy_game_reset_btn")
            ) {
                Text("Copy Reset", maxLines = 1, color = TextPrimary)
            }
        }
    }

    StudioCard(title = "GLOBAL DISPLAY FALLBACK (WM SIZE)", accent = CrimsonBright) {
        CodeBox(text = plan.globalWmSizeCommand)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { onCopyText("WM Size ADB", plan.globalWmSizeCommand) },
                modifier = Modifier.weight(1f)
            ) {
                Text("Copy Size", maxLines = 1, color = TextPrimary)
            }
            OutlinedButton(
                onClick = { onCopyText("WM Reset ADB", plan.globalWmResetCommand) },
                modifier = Modifier.weight(1f)
            ) {
                Text("Copy Reset", maxLines = 1, color = CyberAmber)
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onOpenDeveloperOptions, modifier = Modifier.weight(1f)) {
                Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(5.dp))
                Text("Dev Options", maxLines = 1, fontSize = 12.sp)
            }
            OutlinedButton(onClick = onOpenDisplaySettings, modifier = Modifier.weight(1f)) {
                Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(5.dp))
                Text("Display", maxLines = 1, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun ScreenRecorderTab(
    settings: GameTurboSettings,
    recorderState: ScreenRecorderUiState,
    onUpdateConfig: (RecorderQuality?, RecorderFps?, RecorderBitrate?) -> Unit,
    onToggleRecording: () -> Unit,
    onOpenGallery: () -> Unit
) {
    StudioCard(
        title = if (recorderState.isRecording) "RECORDING LIVE" else "BUILT-IN NO-ROOT SCREEN RECORDER",
        accent = if (recorderState.isRecording) CrimsonBright else ElectricCyan
    ) {
        Text(
            text = "Video-only hardware H.264 MP4 recorder using Android MediaProjection. Requires NO Root, NO Shizuku, NO microphone, and NO storage permission (saves to Movies/TurboX).",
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
                        .background(if (recorderState.isRecording) CrimsonTurbo else TextMuted)
                )
                Text(
                    text = if (recorderState.isRecording) "REC ${recorderState.formattedDuration()}" else "READY TO RECORD",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (recorderState.isRecording) CrimsonBright else TextPrimary
                )
            }
            Text(
                text = "${settings.v14RecorderQuality.label} • ${settings.v14RecorderFps.label}",
                style = MaterialTheme.typography.labelSmall,
                color = ElectricCyan
            )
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

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = onToggleRecording,
                modifier = Modifier.weight(1f).testTag("v14_recorder_toggle_btn"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (recorderState.isRecording) CrimsonTurbo else EmeraldBright,
                    contentColor = if (recorderState.isRecording) Color.White else ObsidianVoid
                )
            ) {
                Icon(
                    imageVector = if (recorderState.isRecording) Icons.Rounded.Stop else Icons.Rounded.FiberManualRecord,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(if (recorderState.isRecording) "Stop & Save" else "Start Recording", fontWeight = FontWeight.Bold)
            }
            OutlinedButton(onClick = onOpenGallery, modifier = Modifier.testTag("v14_open_recordings_btn")) {
                Icon(Icons.Rounded.VideoLibrary, contentDescription = "Open Recordings", modifier = Modifier.size(18.dp))
            }
        }
    }

    StudioCard(title = "QUALITY & ENCODER", accent = EmeraldBright) {
        Text("Resolution", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RecorderQuality.entries.forEach { q ->
                SelectableChip(
                    label = q.label,
                    selected = settings.v14RecorderQuality == q,
                    accent = ElectricCyan,
                    enabled = !recorderState.isRecording,
                    modifier = Modifier.weight(1f),
                    onClick = { onUpdateConfig(q, null, null) }
                )
            }
        }
        Text("Frame Rate", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RecorderFps.entries.forEach { f ->
                SelectableChip(
                    label = f.label,
                    selected = settings.v14RecorderFps == f,
                    accent = EmeraldBright,
                    enabled = !recorderState.isRecording,
                    modifier = Modifier.weight(1f),
                    onClick = { onUpdateConfig(null, f, null) }
                )
            }
        }
        Text("Video Bitrate", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RecorderBitrate.entries.forEach { b ->
                SelectableChip(
                    label = b.label,
                    selected = settings.v14RecorderBitrate == b,
                    accent = CyberAmber,
                    enabled = !recorderState.isRecording,
                    modifier = Modifier.weight(1f),
                    onClick = { onUpdateConfig(null, null, b) }
                )
            }
        }
    }
}

@Composable
internal fun StudioCard(
    title: String,
    accent: Color,
    content: @Composable () -> Unit
) {
    val shape = CutCornerShape(topStart = 12.dp, bottomEnd = 12.dp, topEnd = 4.dp, bottomStart = 4.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MidnightSurface.copy(alpha = 0.94f))
            .border(1.dp, accent.copy(alpha = 0.45f), shape)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = RajdhaniFontFamily,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            ),
            color = accent
        )
        content()
    }
}

@Composable
internal fun MetricPill(label: String, value: String, valueColor: Color) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(CyberElevated)
            .border(1.dp, CyberBorder, RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted, fontSize = 10.sp)
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = RajdhaniFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = valueColor,
            maxLines = 1
        )
    }
}

@Composable
internal fun CodeBox(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF060911))
            .border(1.dp, CyberBorder, RoundedCornerShape(8.dp))
            .padding(10.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace, fontSize = 11.5.sp),
            color = ElectricCyan
        )
    }
}

@Composable
internal fun SelectableChip(
    label: String,
    selected: Boolean,
    accent: Color,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) accent.copy(alpha = 0.22f) else CyberElevated)
            .border(1.dp, if (selected) accent else CyberBorder, RoundedCornerShape(8.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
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
    }
}
