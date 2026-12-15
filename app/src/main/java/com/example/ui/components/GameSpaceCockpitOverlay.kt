package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameTurboSettings
import com.example.data.GamingOverlayPerfUiState
import com.example.data.HardwareTelemetry
import com.example.ui.theme.RajdhaniFontFamily

/**
 * Mode B ONLY: Full Landscape Game Space 3-Zone Overlay.
 * Left Panel (24-28% width) | Open Non-Blocking Center Game Area (44-52% width) | Right Panel (24-28% width).
 */
@Composable
internal fun GameSpaceCockpitOverlayContent(
    isWideLandscape: Boolean,
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    overlayPerfState: GamingOverlayPerfUiState,
    showFrameDropBanner: Boolean = false,
    brightnessFraction: Float,
    volumeFraction: Float,
    autoBrightness: Boolean,
    stopwatchSeconds: Long,
    isStopwatchRunning: Boolean,
    statusMessage: String?,
    activeGamePackage: String?,
    callbacks: OverlayCallbacks,
    onOpenAudioProSheet: () -> Unit,
    onOpenColorFxSheet: () -> Unit,
    onOpenNoCallsNotice: () -> Unit,
    onOpen120HzAssistant: () -> Unit
) {
    val entrance = remember(settings.lowRamOverlayMode) {
        Animatable(if (settings.lowRamOverlayMode) 1f else 0f)
    }
    LaunchedEffect(settings.lowRamOverlayMode) {
        if (settings.lowRamOverlayMode) {
            entrance.snapTo(1f)
        } else {
            entrance.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.84f, stiffness = Spring.StiffnessMediumLow)
            )
        }
    }

    val reactorPulse = if (!settings.lowRamOverlayMode) {
        val inf = rememberInfiniteTransition(label = "modeb_reactor_pulse")
        val p by inf.animateFloat(
            initialValue = 0.86f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "modeb_pulse_alpha"
        )
        p
    } else {
        0.92f
    }

    var leftTab by remember { mutableIntStateOf(0) }
    var compactSideTab by remember { mutableIntStateOf(0) }

    BoxWithConstraints(
        modifier = Modifier
            .testTag("overlay_gamespace_cockpit_root")
            .fillMaxSize()
    ) {
        if (isWideLandscape) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
            ) {
                // LEFT PANEL (~26% width: Gaming Tuning + Profiles + Brightness Slider)
                ModeBLeftTuningPanel(
                    settings = settings,
                    telemetry = telemetry,
                    brightnessFraction = brightnessFraction,
                    reactorPulse = reactorPulse,
                    leftTab = leftTab,
                    onSelectLeftTab = { leftTab = it },
                    callbacks = callbacks,
                    useBevelShape = true,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .fillMaxWidth(0.26f)
                        .graphicsLayer {
                            val t = entrance.value.coerceIn(0f, 1f)
                            alpha = 0.25f + 0.75f * t
                            translationX = -120f * (1f - t)
                        }
                )

                // CENTER GAMEPLAY VIEWPORT (~48% width: Top Status + Open Center + Bottom Status)
                // Does NOT attach a clickable scrim so center touches always remain unobstructed.
                Box(
                    modifier = Modifier
                        .testTag("gamespace_center_viewport")
                        .align(Alignment.Center)
                        .fillMaxWidth(0.48f)
                        .fillMaxHeight()
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Column(
                        modifier = Modifier.align(Alignment.TopCenter),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ModeBTopStatusStrip(
                            settings = settings,
                            telemetry = telemetry
                        )
                        if (showFrameDropBanner) {
                            FrameDropAlertPill(
                                riskLevel = overlayPerfState.frameDropRisk.level,
                                onMitigateOneTap = callbacks.onApplyFrameDropMitigation,
                                onSnooze = callbacks.onSnoozeFrameDropWarning
                            )
                        }
                        if (settings.edgeMistouchGuard) {
                            ModeBTouchLockBadge(
                                onUnlock = { callbacks.onToggleEdgeMistouchGuard(false) }
                            )
                        }
                    }

                    ModeBBottomStatusArea(
                        settings = settings,
                        telemetry = telemetry,
                        brightnessFraction = brightnessFraction,
                        volumeFraction = volumeFraction,
                        autoBrightness = autoBrightness,
                        stopwatchSeconds = stopwatchSeconds,
                        isStopwatchRunning = isStopwatchRunning,
                        statusMessage = statusMessage,
                        activeGamePackage = activeGamePackage,
                        callbacks = callbacks,
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }

                // RIGHT PANEL (~26% width: Quick Controls 2-column grid + Volume + Minimize/Close)
                ModeBRightQuickPanel(
                    settings = settings,
                    telemetry = telemetry,
                    overlayPerfState = overlayPerfState,
                    volumeFraction = volumeFraction,
                    stopwatchSeconds = stopwatchSeconds,
                    isStopwatchRunning = isStopwatchRunning,
                    reactorPulse = reactorPulse,
                    callbacks = callbacks,
                    onOpenAudioProSheet = onOpenAudioProSheet,
                    onOpenColorFxSheet = onOpenColorFxSheet,
                    onOpenNoCallsNotice = onOpenNoCallsNotice,
                    onOpen120HzAssistant = onOpen120HzAssistant,
                    useBevelShape = true,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxWidth(0.26f)
                        .graphicsLayer {
                            val t = entrance.value.coerceIn(0f, 1f)
                            alpha = 0.25f + 0.75f * t
                            translationX = 120f * (1f - t)
                        }
                )
            }
        } else {
            // Compact Adaptive Fallback if momentarily opened on narrow portrait viewport
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                ModeBTopStatusStrip(
                    settings = settings,
                    telemetry = telemetry,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
                if (showFrameDropBanner) {
                    FrameDropAlertPill(
                        riskLevel = overlayPerfState.frameDropRisk.level,
                        onMitigateOneTap = callbacks.onApplyFrameDropMitigation,
                        onSnooze = callbacks.onSnoozeFrameDropWarning,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(370.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(ModeBColors.PanelBackground)
                        .border(1.2.dp, ModeBColors.PrimaryRed, RoundedCornerShape(14.dp))
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Left • Tuning", "Right • Quick Controls").forEachIndexed { idx, title ->
                            val selected = compactSideTab == idx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("modeb_compact_tab_$idx")
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(if (selected) ModeBColors.PrimaryRed else ModeBColors.CardBackground)
                                    .clickable { compactSideTab = idx }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = RajdhaniFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    ),
                                    color = ModeBColors.TextPrimary
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        if (compactSideTab == 0) {
                            ModeBLeftTuningPanel(
                                settings = settings,
                                telemetry = telemetry,
                                brightnessFraction = brightnessFraction,
                                reactorPulse = reactorPulse,
                                leftTab = leftTab,
                                onSelectLeftTab = { leftTab = it },
                                callbacks = callbacks,
                                useBevelShape = false,
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            ModeBRightQuickPanel(
                                settings = settings,
                                telemetry = telemetry,
                                overlayPerfState = overlayPerfState,
                                volumeFraction = volumeFraction,
                                stopwatchSeconds = stopwatchSeconds,
                                isStopwatchRunning = isStopwatchRunning,
                                reactorPulse = reactorPulse,
                                callbacks = callbacks,
                                onOpenAudioProSheet = onOpenAudioProSheet,
                                onOpenColorFxSheet = onOpenColorFxSheet,
                                onOpenNoCallsNotice = onOpenNoCallsNotice,
                                onOpen120HzAssistant = onOpen120HzAssistant,
                                useBevelShape = false,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    ModeBBottomStatusArea(
                        settings = settings,
                        telemetry = telemetry,
                        brightnessFraction = brightnessFraction,
                        volumeFraction = volumeFraction,
                        autoBrightness = autoBrightness,
                        stopwatchSeconds = stopwatchSeconds,
                        isStopwatchRunning = isStopwatchRunning,
                        statusMessage = statusMessage,
                        activeGamePackage = activeGamePackage,
                        callbacks = callbacks,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            }
        }
    }
}
