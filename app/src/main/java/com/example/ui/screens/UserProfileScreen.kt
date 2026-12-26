package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.GameTurboSettings
import com.example.data.HardwareTelemetry
import com.example.data.PermissionStatus
import com.example.data.UserProfileEngine
import com.example.data.UserProfileStatsSnapshot
import com.example.firebase.CloudSyncUiState
import com.example.ui.components.CareerAndDeviceStatsCard
import com.example.ui.components.EditUserProfileDialog
import com.example.ui.components.ProfileHeroIdentityCard
import com.example.ui.components.TurboXTopBar
import com.example.ui.components.WeekPlayTopGameSection
import com.example.ui.components.WeeklyScreenTimeDashboardCard
import com.example.ui.components.rememberTurboFlingBehavior
import com.example.ui.theme.CyberElevated
import com.example.ui.theme.LocalTurboAccent
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TextPrimary
import kotlinx.coroutines.delay

@Composable
fun UserProfileScreen(
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    permissions: PermissionStatus,
    profileStats: UserProfileStatsSnapshot,
    remainingTurboSeconds: Long,
    cloudState: CloudSyncUiState,
    statusMessage: String?,
    peekAppIcon: (String) -> ImageBitmap?,
    loadAppIconAsync: suspend (String) -> ImageBitmap?,
    onSaveProfile: (displayName: String, gamerTitle: String, dailyGoalMinutes: Int, avatarPreset: Int, avatarUri: String?) -> Unit,
    onRefreshProfileStats: () -> Unit,
    onLaunchGame: (String) -> Unit,
    onNavigateAddApps: () -> Unit,
    onRequestUsageAccess: () -> Unit,
    onCloudSignIn: () -> Unit,
    onCloudSignOut: () -> Unit,
    onCloudSyncNow: () -> Unit,
    onCopiedUid: () -> Unit,
    onDismissStatus: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val accent = LocalTurboAccent.current.accent
    val turboFling = rememberTurboFlingBehavior()
    var showEditDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        onRefreshProfileStats()
    }

    LaunchedEffect(statusMessage) {
        if (statusMessage != null) {
            delay(2800L)
            onDismissStatus()
        }
    }

    BackHandler(enabled = showEditDialog) {
        showEditDialog = false
    }

    val resolvedName = remember(settings.profileDisplayName, cloudState.user) {
        settings.profileDisplayName
            .ifBlank { cloudState.user?.displayName.orEmpty() }
            .ifBlank { "Turbo X Player" }
    }
    val resolvedEmail = cloudState.user?.email.orEmpty()

    val shareProfileSummary: () -> Unit = {
        val topGameLine = profileStats.topGameOfWeek?.let { top ->
            "${top.appName} (${UserProfileEngine.formatPlayDuration(top.totalMinutes)}, ${top.sharePercent}%)"
        } ?: "No games logged this week"
        val shareText = buildString {
            appendLine("TURBO X GAMER PROFILE")
            appendLine("Player: $resolvedName • ${settings.profileGamerTitle}")
            appendLine("Rank: ${profileStats.gamerRank.tier.label} (Lv.${profileStats.gamerRank.level} • ${profileStats.gamerRank.currentXp} XP)")
            if (resolvedEmail.isNotBlank()) appendLine("Gmail: $resolvedEmail")
            appendLine("Week Game Screen Time: ${UserProfileEngine.formatPlayDuration(profileStats.weeklyTotalMinutes)} (Today ${UserProfileEngine.formatPlayDuration(profileStats.todayMinutes)})")
            appendLine("Week Top Game: $topGameLine")
            profileStats.bestAvgFps?.let { fps ->
                appendLine("Best Match Avg: $fps FPS • Stability ${profileStats.bestStabilityScore ?: 100}%")
            }
            append("Device: ${telemetry.deviceModel} (Android ${telemetry.androidVersion})")
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Turbo X Gamer Profile — $resolvedName")
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        runCatching {
            context.startActivity(Intent.createChooser(intent, "Share Gamer Profile"))
        }
    }

    Box(
        modifier = Modifier
            .testTag("profile_screen_root")
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(ObsidianVoid, Color(0xFF0A0F1D), ObsidianVoid)
                )
            )
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            val isWide = maxWidth >= 600.dp
            val isCompactHeight = maxHeight < 480.dp

            Column(modifier = Modifier.fillMaxSize()) {
                TurboXTopBar(
                    title = "Gamer Profile",
                    subtitle = "${profileStats.gamerRank.tier.label} • Lv.${profileStats.gamerRank.level}",
                    compact = isCompactHeight,
                    onBack = onBack,
                    backTestTag = "profile_back_btn"
                ) {
                    IconButton(
                        onClick = onRefreshProfileStats,
                        modifier = Modifier.testTag("profile_refresh_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Refresh screen time stats",
                            tint = TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = shareProfileSummary,
                        modifier = Modifier.testTag("profile_share_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "Share gamer card",
                            tint = TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = { showEditDialog = true },
                        modifier = Modifier.testTag("profile_edit_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit profile",
                            tint = accent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                if (isWide) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(
                                horizontal = if (isCompactHeight) 14.dp else 18.dp,
                                vertical = if (isCompactHeight) 8.dp else 12.dp
                            ),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(0.92f)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState(), flingBehavior = turboFling),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ProfileHeroIdentityCard(
                                displayName = resolvedName,
                                gamerTitle = settings.profileGamerTitle,
                                gmail = resolvedEmail,
                                avatarPreset = settings.profileAvatarPreset,
                                avatarUri = settings.profileAvatarUri,
                                rank = profileStats.gamerRank,
                                cloudState = cloudState,
                                onEditClick = { showEditDialog = true },
                                onCloudSignIn = onCloudSignIn,
                                onCloudSignOut = onCloudSignOut,
                                onCloudSyncNow = onCloudSyncNow,
                                onCopiedUid = onCopiedUid
                            )
                            CareerAndDeviceStatsCard(
                                settings = settings,
                                telemetry = telemetry,
                                profileStats = profileStats,
                                remainingTurboSeconds = remainingTurboSeconds
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        Column(
                            modifier = Modifier
                                .weight(1.08f)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState(), flingBehavior = turboFling),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            WeeklyScreenTimeDashboardCard(
                                profileStats = profileStats,
                                usageAccessGranted = permissions.usageStatsGranted,
                                onRequestUsageAccess = onRequestUsageAccess
                            )
                            WeekPlayTopGameSection(
                                topGame = profileStats.topGameOfWeek,
                                topGames = profileStats.topGames,
                                peekAppIcon = peekAppIcon,
                                loadAppIconAsync = loadAppIconAsync,
                                onLaunchGame = onLaunchGame,
                                onNavigateAddApps = onNavigateAddApps
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState(), flingBehavior = turboFling)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .widthIn(max = 580.dp)
                                .fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ProfileHeroIdentityCard(
                                displayName = resolvedName,
                                gamerTitle = settings.profileGamerTitle,
                                gmail = resolvedEmail,
                                avatarPreset = settings.profileAvatarPreset,
                                avatarUri = settings.profileAvatarUri,
                                rank = profileStats.gamerRank,
                                cloudState = cloudState,
                                onEditClick = { showEditDialog = true },
                                onCloudSignIn = onCloudSignIn,
                                onCloudSignOut = onCloudSignOut,
                                onCloudSyncNow = onCloudSyncNow,
                                onCopiedUid = onCopiedUid
                            )
                            WeeklyScreenTimeDashboardCard(
                                profileStats = profileStats,
                                usageAccessGranted = permissions.usageStatsGranted,
                                onRequestUsageAccess = onRequestUsageAccess
                            )
                            WeekPlayTopGameSection(
                                topGame = profileStats.topGameOfWeek,
                                topGames = profileStats.topGames,
                                peekAppIcon = peekAppIcon,
                                loadAppIconAsync = loadAppIconAsync,
                                onLaunchGame = onLaunchGame,
                                onNavigateAddApps = onNavigateAddApps
                            )
                            CareerAndDeviceStatsCard(
                                settings = settings,
                                telemetry = telemetry,
                                profileStats = profileStats,
                                remainingTurboSeconds = remainingTurboSeconds
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = statusMessage != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 64.dp, start = 16.dp, end = 16.dp)
            ) {
                if (statusMessage != null) {
                    Surface(
                        color = CyberElevated.copy(alpha = 0.96f),
                        shape = RoundedCornerShape(14.dp),
                        shadowElevation = 8.dp,
                        modifier = Modifier.border(1.dp, accent.copy(alpha = 0.85f), RoundedCornerShape(14.dp))
                    ) {
                        Text(
                            text = statusMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                        )
                    }
                }
            }
        }
    }

    if (showEditDialog) {
        EditUserProfileDialog(
            initialName = settings.profileDisplayName.ifBlank { cloudState.user?.displayName.orEmpty() },
            initialTitle = settings.profileGamerTitle,
            initialDailyGoalMinutes = settings.profileDailyGoalMinutes,
            initialAvatarPreset = settings.profileAvatarPreset,
            initialAvatarUri = settings.profileAvatarUri,
            onDismiss = { showEditDialog = false },
            onSave = { name, title, goal, preset, uri ->
                onSaveProfile(name, title, goal, preset, uri)
                showEditDialog = false
            }
        )
    }
}
