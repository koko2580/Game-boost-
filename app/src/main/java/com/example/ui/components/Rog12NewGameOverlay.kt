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
import androidx.compose.foundation.layout.wrapContentHeight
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CpuMode
import com.example.data.CpuUnitFormat
import com.example.data.CrosshairSlotProfile
import com.example.data.CrosshairStyle
import com.example.data.GameTurboSettings
import com.example.data.GamingOverlayPerfUiState
import com.example.data.HardwareTelemetry
import com.example.data.NetworkRadarSnapshot
import com.example.data.TacticalTimerCatalog
import com.example.data.TacticalTimerItem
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
private val RogObsidianTop = Color(0xEE0A0D16)
private val RogObsidianBottom = Color(0xF606080F)
private val RogSlotGlass = Color(0xCC111624)
private val RogCoreGlass = Color(0xEB0C101B)

/**
 * ROG 1.2 New Overlay — Sculpted Cyber-Wing HUD matching the hand-drawn blueprint:
 * - Unified curved-rail chassis with open V-jaw boomerang wings on Left (< MHz) and Right (> RAM)
 * - Sweeping S-curve divider ribs separating A/B (left) and C/D (right) around the Center Core Box
 * - Staged cyber-unfold entrance animation (center core -> horizontal wing flare & rail laser sweep)
 * - Slim non-intrusive bottom footprint; inline Voice FX (Slot C) & Tactical Tools (Slot D) drawers open cleanly above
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
    crosshairSlots: List<CrosshairSlotProfile> = CrosshairSlotProfile.defaultSlots(),
    tacticalTimers: List<TacticalTimerItem> = TacticalTimerCatalog.defaults(),
    networkRadar: NetworkRadarSnapshot = NetworkRadarSnapshot(),
    compactWindowMode: Boolean = false
) {
    var toolsDrawerOpen by remember { mutableStateOf(false) }
    var voiceDrawerOpen by remember { mutableStateOf(false) }
    var boostSurgeTick by remember { mutableIntStateOf(0) }

    // Stage 1 (Core materialize) & Stage 2 (Wing horizontal cyber unfold) entrance animation
    val coreDeploy = remember { Animatable(0f) }
    val wingsDeploy = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        if (settings.lowRamOverlayMode) {
            coreDeploy.animateTo(1f, animationSpec = tween(90))
            wingsDeploy.animateTo(1f, animationSpec = tween(110))
        } else {
            coreDeploy.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 140, easing = FastOutSlowInEasing)
            )
            wingsDeploy.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing)
            )
        }
    }

    // Surge flash across MHz & RAM boomerang tracks on 1-Tap Boost
    val surgeFlash = remember { Animatable(0f) }
    LaunchedEffect(boostSurgeTick) {
        if (boostSurgeTick > 0) {
            surgeFlash.snapTo(1f)
            surgeFlash.animateTo(0f, animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing))
        }
    }

    // Continuous kinetic sweep for MHz & RAM wing bars (paused in Low-RAM mode)
    val sweepPhase = if (!settings.lowRamOverlayMode) {
        val transition = rememberInfiniteTransition(label = "rog12_energy_sweep")
        val anim by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1850, easing = LinearEasing),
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

    val dockCluster: @Composable (Modifier) -> Unit = { clusterMod ->
        Column(
            modifier = clusterMod
                .then(if (!compactWindowMode) Modifier.safeDrawingPadding() else Modifier)
                .padding(horizontal = if (isWideLandscape) 8.dp else 4.dp, vertical = 4.dp)
                .widthIn(max = if (isWideLandscape) 740.dp else 456.dp)
                .fillMaxWidth()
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

            // Expandable Drawers open cleanly ABOVE the sculpted cyber-wing silhouette
            AnimatedVisibility(
                visible = voiceDrawerOpen || toolsDrawerOpen,
                enter = fadeIn(tween(180)) + expandVertically(tween(220)),
                exit = fadeOut(tween(150)) + shrinkVertically(tween(180))
            ) {
                Box(
                    modifier = Modifier
                        .widthIn(max = if (isWideLandscape) 640.dp else 432.dp)
                        .fillMaxWidth()
                        .heightIn(max = if (isWideLandscape) 136.dp else 192.dp)
                        .clip(CutCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = 6.dp, bottomEnd = 6.dp))
                        .background(Color(0xEE0B0E17))
                        .border(1.dp, RogCrimson.copy(alpha = 0.65f), CutCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = 6.dp, bottomEnd = 6.dp))
                        .verticalScroll(rememberScrollState())
                        .padding(6.dp)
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
                            brightnessFraction = brightnessFraction,
                            volumeFraction = volumeFraction,
                            autoBrightness = autoBrightness,
                            crosshairSlots = crosshairSlots,
                            tacticalTimers = tacticalTimers,
                            networkRadar = networkRadar,
                            callbacks = callbacks
                        )
                    }
                }
            }

            // MAIN SCULPTED ROG 1.2 NEW CYBER-WING CHASSIS (Single cohesive silhouette)
            BoxWithConstraints(
                modifier = Modifier
                    .testTag("rog12_dock_surface")
                    .fillMaxWidth()
                    .graphicsLayer {
                        val c = coreDeploy.value.coerceIn(0f, 1f)
                        val w = wingsDeploy.value.coerceIn(0f, 1f)
                        alpha = c
                        scaleX = 0.62f + 0.38f * w
                        scaleY = 0.78f + 0.22f * c
                        translationY = (1f - c) * 28f
                    }
            ) {
                val narrow = maxWidth < 340.dp
                val wingRatio = if (narrow) 0.175f else 0.185f
                val chassisHeight = if (narrow) 156.dp else 160.dp

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(chassisHeight)
                ) {
                    // LAYER 1: Custom Sculpted Silhouette + Open V-Jaws + Sweeping S-Ribs + Center Core Outline
                    Rog12SculptedChassisCanvas(
                        wingFraction = wingRatio,
                        sweepPhase = sweepPhase,
                        wingsDeploy = wingsDeploy.value,
                        surgeBoost = surgeFlash.value,
                        turboXActive = settings.turboXMode,
                        modifier = Modifier.fillMaxSize()
                    )

                    // LAYER 2: Interactive Ergonomic Controls nested strictly inside the sculpted cavities
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Top Spine Telemetry Strip integrated along the arched top rail
                        Rog12TopTelemetryRidge(
                            settings = settings,
                            telemetry = telemetry,
                            sweepPhase = sweepPhase,
                            onHideDock = callbacks.onMinimizeClick,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(22.dp)
                                .padding(horizontal = if (narrow) 20.dp else 30.dp)
                        )

                        // Center Sculpted Cockpit: [Left MHz V-Wing] [A / Rib / B] [Center Core] [C / Rib / D] [Right RAM V-Wing]
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(horizontal = 2.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // LEFT V-JAW WING: MHz animation
                            Rog12BoomerangGaugeWing(
                                isLeftWing = true,
                                valueText = if (settings.cpuUnitFormat == CpuUnitFormat.GHZ && telemetry.cpuFreqMHz > 0) {
                                    String.format(Locale.US, "%.2f", telemetry.cpuFreqMHz / 1000f)
                                } else if (telemetry.cpuFreqMHz > 0) {
                                    "${telemetry.cpuFreqMHz}"
                                } else {
                                    "2400"
                                },
                                unitText = if (settings.cpuUnitFormat == CpuUnitFormat.GHZ) "GHz" else "MHz",
                                fillRatio = animatedMhzRatio,
                                sweepPhase = sweepPhase,
                                surgeBoost = surgeFlash.value,
                                primaryColor = ElectricCyan,
                                secondaryColor = RogCrimson,
                                testTag = "rog12_mhz_wing",
                                modifier = Modifier
                                    .weight(wingRatio)
                                    .fillMaxHeight()
                            )

                            // LEFT CAVITY: Slot A (top-left) / S-Curve Divider Gap / Slot B (bottom-left)
                            Column(
                                modifier = Modifier
                                    .weight(0.195f)
                                    .fillMaxHeight()
                                    .padding(horizontal = if (narrow) 2.dp else 4.dp, vertical = 1.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Rog12CavitySlotChip(
                                    slotTag = "A",
                                    title = "COOL",
                                    subtitle = if (overlayPerfState.xCoolingEngineActive) "ACTIVE" else "${telemetry.batteryTempCelsius.toInt().coerceAtLeast(30)}°C",
                                    icon = Icons.Rounded.AcUnit,
                                    active = overlayPerfState.xCoolingEngineActive,
                                    accentColor = ElectricCyan,
                                    alignEnd = false,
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

                                // Runway gap so the glowing sweeping S-curve divider rib stays visible
                                Spacer(modifier = Modifier.height(10.dp))

                                Rog12CavitySlotChip(
                                    slotTag = "B",
                                    title = "${settings.frameRateTarget}FPS",
                                    subtitle = if (settings.frameRateTarget > 60 || settings.highFpsModeEnabled) "HIGH" else "STD",
                                    icon = Icons.Rounded.Speed,
                                    active = settings.frameRateTarget > 60 || settings.highFpsModeEnabled,
                                    accentColor = RogCrimson,
                                    alignEnd = false,
                                    testTag = "overlay_tool_framerate",
                                    slotTestTag = "rog12_slot_b",
                                    onClick = callbacks.onCycleFrameRate,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                )
                            }

                            // CENTER RECTANGULAR CORE BOX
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
                                    .weight(0.24f)
                                    .fillMaxHeight()
                                    .padding(horizontal = 2.dp, vertical = 2.dp)
                            )

                            // RIGHT CAVITY: Slot C (top-right) / S-Curve Divider Gap / Slot D (bottom-right)
                            Column(
                                modifier = Modifier
                                    .weight(0.195f)
                                    .fillMaxHeight()
                                    .padding(horizontal = if (narrow) 2.dp else 4.dp, vertical = 1.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Rog12CavitySlotChip(
                                    slotTag = "C",
                                    title = if (voiceState.params.enabled) "FX ON" else "VOICE",
                                    subtitle = if (voiceDrawerOpen) "OPEN" else "CHANGER",
                                    icon = Icons.Rounded.Mic,
                                    active = voiceDrawerOpen || voiceState.params.enabled,
                                    accentColor = ElectricCyan,
                                    alignEnd = true,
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

                                // Runway gap so the glowing sweeping S-curve divider rib stays visible
                                Spacer(modifier = Modifier.height(10.dp))

                                Rog12CavitySlotChip(
                                    slotTag = "D",
                                    title = "TOOLS",
                                    subtitle = if (toolsDrawerOpen) "CLOSE" else "CTRL",
                                    icon = Icons.Rounded.Tune,
                                    active = toolsDrawerOpen,
                                    accentColor = CyberAmber,
                                    alignEnd = true,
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

                            // RIGHT V-JAW WING: RAM animation
                            Rog12BoomerangGaugeWing(
                                isLeftWing = false,
                                valueText = "${telemetry.ramUsedPercent}%",
                                unitText = "RAM",
                                fillRatio = animatedRamRatio,
                                sweepPhase = 1f - sweepPhase,
                                surgeBoost = surgeFlash.value,
                                primaryColor = RogCrimson,
                                secondaryColor = CyberAmber,
                                testTag = "rog12_ram_wing",
                                modifier = Modifier
                                    .weight(wingRatio)
                                    .fillMaxHeight()
                            )
                        }

                        // Bottom Spine Utility Strip tucked neatly inside the curved bottom rail
                        Rog12BottomUtilityBar(
                            settings = settings,
                            isWideLandscape = isWideLandscape,
                            callbacks = callbacks,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(24.dp)
                                .padding(horizontal = if (narrow) 20.dp else 30.dp)
                        )
                    }
                }
            }
        }
    }

    if (compactWindowMode) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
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

/**
 * Draws the single cohesive sculpted ROG 1.2 New chassis geometry:
 * - Smooth arched top & bottom horizontal rails
 * - Open-mouth left & right V-jaw notches
 * - Sweeping S-curve divider ribs separating A/B (left) and C/D (right)
 * - Central rectangular core outline & entrance energy laser trace
 */
