package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ChargingGuardSnapshot
import com.example.data.GameTurboSettings
import com.example.data.InstalledAppInfo
import com.example.data.MatchSessionReport
import com.example.data.NetworkRadarSnapshot
import com.example.data.PerGameAutoRule
import com.example.data.ScreenshotVaultItem
import com.example.data.TacticalTimerItem
import com.example.data.ThermalPredictionSnapshot
import com.example.data.Update13AccentPreset
import com.example.ui.components.TurboXTopBar
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberSlate
import com.example.ui.theme.LocalTurboAccent
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.voice.preset.VoicePreset

/**
 * TURBO X — UPDATE 1.3 COMMAND HUB
 * Central console for Theme Studio (#2, #4, #5, #11), Intelligence (#6, #7, #8, #10),
 * Rules & Timers (#9, #15), Touch/Gyro Lab & Vault (#13, #14), and 1-Code Backup (#20).
 */
@Composable
fun Update13CommandCenterScreen(
    settings: GameTurboSettings,
    addedGames: List<InstalledAppInfo>,
    thermalPrediction: ThermalPredictionSnapshot,
    chargingGuard: ChargingGuardSnapshot,
    networkRadar: NetworkRadarSnapshot,
    matchReports: List<MatchSessionReport>,
    screenshotVault: List<ScreenshotVaultItem>,
    tacticalTimers: List<TacticalTimerItem>,
    autoRules: Map<String, PerGameAutoRule>,
    voicePresets: List<VoicePreset>,
    onUpdateTheme: (Update13AccentPreset?, Long?, Float?, Float?) -> Unit,
    onSetFeedback: (Boolean?, Boolean?) -> Unit,
    onSetUltraLite: (Boolean) -> Unit,
    onSetFloatingPillConfig: (Boolean?, Float?, Boolean?) -> Unit,
    onRunPingTest: () -> Unit,
    onRecordMatchReport: () -> Unit,
    onClearMatchReports: () -> Unit,
    onUpsertRule: (PerGameAutoRule) -> Unit,
    onDeleteRule: (String) -> Unit,
    onToggleTimer: (String) -> Unit,
    onResetTimer: (String) -> Unit,
    onSetMobaBubbleVisible: (Boolean) -> Unit,
    onAddVaultPhotoUri: (Uri) -> Unit,
    onUpdateShotTag: (String, String) -> Unit,
    onDeleteShot: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    onExportBackupCode: () -> String,
    onImportBackupCode: (String) -> Boolean,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val accent = LocalTurboAccent.current.accent
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Theme & HUD", "Analytics", "Rules & Timers", "Lab & Vault", "Backup")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .testTag("update13_command_hub_screen")
    ) {
        TurboXTopBar(
            title = "TURBO X 1.3 COMMAND HUB",
            onBack = onBack,
            backTestTag = "update13_hub_back_btn"
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tabs.forEachIndexed { idx, title ->
                val active = idx == selectedTab
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) accent.copy(alpha = 0.22f) else CyberSlate)
                        .border(1.dp, if (active) accent else CyberBorder, RoundedCornerShape(10.dp))
                        .clickable { selectedTab = idx }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("u13_tab_$idx"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (active) TextPrimary else TextSecondary
                    )
                }
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (selectedTab) {
                0 -> Update13ThemeAndHudTab(
                    settings = settings,
                    accent = accent,
                    onUpdateTheme = onUpdateTheme,
                    onSetFeedback = onSetFeedback,
                    onSetUltraLite = onSetUltraLite,
                    onSetFloatingPillConfig = onSetFloatingPillConfig
                )
                1 -> Update13AnalyticsAndGuardTab(
                    thermalPrediction = thermalPrediction,
                    chargingGuard = chargingGuard,
                    networkRadar = networkRadar,
                    matchReports = matchReports,
                    accent = accent,
                    onRunPingTest = onRunPingTest,
                    onRecordMatchReport = onRecordMatchReport,
                    onClearMatchReports = onClearMatchReports
                )
                2 -> Update13RulesAndTimersTab(
                    settings = settings,
                    addedGames = addedGames,
                    autoRules = autoRules,
                    tacticalTimers = tacticalTimers,
                    voicePresets = voicePresets,
                    accent = accent,
                    onUpsertRule = onUpsertRule,
                    onDeleteRule = onDeleteRule,
                    onToggleTimer = onToggleTimer,
                    onResetTimer = onResetTimer,
                    onSetMobaBubbleVisible = onSetMobaBubbleVisible
                )
                3 -> Update13LabAndVaultTab(
                    screenshotVault = screenshotVault,
                    accent = accent,
                    onAddVaultPhotoUri = onAddVaultPhotoUri,
                    onUpdateShotTag = onUpdateShotTag,
                    onDeleteShot = onDeleteShot,
                    onShowMessage = onShowMessage
                )
                else -> Update13BackupTab(
                    accent = accent,
                    onExportCode = onExportBackupCode,
                    onImportCode = onImportBackupCode
                )
            }
        }
    }
}
