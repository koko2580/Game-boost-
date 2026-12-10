package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.GameTurboSettings
import com.example.data.PermissionStatus
import com.example.data.StarterMissionItem
import com.example.data.TutorialCatalog
import com.example.data.TutorialLanguage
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

/**
 * #8 Interactive Checklist ("Starter Missions") Card
 */
@Composable
fun StarterMissionsCard(
    missions: List<StarterMissionItem>,
    language: TutorialLanguage,
    accentColor: Color,
    onMissionAction: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val doneCount = missions.count { it.isCompleted }
    val totalCount = missions.size.coerceAtLeast(1)
    val progress = doneCount.toFloat() / totalCount.toFloat()
    val allDone = doneCount == totalCount

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("starter_missions_card")
            .clip(RoundedCornerShape(14.dp))
            .background(CyberElevated)
            .border(1.dp, (if (allDone) EmeraldBright else accentColor).copy(alpha = 0.6f), RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = if (allDone) EmeraldBright else CyberAmber,
                    modifier = Modifier.size(20.dp)
                )
                Column {
                    Text(
                        text = if (language == TutorialLanguage.MYANMAR) "Starter Missions (အခြေခံအဆင့် ၅ ခု)" else "STARTER MISSIONS",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = TextPrimary
                    )
                    Text(
                        text = if (allDone) {
                            if (language == TutorialLanguage.MYANMAR) "အားလုံးပြီးဆုံးပါပြီ — Pro Gamer Mode Ready!" else "All missions complete — Pro setup ready!"
                        } else {
                            if (language == TutorialLanguage.MYANMAR) "Turbo X ကို အပြည့်အဝသုံးနိုင်ဖို့ ပြီးအောင်လုပ်ကြည့်ပါ" else "Complete these 5 quick steps to master Turbo X"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background((if (allDone) EmeraldBright else accentColor).copy(alpha = 0.18f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "$doneCount / $totalCount",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (allDone) EmeraldBright else accentColor
                )
            }
        }

        LinearProgressIndicator(
            progress = { progress },
            color = if (allDone) EmeraldBright else accentColor,
            trackColor = CyberSlate,
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(4.dp))
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            missions.forEach { mission ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mission_row_${mission.id}")
                        .clip(RoundedCornerShape(10.dp))
                        .background(MidnightSurface)
                        .border(
                            1.dp,
                            if (mission.isCompleted) EmeraldBright.copy(alpha = 0.45f) else CyberBorder.copy(alpha = 0.6f),
                            RoundedCornerShape(10.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (mission.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (mission.isCompleted) EmeraldBright else TextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = mission.title.resolve(language),
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (mission.isCompleted) EmeraldBright else TextPrimary
                        )
                        Text(
                            text = mission.description.resolve(language),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                    if (!mission.isCompleted) {
                        OutlinedButton(
                            onClick = { onMissionAction(mission.id) },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .testTag("mission_action_${mission.id}")
                                .minimumInteractiveComponentSize()
                        ) {
                            Text(
                                text = mission.actionLabel.resolve(language),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = accentColor,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StarterMissionsDialog(
    missions: List<StarterMissionItem>,
    language: TutorialLanguage,
    onSelectLanguage: (TutorialLanguage) -> Unit,
    onMissionAction: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val accent = LocalTurboAccent.current.accent
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.78f))
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            val shape = CutCornerShape(topStart = 18.dp, bottomEnd = 18.dp, topEnd = 6.dp, bottomStart = 6.dp)
            Column(
                modifier = Modifier
                    .testTag("starter_missions_dialog")
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .clip(shape)
                    .background(MidnightSurface)
                    .border(1.5.dp, accent.copy(alpha = 0.85f), shape)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TutorialLanguageSwitchPill(language = language, onSelectLanguage = onSelectLanguage)
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .testTag("starter_missions_close_btn")
                            .minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close Starter Missions", tint = TextPrimary)
                    }
                }
                StarterMissionsCard(
                    missions = missions,
                    language = language,
                    accentColor = accent,
                    onMissionAction = onMissionAction
                )
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(if (language == TutorialLanguage.MYANMAR) "ပိတ်မည်" else "Done", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/**
 * #10 Replay Tutorial & "What's New" Center (reusable inside Settings & Home Guide Modal)
 */
@Composable
fun TutorialCenterContent(
    settings: GameTurboSettings,
    permissions: PermissionStatus,
    onSelectLanguage: (TutorialLanguage) -> Unit,
    onReplayOnboarding: () -> Unit,
    onOpenHomeSpotlight: () -> Unit = {},
    onOpenXSpaceTour: () -> Unit,
    onOpenHudGuide: () -> Unit,
    onMissionAction: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = LocalTurboAccent.current.accent
    val language = settings.tutorialLanguage
    val missions = TutorialCatalog.buildStarterMissions(settings, permissions)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("tutorial_center_content"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Language Selector Header Card (#9)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(CyberElevated)
                .border(1.dp, CyberBorder, RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                    text = if (language == TutorialLanguage.MYANMAR) "Tutorial ဘာသာစကား" else "Tutorial Language",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Text(
                    text = if (language == TutorialLanguage.MYANMAR) "မြန်မာ နှင့် English ပြောင်းနိုင်သည်" else "Switch guides between Burmese & English",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
            TutorialLanguageSwitchPill(
                language = language,
                onSelectLanguage = onSelectLanguage
            )
        }

        // Interactive Guides Launch Grid (#1, #4, #5)
        TutorialGuideActionTile(
            icon = Icons.Rounded.RocketLaunch,
            accent = accent,
            title = if (language == TutorialLanguage.MYANMAR) "၁။ Turbo X အခြေခံ 4-Step လမ်းညွှန်" else "1. Welcome Onboarding (4 Steps)",
            subtitle = if (language == TutorialLanguage.MYANMAR) "Game Booster, 120Hz Lock, Floating HUD နှင့် X-Space မိတ်ဆက်" else "Replay the 4-step tour of Booster, 120Hz & X-Space",
            buttonLabel = if (language == TutorialLanguage.MYANMAR) "ပြန်ကြည့်မည်" else "Replay",
            onClick = onReplayOnboarding,
            testTag = "replay_onboarding_btn"
        )
        TutorialGuideActionTile(
            icon = Icons.Rounded.TouchApp,
            accent = CyberAmber,
            title = if (language == TutorialLanguage.MYANMAR) "၂။ Home Spotlight (လက်ညှိုးထိုး Highlight)" else "2. Home Screen Spotlight Coachmarks",
            subtitle = if (language == TutorialLanguage.MYANMAR) "Home Screen ပေါ်က ခလုတ်အစစ်တွေကို Highlight ဖောက်ပြီး တစ်ဆင့်ချင်း နှိပ်ပြပေးခြင်း" else "Interactive step-by-step highlight over live Home buttons",
            buttonLabel = if (language == TutorialLanguage.MYANMAR) "စတင်မည်" else "Launch",
            onClick = onOpenHomeSpotlight,
            testTag = "open_home_spotlight_btn"
        )
        TutorialGuideActionTile(
            icon = Icons.Rounded.SportsEsports,
            accent = ElectricCyan,
            title = if (language == TutorialLanguage.MYANMAR) "၃။ X-Game Space 3-Zone လမ်းညွှန်" else "3. X-Game Space 3-Zone Tour",
            subtitle = if (language == TutorialLanguage.MYANMAR) "Telemetry, 3D Hangar နှင့် ESPORTS / MAX 120 Presets အသုံးပြုနည်း" else "Explore Left Telemetry, 3D Hangar & Quick Presets",
            buttonLabel = if (language == TutorialLanguage.MYANMAR) "ဖွင့်ကြည့်မည်" else "Open",
            onClick = onOpenXSpaceTour,
            testTag = "open_xspace_tour_btn"
        )
        TutorialGuideActionTile(
            icon = Icons.Rounded.Layers,
            accent = EmeraldBright,
            title = if (language == TutorialLanguage.MYANMAR) "၄။ Floating HUD & Gesture လမ်းညွှန်" else "4. Floating HUD & Gesture Guide",
            subtitle = if (language == TutorialLanguage.MYANMAR) "ဂိမ်းထဲမှ Floating Pill ရွှေ့နည်း၊ Crosshair & Cooling ဖွင့်နည်း" else "Animated demo for dragging pill, radial HUD & pro tools",
            buttonLabel = if (language == TutorialLanguage.MYANMAR) "ကြည့်မည်" else "Guide",
            onClick = onOpenHudGuide,
            testTag = "open_hud_guide_btn"
        )

        // Starter Missions Checklist (#8)
        StarterMissionsCard(
            missions = missions,
            language = language,
            accentColor = accent,
            onMissionAction = onMissionAction
        )

        // What's New Changelog (#10)
        TutorialCatalog.whatsNewEntries.forEachIndexed { idx, entry ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(if (idx == 0) "whats_new_card" else "whats_new_card_${entry.version}")
                    .clip(RoundedCornerShape(14.dp))
                    .background(MidnightSurface)
                    .border(1.dp, ElectricCyan.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.NewReleases, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(20.dp))
                    Text(
                        text = if (language == TutorialLanguage.MYANMAR) "ဗားရှင်းသစ် (${entry.version}) What's New" else "WHAT'S NEW (${entry.version})",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = ElectricCyan
                    )
                }
                Text(
                    text = entry.title.resolve(language),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary
                )
                HorizontalDivider(color = CyberBorder.copy(alpha = 0.5f))
                entry.highlights.forEach { item ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text("•", color = ElectricCyan, fontWeight = FontWeight.Bold)
                        Text(
                            text = item.resolve(language),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TutorialGuideActionTile(
    icon: ImageVector,
    accent: Color,
    title: String,
    subtitle: String,
    buttonLabel: String,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clip(RoundedCornerShape(12.dp))
            .background(MidnightSurface)
            .border(1.dp, accent.copy(alpha = 0.48f), RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(accent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(accent.copy(alpha = 0.2f))
                .border(1.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Text(
                text = buttonLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
        }
    }
}

@Composable
fun TutorialCenterDialog(
    settings: GameTurboSettings,
    permissions: PermissionStatus,
    onSelectLanguage: (TutorialLanguage) -> Unit,
    onReplayOnboarding: () -> Unit,
    onOpenHomeSpotlight: () -> Unit = {},
    onOpenXSpaceTour: () -> Unit,
    onOpenHudGuide: () -> Unit,
    onMissionAction: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val accent = LocalTurboAccent.current.accent
    val language = settings.tutorialLanguage

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.80f))
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            val shape = CutCornerShape(topStart = 18.dp, bottomEnd = 18.dp, topEnd = 6.dp, bottomStart = 6.dp)
            Column(
                modifier = Modifier
                    .testTag("tutorial_center_dialog")
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .clip(shape)
                    .background(ObsidianVoid)
                    .border(1.5.dp, accent.copy(alpha = 0.8f), shape)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.School, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
                        Column {
                            Text(
                                text = if (language == TutorialLanguage.MYANMAR) "TURBO X လမ်းညွှန်စင်တာ" else "TURBO X TUTORIAL CENTER",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = RajdhaniFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                ),
                                color = TextPrimary
                            )
                            Text(
                                text = if (language == TutorialLanguage.MYANMAR) "Guides, Starter Missions & What's New" else "Guides, Starter Missions & What's New",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .testTag("tutorial_center_close_btn")
                            .minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close Tutorial Center", tint = TextPrimary)
                    }
                }

                TutorialCenterContent(
                    settings = settings,
                    permissions = permissions,
                    onSelectLanguage = onSelectLanguage,
                    onReplayOnboarding = onReplayOnboarding,
                    onOpenHomeSpotlight = onOpenHomeSpotlight,
                    onOpenXSpaceTour = onOpenXSpaceTour,
                    onOpenHudGuide = onOpenHudGuide,
                    onMissionAction = onMissionAction
                )
            }
        }
    }
}