@Composable
private fun Rog12SculptedChassisCanvas(
    wingFraction: Float,
    sweepPhase: Float,
    wingsDeploy: Float,
    surgeBoost: Float,
    turboXActive: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokePx = 1.5.dp.toPx()

        // Outer unified sculpted cyber-wing silhouette (transparent outside this path)
        val chassisPath = Path().apply {
            moveTo(w * 0.015f, h * 0.14f)
            cubicTo(w * 0.28f, h * 0.03f, w * 0.72f, h * 0.02f, w * 0.985f, h * 0.14f)
            // Right V-jaw mouth notch (open >)
            lineTo(w * 0.865f, h * 0.50f)
            lineTo(w * 0.985f, h * 0.88f)
            // Bottom arched rail
            cubicTo(w * 0.72f, h * 0.98f, w * 0.28f, h * 0.98f, w * 0.015f, h * 0.88f)
            // Left V-jaw mouth notch (open <)
            lineTo(w * 0.135f, h * 0.50f)
            close()
        }

        // Fill sculpted obsidian cyber-glass
        drawPath(
            path = chassisPath,
            brush = Brush.verticalGradient(listOf(RogObsidianTop, RogObsidianBottom))
        )

        // Subtle inner cyber mesh lines & entrance sweep clipped strictly inside sculpted silhouette
        clipPath(chassisPath) {
            val scanX = w * sweepPhase
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        (if (surgeBoost > 0.1f) EmeraldBright else if (turboXActive) ElectricCyan else RogCrimson).copy(alpha = 0.10f + surgeBoost * 0.14f),
                        Color.Transparent
                    ),
                    startX = scanX - w * 0.18f,
                    endX = scanX + w * 0.18f
                )
            )
            // Delicate inner top & bottom rail accent tracks
            drawPath(
                path = Path().apply {
                    moveTo(w * 0.05f, h * 0.17f)
                    cubicTo(w * 0.30f, h * 0.075f, w * 0.70f, h * 0.065f, w * 0.95f, h * 0.17f)
                },
                color = CyberBorder.copy(alpha = 0.50f),
                style = Stroke(width = 0.9.dp.toPx(), cap = StrokeCap.Round)
            )
            drawPath(
                path = Path().apply {
                    moveTo(w * 0.05f, h * 0.84f)
                    cubicTo(w * 0.30f, h * 0.925f, w * 0.70f, h * 0.925f, w * 0.95f, h * 0.84f)
                },
                color = CyberBorder.copy(alpha = 0.45f),
                style = Stroke(width = 0.9.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        // Outer metallic ROG Crimson <-> Electric Cyan perimeter frame
        drawPath(
            path = chassisPath,
            brush = Brush.horizontalGradient(
                listOf(
                    ElectricCyan.copy(alpha = 0.82f),
                    RogCrimson.copy(alpha = 0.88f),
                    ElectricCyan.copy(alpha = 0.82f)
                )
            ),
            style = Stroke(width = strokePx, join = StrokeJoin.Round, cap = StrokeCap.Round)
        )

        // Left & Right Sweeping S-Curve Divider Ribs (matching the almond/wave lines in the sketch)
        val leftRibStart = wingFraction * w + w * 0.01f
        val centerLeftEdge = (wingFraction + 0.195f) * w
        val centerRightEdge = (wingFraction + 0.195f + 0.24f) * w
        val rightRibEnd = (1f - wingFraction) * w - w * 0.01f

        val ribProgress = wingsDeploy.coerceIn(0f, 1f)
        if (ribProgress > 0.05f) {
            // Left S-curve + double-arc cyber almond dividing Slot A (top) & Slot B (bottom)
            val leftRibUpper = Path().apply {
                moveTo(leftRibStart, h * 0.56f)
                cubicTo(
                    leftRibStart + (centerLeftEdge - leftRibStart) * 0.35f, h * 0.43f,
                    leftRibStart + (centerLeftEdge - leftRibStart) * 0.68f, h * 0.47f,
                    centerLeftEdge, h * 0.50f
                )
            }
            val leftRibLower = Path().apply {
                moveTo(leftRibStart, h * 0.56f)
                cubicTo(
                    leftRibStart + (centerLeftEdge - leftRibStart) * 0.38f, h * 0.54f,
                    leftRibStart + (centerLeftEdge - leftRibStart) * 0.72f, h * 0.53f,
                    centerLeftEdge, h * 0.50f
                )
            }
            drawPath(
                path = leftRibUpper,
                color = ElectricCyan.copy(alpha = 0.75f * ribProgress),
                style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)
            )
            drawPath(
                path = leftRibLower,
                color = RogCrimson.copy(alpha = 0.58f * ribProgress),
                style = Stroke(width = 1.1.dp.toPx(), cap = StrokeCap.Round)
            )

            // Right mirrored sweeping S-curve dividing Slot C (top) & Slot D (bottom)
            val rightRib = Path().apply {
                moveTo(centerRightEdge, h * 0.51f)
                cubicTo(
                    centerRightEdge + (rightRibEnd - centerRightEdge) * 0.32f, h * 0.57f,
                    centerRightEdge + (rightRibEnd - centerRightEdge) * 0.70f, h * 0.59f,
                    rightRibEnd, h * 0.47f
                )
            }
            drawPath(
                path = rightRib,
                color = RogCrimson.copy(alpha = 0.78f * ribProgress),
                style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)
            )
            drawPath(
                path = rightRib,
                color = ElectricCyan.copy(alpha = 0.45f * ribProgress),
                style = Stroke(
                    width = 1.0.dp.toPx(),
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), phase = sweepPhase * 40f)
                )
            )
        }

        // Central Rectangular Core Highlight Bevel
        drawRoundRect(
            color = RogCrimson.copy(alpha = 0.32f + surgeBoost * 0.4f),
            topLeft = Offset(centerLeftEdge - 1.dp.toPx(), h * 0.16f),
            size = Size((centerRightEdge - centerLeftEdge) + 2.dp.toPx(), h * 0.68f),
            cornerRadius = CornerRadius(6.dp.toPx()),
            style = Stroke(width = 1.dp.toPx())
        )
    }
}

