package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ChargingGuardSnapshot
import com.example.data.GameLibraryLayoutMode
import com.example.data.InstalledAppInfo
import com.example.data.NetworkRadarSnapshot
import com.example.data.PerGameCustomMeta
import com.example.data.ThermalPredictRisk
import com.example.data.ThermalPredictionSnapshot
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldActive
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.LocalTurboAccent
import com.example.ui.theme.CrimsonTurbo
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Glass-Mecha 1.3 Command Center Hero Banner (#1 + #6 + #8 + #10 quick pulse).
 */
@Composable
fun Update13CommandBannerCard(
    thermalPrediction: ThermalPredictionSnapshot,
    chargingGuard: ChargingGuardSnapshot,
    networkRadar: NetworkRadarSnapshot,
    accentColor: Color,
    ultraLite: Boolean,
    onOpenCommandHub: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTurboAccent.current
    val shape = CutCornerShape(topStart = 12.dp, bottomEnd = 12.dp, topEnd = 4.dp, bottomStart = 4.dp)
    val riskColor = when (thermalPrediction.riskLevel) {
        ThermalPredictRisk.COOL -> EmeraldBright
        ThermalPredictRisk.WARMING -> ElectricCyan
        ThermalPredictRisk.THROTTLE_SOON -> CyberAmber
        ThermalPredictRisk.CRITICAL -> CrimsonTurbo
    }

    Column(
        modifier = modifier
            .clip(shape)
            .background(
                if (ultraLite) MidnightSurface else MidnightSurface.copy(alpha = palette.glassAlpha)
            )
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    listOf(
                        accentColor.copy(alpha = (0.65f * palette.glowIntensity).coerceIn(0.25f, 1f)),
                        ElectricCyan.copy(alpha = (0.5f * palette.glowIntensity).coerceIn(0.2f, 0.9f))
                    )
                ),
                shape = shape
            )
            .clickable { onOpenCommandHub() }
            .minimumInteractiveComponentSize()
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("open_update13_hub_btn"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f).padding(end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.16f))
                        .border(1.dp, accentColor.copy(alpha = 0.65f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = "Turbo X 1.3 Command Hub",
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Column {
                    Text(
                        text = "TURBO X 1.3 COMMAND HUB",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "RGB Studio • Match Reports • Auto-Rules • Timers • Vault",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(accentColor.copy(alpha = 0.18f))
                    .border(1.dp, accentColor.copy(alpha = 0.75f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    text = "V1.3 PRO",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = accentColor
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MiniIntelligencePill(
                icon = Icons.Rounded.Thermostat,
                label = "${String.format(java.util.Locale.US, "%.1f", thermalPrediction.currentTempC)}°C • ${thermalPrediction.riskLevel.label}",
                color = riskColor,
                modifier = Modifier.weight(1f)
            )
            MiniIntelligencePill(
                icon = Icons.Rounded.BatteryChargingFull,
                label = if (chargingGuard.isCharging) {
                    if (chargingGuard.warningActive) "HOT CHG!" else "CHG SAFE"
                } else {
                    "${chargingGuard.batteryPercent}% BAT"
                },
                color = if (chargingGuard.warningActive) CrimsonTurbo else EmeraldActive,
                modifier = Modifier.weight(0.72f)
            )
            MiniIntelligencePill(
                icon = Icons.Rounded.NetworkCheck,
                label = networkRadar.pingMs?.let { "${it}ms (${networkRadar.stabilityScore}%)" }
                    ?: "NET ${networkRadar.stabilityScore}%",
                color = if (networkRadar.stabilityScore >= 80) ElectricCyan else CyberAmber,
                modifier = Modifier.weight(0.85f)
            )
        }
    }
}

@Composable
private fun MiniIntelligencePill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF0C1423))
            .border(1.dp, color.copy(alpha = 0.42f), RoundedCornerShape(8.dp))
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(12.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = RajdhaniFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp
            ),
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Interactive Game Library Switcher (#3 Banner / Compact Grid / 3D Carousel + Custom Name & Tint).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Update13InteractiveGameLibrary(
    games: List<InstalledAppInfo>,
    selectedPackage: String?,
    layoutMode: GameLibraryLayoutMode,
    customMetaMap: Map<String, PerGameCustomMeta>,
    accentColor: Color,
    lowRamMode: Boolean,
    peekAppIcon: (String) -> ImageBitmap?,
    loadAppIconAsync: suspend (String) -> ImageBitmap?,
    onSelectLayoutMode: (GameLibraryLayoutMode) -> Unit,
    onSelectGame: (String) -> Unit,
    onEditGameMeta: (InstalledAppInfo, PerGameCustomMeta?) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTurboAccent.current
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (games.isNotEmpty()) {
            when (layoutMode) {
                GameLibraryLayoutMode.CAROUSEL_3D -> {
                    PerspectiveGameDeck(
                        games = games,
                        selectedPackage = selectedPackage,
                        accentColor = accentColor,
                        peekAppIcon = peekAppIcon,
                        loadAppIconAsync = loadAppIconAsync,
                        onSelectGame = onSelectGame,
                        lowRamMode = lowRamMode,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                GameLibraryLayoutMode.COMPACT_GRID -> {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        games.forEach { app ->
                            val meta = customMetaMap[app.packageName]
                            val cardTint = meta?.accentColorHex?.takeIf { it != 0L }?.let { Color(it) } ?: accentColor
                            val isSelected = app.packageName == selectedPackage
                            GameGridTileCard(
                                app = app,
                                customMeta = meta,
                                isSelected = isSelected,
                                cardAccent = cardTint,
                                glassAlpha = palette.glassAlpha,
                                peekAppIcon = peekAppIcon,
                                loadAppIconAsync = loadAppIconAsync,
                                onSelect = { onSelectGame(app.packageName) },
                                onEdit = { onEditGameMeta(app, meta) },
                                modifier = Modifier.width(106.dp)
                            )
                        }
                    }
                }
                GameLibraryLayoutMode.BANNER_CARDS -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        games.forEach { app ->
                            val meta = customMetaMap[app.packageName]
                            val cardTint = meta?.accentColorHex?.takeIf { it != 0L }?.let { Color(it) } ?: accentColor
                            val isSelected = app.packageName == selectedPackage
                            GameBannerCard(
                                app = app,
                                customMeta = meta,
                                isSelected = isSelected,
                                cardAccent = cardTint,
                                glassAlpha = palette.glassAlpha,
                                peekAppIcon = peekAppIcon,
                                loadAppIconAsync = loadAppIconAsync,
                                onSelect = { onSelectGame(app.packageName) },
                                onEdit = { onEditGameMeta(app, meta) }
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "VIEW • ${layoutMode.label.uppercase()}",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                ),
                color = TextMuted
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                GameLibraryLayoutMode.entries.forEach { mode ->
                    val selected = mode == layoutMode
                    val chipBg by animateColorAsState(
                        if (selected) accentColor.copy(alpha = 0.22f) else MidnightSurface.copy(alpha = 0.8f),
                        animationSpec = tween(160),
                        label = "lib_layout_${mode.name}"
                    )
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .background(chipBg)
                            .border(
                                1.dp,
                                if (selected) accentColor else CyberBorder.copy(alpha = 0.65f),
                                RoundedCornerShape(8.dp)
                            )
                            .clickable { onSelectLayoutMode(mode) }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("layout_mode_${mode.name}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 11.sp
                            ),
                            color = if (selected) accentColor else TextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GameGridTileCard(
    app: InstalledAppInfo,
    customMeta: PerGameCustomMeta?,
    isSelected: Boolean,
    cardAccent: Color,
    glassAlpha: Float,
    peekAppIcon: (String) -> ImageBitmap?,
    loadAppIconAsync: suspend (String) -> ImageBitmap?,
    onSelect: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val iconBitmap by produceState<ImageBitmap?>(
        initialValue = peekAppIcon(app.packageName),
        key1 = app.packageName
    ) {
        if (value == null) value = loadAppIconAsync(app.packageName)
    }
    val title = customMeta?.customNickname?.takeIf { it.isNotBlank() } ?: app.appName
    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(MidnightSurface.copy(alpha = glassAlpha))
            .border(if (isSelected) 1.5.dp else 1.dp, if (isSelected) cardAccent else CyberBorder.copy(alpha = 0.6f), shape)
            .clickable { onSelect() }
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .align(Alignment.Center)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF121C2E)),
                contentAlignment = Alignment.Center
            ) {
                if (iconBitmap != null) {
                    Image(
                        bitmap = iconBitmap!!,
                        contentDescription = app.appName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(36.dp).clip(RoundedCornerShape(8.dp))
                    )
                } else {
                    Text(
                        text = title.take(1).uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        color = cardAccent
                    )
                }
            }
            IconButton(
                onClick = onEdit,
                modifier = Modifier.align(Alignment.TopEnd).size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = "Customize ${app.appName}",
                    tint = TextMuted,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = RajdhaniFontFamily,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (isSelected) TextPrimary else TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun GameBannerCard(
    app: InstalledAppInfo,
    customMeta: PerGameCustomMeta?,
    isSelected: Boolean,
    cardAccent: Color,
    glassAlpha: Float,
    peekAppIcon: (String) -> ImageBitmap?,
    loadAppIconAsync: suspend (String) -> ImageBitmap?,
    onSelect: () -> Unit,
    onEdit: () -> Unit
) {
    val iconBitmap by produceState<ImageBitmap?>(
        initialValue = peekAppIcon(app.packageName),
        key1 = app.packageName
    ) {
        if (value == null) value = loadAppIconAsync(app.packageName)
    }
    val title = customMeta?.customNickname?.takeIf { it.isNotBlank() } ?: app.appName
    val shape = CutCornerShape(topStart = 12.dp, bottomEnd = 12.dp, topEnd = 4.dp, bottomStart = 4.dp)
    Row(
        modifier = Modifier
            .width(196.dp)
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    listOf(
                        cardAccent.copy(alpha = if (isSelected) 0.24f else 0.08f),
                        MidnightSurface.copy(alpha = glassAlpha)
                    )
                )
            )
            .border(if (isSelected) 1.5.dp else 1.dp, if (isSelected) cardAccent else CyberBorder.copy(alpha = 0.65f), shape)
            .clickable { onSelect() }
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF10192A)),
            contentAlignment = Alignment.Center
        ) {
            if (iconBitmap != null) {
                Image(
                    bitmap = iconBitmap!!,
                    contentDescription = app.appName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(34.dp).clip(RoundedCornerShape(8.dp))
                )
            } else {
                Text(
                    text = title.take(1).uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    color = cardAccent
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (isSelected) "ARMED • READY" else "TAP TO SELECT",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = if (isSelected) cardAccent else TextMuted,
                maxLines = 1
            )
        }
        IconButton(
            onClick = onEdit,
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Edit,
                contentDescription = "Customize ${app.appName}",
                tint = TextSecondary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun GameCustomMetaDialog(
    app: InstalledAppInfo,
    existing: PerGameCustomMeta?,
    onSave: (nickname: String, accentHex: Long) -> Unit,
    onDismiss: () -> Unit
) {
    var nickname by remember(app.packageName) {
        mutableStateOf(existing?.customNickname?.ifBlank { app.appName } ?: app.appName)
    }
    var selectedHex by remember(app.packageName) {
        mutableLongStateOf(existing?.accentColorHex?.takeIf { it != 0L } ?: 0xFFFF2438L)
    }
    val hexChoices = listOf(0xFFFF2438L, 0xFF00E5FFL, 0xFF00E676L, 0xFFFFB300L, 0xFFB366FFL, 0xFFFFFFFFL)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MidnightSurface,
        title = {
            Text(
                text = "Customize ${app.appName}",
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = nickname,
                    onValueChange = { nickname = it.take(22) },
                    label = { Text("Custom Card Nickname") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Card Neon Accent", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    hexChoices.forEach { hex ->
                        val c = Color(hex)
                        val active = hex == selectedHex
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(c)
                                .border(if (active) 2.5.dp else 1.dp, Color.White.copy(alpha = if (active) 1f else 0.35f), CircleShape)
                                .clickable { selectedHex = hex }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(nickname, selectedHex)
                onDismiss()
            }) {
                Text("Save", color = ElectricCyan, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}
