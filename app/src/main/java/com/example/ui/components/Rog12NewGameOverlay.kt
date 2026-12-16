package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CpuMode
import com.example.data.CpuUnitFormat
import com.example.data.CrosshairStyle
import com.example.data.GameTurboSettings
import com.example.data.GamingOverlayPerfUiState
import com.example.data.HardwareTelemetry
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.voice.model.VoiceEngineUiState
import com.example.voice.preset.VoicePreset
import com.example.voice.preset.VoicePresetCatalog
import java.util.Locale
import kotlin.math.abs

private val RogCrimson = Color(0xFFFF1E3C)
private val RogDarkObsidian = Color(0xEC090B12)
private val RogBladeSurface = Color(0xFF121622)
private val RogCoreSurface = Color(0xFF0E121D)

/**
 * ROG 1.2 New Overlay:
 * Follows the custom cyber-wing silhouette:
 * - Animated deploy entrance on appearance
 * - Left angled V-jaw wing with real-time animated MHz segmented bars
 * - Right mirrored V-jaw wing with real-time animated RAM segmented bars
 * - Flanking tactical slots A / B (left) & C / D (right) around the central ROG Core Hub
 * - Slim non-intrusive bottom rail & inline expandable Voice FX / Tactical Tools drawers
 */
@Composable
internal fun Rog12NewGameOverlay(
    isWideLandscape: Boolean,
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    overlayPerfState: GamingOverlayPerfUiState,
    showFrameDropBanner: Boolean = false,
    brightnessFraction: Float,
    volumeFraction: Float,
    autoBrightness: Boolean,
    autoRotate: Boolean,
    stopwatchSeconds: Long,
    isStopwatchRunning: Boolean,
    statusMessage: String?,
    callbacks: OverlayCallbacks,
    voiceState: VoiceEngineUiState = VoiceEngineUiState(),
    voicePresets: List<VoicePreset> = VoicePresetCatalog.builtInPresets,
    compactWindowMode: Boolean = false
) {
    var toolsDrawerOpen by remember { mutableStateOf(false) }
    var voiceDrawerOpen by remember { mutableStateOf(false) }
    var boostSurgeTick by remember { mutableIntStateOf(0) }

    // 1. Professional entrance animation when overlay UI appears
    val deployProgress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        if (settings.lowRamOverlayMode) {
            deployProgress.animateTo(1f, animationSpec = tween(durationMillis = 120))
        } else {
            deployProgress.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.72f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }

    // Surge flash across MHz & RAM wings when user triggers 1-Tap Boost
    val surgeFlash = remember { Animatable(0f) }
    LaunchedEffect(boostSurgeTick) {
        if (boostSurgeTick > 0) {
            surgeFlash.snapTo(1f)
            surgeFlash.animateTo(0f, animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing))
        }
    }

    // Continuous smooth cyber energy sweep for MHz & RAM animation (skipped in low-RAM mode)
    val sweepPhase = if (!settings.lowRamOverlayMode) {
        val transition = rememberInfiniteTransition(label = "rog12_energy_sweep")
        val anim by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1900, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "rog12_sweep_phase"
        )
        anim
    } else {
        0.5f
    }

    val mhzTarget = (telemetry.cpuFreqMHz.coerceAtLeast(400) / 3400f).coerceIn(0.18f, 1f)
    val ramTarget = (telemetry.ramUsedPercent.coerceIn(5, 100) / 100f).coerceIn(0.15f, 1f)
    val animatedMhzRatio by animateFloatAsState(
        targetValue = mhzTarget,
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
        label = "rog12_mhz_ratio"
    )
    val animatedRamRatio by animateFloatAsState(
        targetValue = ramTarget,
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
        label = "rog12_ram_ratio"
    )

    val chassisShape = CutCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 10.dp, bottomEnd = 10.dp)

    val dockCluster: @Composable (Modifier) -> Unit = { clusterMod ->
        Column(
            modifier = clusterMod
                .safeDrawingPadding()
                .padding(horizontal = if (isWideLandscape) 14.dp else 6.dp, vertical = 4.dp)
                .widthIn(max = if (isWideLandscape) 720.dp else 448.dp)
                .fillMaxWidth()
                .graphicsLayer {
                    val p = deployProgress.value.coerceIn(0f, 1f)
                    alpha = p
                    scaleX = 0.88f + 0.12f * p
                    scaleY = 0.90f + 0.10f * p
                    translationY = (1f - p) * 36f
                }
                .pointerInput(Unit) { detectTapGestures { /* shield touch passthrough on HUD body */ } },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (isStopwatchRunning || stopwatchSeconds > 0L) {
                EsportsStopwatchBar(
                    stopwatchSeconds = stopwatchSeconds,
                    isRunning = isStopwatchRunning,
                    accent = RogCrimson,
                    shape = RoundedCornerShape(10.dp),
                    onToggle = callbacks.onToggleStopwatch,
                    onReset = callbacks.onResetStopwatch
                )
            }

            if (showFrameDropBanner) {
                FrameDropAlertPill(
                    riskLevel = overlayPerfState.frameDropRisk.level,
                    onMitigateOneTap = callbacks.onApplyFrameDropMitigation,
                    onSnooze = callbacks.onSnoozeFrameDropWarning
                )
            }

            // Slim ROG top ridge telemetry bar + 1-tap HIDE
            Rog12TopTelemetryRidge(
                settings = settings,
                telemetry = telemetry,
                sweepPhase = sweepPhase,
                onHideDock = callbacks.onMinimizeClick
            )

            // Main ROG 1.2 New Winged Cockpit Container
            Column(
                modifier = Modifier
                    .testTag("rog12_dock_surface")
                    .fillMaxWidth()
                    .heightIn(
                        max = if (isWideLandscape) {
                            if (voiceDrawerOpen || toolsDrawerOpen) 292.dp else 210.dp
                        } else {
                            370.dp
                        }
                    )
                    .clip(chassisShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(RogDarkObsidian, Color(0xF607090F))
                        )
                    )
                    .border(1.1.dp, RogCrimson.copy(alpha = 0.72f), chassisShape)
                    .padding(horizontal = 6.dp, vertical = 5.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Inline Expandable Drawers (Slot C: Voice FX, Slot D: Tools & Quick Controls)
                AnimatedVisibility(
                    visible = voiceDrawerOpen || toolsDrawerOpen,
                    enter = fadeIn(tween(180)) + expandVertically(tween(220)),
                    exit = fadeOut(tween(150)) + shrinkVertically(tween(180))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = if (isWideLandscape) 130.dp else 188.dp)
                            .clipToBounds()
                            .verticalScroll(rememberScrollState())
                    ) {
                        if (voiceDrawerOpen) {
                            VoiceOverlayPanel(
                                voiceState = voiceState,
                                presets = voicePresets,
                                callbacks = callbacks
                            )
                        } else if (toolsDrawerOpen) {
                            Rog12TacticalToolsDrawer(
                                settings = settings,
                                telemetry = telemetry,
                                overlayPerfState = overlayPerfState,
                                brightnessFraction = brightnessFraction,
                                volumeFraction = volumeFraction,
                                autoBrightness = autoBrightness,
                                callbacks = callbacks
                            )
                        }
                    }
                }

                // Core Sketch Architecture: [Left MHz Wing] [Slot A / B] [Center Core Box] [Slot C / D] [Right RAM Wing]
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val narrow = maxWidth < 340.dp
                    val wingWidth = if (narrow) 50.dp else if (isWideLandscape) 78.dp else 60.dp

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(if (narrow) 100.dp else 104.dp),
                        horizontalArrangement = Arrangement.spacedBy(if (narrow) 3.dp else 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // LEFT WING: Real-time MHz Animation Wing
                        Rog12AnimatedGaugeWing(
                            isLeftWing = true,
                            title = if (settings.cpuUnitFormat == CpuUnitFormat.GHZ && telemetry.cpuFreqMHz > 0) {
                                String.format(Locale.US, "%.2f", telemetry.cpuFreqMHz / 1000f)
                            } else if (telemetry.cpuFreqMHz > 0) {
                                "${telemetry.cpuFreqMHz}"
                            } else {
                                "2400"
                            },
                            unit = if (settings.cpuUnitFormat == CpuUnitFormat.GHZ) "GHz" else "MHz",
                            fillRatio = animatedMhzRatio,
                            sweepPhase = sweepPhase,
                            surgeBoost = surgeFlash.value,
                            primaryColor = ElectricCyan,
                            secondaryColor = RogCrimson,
                            testTag = "rog12_mhz_wing",
                            modifier = Modifier
                                .width(wingWidth)
                                .fillMaxHeight()
                        )

                        // LEFT SLOTS (A = Top-Left, B = Bottom-Left)
                        Column(
                            modifier = Modifier
                                .weight(0.9f)
                                .fillMaxHeight(),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            // Slot A: Cool Boost (1-Tap)
                            Rog12WingSlotCard(
                                slotTag = "A",
                                title = "COOL",
                                subtitle = if (overlayPerfState.xCoolingEngineActive) "ACTIVE" else "${telemetry.batteryTempCelsius.toInt().coerceAtLeast(30)}°C",
                                icon = Icons.Rounded.AcUnit,
                                active = overlayPerfState.xCoolingEngineActive,
                                accentColor = ElectricCyan,
                                tiltRight = false,
                                testTag = "overlay_tool_cooling",
                                slotTestTag = "rog12_slot_a",
                                onClick = {
                                    (callbacks.onOneTapCooling ?: {
                                        callbacks.onToggleCoolingEngine(!overlayPerfState.xCoolingEngineActive)
                                    })()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            )

                            // Slot B: High FPS Target Cycle (1-Tap)
                            Rog12WingSlotCard(
                                slotTag = "B",
                                title = "${settings.frameRateTarget}FPS",
                                subtitle = if (settings.frameRateTarget > 60 || settings.highFpsModeEnabled) "HIGH" else "STD",
                                icon = Icons.Rounded.Speed,
                                active = settings.frameRateTarget > 60 || settings.highFpsModeEnabled,
                                accentColor = RogCrimson,
                                tiltRight = false,
                                testTag = "overlay_tool_framerate",
                                slotTestTag = "rog12_slot_b",
                                onClick = callbacks.onCycleFrameRate,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            )
                        }

                        // CENTER CORE BOX: Mode Switcher + TURBO X + 1-Tap BOOST
                        Rog12CenterCoreHub(
                            settings = settings,
                            telemetry = telemetry,
                            sweepPhase = sweepPhase,
                            onSelectCpuMode = callbacks.onSelectCpuMode,
                            onToggleTurboX = callbacks.onToggleTurboX,
                            onBoostRam = {
                                boostSurgeTick++
                                callbacks.onBoostRam()
                            },
                            modifier = Modifier
                                .weight(1.45f)
                                .fillMaxHeight()
                        )

                        // RIGHT SLOTS (C = Top-Right, D = Bottom-Right)
                        Column(
                            modifier = Modifier
                                .weight(0.9f)
                                .fillMaxHeight(),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            // Slot C: Voice FX Drawer
                            Rog12WingSlotCard(
                                slotTag = "C",
                                title = if (voiceState.params.enabled) "FX ON" else "VOICE",
                                subtitle = if (voiceDrawerOpen) "OPEN" else "CHANGER",
                                icon = Icons.Rounded.Mic,
                                active = voiceDrawerOpen || voiceState.params.enabled,
                                accentColor = ElectricCyan,
                                tiltRight = true,
                                testTag = "overlay_voice_fx_pill",
                                slotTestTag = "rog12_slot_c",
                                onClick = {
                                    voiceDrawerOpen = !voiceDrawerOpen
                                    if (voiceDrawerOpen) toolsDrawerOpen = false
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            )

                            // Slot D: Tactical Tools & Quick Control Drawer
                            Rog12WingSlotCard(
                                slotTag = "D",
                                title = "TOOLS",
                                subtitle = if (toolsDrawerOpen) "CLOSE" else "CTRL",
                                icon = Icons.Rounded.Tune,
                                active = toolsDrawerOpen,
                                accentColor = CyberAmber,
                                tiltRight = true,
                                testTag = "update11_quick_control_pill",
                                slotTestTag = "rog12_slot_d",
                                onClick = {
                                    toolsDrawerOpen = !toolsDrawerOpen
                                    if (toolsDrawerOpen) voiceDrawerOpen = false
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            )
                        }

                        // RIGHT WING: Real-time RAM Animation Wing
                        Rog12AnimatedGaugeWing(
                            isLeftWing = false,
                            title = "${telemetry.ramUsedPercent}%",
                            unit = "RAM",
                            fillRatio = animatedRamRatio,
                            sweepPhase = 1f - sweepPhase,
                            surgeBoost = surgeFlash.value,
                            primaryColor = RogCrimson,
                            secondaryColor = CyberAmber,
                            testTag = "rog12_ram_wing",
                            modifier = Modifier
                                .width(wingWidth)
                                .fillMaxHeight()
                        )
                    }
                }

                // Slim Bottom ROG Utility Strip (Home, Settings, Games, Crosshair, GPU Hz, Hide, Exit)
                Rog12BottomUtilityBar(
                    settings = settings,
                    isWideLandscape = isWideLandscape,
                    callbacks = callbacks
                )
            }
        }
    }

    if (compactWindowMode) {
        Column(
            modifier = Modifier
                .wrapContentSize()
                .testTag("overlay_rog12_root"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (statusMessage != null) {
                OverlayStatusPill(statusMessage, RogCrimson, RoundedCornerShape(999.dp))
            }
            dockCluster(Modifier)
        }
    } else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .testTag("overlay_rog12_root")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("overlay_backdrop_scrim")
                    .background(Color.Transparent)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { callbacks.onMinimizeClick() }
            )

            if (statusMessage != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .safeDrawingPadding()
                        .padding(top = 6.dp)
                ) {
                    OverlayStatusPill(statusMessage, RogCrimson, RoundedCornerShape(999.dp))
                }
            }

            dockCluster(Modifier.align(Alignment.BottomCenter))
        }
    }
}

