package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FiberManualRecord
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import com.example.data.GameTurboSettings
import com.example.data.GameVisualFilterPreset
import com.example.data.ScreenColorMode
import com.example.data.ScreenRecorderUiState
import com.example.data.Update14VisualFilterMath
import com.example.ui.theme.RajdhaniFontFamily

/**
 * #9 Non-blocking visual filter & night eye shield tint layer rendered behind HUD controls.
 * Falls back cleanly to legacy ScreenColorMode tint when v14VisualFilterPreset == OFF.
 */
@Composable
fun GameVisualFilterOverlay(
    settings: GameTurboSettings,
    modifier: Modifier = Modifier
) {
    val resolvedColor = if (settings.v14VisualFilterPreset != GameVisualFilterPreset.OFF) {
        Update14VisualFilterMath.computeFilterColor(
            preset = settings.v14VisualFilterPreset,
            warmth = settings.v14FilterWarmth,
            dimmer = settings.v14FilterDimmer,
            opacity = settings.v14FilterOpacity
        )
    } else {
        when (settings.screenColorMode) {
            ScreenColorMode.DEFAULT -> Color.Transparent
            ScreenColorMode.VIVID -> Color(0x18FF2438)
            ScreenColorMode.NIGHT_VISION -> Color(0x2200E5FF)
            ScreenColorMode.WARM_EYE -> Color(0x24FFB300)
        }
    }
    if (resolvedColor.alpha > 0.004f) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(resolvedColor)
                .testTag("v14_visual_filter_layer")
        )
    }
}

/**
 * Compact live recording badge shown inside gaming overlays while recording MP4 gameplay.
 */
@Composable
fun OverlayRecorderLivePill(
    recorderState: ScreenRecorderUiState,
    onStopClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!recorderState.isRecording) return
    Row(
        modifier = modifier
            .testTag("overlay_recorder_live_pill")
            .clip(RoundedCornerShape(999.dp))
            .background(Color(0xE61F070C))
            .border(1.dp, Color(0xFFFF2442), RoundedCornerShape(999.dp))
            .clickable(onClick = onStopClick)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(Color(0xFFFF2442))
        )
        Text(
            text = "REC ${recorderState.formattedDuration()}",
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = RajdhaniFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp
            ),
            color = Color.White,
            maxLines = 1
        )
        Icon(
            imageVector = Icons.Rounded.Stop,
            contentDescription = "Stop recording",
            tint = Color(0xFFFF7A8C),
            modifier = Modifier.size(13.dp)
        )
    }
}

@Composable
fun RecorderPillIcon(isRecording: Boolean): androidx.compose.ui.graphics.vector.ImageVector =
    if (isRecording) Icons.Rounded.Stop else Icons.Rounded.FiberManualRecord
