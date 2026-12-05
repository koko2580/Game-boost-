package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Redeem
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.BuildConfig
import com.example.cloud.AppConfig
import com.example.cloud.DeviceGift
import com.example.cloud.FeedbackCategory
import com.example.cloud.FeedbackStatus
import com.example.cloud.GoogleSignInButton
import com.example.cloud.UiState
import com.example.cloud.UserCloudProfile
import com.example.cloud.UserFeedback
import com.example.cloud.signOutFromGoogle
import com.example.data.CpuMode
import com.example.data.HardwareTelemetry
import com.example.viewmodel.AdminGiftNotice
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

@Composable
fun TurboAuthScreen(
    onAuthSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = LocalTurboAccent.current.accent
    var authError by remember { mutableStateOf<String?>(null) }
    var cancelledNotice by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(ObsidianVoid, Color(0xFF0A1020), ObsidianVoid)
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center
    ) {
        val isWide = maxWidth >= 520.dp
        Column(
            modifier = Modifier
                .widthIn(max = if (isWide) 500.dp else 440.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(74.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.14f))
                    .border(1.5.dp, accent.copy(alpha = 0.65f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                TurboXLogoMark(
                    accentColor = accent,
                    modifier = Modifier.size(46.dp)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = TextPrimary, fontWeight = FontWeight.Bold)) {
                            append("TURBO ")
                        }
                        withStyle(SpanStyle(color = accent, fontWeight = FontWeight.Bold)) {
                            append("X")
                        }
                    },
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontFamily = RajdhaniFontFamily,
                        letterSpacing = 2.sp
                    )
                )
                Text(
                    text = "CLOUD SYNC & GAME SPACE",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = RajdhaniFontFamily,
                        letterSpacing = 1.6.sp
                    ),
                    color = ElectricCyan
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(MidnightSurface.copy(alpha = 0.94f))
                    .border(1.dp, CyberBorder, RoundedCornerShape(18.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Sign in to unlock Turbo X Cloud",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = TextPrimary
                )
                AuthFeatureRow(
                    icon = Icons.Rounded.CloudSync,
                    tint = ElectricCyan,
                    title = "Sync Profile & Telemetry",
                    subtitle = "Keep your Turbo X modes and device tuning profile backed up across sessions."
                )
                AuthFeatureRow(
                    icon = Icons.Rounded.Campaign,
                    tint = accent,
                    title = "Live Admin Updates & Profiles",
                    subtitle = "Receive real-time announcements, hotfix alerts, and recommended performance configs."
                )
                AuthFeatureRow(
                    icon = Icons.Rounded.SupportAgent,
                    tint = EmeraldBright,
                    title = "Direct Feedback & Replies",
                    subtitle = "Report FPS or overlay issues and receive replies directly inside Turbo X."
                )

                if (authError != null) {
                    Text(
                        text = authError ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFFF6B6B),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0x28FF5252))
                            .border(1.dp, Color(0x66FF5252), RoundedCornerShape(10.dp))
                            .padding(10.dp)
                            .testTag("auth_error_banner")
                    )
                } else if (cancelledNotice) {
                    Text(
                        text = "Sign-in was cancelled. Tap below to select your Google account.",
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberAmber,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                }

                GoogleSignInButton(
                    onAuthSuccess = {
                        authError = null
                        cancelledNotice = false
                        onAuthSuccess()
                    },
                    onAuthError = { msg ->
                        cancelledNotice = false
                        authError = msg
                    },
                    onAuthCancelled = {
                        authError = null
                        cancelledNotice = true
                    }
                )
            }

            Text(
                text = "Secured by Google Sign-In & Firebase Cloud",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun AuthFeatureRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    title: String,
    subtitle: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(tint.copy(alpha = 0.14f))
                .border(1.dp, tint.copy(alpha = 0.45f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
fun RemoteAdminBannerCard(
    appConfig: AppConfig?,
    onApplyRecommendedCpuMode: (CpuMode) -> Unit,
    onOpenSupportInbox: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (appConfig == null) return
    val hasUpdate = appConfig.latestVersionCode > BuildConfig.VERSION_CODE
    val hasBanner = appConfig.bannerEnabled && (appConfig.bannerTitle.isNotBlank() || appConfig.bannerMessage.isNotBlank())
    if (!hasUpdate && !hasBanner) return

    val accent = LocalTurboAccent.current.accent
    val uriHandler = LocalUriHandler.current
    val highlightColor = if (hasUpdate) ElectricCyan else accent
    val headline = when {
        hasUpdate -> "Update v${appConfig.latestVersionName} Available"
        else -> appConfig.bannerTitle.ifBlank { "Turbo X Admin Notice" }
    }
    val body = when {
        hasUpdate && appConfig.updateNotes.isNotBlank() -> appConfig.updateNotes
        else -> appConfig.bannerMessage
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MidnightSurface.copy(alpha = 0.94f))
            .border(1.dp, highlightColor.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("remote_admin_banner_card"),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (hasUpdate) Icons.Rounded.SystemUpdate else Icons.Rounded.Campaign,
            contentDescription = headline,
            tint = highlightColor,
            modifier = Modifier.size(22.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = headline,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = highlightColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (body.isNotBlank()) {
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        val safeUrl = appConfig.updateUrl.trim()
        if (hasUpdate && safeUrl.startsWith("https://")) {
            OutlinedButton(
                onClick = { runCatching { uriHandler.openUri(safeUrl) } },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("remote_update_link_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = "Open Update Link",
                    tint = highlightColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Update", color = TextPrimary, style = MaterialTheme.typography.labelMedium)
            }
        } else {
            TextButton(
                onClick = {
                    if (hasBanner) {
                        onApplyRecommendedCpuMode(appConfig.resolvedRecommendedCpuMode())
                    } else {
                        onOpenSupportInbox()
                    }
                },
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Text(
                    text = appConfig.resolvedRecommendedCpuMode().label.uppercase(),
                    color = highlightColor,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@Composable
fun MaintenanceBlockingOverlay(
    appConfig: AppConfig?,
    userProfile: UserCloudProfile?,
    deviceGift: DeviceGift? = null,
    deviceId: String? = null,
    isSignedIn: Boolean = true,
    isBootstrappedAdminUser: Boolean,
    onAdminBypass: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDeviceSuspended = deviceGift?.deviceSuspended == true
    val isAccountSuspended = userProfile?.isSuspended() == true
    val isSuspended = isDeviceSuspended || isAccountSuspended
    val isMaintenance = appConfig?.maintenanceMode == true
    if (!isSuspended && !isMaintenance) return

    val accent = LocalTurboAccent.current.accent
    val title = when {
        isDeviceSuspended -> "Device Access Paused"
        isAccountSuspended -> "Account Suspended"
        else -> "Turbo X Maintenance"
    }
    val message = when {
        isDeviceSuspended -> deviceGift?.adminNote?.takeIf { it.isNotBlank() }
            ?: "This device (${deviceId ?: "Turbo X"}) has been paused by an administrator."
        isAccountSuspended -> userProfile?.adminNote?.takeIf { it.isNotBlank() }
            ?: "Your Turbo X cloud access has been paused by an administrator."
        else -> appConfig?.maintenanceMessage?.takeIf { it.isNotBlank() }
            ?: "Turbo X servers are undergoing maintenance. Please check back shortly."
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid.copy(alpha = 0.96f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp)
            .testTag("maintenance_blocking_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(MidnightSurface)
                .border(1.dp, CyberAmber.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = title,
                tint = CyberAmber,
                modifier = Modifier.size(44.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            if (!deviceId.isNullOrBlank()) {
                Text(
                    text = "Device ID: $deviceId",
                    style = MaterialTheme.typography.labelMedium,
                    color = ElectricCyan
                )
            }
            if (isSignedIn || (isMaintenance && !isSuspended && isBootstrappedAdminUser)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (isSignedIn) {
                        OutlinedButton(
                            onClick = onSignOut,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("maintenance_sign_out_btn")
                        ) {
                            Text("Sign Out", color = TextPrimary)
                        }
                    }
                    if (isMaintenance && !isSuspended && isBootstrappedAdminUser) {
                        Button(
                            onClick = onAdminBypass,
                            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = ObsidianVoid),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("maintenance_admin_bypass_btn")
                        ) {
                            Text("Admin Bypass")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminGiftReceivedDialog(
    notice: AdminGiftNotice?,
    onDismiss: () -> Unit
) {
    if (notice == null) return
    val accent = LocalTurboAccent.current.accent

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MidnightSurface,
        icon = {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(EmeraldBright.copy(alpha = 0.16f))
                    .border(1.dp, EmeraldBright.copy(alpha = 0.65f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.CardGiftcard,
                    contentDescription = "Turbo Time Gift",
                    tint = EmeraldBright,
                    modifier = Modifier.size(30.dp)
                )
            }
        },
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = notice.sourceLabel.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = RajdhaniFontFamily,
                        letterSpacing = 1.4.sp
                    ),
                    color = ElectricCyan
                )
                Text(
                    text = notice.title,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "+${notice.bonusMinutes} MIN TURBO TIME",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = EmeraldBright,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(EmeraldBright.copy(alpha = 0.12f))
                        .border(1.dp, EmeraldBright.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                )
                Text(
                    text = notice.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = ObsidianVoid),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("btn_dismiss_admin_gift")
            ) {
                Text("Awesome!", fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
fun CloudSupportAndGiftsSection(
    deviceId: String,
    appConfigState: UiState<AppConfig?>,
    deviceGiftState: UiState<DeviceGift?>,
    claimedGiftIds: Set<String>,
    isRedeemingCode: Boolean,
    giftCodeFeedback: String?,
    onRedeemGiftCode: (String) -> Unit,
    onApplyRecommendedCpuMode: (CpuMode) -> Unit,
    isSignedIn: Boolean,
    signedInAccountContent: (@Composable () -> Unit)? = null
) {
    val context = LocalContext.current
    val accent = LocalTurboAccent.current.accent
    var giftCodeInput by remember { mutableStateOf("") }
    var copiedDeviceId by remember { mutableStateOf(false) }
    var googleError by remember { mutableStateOf<String?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // 1. Turbo Device ID Card (No Login Required)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(CyberSlate)
                .border(1.dp, ElectricCyan.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Devices,
                        contentDescription = "Turbo Device ID",
                        tint = ElectricCyan,
                        modifier = Modifier.size(22.dp)
                    )
                    Column {
                        Text(
                            text = "Your Turbo Device ID",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = deviceId,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.4.sp
                            ),
                            color = ElectricCyan,
                            modifier = Modifier.testTag("turbo_device_id_text")
                        )
                    }
                }
                OutlinedButton(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        clipboard?.setPrimaryClip(ClipData.newPlainText("Turbo Device ID", deviceId))
                        copiedDeviceId = true
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("btn_copy_device_id")
                ) {
                    Icon(
                        imageVector = if (copiedDeviceId) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                        contentDescription = "Copy Device ID",
                        tint = if (copiedDeviceId) EmeraldBright else ElectricCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (copiedDeviceId) "Copied" else "Copy", color = TextPrimary)
                }
            }
            Text(
                text = "Share this Device ID with the Admin to receive direct Turbo Time gifts without logging in.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            when (deviceGiftState) {
                is UiState.Loading -> {
                    Text("Checking device gifts...", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                }
                is UiState.Error -> {
                    Text(deviceGiftState.message, style = MaterialTheme.typography.bodySmall, color = CyberAmber)
                }
                is UiState.Success -> {
                    val gift = deviceGiftState.data
                    if (gift != null && gift.isActiveGift()) {
                        val claimed = gift.giftId in claimedGiftIds
                        Text(
                            text = if (claimed) {
                                "Latest Gift Claimed: ${gift.giftTitle} (+${gift.bonusMinutes}m)"
                            } else {
                                "Incoming Gift: ${gift.giftTitle} (+${gift.bonusMinutes}m)"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldBright
                        )
                    }
                }
            }
        }

        // 2. Redeem Gift Code Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(CyberSlate)
                .border(1.dp, CyberBorder, RoundedCornerShape(14.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Redeem,
                    contentDescription = "Redeem Gift Code",
                    tint = EmeraldBright,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Redeem Admin Gift Code",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
            }
            OutlinedTextField(
                value = giftCodeInput,
                onValueChange = { next ->
                    if (next.length <= 32) {
                        giftCodeInput = next.uppercase()
                    }
                },
                label = { Text("Enter Gift Code (e.g. TURBO60)") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = EmeraldBright,
                    unfocusedBorderColor = CyberBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedLabelColor = EmeraldBright,
                    unfocusedLabelColor = TextSecondary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("gift_code_input")
            )
            if (giftCodeFeedback != null) {
                Text(
                    text = giftCodeFeedback,
                    style = MaterialTheme.typography.labelMedium,
                    color = ElectricCyan,
                    modifier = Modifier.testTag("gift_code_feedback_text")
                )
            }
            Button(
                onClick = { onRedeemGiftCode(giftCodeInput) },
                enabled = !isRedeemingCode && giftCodeInput.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldBright, contentColor = ObsidianVoid),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("btn_redeem_gift_code")
            ) {
                if (isRedeemingCode) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = ObsidianVoid,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.CardGiftcard,
                        contentDescription = "Claim Gift Code",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Claim Turbo Time Gift", fontWeight = FontWeight.Bold)
                }
            }
        }

        // 3. Admin Remote Config Card (Available to All Users)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(CyberSlate)
                .border(1.dp, CyberBorder, RoundedCornerShape(14.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = "Admin Remote Control",
                    tint = ElectricCyan,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Admin Remote Config",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
            }
            when (appConfigState) {
                is UiState.Loading -> {
                    Text("Loading remote config...", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                }
                is UiState.Error -> {
                    Text(appConfigState.message, style = MaterialTheme.typography.bodySmall, color = CyberAmber)
                }
                is UiState.Success -> {
                    val cfg = appConfigState.data
                    if (cfg == null) {
                        Text(
                            text = "Connected to Turbo X Remote Control. Global banners, updates, ad durations, and gift drops published by Admin appear automatically.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    } else {
                        val recMode = cfg.resolvedRecommendedCpuMode()
                        Text(
                            text = "Latest Build: v${cfg.latestVersionName} (${cfg.latestVersionCode}) • Ad Reward: ${cfg.turboRewardMinutes}m • Recommended CPU: ${recMode.label}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        OutlinedButton(
                            onClick = { onApplyRecommendedCpuMode(recMode) },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text("Apply Recommended Mode (${recMode.label})", color = ElectricCyan)
                        }
                    }
                }
            }
        }

        // 4. Optional Google Cloud Sync & Feedback
        if (isSignedIn && signedInAccountContent != null) {
            signedInAccountContent()
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CyberSlate)
                    .border(1.dp, CyberBorder, RoundedCornerShape(14.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CloudSync,
                        contentDescription = "Optional Cloud Sync",
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Optional: Google Cloud Sync & Support",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                }
                Text(
                    text = "Not required for Game Space or receiving gifts. Sign in only if you want to back up settings or message Admin Support.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                if (googleError != null) {
                    Text(
                        text = googleError ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberAmber
                    )
                }
                GoogleSignInButton(
                    onAuthSuccess = { googleError = null },
                    onAuthError = { msg -> googleError = msg },
                    onAuthCancelled = { googleError = null }
                )
            }
        }
    }
}

@Composable
fun CloudAccountAndFeedbackSection(
    userEmail: String?,
    userDisplayName: String?,
    telemetry: HardwareTelemetry,
    userProfileState: UiState<UserCloudProfile?>,
    feedbackState: UiState<List<UserFeedback>>,
    isSyncing: Boolean,
    cloudActionMessage: String?,
    onSyncNow: () -> Unit,
    onSubmitFeedback: (FeedbackCategory, String, () -> Unit) -> Unit,
    onDeleteFeedback: (String) -> Unit,
    onBeforeSignOut: () -> Unit,
    onSignOutComplete: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val accent = LocalTurboAccent.current.accent

    var selectedCategory by remember { mutableStateOf(FeedbackCategory.PERFORMANCE) }
    var feedbackInput by remember { mutableStateOf("") }
    var inputError by remember { mutableStateOf<String?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Account & Sync Status Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(CyberSlate)
                .border(1.dp, CyberBorder, RoundedCornerShape(14.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CloudDone,
                        contentDescription = "Google Cloud Account",
                        tint = EmeraldBright,
                        modifier = Modifier.size(24.dp)
                    )
                    Column {
                        Text(
                            text = userDisplayName?.takeIf { it.isNotBlank() } ?: "Turbo X Cloud User",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = userEmail?.takeIf { it.isNotBlank() } ?: "Google Account Connected",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                OutlinedButton(
                    onClick = {
                        signOutFromGoogle(
                            credentialManager = credentialManager,
                            scope = scope,
                            onBeforeSignOut = onBeforeSignOut,
                            onSignOutComplete = onSignOutComplete
                        )
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("cloud_sign_out_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = "Sign Out",
                        tint = accent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Sign Out", color = TextPrimary)
                }
            }

            if (cloudActionMessage != null) {
                Text(
                    text = cloudActionMessage,
                    style = MaterialTheme.typography.labelMedium,
                    color = ElectricCyan,
                    modifier = Modifier.testTag("cloud_action_message")
                )
            }

            when (userProfileState) {
                is UiState.Loading -> {
                    Text("Syncing cloud profile...", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                }
                is UiState.Error -> {
                    Text(
                        text = userProfileState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberAmber
                    )
                }
                is UiState.Success -> {
                    val profile = userProfileState.data
                    if (profile != null) {
                        Text(
                            text = "Synced Boosts: ${profile.totalBoostCount} • Ads: ${profile.adsWatchedCount} • Status: ${profile.accountStatus}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            Button(
                onClick = onSyncNow,
                enabled = !isSyncing,
                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = ObsidianVoid),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("btn_sync_cloud_profile")
            ) {
                if (isSyncing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = ObsidianVoid,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.CloudSync,
                        contentDescription = "Sync Profile Now",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sync Profile & Telemetry Now", fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Feedback & Admin Reply Inbox
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(CyberSlate)
                .border(1.dp, CyberBorder, RoundedCornerShape(14.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.SupportAgent,
                    contentDescription = "Send Feedback to Admin",
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Send Feedback to Admin",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FeedbackCategory.entries.forEach { cat ->
                    val selected = cat == selectedCategory
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) accent.copy(alpha = 0.22f) else CyberElevated)
                            .border(
                                1.dp,
                                if (selected) accent else CyberBorder,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { selectedCategory = cat }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = cat.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) accent else TextSecondary
                        )
                    }
                }
            }

            OutlinedTextField(
                value = feedbackInput,
                onValueChange = { next ->
                    if (next.length <= 1000) {
                        feedbackInput = next
                        inputError = null
                    }
                },
                label = { Text("Describe issue or suggestion (3–1000 chars)") },
                supportingText = {
                    Text(
                        text = inputError ?: "${feedbackInput.trim().length}/1000 • ${telemetry.deviceModel}",
                        color = if (inputError != null) CyberAmber else TextMuted
                    )
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accent,
                    unfocusedBorderColor = CyberBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedLabelColor = accent,
                    unfocusedLabelColor = TextSecondary
                ),
                minLines = 3,
                maxLines = 5,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("feedback_message_input")
            )

            Button(
                onClick = {
                    val trimmed = feedbackInput.trim()
                    if (trimmed.length < 3) {
                        inputError = "Please enter at least 3 characters."
                    } else {
                        onSubmitFeedback(selectedCategory, trimmed) {
                            feedbackInput = ""
                            inputError = null
                        }
                    }
                },
                enabled = !isSyncing,
                colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = ObsidianVoid),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("btn_submit_feedback")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Send,
                    contentDescription = "Send Feedback",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Send Feedback", fontWeight = FontWeight.Bold)
            }

            HorizontalDivider(color = CyberBorder.copy(alpha = 0.6f))
            Text(
                text = "Your Support Tickets",
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary
            )

            when (feedbackState) {
                is UiState.Loading -> {
                    Text("Loading tickets...", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                }
                is UiState.Error -> {
                    Text(feedbackState.message, style = MaterialTheme.typography.bodySmall, color = CyberAmber)
                }
                is UiState.Success -> {
                    val tickets = feedbackState.data
                    if (tickets.isEmpty()) {
                        Text(
                            text = "No feedback submitted yet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    } else {
                        tickets.forEach { ticket ->
                            val status = ticket.resolvedStatus()
                            val statusColor = when (status) {
                                FeedbackStatus.OPEN -> CyberAmber
                                FeedbackStatus.IN_PROGRESS -> ElectricCyan
                                FeedbackStatus.RESOLVED -> EmeraldBright
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MidnightSurface)
                                    .border(1.dp, CyberBorder.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${ticket.resolvedCategory().label} • ${status.label}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = statusColor
                                    )
                                    IconButton(
                                        onClick = { onDeleteFeedback(ticket.id) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Delete feedback ticket",
                                            tint = TextMuted,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = ticket.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary
                                )
                                val reply = ticket.adminReply?.takeIf { it.isNotBlank() }
                                if (reply != null) {
                                    Text(
                                        text = "Admin Reply: $reply",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = EmeraldBright,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(EmeraldBright.copy(alpha = 0.1f))
                                            .padding(8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