@Composable
private fun Rog12TopTelemetryRidge(
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    sweepPhase: Float,
    onHideDock: () -> Unit
) {
    val fpsStr = if (telemetry.actualFps > 0) "${telemetry.actualFps} FPS" else "LIVE"
    val tempStr = if (telemetry.batteryTempCelsius > 0f) String.format(Locale.US, "%.1f°C", telemetry.batteryTempCelsius) else "COOL"
    val pingStr = telemetry.pingMs?.let { "${it}ms" } ?: telemetry.networkType.ifBlank { "NET" }
    val batStr = if (telemetry.batteryPercent >= 0) "${telemetry.batteryPercent}%" else "BAT"

    val ridgeShape = CutCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = 4.dp, bottomEnd = 4.dp)
    Row(
        modifier = Modifier
            .widthIn(max = 620.dp)
            .fillMaxWidth()
            .testTag("rog12_top_telemetry_ridge")
            .clip(ridgeShape)
            .background(Color(0xEB0A0D16))
            .border(0.9.dp, RogCrimson.copy(alpha = 0.65f), ridgeShape)
            .padding(horizontal = 10.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "ROG 1.2",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontStyle = FontStyle.Italic,
                    fontSize = 9.5.sp
                ),
                color = RogCrimson
            )
            Text("|", color = TextMuted, fontSize = 9.sp)
            Text(fpsStr, style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold, fontSize = 9.5.sp), color = EmeraldBright)
            Text("|", color = TextMuted, fontSize = 9.sp)
            Text(tempStr, style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold, fontSize = 9.5.sp), color = if (telemetry.batteryTempCelsius >= 40f) CyberAmber else TextPrimary)
            Text("|", color = TextMuted, fontSize = 9.sp)
            Text(pingStr, style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold, fontSize = 9.5.sp), color = ElectricCyan)
            Text("|", color = TextMuted, fontSize = 9.sp)
            Text(batStr, style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold, fontSize = 9.5.sp), color = CyberAmber)
            if (settings.turboXMode) {
                Text("|", color = TextMuted, fontSize = 9.sp)
                Text(
                    text = "X-ON",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp
                    ),
                    color = ElectricCyan.copy(alpha = 0.7f + 0.3f * abs(sweepPhase - 0.5f) * 2f)
                )
            }
        }

        Spacer(modifier = Modifier.width(6.dp))

        Row(
            modifier = Modifier
                .testTag("overlay_hide_btn")
                .clip(RoundedCornerShape(999.dp))
                .background(RogCrimson.copy(alpha = 0.25f))
                .border(0.8.dp, RogCrimson, RoundedCornerShape(999.dp))
                .clickable { onHideDock() }
                .padding(horizontal = 8.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Hide overlay", tint = Color.White, modifier = Modifier.size(11.dp))
            Text(
                text = "HIDE",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold, fontSize = 8.5.sp),
                color = Color.White
            )
        }
    }
}

