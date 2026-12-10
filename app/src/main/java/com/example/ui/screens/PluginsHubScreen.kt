package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Brightness2
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameTurboSettings
import com.example.data.HardwareTelemetry
import com.example.data.PluginCatalog
import com.example.data.PluginQuickPack
import com.example.data.RamHogAppInfo
import com.example.data.StorageRamHealthSnapshot
import com.example.data.TurboPluginId
import com.example.data.TurboPluginSpec
import com.example.data.TutorialLanguage
import com.example.ui.components.CyberToggleSwitch
import com.example.ui.components.ProToolkitStudioTab
import com.example.ui.components.TurboXTopBar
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
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun PluginsHubScreen(
    settings: GameTurboSettings,
    statusMessage: String?,
    onTogglePlugin: (String) -> Unit,
    onApplyQuickPack: (String) -> Unit,
    onExportSetupCode: () -> String,
    onImportSetupCode: (String) -> Boolean,
    onSelectLanguage: (TutorialLanguage) -> Unit,
    onOpenProStudio: (ProToolkitStudioTab) -> Unit,
    onLaunchAfkDimmer: () -> Unit,
    onDismissStatus: () -> Unit,
    onBack: () -> Unit,
    telemetry: HardwareTelemetry = HardwareTelemetry(),
    storageHealth: StorageRamHealthSnapshot = StorageRamHealthSnapshot(),
    ramHogs: List<RamHogAppInfo> = emptyList(),
    onRunAllDeepBoosters: () -> Unit = {},
    onRunPluginNow: (String) -> Unit = {},
    onOpenSystemStorageCleaner: () -> Unit = {},
    onForceStopRamHog: (String) -> Unit = {}
) {
    val accent = LocalTurboAccent.current.accent
    val lang = settings.tutorialLanguage
    var showImportDialog by remember { mutableStateOf(false) }

    LaunchedEffect(statusMessage) {
        if (statusMessage != null) {
            delay(2600L)
            onDismissStatus()
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .testTag("plugins_hub_screen")
            .background(ObsidianVoid)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        val isWide = maxWidth >= 540.dp
        val isCompactHeight = maxHeight < 480.dp

        Column(modifier = Modifier.fillMaxSize()) {
            TurboXTopBar(
                title = if (lang == TutorialLanguage.MYANMAR) "Turbo Plugins" else "Turbo Plugins",
                subtitle = if (lang == TutorialLanguage.MYANMAR) {
                    "ဖွင့်ထားသည် ${settings.enabledPluginIds.size} ခု • ၁ ချက်တည်း အဖွင့်/အပိတ်"
                } else {
                    "${settings.enabledPluginIds.size} Active • Simple 1-Tap Add-ons"
                },
                compact = isCompactHeight,
                onBack = onBack,
                backTestTag = "plugins_back_btn"
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(MidnightSurface)
                        .border(1.dp, CyberBorder, RoundedCornerShape(10.dp))
                        .padding(2.dp)
                ) {
                    TutorialLanguage.entries.forEach { option ->
                        val selected = lang == option
                        Box(
                            modifier = Modifier
                                .testTag("plugins_lang_${option.name}")
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) accent else Color.Transparent)
                                .clickable { onSelectLanguage(option) }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = option.displayLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = RajdhaniFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (selected) Color(0xFF041016) else TextSecondary
                            )
                        }
                    }
                }
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("plugins_lazy_list"),
                    contentPadding = PaddingValues(
                        horizontal = 16.dp,
                        vertical = if (isCompactHeight) 8.dp else 12.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // 0. 1-TAP DEEP CLEANER HERO BAR
                    item(key = "deep_cleaner_hero_bar") {
                        DeepCleanerHeroCard(
                            language = lang,
                            accent = accent,
                            compact = isCompactHeight,
                            enabledDeepCount = settings.enabledPluginIds.count { it in TurboPluginId.DEEP_BOOSTER_IDS },
                            telemetry = telemetry,
                            storageHealth = storageHealth,
                            lastFreedMb = settings.lastFreedMb,
                            lastClearedKb = settings.lastStorageFreedKb,
                            onRunAllDeepBoosters = onRunAllDeepBoosters
                        )
                    }

                    // 1. FRIENDLY 1-TAP GAME PACKS
                    item(key = "quick_packs_header") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.Extension, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                                Text(
                                    text = if (lang == TutorialLanguage.MYANMAR) {
                                        "၁။ ဂိမ်းအမျိုးအစားအလိုက် ၁ ချက်တည်း ရွေးရန်"
                                    } else {
                                        "1. Easy 1-Tap Game Packs"
                                    },
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = RajdhaniFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = TextPrimary
                                )
                            }
                            Text(
                                text = if (lang == TutorialLanguage.MYANMAR) {
                                    "တစ်ခုချင်း မရွေးတတ်ရင် ကိုယ်ဆော့တဲ့ ဂိမ်းပုံစံကို နှိပ်ရုံနဲ့ အသင့်ပြင်ပေးပါမယ်။"
                                } else {
                                    "Pick your game style below — Turbo X activates the best add-ons automatically."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )

                            if (isWide) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    PluginCatalog.quickPacks.forEach { pack ->
                                        QuickPackCard(
                                            pack = pack,
                                            isActive = settings.enabledPluginIds == pack.pluginIds,
                                            language = lang,
                                            onClick = { onApplyQuickPack(pack.id) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            } else {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    items(
                                        items = PluginCatalog.quickPacks,
                                        key = { it.id },
                                        contentType = { "quick_pack" }
                                    ) { pack ->
                                        QuickPackCard(
                                            pack = pack,
                                            isActive = settings.enabledPluginIds == pack.pluginIds,
                                            language = lang,
                                            onClick = { onApplyQuickPack(pack.id) },
                                            modifier = Modifier.width(196.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 2A. DEEP PHONE BOOSTER PLUGINS (5)
                    val deepPlugins = PluginCatalog.plugins.filter { it.isDeepBooster }
                    item(key = "deep_boosters_title") {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = if (lang == TutorialLanguage.MYANMAR) {
                                    "၂။ ဖုန်းအတွင်းပိုင်း Deep Booster Plugins (၅ ခု)"
                                } else {
                                    "2. Deep Phone Boosters (RAM, Cache, Ping & Heat)"
                                },
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = RajdhaniFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = EmeraldBright
                            )
                            Text(
                                text = if (lang == TutorialLanguage.MYANMAR) {
                                    "Root မလိုဘဲ ဖုန်းထဲက လေးနေတဲ့ App တွေနဲ့ Cache အမှိုက်တွေကို သေချာရှင်းပေးပါမည်။"
                                } else {
                                    "Root-free Android cleaning engines — tap any Run Now button or flip ON for auto protection."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }

                    val deepRows = if (isWide) deepPlugins.chunked(2) else deepPlugins.map { listOf(it) }
                    items(
                        items = deepRows,
                        key = { row -> "deep_" + row.joinToString("_") { it.id } },
                        contentType = { "deep_booster_row" }
                    ) { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { plugin ->
                                val isEnabled = plugin.id in settings.enabledPluginIds
                                PluginToggleCard(
                                    plugin = plugin,
                                    enabled = isEnabled,
                                    language = lang,
                                    ramHogs = if (plugin.pluginId == TurboPluginId.DEEP_RAM_SWEEPER) ramHogs else emptyList(),
                                    onToggle = { onTogglePlugin(plugin.id) },
                                    onQuickConfigure = { onRunPluginNow(plugin.id) },
                                    onSecondaryAction = if (plugin.pluginId == TurboPluginId.DEEP_CACHE_CLEANER) {
                                        onOpenSystemStorageCleaner
                                    } else null,
                                    onForceStopRamHog = onForceStopRamHog,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (isWide && rowItems.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }

                    // 2B. GAMEPLAY & OVERLAY ADD-ONS (6)
                    val gameplayPlugins = PluginCatalog.plugins.filter { !it.isDeepBooster }
                    item(key = "addons_title") {
                        Text(
                            text = if (lang == TutorialLanguage.MYANMAR) {
                                "၃။ ဂိမ်းကစား & Overlay Add-ons (အဖွင့်/အပိတ်)"
                            } else {
                                "3. Gameplay & Overlay Add-ons (Switch ON / OFF)"
                            },
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = TextPrimary
                        )
                    }

                    val pluginRows = if (isWide) gameplayPlugins.chunked(2) else gameplayPlugins.map { listOf(it) }
                    items(
                        items = pluginRows,
                        key = { row -> row.joinToString("_") { it.id } },
                        contentType = { "addon_row" }
                    ) { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { plugin ->
                                val isEnabled = plugin.id in settings.enabledPluginIds
                                PluginToggleCard(
                                    plugin = plugin,
                                    enabled = isEnabled,
                                    language = lang,
                                    onToggle = { onTogglePlugin(plugin.id) },
                                    onQuickConfigure = when (plugin.pluginId) {
                                        TurboPluginId.AIM_RETICLE -> {
                                            { onOpenProStudio(ProToolkitStudioTab.AIM_GUARD) }
                                        }
                                        TurboPluginId.FOOTSTEPS_AUDIO -> {
                                            { onOpenProStudio(ProToolkitStudioTab.AUDIO_PRO) }
                                        }
                                        TurboPluginId.AFK_SAVER -> onLaunchAfkDimmer
                                        else -> null
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (isWide && rowItems.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }

                    // 3. EASY SHARE / IMPORT SETUP CODE
                    item(key = "share_setup_card") {
                        val cardShape = RoundedCornerShape(16.dp)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 680.dp)
                                .clip(cardShape)
                                .background(MidnightSurface.copy(alpha = 0.92f))
                                .border(1.dp, CyberBorder.copy(alpha = 0.85f), cardShape)
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (lang == TutorialLanguage.MYANMAR) {
                                    "၃။ သူငယ်ချင်းဆီ မျှဝေရန် (သို့) Setup ပြန်ထည့်ရန်"
                                } else {
                                    "3. Share or Restore Your Setup"
                                },
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = RajdhaniFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = ElectricCyan
                            )
                            Text(
                                text = if (lang == TutorialLanguage.MYANMAR) {
                                    "ကိုယ်ရွေးထားတဲ့ Plugin နဲ့ Setting တွေကို Copy ကူးပြီး သူငယ်ချင်းဆီ ပို့ပေးနိုင်သလို သူတို့ Code ကိုလည်း ပြန်ထည့်သုံးနိုင်ပါတယ်။"
                                } else {
                                    "Copy your setup as a short safe code to share with friends, or paste a friend's setup code."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { onExportSetupCode() },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = accent.copy(alpha = 0.18f),
                                        contentColor = accent
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .border(1.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                                        .testTag("plugins_copy_setup_btn")
                                ) {
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (lang == TutorialLanguage.MYANMAR) "Setup Copy ကူးမည်" else "Copy My Setup",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = RajdhaniFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        maxLines = 1
                                    )
                                }
                                OutlinedButton(
                                    onClick = { showImportDialog = true },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("plugins_import_setup_btn")
                                ) {
                                    Icon(Icons.Rounded.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp), tint = ElectricCyan)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (lang == TutorialLanguage.MYANMAR) "Code ပြန်ထည့်မည်" else "Paste Setup",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = RajdhaniFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = ElectricCyan,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    item(key = "bottom_spacer") {
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }

                androidx.compose.animation.AnimatedVisibility(
                    visible = statusMessage != null,
                    enter = fadeIn(tween(180)),
                    exit = fadeOut(tween(180)),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 8.dp, start = 16.dp, end = 16.dp)
                ) {
                    if (statusMessage != null) {
                        Surface(
                            color = CyberElevated.copy(alpha = 0.96f),
                            shape = RoundedCornerShape(14.dp),
                            shadowElevation = 6.dp,
                            modifier = Modifier.border(1.dp, accent.copy(alpha = 0.85f), RoundedCornerShape(14.dp))
                        ) {
                            Text(
                                text = statusMessage,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }
        if (showImportDialog) {
            BackHandler { showImportDialog = false }
            ImportPluginSetupModal(
                language = lang,
                accent = accent,
                onDismiss = { showImportDialog = false },
                onApply = { rawCode ->
                    if (onImportSetupCode(rawCode)) {
                        showImportDialog = false
                    }
                }
            )
        }
    }
}

@Composable
private fun QuickPackCard(
    pack: PluginQuickPack,
    isActive: Boolean,
    language: TutorialLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = Color(pack.accentHex)
    val shape = CutCornerShape(topStart = 14.dp, bottomEnd = 14.dp, topEnd = 6.dp, bottomStart = 6.dp)
    val border by animateColorAsState(
        targetValue = if (isActive) accent else CyberBorder.copy(alpha = 0.75f),
        animationSpec = tween(200),
        label = "pack_border_${pack.id}"
    )

    Column(
        modifier = modifier
            .testTag("plugin_pack_${pack.id}")
            .minimumInteractiveComponentSize()
            .clip(shape)
            .background(
                if (isActive) {
                    Brush.verticalGradient(listOf(accent.copy(alpha = 0.22f), MidnightSurface))
                } else {
                    Brush.verticalGradient(listOf(CyberSlate.copy(alpha = 0.92f), MidnightSurface))
                }
            )
            .border(if (isActive) 1.5.dp else 1.dp, border, shape)
            .clickable { onClick() }
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = pack.title.resolve(language),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = if (isActive) accent else TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (isActive) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Active pack",
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Text(
            text = pack.subtitle.resolve(language),
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(accent.copy(alpha = if (isActive) 0.25f else 0.14f))
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(
                text = when {
                    isActive && language == TutorialLanguage.MYANMAR -> "ဖွင့်ထားပြီး (${pack.pluginIds.size} ခု)"
                    isActive -> "ACTIVE (${pack.pluginIds.size})"
                    language == TutorialLanguage.MYANMAR -> "၁ ချက်တည်း သုံးမည် (${pack.pluginIds.size} ခု)"
                    else -> "Apply Pack (${pack.pluginIds.size})"
                },
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = accent
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DeepCleanerHeroCard(
    language: TutorialLanguage,
    accent: Color,
    compact: Boolean = false,
    enabledDeepCount: Int,
    telemetry: HardwareTelemetry,
    storageHealth: StorageRamHealthSnapshot,
    lastFreedMb: Int,
    lastClearedKb: Long,
    onRunAllDeepBoosters: () -> Unit
) {
    val shape = CutCornerShape(topStart = 16.dp, bottomEnd = 16.dp, topEnd = 6.dp, bottomStart = 6.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 720.dp)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(EmeraldBright.copy(alpha = 0.16f), ElectricCyan.copy(alpha = 0.08f), MidnightSurface)
                )
            )
            .border(1.2.dp, EmeraldBright.copy(alpha = 0.65f), shape)
            .padding(if (compact) 10.dp else 14.dp),
        verticalArrangement = Arrangement.spacedBy(if (compact) 7.dp else 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(EmeraldBright.copy(alpha = 0.2f))
                    .border(1.dp, EmeraldBright.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.CleaningServices, contentDescription = null, tint = EmeraldBright, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (language == TutorialLanguage.MYANMAR) {
                        "၁ ချက်တည်း Deep Clean & Phone Boost"
                    } else {
                        "1-Tap Deep Clean & Phone Boost"
                    },
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = TextPrimary
                )
                Text(
                    text = if (language == TutorialLanguage.MYANMAR) {
                        "ဖွင့်ထားတဲ့ Deep Boosters $enabledDeepCount/5 ခုနဲ့ RAM • Cache • Ping တွေကို ၁ ခါတည်း ရှင်းပေးမည်"
                    } else {
                        "Active Deep Boosters: $enabledDeepCount/5 • Sweeps RAM, junk caches & latency load"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            StatBadgePill("RAM ${telemetry.ramUsedPercent}%", accent)
            if (storageHealth.storageTotalGb > 0f) {
                StatBadgePill(
                    "${String.format(Locale.US, "%.1f", storageHealth.storageFreeGb)} GB Free",
                    EmeraldBright
                )
            }
            StatBadgePill("${String.format(Locale.US, "%.1f", telemetry.batteryTempCelsius)}°C", Color(0xFFFFB300L))
            if (lastFreedMb > 0 || lastClearedKb > 0L) {
                StatBadgePill(
                    "+${lastFreedMb}MB / ${lastClearedKb}KB",
                    ElectricCyan
                )
            }
        }

        Button(
            onClick = onRunAllDeepBoosters,
            colors = ButtonDefaults.buttonColors(
                containerColor = EmeraldBright,
                contentColor = Color(0xFF041016)
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .testTag("plugins_deep_clean_now_btn")
        ) {
            Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (language == TutorialLanguage.MYANMAR) {
                    "၁ ချက်တည်း Deep Clean ရှင်းလင်းမည်"
                } else {
                    "Run 1-Tap Deep Clean Now"
                },
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

@Composable
private fun StatBadgePill(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(color.copy(alpha = 0.14f))
            .border(1.dp, color.copy(alpha = 0.45f), CircleShape)
            .padding(horizontal = 9.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = RajdhaniFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = color
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PluginToggleCard(
    plugin: TurboPluginSpec,
    enabled: Boolean,
    language: TutorialLanguage,
    onToggle: () -> Unit,
    onQuickConfigure: (() -> Unit)?,
    modifier: Modifier = Modifier,
    ramHogs: List<RamHogAppInfo> = emptyList(),
    onSecondaryAction: (() -> Unit)? = null,
    onForceStopRamHog: (String) -> Unit = {}
) {
    val accent = Color(plugin.accentHex)
    val shape = RoundedCornerShape(14.dp)
    val icon: ImageVector = when (plugin.pluginId) {
        TurboPluginId.DEEP_RAM_SWEEPER -> Icons.Rounded.Memory
        TurboPluginId.DEEP_CACHE_CLEANER -> Icons.Rounded.CleaningServices
        TurboPluginId.AUTO_PREGAME_FLUSH -> Icons.Rounded.RocketLaunch
        TurboPluginId.PING_BANDWIDTH_CLEANER -> Icons.Rounded.WifiTethering
        TurboPluginId.THERMAL_BG_FLUSH -> Icons.Rounded.LocalFireDepartment
        TurboPluginId.AIM_RETICLE -> Icons.Rounded.MyLocation
        TurboPluginId.MOBA_TIMERS -> Icons.Rounded.Timer
        TurboPluginId.FOOTSTEPS_AUDIO -> Icons.Rounded.GraphicEq
        TurboPluginId.EDGE_SHIELD -> Icons.Rounded.Shield
        TurboPluginId.THERMAL_GUARD -> Icons.Rounded.AcUnit
        TurboPluginId.AFK_SAVER -> Icons.Rounded.Brightness2
    }

    Column(
        modifier = modifier
            .testTag("plugin_card_${plugin.id}")
            .clip(shape)
            .background(if (enabled) accent.copy(alpha = 0.09f) else MidnightSurface.copy(alpha = 0.9f))
            .border(
                width = if (enabled) 1.3.dp else 1.dp,
                color = if (enabled) accent.copy(alpha = 0.8f) else CyberBorder.copy(alpha = 0.7f),
                shape = shape
            )
            .clickable { onToggle() }
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(accent.copy(alpha = if (enabled) 0.22f else 0.10f))
                    .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(11.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(21.dp))
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = plugin.title.resolve(language),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        ),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.16f))
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = plugin.badge.resolve(language),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = accent
                        )
                    }
                }
                Text(
                    text = plugin.description.resolve(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            CyberToggleSwitch(
                checked = enabled,
                onCheckedChange = { onToggle() },
                testTag = "plugin_toggle_${plugin.id}"
            )
        }

        if (enabled && (onQuickConfigure != null || onSecondaryAction != null)) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (onQuickConfigure != null) {
                    Row(
                        modifier = Modifier
                            .testTag("plugin_action_${plugin.id}")
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .background(accent.copy(alpha = 0.14f))
                            .border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .clickable { onQuickConfigure() }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = if (plugin.isDeepBooster) Icons.Rounded.PlayArrow else Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = when {
                                plugin.pluginId == TurboPluginId.AFK_SAVER && language == TutorialLanguage.MYANMAR -> "မျက်နှာပြင် ချက်ချင်းပိတ်မည်"
                                plugin.pluginId == TurboPluginId.AFK_SAVER -> "Dim Screen Now"
                                plugin.isDeepBooster && language == TutorialLanguage.MYANMAR -> "ချက်ချင်း Run မည်"
                                plugin.isDeepBooster -> "Run Now"
                                language == TutorialLanguage.MYANMAR -> "အသေးစိတ် ချိန်ညှိမည်"
                                else -> "Customize"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = accent
                        )
                    }
                }

                if (onSecondaryAction != null) {
                    Row(
                        modifier = Modifier
                            .testTag("plugins_system_storage_btn")
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .background(ElectricCyan.copy(alpha = 0.12f))
                            .border(1.dp, ElectricCyan.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                            .clickable { onSecondaryAction() }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Rounded.Storage, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(14.dp))
                        Text(
                            text = if (language == TutorialLanguage.MYANMAR) "ဖုန်း Storage ရှင်းမည်" else "System Storage",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = ElectricCyan
                        )
                    }
                }
            }
        }

        if (enabled && plugin.pluginId == TurboPluginId.DEEP_RAM_SWEEPER && ramHogs.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(ObsidianVoid.copy(alpha = 0.65f))
                    .border(1.dp, CyberBorder.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (language == TutorialLanguage.MYANMAR) {
                        "RAM အစားများနေသော App များ (၁ ချက်နှိပ်ပိတ်ရန်)"
                    } else {
                        "Heavy Background Apps (Tap Stop to inspect)"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextSecondary
                )
                ramHogs.filter { !it.isProtected }.take(2).forEach { hog ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = hog.appName,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${hog.estimatedPssMb} MB • ${hog.importanceLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                        TextButton(
                            onClick = { onForceStopRamHog(hog.packageName) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("plugin_stop_hog_${hog.packageName}")
                        ) {
                            Text(
                                text = if (language == TutorialLanguage.MYANMAR) "ပိတ်မည်" else "Stop",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = RajdhaniFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color(0xFFFF5252L)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ImportPluginSetupModal(
    language: TutorialLanguage,
    accent: Color,
    onDismiss: () -> Unit,
    onApply: (String) -> Unit
) {
    val context = LocalContext.current
    var inputText by remember { mutableStateOf("") }
    val modalShape = RoundedCornerShape(18.dp)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid.copy(alpha = 0.78f))
            .clickable { onDismiss() }
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .clip(modalShape)
                .background(MidnightSurface)
                .border(1.2.dp, accent.copy(alpha = 0.7f), modalShape)
                .clickable(enabled = false) {}
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (language == TutorialLanguage.MYANMAR) "Setup Code ထည့်သွင်းရန်" else "Import Setup Code",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = accent
            )
            Text(
                text = if (language == TutorialLanguage.MYANMAR) {
                    "သူငယ်ချင်းပို့ထားတဲ့ TURBOX1:... Code ကို အောက်ကအကွက်ထဲ Paste ချပြီး Apply နှိပ်ပါ။"
                } else {
                    "Paste a TURBOX1:... setup code below and tap Apply."
                },
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text("TURBOX1:...", color = TextMuted) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedBorderColor = accent,
                    unfocusedBorderColor = CyberBorder,
                    cursorColor = accent
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("plugins_import_input")
            )
            OutlinedButton(
                onClick = {
                    val cm = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
                    val clip = cm?.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString()
                    if (!clip.isNullOrBlank()) {
                        inputText = clip
                    }
                },
                modifier = Modifier.testTag("plugins_paste_clipboard_btn")
            ) {
                Icon(Icons.Rounded.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp), tint = ElectricCyan)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (language == TutorialLanguage.MYANMAR) "Clipboard မှ Paste ချမည်" else "Paste from Clipboard",
                    color = ElectricCyan
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDismiss) {
                    Text(if (language == TutorialLanguage.MYANMAR) "ပိတ်မည်" else "Cancel", color = TextSecondary)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { onApply(inputText) },
                    enabled = inputText.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color(0xFF041016)),
                    modifier = Modifier.testTag("plugins_import_apply_btn")
                ) {
                    Text(
                        text = if (language == TutorialLanguage.MYANMAR) "Apply လုပ်မည်" else "Apply",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

