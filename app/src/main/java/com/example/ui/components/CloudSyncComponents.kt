package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.example.BuildConfig
import com.example.firebase.AnnouncementType
import com.example.firebase.CloudSyncUiState
import com.example.firebase.RemoteAppConfig
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CloudAnnouncementBanner(
    config: RemoteAppConfig,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = when (config.parsedAnnouncementType()) {
        AnnouncementType.WARNING -> CyberAmber
        AnnouncementType.UPDATE -> ElectricCyan
        AnnouncementType.EVENT -> EmeraldBright
        AnnouncementType.INFO -> LocalTurboAccent.current.accent
    }
    val icon = when (config.parsedAnnouncementType()) {
        AnnouncementType.WARNING -> Icons.Rounded.WarningAmber
        AnnouncementType.UPDATE -> Icons.Rounded.SystemUpdate
        AnnouncementType.EVENT -> Icons.Rounded.Campaign
        AnnouncementType.INFO -> Icons.Rounded.Info
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag("cloud_announcement_banner")
            .clip(RoundedCornerShape(14.dp))
            .background(MidnightSurface.copy(alpha = 0.96f))
            .border(1.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
            .padding(start = 12.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = "Announcement",
            tint = accent,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = config.announcementTitle.ifBlank { "Notice" },
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (config.announcementBody.isNotBlank()) {
                Text(
                    text = config.announcementBody,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        IconButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("cloud_announcement_dismiss_btn")
        ) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Dismiss notice",
                tint = TextMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun CloudSyncPromptChip(
    authBusy: Boolean,
    onSignInClick: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = LocalTurboAccent.current.accent
    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag("cloud_signin_prompt_chip")
            .clip(RoundedCornerShape(12.dp))
            .background(CyberSlate.copy(alpha = 0.85f))
            .border(1.dp, CyberBorder.copy(alpha = 0.75f), RoundedCornerShape(12.dp))
            .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.CloudSync,
            contentDescription = "Cloud Sync",
            tint = accent,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "Connect Google for updates, notices & bonus Turbo Time",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        TextButton(
            onClick = onSignInClick,
            enabled = !authBusy,
            modifier = Modifier.testTag("cloud_prompt_signin_btn")
        ) {
            if (authBusy) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = accent
                )
            } else {
                Text("Sign in", color = accent, fontWeight = FontWeight.Bold)
            }
        }
        IconButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("cloud_prompt_dismiss_btn")
        ) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Dismiss cloud sync prompt",
                tint = TextMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun CloudMaintenanceOverlay(
    config: RemoteAppConfig,
    onRetrySync: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid.copy(alpha = 0.98f))
            .clickable(enabled = false) {}
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(MidnightSurface)
                .border(1.dp, CyberAmber.copy(alpha = 0.7f), RoundedCornerShape(20.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Engineering,
                contentDescription = "Maintenance mode",
                tint = CyberAmber,
                modifier = Modifier.size(52.dp)
            )
            Text(
                text = config.maintenanceTitle.ifBlank { "Scheduled Maintenance" },
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = config.maintenanceMessage.ifBlank {
                    "Turbo X is temporarily paused for updates. Please check back shortly."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = onRetrySync,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberAmber,
                    contentColor = ObsidianVoid
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("cloud_maintenance_retry_btn")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Check Again", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun CloudUpdateDialog(
    config: RemoteAppConfig,
    isForced: Boolean,
    onDismiss: () -> Unit
) {
    val uriHandler = LocalUriHandler.current
    val safeUrl = config.safeHttpsUpdateUrl()
    val accent = if (isForced) CyberAmber else ElectricCyan

    AlertDialog(
        onDismissRequest = { if (!isForced) onDismiss() },
        properties = DialogProperties(
            dismissOnBackPress = !isForced,
            dismissOnClickOutside = !isForced
        ),
        containerColor = MidnightSurface,
        icon = {
            Icon(
                imageVector = Icons.Rounded.SystemUpdate,
                contentDescription = "Update available",
                tint = accent,
                modifier = Modifier.size(34.dp)
            )
        },
        title = {
            Text(
                text = if (isForced) "Update Required" else "New Update Available",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = TextPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Version ${config.latestVersionName} (Build ${config.latestVersionCode}) • Current ${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.labelMedium,
                    color = accent
                )
                Text(
                    text = config.updateMessage.ifBlank {
                        "A newer version of Turbo X is available with performance and stability upgrades."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        },
        confirmButton = {
            if (safeUrl != null) {
                Button(
                    onClick = { runCatching { uriHandler.openUri(safeUrl) } },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = ObsidianVoid
                    ),
                    modifier = Modifier.testTag("cloud_update_now_btn")
                ) {
                    Text("Update Now", fontWeight = FontWeight.Bold)
                }
            } else if (!isForced) {
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("cloud_update_ok_btn")
                ) {
                    Text("OK")
                }
            }
        },
        dismissButton = {
            if (!isForced) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("cloud_update_later_btn")
                ) {
                    Text("Later", color = TextSecondary)
                }
            }
        }
    )
}

@Composable
fun CloudAccountSettingsCard(
    cloudState: CloudSyncUiState,
    onSignInClick: () -> Unit,
    onSignOutClick: () -> Unit,
    onSyncNowClick: () -> Unit,
    onCopiedUid: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = LocalTurboAccent.current.accent
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    val shape = RoundedCornerShape(14.dp)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, CyberBorder.copy(alpha = 0.7f), shape),
        shape = shape,
        color = CyberSlate.copy(alpha = 0.7f)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (cloudState.signedIn) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
                    contentDescription = "Cloud status",
                    tint = if (cloudState.signedIn) EmeraldBright else TextMuted,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "CLOUD SYNC & UPDATES",
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = RajdhaniFontFamily),
                    color = if (cloudState.signedIn) EmeraldBright else accent
                )
            }

            if (cloudState.signedIn && cloudState.user != null) {
                val user = cloudState.user
                Text(
                    text = user.email.ifBlank { user.displayName.ifBlank { "Google Account Connected" } },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(MidnightSurface.copy(alpha = 0.8f))
                        .padding(start = 10.dp, end = 2.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "User ID (for bonus Turbo Time)",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                        Text(
                            text = user.uid,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(user.uid))
                            onCopiedUid()
                        },
                        modifier = Modifier.testTag("cloud_copy_uid_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Copy User ID",
                            tint = accent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                if (cloudState.syncing) {
                    Text(
                        text = "Syncing device profile to cloud...",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent
                    )
                } else if (cloudState.lastSyncedAtMs > 0L) {
                    val timeText = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault())
                        .format(Date(cloudState.lastSyncedAtMs))
                    Text(
                        text = "Last synced: $timeText",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldBright
                    )
                } else {
                    Text(
                        text = "Not synced yet — tap Sync Now",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }

                AnimatedVisibility(
                    visible = !cloudState.errorMessage.isNullOrBlank(),
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Text(
                        text = cloudState.errorMessage.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberAmber
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onSyncNowClick,
                        enabled = !cloudState.syncing && !cloudState.authBusy,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accent,
                            contentColor = ObsidianVoid
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("cloud_sync_now_btn")
                    ) {
                        if (cloudState.syncing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = ObsidianVoid
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Sync Now", fontWeight = FontWeight.Bold)
                        }
                    }
                    OutlinedButton(
                        onClick = onSignOutClick,
                        enabled = !cloudState.authBusy,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("cloud_sign_out_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Logout,
                            contentDescription = "Sign out",
                            tint = TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Sign out", color = TextPrimary)
                    }
                }
            } else {
                Text(
                    text = "Sign in with Google to receive remote updates, notices, and Admin-granted Turbo Time.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                if (!cloudState.errorMessage.isNullOrBlank()) {
                    Text(
                        text = cloudState.errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberAmber
                    )
                }
                Button(
                    onClick = onSignInClick,
                    enabled = !cloudState.authBusy && cloudState.firebaseAvailable,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = ObsidianVoid
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("cloud_google_sign_in_btn")
                ) {
                    if (cloudState.authBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = ObsidianVoid
                        )
                    } else {
                        Text("Sign in with Google", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