/**
 * Custom Canvas V-jaw segmented cyber wing matching the sketch's left MHz wing and right RAM wing.
 */
@Composable
private fun Rog12AnimatedGaugeWing(
    isLeftWing: Boolean,
    title: String,
    unit: String,
    fillRatio: Float,
    sweepPhase: Float,
    surgeBoost: Float,
    primaryColor: Color,
    secondaryColor: Color,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .testTag(testTag)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF0A0D16)),
        contentAlignment = if (isLeftWing) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val segCount = 6

            // Outer V-jaw frame matching user's drawing
            val wingPath = Path().apply {
                if (isLeftWing) {
                    moveTo(w * 0.04f, h * 0.14f)
                    lineTo(w * 0.96f, h * 0.04f)
                    lineTo(w * 0.62f, h * 0.50f)
                    lineTo(w * 0.96f, h * 0.96f)
                    lineTo(w * 0.04f, h * 0.86f)
                    lineTo(w * 0.34f, h * 0.50f)
                    close()
                } else {
                    moveTo(w * 0.96f, h * 0.14f)
                    lineTo(w * 0.04f, h * 0.04f)
                    lineTo(w * 0.38f, h * 0.50f)
                    lineTo(w * 0.04f, h * 0.96f)
                    lineTo(w * 0.96f, h * 0.86f)
                    lineTo(w * 0.66f, h * 0.50f)
                    close()
                }
            }
            drawPath(
                path = wingPath,
                color = Color(0xFF131826)
            )
            drawPath(
                path = wingPath,
                brush = Brush.verticalGradient(
                    listOf(
                        primaryColor.copy(alpha = 0.85f),
                        secondaryColor.copy(alpha = 0.85f)
                    )
                ),
                style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)
            )

            // 6 animated angled cyber bars inside the V-jaw wing
            val activeBars = (fillRatio * segCount).coerceIn(1f, segCount.toFloat())
            for (i in 0 until segCount) {
                val t = i / (segCount - 1f).coerceAtLeast(1f)
                val yCenter = h * (0.17f + t * 0.66f)
                val barHalfH = h * 0.042f
                val isLit = (segCount - 1 - i) < activeBars
                val distFromSweep = abs(t - sweepPhase)
                val shimmer = (1f - (distFromSweep * 3.2f).coerceIn(0f, 1f)) * 0.45f
                val barAlpha = if (isLit) (0.58f + shimmer + surgeBoost * 0.42f).coerceIn(0f, 1f) else 0.14f

                val barColor = when {
                    surgeBoost > 0.15f -> EmeraldBright.copy(alpha = barAlpha)
                    i < 2 -> secondaryColor.copy(alpha = barAlpha)
                    else -> primaryColor.copy(alpha = barAlpha)
                }

                // Indent middle bars to follow V-notch contour from the sketch
                val vIndent = (1f - abs(t - 0.5f) * 2f) * (w * 0.24f)
                val startX = if (isLeftWing) w * 0.10f + vIndent * 0.65f else w * 0.12f
                val endX = if (isLeftWing) w * 0.68f - vIndent * 0.35f else w * 0.90f - vIndent * 0.65f

                val segPath = Path().apply {
                    val skew = if (isLeftWing) w * 0.05f else -w * 0.05f
                    moveTo(startX + skew, yCenter - barHalfH)
                    lineTo(endX + skew, yCenter - barHalfH)
                    lineTo(endX - skew, yCenter + barHalfH)
                    lineTo(startX - skew, yCenter + barHalfH)
                    close()
                }
                drawPath(segPath, color = barColor)
            }
        }

        // Crisp live MHz / RAM badge anchored at the wing core
        Column(
            modifier = Modifier
                .padding(horizontal = 4.dp, vertical = 3.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(Color(0xD90A0C14))
                .border(0.7.dp, primaryColor.copy(alpha = 0.65f), RoundedCornerShape(5.dp))
                .padding(horizontal = 4.dp, vertical = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 9.5.sp,
                    lineHeight = 10.sp
                ),
                color = Color.White,
                maxLines = 1
            )
            Text(
                text = unit,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 7.5.sp,
                    lineHeight = 8.sp
                ),
                color = primaryColor,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun Rog12WingSlotCard(
    slotTag: String,
    title: String,
    subtitle: String,
    icon: ImageVector,
    active: Boolean,
    accentColor: Color,
    tiltRight: Boolean,
    testTag: String,
    slotTestTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = if (tiltRight) {
        CutCornerShape(topEnd = 10.dp, bottomStart = 8.dp, topStart = 3.dp, bottomEnd = 3.dp)
    } else {
        CutCornerShape(topStart = 10.dp, bottomEnd = 8.dp, topEnd = 3.dp, bottomStart = 3.dp)
    }
    val borderCol by animateColorAsState(
        targetValue = if (active) accentColor else CyberBorder.copy(alpha = 0.75f),
        animationSpec = tween(200),
        label = "rog_slot_${slotTag}_border"
    )
    val bgCol by animateColorAsState(
        targetValue = if (active) accentColor.copy(alpha = 0.20f) else RogBladeSurface,
        animationSpec = tween(200),
        label = "rog_slot_${slotTag}_bg"
    )

    Row(
        modifier = modifier
            .testTag(testTag)
            .clip(shape)
            .background(bgCol)
            .border(if (active) 1.1.dp else 0.8.dp, borderCol, shape)
            .clickable { onClick() }
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .testTag(slotTestTag)
                .size(20.dp)
                .clip(CircleShape)
                .background(if (active) accentColor.copy(alpha = 0.28f) else Color(0xFF191F2E))
                .border(0.8.dp, if (active) accentColor else CyberBorder.copy(alpha = 0.6f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = "$slotTag $title",
                tint = if (active) Color.White else accentColor,
                modifier = Modifier.size(11.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.5.sp,
                    lineHeight = 10.sp
                ),
                color = if (active) Color.White else TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 7.5.sp,
                    lineHeight = 8.5.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = if (active) accentColor else TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun Rog12CenterCoreHub(
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    sweepPhase: Float,
    onSelectCpuMode: (CpuMode) -> Unit,
    onToggleTurboX: () -> Unit,
    onBoostRam: () -> Unit,
    modifier: Modifier = Modifier
) {
    val coreShape = CutCornerShape(10.dp)
    val glowAlpha = 0.50f + 0.25f * abs(sweepPhase - 0.5f) * 2f

    Column(
        modifier = modifier
            .testTag("rog12_center_core")
            .clip(coreShape)
            .background(RogCoreSurface)
            .border(1.1.dp, RogCrimson.copy(alpha = glowAlpha), coreShape)
            .padding(horizontal = 6.dp, vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // 4 CPU Mode Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(6.dp))
                .background(Color(0xFF080A11))
                .padding(2.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            CpuMode.entries.forEach { mode ->
                val selected = settings.cpuMode == mode
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("overlay_cpu_${mode.name}")
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (selected) RogCrimson.copy(alpha = 0.34f) else Color.Transparent)
                        .border(
                            width = if (selected) 0.8.dp else 0.dp,
                            color = if (selected) RogCrimson else Color.Transparent,
                            shape = RoundedCornerShape(4.dp)
                        )
                        .clickable { onSelectCpuMode(mode) }
                        .padding(vertical = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = mode.compactChipLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 8.sp
                        ),
                        color = if (selected) Color.White else TextSecondary,
                        maxLines = 1
                    )
                }
            }
        }

        // Live Core Telemetry Strip + TURBO X Toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (telemetry.actualFps > 0) "${telemetry.actualFps} FPS" else "${settings.frameRateTarget}Hz",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.sp
                ),
                color = EmeraldBright
            )
            Box(
                modifier = Modifier
                    .testTag("overlay_tool_turbo_x")
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (settings.turboXMode) ElectricCyan.copy(alpha = 0.24f) else Color(0xFF171C2A))
                    .border(0.8.dp, if (settings.turboXMode) ElectricCyan else CyberBorder, RoundedCornerShape(999.dp))
                    .clickable { onToggleTurboX() }
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = if (settings.turboXMode) "X-ON" else "TURBO X",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontStyle = FontStyle.Italic,
                        fontSize = 8.5.sp
                    ),
                    color = if (settings.turboXMode) ElectricCyan else Color.White,
                    maxLines = 1
                )
            }
        }

        // Primary 1-Tap BOOST Pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("overlay_ram_boost_pill")
                .clip(RoundedCornerShape(999.dp))
                .background(Brush.horizontalGradient(listOf(Color(0xFFB30E2A), RogCrimson)))
                .border(0.8.dp, Color(0xFFFF8AA0).copy(alpha = 0.8f), RoundedCornerShape(999.dp))
                .clickable { onBoostRam() }
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Rounded.Bolt, contentDescription = "Boost RAM", tint = Color.White, modifier = Modifier.size(12.dp))
            Spacer(modifier = Modifier.width(2.dp))
            Text(
                text = "BOOST ${telemetry.ramUsedPercent}%",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.5.sp
                ),
                color = Color.White,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun Rog12TacticalToolsDrawer(
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    overlayPerfState: GamingOverlayPerfUiState,
    brightnessFraction: Float,
    volumeFraction: Float,
    autoBrightness: Boolean,
    callbacks: OverlayCallbacks
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("rog12_tools_drawer")
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF0E111B))
            .border(0.9.dp, RogCrimson.copy(alpha = 0.50f), RoundedCornerShape(10.dp))
            .padding(6.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            RogDrawerActionChip(
                label = "Esports",
                icon = Icons.Rounded.SportsEsports,
                active = settings.esportsModeEnabled,
                accent = RogCrimson,
                testTag = "overlay_tool_esports",
                onClick = { callbacks.onToggleEsportsMode(!settings.esportsModeEnabled) }
            )
            RogDrawerActionChip(
                label = "Perf Boost",
                icon = Icons.Rounded.Bolt,
                active = settings.performanceBoostActive,
                accent = RogCrimson,
                testTag = "overlay_tool_perf_boost",
                onClick = { callbacks.onTogglePerformanceBoost(!settings.performanceBoostActive) }
            )
            RogDrawerActionChip(
                label = "Drop Guard",
                icon = Icons.Rounded.Shield,
                active = settings.frameDropProtectionEnabled,
                accent = EmeraldBright,
                testTag = "overlay_tool_drop_guard",
                onClick = {
                    (callbacks.onOneTapDropGuard ?: {
                        callbacks.onToggleFrameDropProtection(!settings.frameDropProtectionEnabled)
                    })()
                }
            )
            RogDrawerActionChip(
                label = "Deep Clean",
                icon = Icons.Rounded.CleaningServices,
                active = false,
                accent = EmeraldBright,
                testTag = "overlay_tool_storage_clean",
                onClick = { (callbacks.onOneTapStorageClean ?: callbacks.onRunPreLaunchStorageClean)() }
            )
            RogDrawerActionChip(
                label = telemetry.pingMs?.let { "${it}ms" } ?: "Ping",
                icon = Icons.Rounded.NetworkCheck,
                active = telemetry.pingMs != null,
                accent = ElectricCyan,
                testTag = "overlay_tool_ping",
                onClick = callbacks.onPingTest
            )
            RogDrawerActionChip(
                label = "DND",
                icon = Icons.Rounded.DoNotDisturbOn,
                active = settings.dndMode,
                accent = CyberAmber,
                testTag = "overlay_tool_dnd",
                onClick = callbacks.onToggleDnd
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.weight(1f)) {
                EsportsHorizontalSliderRow(
                    icon = Icons.Rounded.WbSunny,
                    label = "Brightness",
                    value = brightnessFraction,
                    accentColor = RogCrimson,
                    onValueChange = callbacks.onBrightnessChange
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                EsportsHorizontalSliderRow(
                    icon = Icons.AutoMirrored.Rounded.VolumeUp,
                    label = "Volume",
                    value = volumeFraction,
                    accentColor = ElectricCyan,
                    onValueChange = callbacks.onVolumeChange
                )
            }
            Box(
                modifier = Modifier
                    .testTag("overlay_auto_brightness_btn")
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (autoBrightness) ElectricCyan.copy(alpha = 0.22f) else RogBladeSurface)
                    .border(0.8.dp, if (autoBrightness) ElectricCyan else CyberBorder, RoundedCornerShape(6.dp))
                    .clickable { callbacks.onToggleAutoBrightness() }
                    .padding(horizontal = 6.dp, vertical = 3.dp)
            ) {
                Text("AUTO", style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp, fontWeight = FontWeight.Bold), color = Color.White)
            }
        }

        EsportsQuickAppBar(shape = RoundedCornerShape(8.dp), callbacks = callbacks)
        OverlayPluginTimersBar(accent = RogCrimson, shape = RoundedCornerShape(8.dp))
    }
}