/**
 * Custom Canvas V-Jaw Boomerang Track (Left: MHz animation, Right: RAM animation):
 * Draws double-walled angled upper & lower boomerang arms containing kinetic segmented bars
 * matching the left & right wing drawings in the sketch.
 */
@Composable
private fun Rog12BoomerangGaugeWing(
    isLeftWing: Boolean,
    valueText: String,
    unitText: String,
    fillRatio: Float,
    sweepPhase: Float,
    surgeBoost: Float,
    primaryColor: Color,
    secondaryColor: Color,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.testTag(testTag),
        contentAlignment = if (isLeftWing) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Double-walled boomerang / open V-jaw track outline matching user's drawing
            val boomerangOutline = Path().apply {
                if (isLeftWing) {
                    moveTo(w * 0.05f, h * 0.10f)
                    lineTo(w * 0.90f, h * 0.36f)
                    lineTo(w * 0.90f, h * 0.64f)
                    lineTo(w * 0.05f, h * 0.90f)
                    lineTo(w * 0.42f, h * 0.50f)
                    close()
                } else {
                    moveTo(w * 0.95f, h * 0.10f)
                    lineTo(w * 0.10f, h * 0.36f)
                    lineTo(w * 0.10f, h * 0.64f)
                    lineTo(w * 0.95f, h * 0.90f)
                    lineTo(w * 0.58f, h * 0.50f)
                    close()
                }
            }
            drawPath(
                path = boomerangOutline,
                color = Color(0xCC111726)
            )
            drawPath(
                path = boomerangOutline,
                brush = Brush.verticalGradient(listOf(primaryColor.copy(alpha = 0.85f), secondaryColor.copy(alpha = 0.85f))),
                style = Stroke(width = 1.25.dp.toPx(), join = StrokeJoin.Round, cap = StrokeCap.Round)
            )

            // Draw 4 segmented cells along the UPPER angled jaw arm + 4 along the LOWER angled jaw arm
            val armSegments = 4
            val activeTotal = (fillRatio * (armSegments * 2)).coerceIn(1f, (armSegments * 2).toFloat())

            for (arm in 0..1) {
                val isUpper = arm == 0
                for (i in 0 until armSegments) {
                    val segIdx = if (isUpper) (armSegments - 1 - i) else (armSegments + i)
                    val t0 = i / armSegments.toFloat()
                    val t1 = (i + 0.72f) / armSegments.toFloat()
                    val normPos = segIdx / (armSegments * 2f - 1f)

                    // Outer arm edge -> Inner arm edge interpolation
                    val yOuter0 = if (isUpper) lerp(h * 0.15f, h * 0.39f, t0) else lerp(h * 0.61f, h * 0.85f, t0)
                    val yOuter1 = if (isUpper) lerp(h * 0.15f, h * 0.39f, t1) else lerp(h * 0.61f, h * 0.85f, t1)
                    val yInnerOffset = h * 0.10f

                    val xStart0: Float
                    val xStart1: Float
                    val xEnd0: Float
                    val xEnd1: Float
                    if (isLeftWing) {
                        xStart0 = if (isUpper) lerp(w * 0.14f, w * 0.78f, t0) else lerp(w * 0.78f, w * 0.14f, t0)
                        xStart1 = if (isUpper) lerp(w * 0.14f, w * 0.78f, t1) else lerp(w * 0.78f, w * 0.14f, t1)
                        xEnd0 = xStart0 - w * 0.12f
                        xEnd1 = xStart1 - w * 0.12f
                    } else {
                        xStart0 = if (isUpper) lerp(w * 0.86f, w * 0.22f, t0) else lerp(w * 0.22f, w * 0.86f, t0)
                        xStart1 = if (isUpper) lerp(w * 0.86f, w * 0.22f, t1) else lerp(w * 0.22f, w * 0.86f, t1)
                        xEnd0 = xStart0 + w * 0.12f
                        xEnd1 = xStart1 + w * 0.12f
                    }

                    val distFromSweep = abs(normPos - sweepPhase)
                    val shimmer = (1f - (distFromSweep * 3.0f).coerceIn(0f, 1f)) * 0.45f
                    val isLit = segIdx < activeTotal
                    val alpha = if (isLit) (0.58f + shimmer + surgeBoost * 0.42f).coerceIn(0f, 1f) else 0.15f

                    val barColor = when {
                        surgeBoost > 0.15f -> EmeraldBright.copy(alpha = alpha)
                        isUpper -> primaryColor.copy(alpha = alpha)
                        else -> secondaryColor.copy(alpha = alpha)
                    }

                    val cellPath = Path().apply {
                        moveTo(xStart0, yOuter0)
                        lineTo(xStart1, yOuter1)
                        lineTo(xEnd1, if (isUpper) yOuter1 + yInnerOffset else yOuter1 - yInnerOffset)
                        lineTo(xEnd0, if (isUpper) yOuter0 + yInnerOffset else yOuter0 - yInnerOffset)
                        close()
                    }
                    drawPath(cellPath, color = barColor)
                }
            }
        }

        // Crisp telemetry badge anchored right at the inner V-elbow
        Column(
            modifier = Modifier
                .padding(horizontal = 3.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xE0080B13))
                .border(0.7.dp, primaryColor.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
                .padding(horizontal = 4.dp, vertical = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 9.sp,
                    lineHeight = 9.5.sp
                ),
                color = Color.White,
                maxLines = 1
            )
            Text(
                text = unitText,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 7.sp,
                    lineHeight = 7.5.sp
                ),
                color = primaryColor,
                maxLines = 1
            )
        }
    }
}

