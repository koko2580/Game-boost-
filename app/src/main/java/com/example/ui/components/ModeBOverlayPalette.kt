package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CpuMode
import com.example.ui.theme.RajdhaniFontFamily

internal object ModeBColors {
    val Background = Color(0xFF08080C)
    val PanelBackground = Color(0xFF0E1017)
    val CardBackground = Color(0xFF151722)
    val PrimaryRed = Color(0xFFFF1744)
    val CrimsonDeep = Color(0xFFB7092E)
    val SecondaryBlue = Color(0xFF00B8FF)
    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFF9699A5)
    val SubtleBorder = Color(0xFF262A3A)
}

internal fun CpuMode.modeBLabel(): String = when (this) {
    CpuMode.ENERGY_SAVING -> "ECO"
    CpuMode.BALANCED -> "BALANCED"
    CpuMode.ACCELERATION -> "PERFORMANCE"
    CpuMode.MAX_PERFORMANCE -> "EXTREME"
}

internal fun modeBLeftWingPath(width: Float, height: Float): Path = Path().apply {
    moveTo(0f, 0f)
    lineTo(width, 0f)
    lineTo(width * 0.86f, height)
    lineTo(0f, height)
    close()
}

internal fun modeBRightWingPath(width: Float, height: Float): Path = Path().apply {
    moveTo(0f, 0f)
    lineTo(width, 0f)
    lineTo(width, height)
    lineTo(width * 0.14f, height)
    close()
}

@Composable
internal fun ModeBCircleNavButton(
    icon: ImageVector,
    description: String,
    active: Boolean = false,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .testTag(testTag)
            .size(28.dp)
            .clip(CircleShape)
            .background(if (active) ModeBColors.PrimaryRed.copy(alpha = 0.24f) else Color(0xCC161925))
            .border(
                width = if (active) 1.2.dp else 0.9.dp,
                color = if (active) ModeBColors.PrimaryRed else Color(0x55FFFFFF),
                shape = CircleShape
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = if (active) ModeBColors.PrimaryRed else ModeBColors.TextPrimary,
            modifier = Modifier.size(14.dp)
        )
    }
}

@Composable
internal fun ModeBReactorDial(
    value: String,
    unit: String,
    label: String,
    pulseAlpha: Float,
    accent: Color = ModeBColors.PrimaryRed,
    size: Dp = 62.dp
) {
    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(this.size.width / 2f, this.size.height / 2f)
            val r = (minOf(this.size.width, this.size.height) * 0.46f).coerceAtLeast(1f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = 0.22f * pulseAlpha), ModeBColors.Background),
                    center = c,
                    radius = r
                ),
                radius = r,
                center = c
            )
            drawCircle(
                color = accent.copy(alpha = 0.90f * pulseAlpha),
                radius = r,
                center = c,
                style = Stroke(width = 2.dp.toPx())
            )
            drawCircle(
                color = ModeBColors.SecondaryBlue.copy(alpha = 0.35f),
                radius = r * 0.80f,
                center = c,
                style = Stroke(width = 0.9.dp.toPx())
            )
        }
        Column(
            modifier = Modifier.wrapContentHeight(unbounded = true),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            @Suppress("DEPRECATION")
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    lineHeight = 14.sp,
                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                ),
                color = ModeBColors.TextPrimary,
                maxLines = 1
            )
            if (unit.isNotEmpty()) {
                @Suppress("DEPRECATION")
                Text(
                    text = unit,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 7.5.sp,
                        lineHeight = 8.5.sp,
                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                    ),
                    color = ModeBColors.TextSecondary,
                    maxLines = 1
                )
            }
            @Suppress("DEPRECATION")
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    lineHeight = 10.sp,
                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                ),
                color = accent,
                maxLines = 1
            )
        }
    }
}

@Composable
internal fun ModeBActionPillButton(
    text: String,
    testTag: String,
    accent: Color = ModeBColors.PrimaryRed,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(999.dp)
    Box(
        modifier = Modifier
            .testTag(testTag)
            .fillMaxWidth()
            .height(24.dp)
            .clip(shape)
            .background(Brush.horizontalGradient(listOf(ModeBColors.CrimsonDeep, accent, ModeBColors.CrimsonDeep)))
            .border(0.8.dp, Color(0xFFFF8AA0), shape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = RajdhaniFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 9.5.sp,
                letterSpacing = 0.5.sp
            ),
            color = ModeBColors.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
internal fun ModeBVerticalSlider(
    icon: ImageVector,
    label: String,
    value: Float,
    accent: Color = ModeBColors.PrimaryRed,
    testTag: String,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val clamped = value.coerceIn(0.05f, 1f)
    Column(
        modifier = modifier.testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .width(12.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(Color(0xFF141825))
                .border(0.8.dp, ModeBColors.SubtleBorder, RoundedCornerShape(999.dp))
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val frac = (1f - (offset.y / size.height.toFloat())).coerceIn(0.05f, 1f)
                        onValueChange(frac)
                    }
                }
                .pointerInput(Unit) {
                    detectVerticalDragGestures { change, _ ->
                        change.consume()
                        val frac = (1f - (change.position.y / size.height.toFloat())).coerceIn(0.05f, 1f)
                        onValueChange(frac)
                    }
                },
            contentAlignment = Alignment.BottomCenter
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(2.dp)) {
                val fillH = (size.height * clamped).coerceAtLeast(4.dp.toPx())
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(accent.copy(alpha = 0.72f), accent)),
                    topLeft = Offset(0f, size.height - fillH),
                    size = Size(size.width, fillH),
                    cornerRadius = CornerRadius(4.dp.toPx())
                )
            }
        }
        Icon(icon, contentDescription = label, tint = ModeBColors.TextPrimary, modifier = Modifier.size(12.dp))
    }
}

internal data class ModeBTileAction(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val active: Boolean,
    val testTag: String,
    val activeColor: Color = ModeBColors.PrimaryRed,
    val onClick: () -> Unit
)

@Composable
internal fun ModeBSquareTileButton(
    tile: ModeBTileAction,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMedium),
        label = "modeb_tile_scale_${tile.id}"
    )
    val bg by animateColorAsState(
        targetValue = if (tile.active) tile.activeColor.copy(alpha = 0.22f) else ModeBColors.CardBackground,
        animationSpec = tween(170),
        label = "modeb_tile_bg_${tile.id}"
    )
    val border by animateColorAsState(
        targetValue = if (tile.active) tile.activeColor else ModeBColors.SubtleBorder,
        animationSpec = tween(170),
        label = "modeb_tile_border_${tile.id}"
    )

    Column(
        modifier = modifier
            .testTag(tile.testTag)
            .minimumInteractiveComponentSize()
            .scale(scale)
            .clip(RoundedCornerShape(8.dp))
            .clickable(interactionSource = interactionSource, indication = null) { tile.onClick() }
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(bg)
                .border(if (tile.active) 1.2.dp else 0.9.dp, border, RoundedCornerShape(7.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = tile.icon,
                contentDescription = tile.label,
                tint = if (tile.active) tile.activeColor else ModeBColors.TextPrimary,
                modifier = Modifier.size(15.dp)
            )
        }
        Text(
            text = tile.label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 8.5.sp,
                lineHeight = 9.5.sp,
                fontWeight = if (tile.active) FontWeight.SemiBold else FontWeight.Normal
            ),
            color = if (tile.active) ModeBColors.TextPrimary else ModeBColors.TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}