@Composable
private fun RogDrawerActionChip(
    label: String,
    icon: ImageVector,
    active: Boolean,
    accent: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .testTag(testTag)
            .clip(RoundedCornerShape(7.dp))
            .background(if (active) accent.copy(alpha = 0.22f) else RogBladeSurface)
            .border(0.8.dp, if (active) accent else CyberBorder.copy(alpha = 0.65f), RoundedCornerShape(7.dp))
            .clickable { onClick() }
            .padding(horizontal = 7.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(icon, contentDescription = label, tint = if (active) accent else TextSecondary, modifier = Modifier.size(11.dp))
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
private fun Rog12BottomUtilityBar(
    settings: GameTurboSettings,
    isWideLandscape: Boolean,
    callbacks: OverlayCallbacks
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF090B12))
            .border(0.7.dp, CyberBorder.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 6.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = if (isWideLandscape) "ROG 1.2 NEW" else "ROG 1.2",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontStyle = FontStyle.Italic,
                    letterSpacing = 0.8.sp,
                    fontSize = 9.sp
                ),
                color = RogCrimson
            )
            RogRailIconBtn(Icons.Rounded.Home, "Home", "overlay_home", onClick = callbacks.onHomeClick)
            RogRailIconBtn(Icons.Rounded.Settings, "Settings", "overlay_settings", onClick = callbacks.onSettingsClick)
            RogRailIconBtn(Icons.Rounded.SportsEsports, "Games", "overlay_games", onClick = callbacks.onGamesClick)
            RogRailIconBtn(Icons.Rounded.KeyboardArrowDown, "Minimize", "overlay_g_handle", onClick = callbacks.onMinimizeClick)
            RogRailIconBtn(Icons.Rounded.PowerSettingsNew, "Power Exit", "overlay_power", tint = RogCrimson, onClick = callbacks.onPowerExitClick)
        }

        Spacer(modifier = Modifier.width(6.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            RogRailPillBtn(
                label = if (settings.crosshairStyle == CrosshairStyle.NONE) "Crosshair" else settings.crosshairStyle.label,
                icon = Icons.Rounded.MyLocation,
                active = settings.crosshairStyle != CrosshairStyle.NONE,
                testTag = "overlay_tool_crosshair",
                onClick = callbacks.onCycleCrosshair
            )
            RogRailPillBtn(
                label = "GPU ${settings.frameRateTarget}Hz",
                icon = Icons.Rounded.Memory,
                active = settings.frameRateTarget > 60 || settings.highFpsModeEnabled,
                testTag = "update11_gpu_hz_pill",
                onClick = callbacks.onCycleFrameRate
            )
        }
    }
}

@Composable
private fun RogRailIconBtn(
    icon: ImageVector,
    description: String,
    testTag: String,
    tint: Color = TextPrimary,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .testTag(testTag)
            .size(22.dp)
            .clip(CircleShape)
            .background(RogBladeSurface)
            .border(0.7.dp, CyberBorder.copy(alpha = 0.65f), CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = description, tint = tint, modifier = Modifier.size(11.dp))
    }
}

@Composable
private fun RogRailPillBtn(
    label: String,
    icon: ImageVector,
    active: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .testTag(testTag)
            .clip(RoundedCornerShape(7.dp))
            .background(if (active) RogCrimson.copy(alpha = 0.22f) else RogBladeSurface)
            .border(0.9.dp, if (active) RogCrimson else CyberBorder, RoundedCornerShape(7.dp))
            .clickable { onClick() }
            .padding(horizontal = 6.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(icon, contentDescription = label, tint = if (active) RogCrimson else TextSecondary, modifier = Modifier.size(11.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp, fontWeight = FontWeight.SemiBold),
            color = if (active) Color.White else TextSecondary,
            maxLines = 1
        )
    }
}