private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t

@Composable
private fun Rog12TopTelemetryRidge(
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    sweepPhase: Float,
    onHideDock: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fpsStr = if (telemetry.actualFps > 0) "${telemetry.actualFps} FPS" else "LIVE"
    val tempStr = if (telemetry.batteryTempCelsius > 0f) String.format(Locale.US, "%.1f°C", telemetry.batteryTempCelsius) else "COOL"
    val pingStr = telemetry.pingMs?.let { "${it}ms" } ?: telemetry.networkType.ifBlank { "NET" }
    val batStr = if (telemetry.batteryPercent >= 0) "${telemetry.batteryPercent}%" else "BAT"

    Row(
        modifier = modifier.testTag("rog12_top_telemetry_ridge"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = "ROG 1.2",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontStyle = FontStyle.Italic,
                    fontSize = 9.sp,
                    lineHeight = 10.sp
                ),
                color = RogCrimson
            )
            Text("|", color = TextMuted, fontSize = 8.5.sp, lineHeight = 10.sp)
            Text(fpsStr, style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold, fontSize = 9.sp, lineHeight = 10.sp), color = EmeraldBright)
            Text("|", color = TextMuted, fontSize = 8.5.sp, lineHeight = 10.sp)
            Text(tempStr, style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold, fontSize = 9.sp, lineHeight = 10.sp), color = if (telemetry.batteryTempCelsius >= 40f) CyberAmber else TextPrimary)
            Text("|", color = TextMuted, fontSize = 8.5.sp, lineHeight = 10.sp)
            Text(pingStr, style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold, fontSize = 9.sp, lineHeight = 10.sp), color = ElectricCyan)
            Text("|", color = TextMuted, fontSize = 8.5.sp, lineHeight = 10.sp)
            Text(batStr, style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold, fontSize = 9.sp, lineHeight = 10.sp), color = CyberAmber)
            if (settings.turboXMode) {
                Text("|", color = TextMuted, fontSize = 8.5.sp, lineHeight = 10.sp)
                Text(
                    text = "X-ON",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 8.5.sp,
                        lineHeight = 10.sp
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
                .background(RogCrimson.copy(alpha = 0.28f))
                .border(0.8.dp, RogCrimson, RoundedCornerShape(999.dp))
                .clickable { onHideDock() }
                .padding(horizontal = 7.dp, vertical = 1.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Hide overlay", tint = Color.White, modifier = Modifier.size(10.dp))
            Text(
                text = "HIDE",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold, fontSize = 8.sp, lineHeight = 10.sp),
                color = Color.White
            )
        }
    }
}

