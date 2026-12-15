package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameTurboSettings
import com.example.data.HardwareTelemetry
import com.example.ui.theme.RajdhaniFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Pure non-blocking geometric edge border frame flanking the open center gameplay viewport.
 * Safe to render inside a FLAG_NOT_TOUCHABLE WindowManager overlay.
 */
@Composable
internal fun ModeBCenterFramePassThroughLayer(
    modifier: Modifier = Modifier,
    leftRatio: Float = 0.26f,
    rightRatio: Float = 0.74f
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val lxTop = w * leftRatio
        val lxBot = w * (leftRatio - 0.036f)
        val rxTop = w * rightRatio
        val rxBot = w * (rightRatio + 0.036f)

        // Clean low-glare center bevel framing lines
        drawLine(
            color = ModeBColors.PrimaryRed.copy(alpha = 0.14f),
            start = Offset(lxTop, 0f),
            end = Offset(lxBot, h),
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = ModeBColors.PrimaryRed.copy(alpha = 0.62f),
            start = Offset(lxTop, 0f),
            end = Offset(lxBot, h),
            strokeWidth = 1.2.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = ModeBColors.PrimaryRed.copy(alpha = 0.14f),
            start = Offset(rxTop, 0f),
            end = Offset(rxBot, h),
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = ModeBColors.PrimaryRed.copy(alpha = 0.62f),
            start = Offset(rxTop, 0f),
            end = Offset(rxBot, h),
            strokeWidth = 1.2.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Composable
internal fun ModeBTopStatusStrip(
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    modifier: Modifier = Modifier
) {
    val batText = if (telemetry.batteryPercent >= 0) "${telemetry.batteryPercent}%" else "N/A"
    val tempText = if (telemetry.batteryTempCelsius > 0f) "${telemetry.batteryTempCelsius.toInt()}°C" else "N/A"
    val netText = if (telemetry.pingMs != null) "${telemetry.networkType} ${telemetry.pingMs}ms" else telemetry.networkType.ifBlank { "N/A" }
    val fpsText = if (telemetry.actualFps > 0) "${telemetry.actualFps}FPS" else "N/A"
    val hzText = if (telemetry.displayRefreshRateHz > 0) "${telemetry.displayRefreshRateHz}Hz" else "N/A"
    val profileText = settings.cpuMode.modeBLabel()

    Row(
        modifier = modifier
            .testTag("overlay_center_top_status")
            .clip(RoundedCornerShape(999.dp))
            .background(ModeBColors.PanelBackground.copy(alpha = 0.84f))
            .border(0.8.dp, ModeBColors.PrimaryRed.copy(alpha = 0.42f), RoundedCornerShape(999.dp))
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 9.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StatusBadgeText(batText, ModeBColors.SecondaryBlue)
        StatusDividerDot()
        StatusBadgeText(tempText, ModeBColors.TextPrimary)
        StatusDividerDot()
        StatusBadgeText(netText, ModeBColors.TextSecondary)
        StatusDividerDot()
        StatusBadgeText(fpsText, ModeBColors.PrimaryRed)
        StatusDividerDot()
        StatusBadgeText(profileText, ModeBColors.SecondaryBlue)
        StatusDividerDot()
        StatusBadgeText(hzText, ModeBColors.TextPrimary)
    }
}

@Composable
internal fun ModeBBottomStatusArea(
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    brightnessFraction: Float,
    volumeFraction: Float,
    autoBrightness: Boolean,
    stopwatchSeconds: Long,
    isStopwatchRunning: Boolean,
    statusMessage: String?,
    activeGamePackage: String?,
    callbacks: OverlayCallbacks,
    modifier: Modifier = Modifier
) {
    val clockLabel = remember(telemetry.batteryPercent, telemetry.ramUsedPercent) {
        SimpleDateFormat("HH:mm", Locale.US).format(Date())
    }
    val batText = if (telemetry.batteryPercent >= 0) "${telemetry.batteryPercent}%" else "N/A"
    val tempText = if (telemetry.batteryTempCelsius > 0f) "${telemetry.batteryTempCelsius.toInt()}°C" else "N/A"
    val audioText = when {
        settings.notificationMuteMode -> "MUTE"
        settings.effectSoundEnabled -> "PRO ${(volumeFraction * 100).toInt()}%"
        else -> "VOL ${(volumeFraction * 100).toInt()}%"
    }
    val brightText = if (autoBrightness) "AUTO" else "BRI ${(brightnessFraction * 100).toInt()}%"

    Column(
        modifier = modifier.padding(horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (statusMessage != null) {
            OverlayStatusPill(statusMessage, ModeBColors.PrimaryRed, RoundedCornerShape(999.dp))
        }

        if (isStopwatchRunning || stopwatchSeconds > 0L) {
            EsportsStopwatchBar(
                stopwatchSeconds = stopwatchSeconds,
                isRunning = isStopwatchRunning,
                accent = ModeBColors.PrimaryRed,
                shape = RoundedCornerShape(8.dp),
                onToggle = callbacks.onToggleStopwatch,
                onReset = callbacks.onResetStopwatch
            )
        }

        if (activeGamePackage.isNullOrBlank()) {
            ModeBNoGameArmedPill(
                onAddGame = callbacks.onGamesClick,
                onOpenLibrary = callbacks.onHomeClick
            )
        }

        // Bottom Telemetry + One Tap Optimization Strip
        Row(
            modifier = Modifier
                .testTag("overlay_center_bottom_status")
                .clip(RoundedCornerShape(999.dp))
                .background(ModeBColors.PanelBackground.copy(alpha = 0.84f))
                .border(0.8.dp, ModeBColors.PrimaryRed.copy(alpha = 0.42f), RoundedCornerShape(999.dp))
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 2.5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            StatusBadgeText(clockLabel, ModeBColors.TextPrimary)
            StatusDividerDot()
            StatusBadgeText(batText, ModeBColors.SecondaryBlue)
            StatusDividerDot()
            StatusBadgeText(tempText, ModeBColors.TextSecondary)
            StatusDividerDot()
            StatusBadgeText(audioText, ModeBColors.TextSecondary)
            StatusDividerDot()
            StatusBadgeText(brightText, ModeBColors.TextSecondary)
            Row(
                modifier = Modifier
                    .testTag("overlay_center_one_tap_boost")
                    .clip(RoundedCornerShape(999.dp))
                    .background(ModeBColors.PrimaryRed.copy(alpha = 0.22f))
                    .border(0.8.dp, ModeBColors.PrimaryRed, RoundedCornerShape(999.dp))
                    .clickable {
                        (callbacks.onOneTapStorageClean ?: callbacks.onBoostRam)()
                    }
                    .padding(horizontal = 7.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = "One Tap Optimize",
                    tint = ModeBColors.PrimaryRed,
                    modifier = Modifier.size(11.dp)
                )
                Text(
                    text = "ONE TAP",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 8.5.sp
                    ),
                    color = ModeBColors.TextPrimary,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun ModeBNoGameArmedPill(
    onAddGame: () -> Unit,
    onOpenLibrary: () -> Unit
) {
    Row(
        modifier = Modifier
            .testTag("overlay_no_game_armed")
            .clip(RoundedCornerShape(999.dp))
            .background(ModeBColors.Background.copy(alpha = 0.80f))
            .border(0.8.dp, ModeBColors.SubtleBorder, RoundedCornerShape(999.dp))
            .padding(horizontal = 7.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.SportsEsports,
            contentDescription = null,
            tint = ModeBColors.SecondaryBlue,
            modifier = Modifier.size(12.dp)
        )
        Text(
            text = "NO GAME ARMED",
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = RajdhaniFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp
            ),
            color = ModeBColors.TextSecondary,
            maxLines = 1
        )
        Row(
            modifier = Modifier
                .testTag("overlay_no_game_add")
                .clip(RoundedCornerShape(999.dp))
                .background(ModeBColors.SecondaryBlue.copy(alpha = 0.22f))
                .border(0.7.dp, ModeBColors.SecondaryBlue, RoundedCornerShape(999.dp))
                .clickable { onAddGame() }
                .padding(horizontal = 6.dp, vertical = 1.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "Add Game", tint = ModeBColors.SecondaryBlue, modifier = Modifier.size(10.dp))
            Text(
                text = "Add Game",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp, fontWeight = FontWeight.Bold),
                color = ModeBColors.TextPrimary,
                maxLines = 1
            )
        }
        Text(
            text = "Library",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp, fontWeight = FontWeight.Bold),
            color = ModeBColors.PrimaryRed,
            maxLines = 1,
            modifier = Modifier
                .testTag("overlay_no_game_library")
                .clip(RoundedCornerShape(999.dp))
                .clickable { onOpenLibrary() }
                .padding(horizontal = 4.dp, vertical = 1.dp)
        )
    }
}

@Composable
private fun StatusBadgeText(text: String, color: Color) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(
            fontFamily = RajdhaniFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 9.sp
        ),
        color = color,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun StatusDividerDot() {
    Box(
        modifier = Modifier
            .size(3.dp)
            .clip(RoundedCornerShape(50))
            .background(ModeBColors.PrimaryRed.copy(alpha = 0.7f))
    )
}