/**
 * Lightweight chamfered cyber-slot chip sitting cleanly inside the A, B, C, D cavities
 * above and below the sculpted sweeping S-curve divider ribs.
 */
@Composable
private fun Rog12CavitySlotChip(
    slotTag: String,
    title: String,
    subtitle: String,
    icon: ImageVector,
    active: Boolean,
    accentColor: Color,
    alignEnd: Boolean,
    testTag: String,
    slotTestTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = if (alignEnd) {
        CutCornerShape(topEnd = 9.dp, bottomStart = 7.dp, topStart = 3.dp, bottomEnd = 3.dp)
    } else {
        CutCornerShape(topStart = 9.dp, bottomEnd = 7.dp, topEnd = 3.dp, bottomStart = 3.dp)
    }
    val borderCol by animateColorAsState(
        targetValue = if (active) accentColor else CyberBorder.copy(alpha = 0.65f),
        animationSpec = tween(180),
        label = "rog_slot_${slotTag}_border"
    )
    val bgCol by animateColorAsState(
        targetValue = if (active) accentColor.copy(alpha = 0.24f) else RogSlotGlass,
        animationSpec = tween(180),
        label = "rog_slot_${slotTag}_bg"
    )

    Row(
        modifier = modifier
            .testTag(testTag)
            .clip(shape)
            .background(bgCol)
            .border(if (active) 1.dp else 0.7.dp, borderCol, shape)
            .clickable { onClick() }
            .padding(horizontal = 5.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .testTag(slotTestTag)
                .size(18.dp)
                .clip(CircleShape)
                .background(if (active) accentColor.copy(alpha = 0.30f) else Color(0xFF171E2E))
                .border(0.7.dp, if (active) accentColor else CyberBorder.copy(alpha = 0.55f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = "$slotTag $title",
                tint = if (active) Color.White else accentColor,
                modifier = Modifier.size(10.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    lineHeight = 9.5.sp
                ),
                color = if (active) Color.White else TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 7.sp,
                    lineHeight = 8.sp,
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
    val coreShape = RoundedCornerShape(6.dp)
    val glowAlpha = 0.55f + 0.25f * abs(sweepPhase - 0.5f) * 2f

    Column(
        modifier = modifier
            .testTag("rog12_center_core")
            .clip(coreShape)
            .background(RogCoreGlass)
            .border(1.1.dp, RogCrimson.copy(alpha = glowAlpha), coreShape)
            .padding(horizontal = 5.dp, vertical = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        // CPU Mode Selector Tabs (ECO / BAL / ACC / MAX)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(5.dp))
                .background(Color(0xFF070910))
                .padding(1.5.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            CpuMode.entries.forEach { mode ->
                val selected = settings.cpuMode == mode
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("overlay_cpu_${mode.name}")
                        .clip(RoundedCornerShape(3.5.dp))
                        .background(if (selected) RogCrimson.copy(alpha = 0.36f) else Color.Transparent)
                        .border(
                            width = if (selected) 0.7.dp else 0.dp,
                            color = if (selected) RogCrimson else Color.Transparent,
                            shape = RoundedCornerShape(3.5.dp)
                        )
                        .clickable { onSelectCpuMode(mode) }
                        .padding(vertical = 1.5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = mode.compactChipLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 7.5.sp,
                            lineHeight = 9.sp
                        ),
                        color = if (selected) Color.White else TextSecondary,
                        maxLines = 1
                    )
                }
            }
        }

        // Core FPS + TURBO X Strip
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
                    fontSize = 9.5.sp,
                    lineHeight = 11.sp
                ),
                color = EmeraldBright
            )
            Box(
                modifier = Modifier
                    .testTag("overlay_tool_turbo_x")
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (settings.turboXMode) ElectricCyan.copy(alpha = 0.25f) else Color(0xFF171C2A))
                    .border(0.7.dp, if (settings.turboXMode) ElectricCyan else CyberBorder, RoundedCornerShape(999.dp))
                    .clickable { onToggleTurboX() }
                    .padding(horizontal = 5.dp, vertical = 1.dp)
            ) {
                Text(
                    text = if (settings.turboXMode) "X-ON" else "TURBO X",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontStyle = FontStyle.Italic,
                        fontSize = 8.sp,
                        lineHeight = 9.5.sp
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
                .padding(horizontal = 5.dp, vertical = 2.5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Rounded.Bolt, contentDescription = "Boost RAM", tint = Color.White, modifier = Modifier.size(11.dp))
            Spacer(modifier = Modifier.width(2.dp))
            Text(
                text = "BOOST ${telemetry.ramUsedPercent}%",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    lineHeight = 11.sp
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
    brightnessFraction: Float,
    volumeFraction: Float,
    autoBrightness: Boolean,
    crosshairSlots: List<CrosshairSlotProfile>,
    tacticalTimers: List<TacticalTimerItem>,
    networkRadar: NetworkRadarSnapshot,
    callbacks: OverlayCallbacks
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("rog12_tools_drawer"),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            RogDrawerActionChip("Esports", Icons.Rounded.SportsEsports, settings.esportsModeEnabled, RogCrimson, "overlay_tool_esports") {
                callbacks.onToggleEsportsMode(!settings.esportsModeEnabled)
            }
            RogDrawerActionChip("Perf Boost", Icons.Rounded.Bolt, settings.performanceBoostActive, RogCrimson, "overlay_tool_perf_boost") {
                callbacks.onTogglePerformanceBoost(!settings.performanceBoostActive)
            }
            RogDrawerActionChip("Drop Guard", Icons.Rounded.Shield, settings.frameDropProtectionEnabled, EmeraldBright, "overlay_tool_drop_guard") {
                (callbacks.onOneTapDropGuard ?: {
                    callbacks.onToggleFrameDropProtection(!settings.frameDropProtectionEnabled)
                })()
            }
            RogDrawerActionChip("Deep Clean", Icons.Rounded.CleaningServices, false, EmeraldBright, "overlay_tool_storage_clean") {
                (callbacks.onOneTapStorageClean ?: callbacks.onRunPreLaunchStorageClean)()
            }
            RogDrawerActionChip(telemetry.pingMs?.let { "${it}ms" } ?: "Ping", Icons.Rounded.NetworkCheck, telemetry.pingMs != null, ElectricCyan, "overlay_tool_ping", callbacks.onPingTest)
            RogDrawerActionChip("DND", Icons.Rounded.DoNotDisturbOn, settings.dndMode, CyberAmber, "overlay_tool_dnd", callbacks.onToggleDnd)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.weight(1f)) {
                EsportsHorizontalSliderRow(Icons.Rounded.WbSunny, "Brightness", brightnessFraction, RogCrimson, callbacks.onBrightnessChange)
            }
            Box(modifier = Modifier.weight(1f)) {
                EsportsHorizontalSliderRow(Icons.AutoMirrored.Rounded.VolumeUp, "Volume", volumeFraction, ElectricCyan, callbacks.onVolumeChange)
            }
            Box(
                modifier = Modifier
                    .testTag("overlay_auto_brightness_btn")
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (autoBrightness) ElectricCyan.copy(alpha = 0.22f) else RogSlotGlass)
                    .border(0.8.dp, if (autoBrightness) ElectricCyan else CyberBorder, RoundedCornerShape(6.dp))
                    .clickable { callbacks.onToggleAutoBrightness() }
                    .padding(horizontal = 6.dp, vertical = 3.dp)
            ) {
                Text("AUTO", style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp, fontWeight = FontWeight.Bold), color = Color.White)
            }
        }

        EsportsQuickAppBar(shape = RoundedCornerShape(8.dp), callbacks = callbacks)
        OverlayPluginTimersBar(accent = RogCrimson, shape = RoundedCornerShape(8.dp))
        OverlayTacticalExtensionStrip(
            activeStyle = settings.crosshairStyle,
            crosshairSlots = crosshairSlots,
            tacticalTimers = tacticalTimers,
            networkRadar = networkRadar,
            mobaBubbleVisible = settings.v13MobaBubbleVisible,
            onApplyCrosshairSlot = callbacks.onApplyCrosshairSlot,
            onSaveCrosshairSlot = callbacks.onSaveCrosshairSlot,
            onToggleTimer = callbacks.onToggleTacticalTimer,
            onToggleMobaBubble = callbacks.onToggleMobaTimerBubble
        )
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
            .background(if (active) accent.copy(alpha = 0.22f) else RogSlotGlass)
            .border(0.8.dp, if (active) accent else CyberBorder.copy(alpha = 0.65f), RoundedCornerShape(7.dp))
            .clickable { onClick() }
            .padding(horizontal = 7.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(icon, contentDescription = label, tint = if (active) accent else TextSecondary, modifier = Modifier.size(11.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold, fontSize = 8.5.sp),
            color = if (active) Color.White else TextPrimary,
            maxLines = 1
        )
    }
}

@Composable
private fun Rog12BottomUtilityBar(
    settings: GameTurboSettings,
    isWideLandscape: Boolean,
    callbacks: OverlayCallbacks,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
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
                    letterSpacing = 0.6.sp,
                    fontSize = 8.5.sp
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
            .size(19.dp)
            .clip(CircleShape)
            .background(RogSlotGlass)
            .border(0.6.dp, CyberBorder.copy(alpha = 0.65f), CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = description, tint = tint, modifier = Modifier.size(10.dp))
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
            .clip(RoundedCornerShape(6.dp))
            .background(if (active) RogCrimson.copy(alpha = 0.24f) else RogSlotGlass)
            .border(0.8.dp, if (active) RogCrimson else CyberBorder, RoundedCornerShape(6.dp))
            .clickable { onClick() }
            .padding(horizontal = 5.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(icon, contentDescription = label, tint = if (active) RogCrimson else TextSecondary, modifier = Modifier.size(10.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.SemiBold),
            color = if (active) Color.White else TextSecondary,
            maxLines = 1
        )
    }
}
