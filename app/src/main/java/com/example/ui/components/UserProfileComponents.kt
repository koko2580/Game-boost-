package com.example.ui.components

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.DailyScreenTimeBucket
import com.example.data.GameTurboSettings
import com.example.data.GamerRankProgress
import com.example.data.HardwareTelemetry
import com.example.data.ScreenTimeSource
import com.example.data.UserProfileEngine
import com.example.data.UserProfileStatsSnapshot
import com.example.data.WeeklyGamePlayEntry
import com.example.firebase.CloudSyncUiState
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberElevated
import com.example.ui.theme.CyberSlate
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldActive
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.LocalTurboAccent
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val AVATAR_CRESTS: List<Pair<ImageVector, Color>> = listOf(
    Icons.Rounded.SportsEsports to Color(0xFFFF2438),
    Icons.Rounded.RocketLaunch to Color(0xFF00E5FF),
    Icons.Rounded.Bolt to Color(0xFFFFB300),
    Icons.Rounded.Shield to Color(0xFF00E676),
    Icons.Rounded.AutoAwesome to Color(0xFFA855F7),
    Icons.Rounded.Stars to Color(0xFFEC4899)
)

@Composable
fun ProfileAvatarBadge(
    avatarPreset: Int,
    avatarUri: String?,
    size: Dp = 64.dp,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val customBitmap by produceState<ImageBitmap?>(initialValue = null, key1 = avatarUri) {
        value = if (!avatarUri.isNullOrBlank()) {
            withContext(Dispatchers.IO) {
                runCatching {
                    val uri = Uri.parse(avatarUri)
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    context.contentResolver.openInputStream(uri)?.use {
                        BitmapFactory.decodeStream(it, null, bounds)
                    }
                    var sample = 1
                    while ((bounds.outWidth / sample) > 256 || (bounds.outHeight / sample) > 256) {
                        sample *= 2
                    }
                    val opts = BitmapFactory.Options().apply { inSampleSize = sample }
                    context.contentResolver.openInputStream(uri)?.use {
                        BitmapFactory.decodeStream(it, null, opts)?.asImageBitmap()
                    }
                }.getOrNull()
            }
        } else null
    }
    val (crestIcon, crestColor) = AVATAR_CRESTS[avatarPreset.coerceIn(0, AVATAR_CRESTS.lastIndex)]
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    listOf(crestColor.copy(alpha = 0.28f), CyberSlate)
                )
            )
            .border(1.5.dp, crestColor.copy(alpha = 0.85f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (customBitmap != null) {
            Image(
                bitmap = customBitmap!!,
                contentDescription = "Profile avatar",
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
        } else {
            Icon(
                imageVector = crestIcon,
                contentDescription = "Gamer avatar emblem",
                tint = crestColor,
                modifier = Modifier.size(size * 0.52f)
            )
        }
    }
}

@Composable
fun ProfileHeroIdentityCard(
    displayName: String,
    gamerTitle: String,
    gmail: String,
    avatarPreset: Int,
    avatarUri: String?,
    rank: GamerRankProgress,
    cloudState: CloudSyncUiState,
    onEditClick: () -> Unit,
    onCloudSignIn: () -> Unit,
    onCloudSignOut: () -> Unit,
    onCloudSyncNow: () -> Unit,
    onCopiedUid: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = LocalTurboAccent.current.accent
    val rankColor = Color(rank.tier.colorHex)
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    val shape = CutCornerShape(topStart = 18.dp, bottomEnd = 18.dp, topEnd = 6.dp, bottomStart = 6.dp)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, accent.copy(alpha = 0.45f), shape),
        shape = shape,
        color = MidnightSurface.copy(alpha = 0.94f)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { onEditClick() }
                ) {
                    ProfileAvatarBadge(
                        avatarPreset = avatarPreset,
                        avatarUri = avatarUri,
                        size = 68.dp
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(CyberElevated)
                            .border(1.dp, accent, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit avatar",
                            tint = accent,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(rankColor.copy(alpha = 0.16f))
                                .border(1.dp, rankColor.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "LV.${rank.level} • ${rank.tier.label.uppercase(Locale.US)}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = RajdhaniFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = rankColor,
                                maxLines = 1
                            )
                        }
                    }

                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("profile_name_text")
                    )

                    Text(
                        text = gamerTitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Rank XP Progress Bar
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${rank.currentXp} XP",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = rankColor
                    )
                    Text(
                        text = if (rank.nextTier != null) {
                            "${rank.xpToNext} XP to ${rank.nextTier.label}"
                        } else {
                            "MAX PRESTIGE TIER"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
                LinearProgressIndicator(
                    progress = { rank.progressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = rankColor,
                    trackColor = CyberSlate
                )
            }

            // Gmail Account Container
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CyberSlate.copy(alpha = 0.72f))
                    .border(
                        1.dp,
                        if (cloudState.signedIn) EmeraldActive.copy(alpha = 0.45f) else CyberBorder.copy(alpha = 0.65f),
                        RoundedCornerShape(12.dp)
                    )
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Email,
                        contentDescription = "Gmail account",
                        tint = if (cloudState.signedIn) EmeraldBright else TextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "GMAIL ACCOUNT",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = TextMuted
                        )
                        Text(
                            text = gmail.ifBlank { "No Gmail linked (Guest Profile)" },
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (gmail.isNotBlank()) TextPrimary else TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("profile_gmail_text")
                        )
                    }
                    if (cloudState.signedIn) {
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = "Google verified",
                            tint = EmeraldBright,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                if (cloudState.signedIn && cloudState.user != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MidnightSurface.copy(alpha = 0.75f))
                            .padding(start = 10.dp, end = 2.dp, top = 2.dp, bottom = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "UID: ${cloudState.user.uid}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(cloudState.user.uid))
                                onCopiedUid()
                            },
                            modifier = Modifier.testTag("profile_copy_uid_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = "Copy UID",
                                tint = accent,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onCloudSyncNow,
                            enabled = !cloudState.syncing && !cloudState.authBusy,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accent,
                                contentColor = ObsidianVoid
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("profile_sync_now_btn")
                        ) {
                            if (cloudState.syncing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(15.dp),
                                    strokeWidth = 2.dp,
                                    color = ObsidianVoid
                                )
                            } else {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("Sync", fontWeight = FontWeight.Bold)
                            }
                        }
                        OutlinedButton(
                            onClick = onCloudSignOut,
                            enabled = !cloudState.authBusy,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("profile_sign_out_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Sign out", color = TextPrimary)
                        }
                    }
                } else {
                    Button(
                        onClick = onCloudSignIn,
                        enabled = !cloudState.authBusy && cloudState.firebaseAvailable,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accent,
                            contentColor = ObsidianVoid
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("profile_connect_gmail_btn")
                    ) {
                        if (cloudState.authBusy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(17.dp),
                                strokeWidth = 2.dp,
                                color = ObsidianVoid
                            )
                        } else {
                            Icon(Icons.Rounded.Person, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Connect Gmail (Google Sign-In)", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WeeklyScreenTimeDashboardCard(
    profileStats: UserProfileStatsSnapshot,
    usageAccessGranted: Boolean,
    onRequestUsageAccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = LocalTurboAccent.current.accent
    val shape = RoundedCornerShape(16.dp)
    val goalPct = if (profileStats.dailyGoalMinutes > 0) {
        (profileStats.todayMinutes.toFloat() / profileStats.dailyGoalMinutes.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Surface(
        modifier = modifier
            .testTag("profile_weekly_screen_time_card")
            .fillMaxWidth()
            .border(1.dp, CyberBorder.copy(alpha = 0.75f), shape),
        shape = shape,
        color = MidnightSurface.copy(alpha = 0.92f)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = ElectricCyan,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "GAME SCREEN TIME (7 DAYS)",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = TextPrimary
                        )
                        Text(
                            text = profileStats.source.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (profileStats.source == ScreenTimeSource.SYSTEM_USAGE_STATS) EmeraldBright else TextMuted
                        )
                    }
                }
                Text(
                    text = UserProfileEngine.formatPlayDuration(profileStats.weeklyTotalMinutes),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = ElectricCyan,
                    modifier = Modifier.testTag("profile_weekly_total_time")
                )
            }

            // Metrics strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompactStatBox(
                    label = "TODAY",
                    value = UserProfileEngine.formatPlayDuration(profileStats.todayMinutes),
                    accent = EmeraldBright,
                    modifier = Modifier.weight(1f)
                )
                CompactStatBox(
                    label = "DAILY AVG",
                    value = UserProfileEngine.formatPlayDuration(profileStats.dailyAvgMinutes),
                    accent = accent,
                    modifier = Modifier.weight(1f)
                )
                CompactStatBox(
                    label = "PEAK DAY",
                    value = if (profileStats.peakDayMinutes > 0) {
                        "${profileStats.peakDayLabel} (${UserProfileEngine.formatPlayDuration(profileStats.peakDayMinutes)})"
                    } else "—",
                    accent = CyberAmber,
                    modifier = Modifier.weight(1f)
                )
            }

            // Daily Goal Progress
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Today's Play Goal",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    Text(
                        text = "${UserProfileEngine.formatPlayDuration(profileStats.todayMinutes)} / ${UserProfileEngine.formatPlayDuration(profileStats.dailyGoalMinutes)}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = TextPrimary
                    )
                }
                LinearProgressIndicator(
                    progress = { goalPct },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = if (goalPct >= 1f) CyberAmber else ElectricCyan,
                    trackColor = CyberSlate
                )
            }

            // 7-Day Screen Time Chart
            WeeklyScreenTimeBarChart(
                buckets = profileStats.dailyBuckets,
                dailyGoalMinutes = profileStats.dailyGoalMinutes,
                accentColor = ElectricCyan
            )

            if (!usageAccessGranted) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CyberAmber.copy(alpha = 0.12f))
                        .border(1.dp, CyberAmber.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Security,
                        contentDescription = null,
                        tint = CyberAmber,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Enable Android Usage Access to measure exact background + system screen time for all games.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = onRequestUsageAccess,
                        modifier = Modifier.testTag("profile_enable_usage_access_btn")
                    ) {
                        Text("Enable", color = CyberAmber, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun WeeklyScreenTimeBarChart(
    buckets: List<DailyScreenTimeBucket>,
    dailyGoalMinutes: Int,
    accentColor: Color
) {
    val safeBuckets = if (buckets.isEmpty()) {
        listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").mapIndexed { idx, lbl ->
            DailyScreenTimeBucket(idx.toLong(), lbl, 0, idx == 6)
        }
    } else buckets

    val maxMinutes = maxOf(
        safeBuckets.maxOfOrNull { it.minutes } ?: 0,
        dailyGoalMinutes.coerceAtLeast(30)
    ).coerceAtLeast(30)

    Column(
        modifier = Modifier
            .testTag("profile_screen_time_chart")
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CyberSlate.copy(alpha = 0.65f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
        ) {
            val count = safeBuckets.size.coerceAtLeast(1)
            val slotW = size.width / count.toFloat()
            val barW = (slotW * 0.46f).coerceIn(10f, 34f)
            val goalY = size.height * (1f - (dailyGoalMinutes.toFloat() / maxMinutes.toFloat()).coerceIn(0.05f, 1f))

            drawLine(
                color = CyberAmber.copy(alpha = 0.45f),
                start = Offset(0f, goalY),
                end = Offset(size.width, goalY),
                strokeWidth = 2f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
            )

            safeBuckets.forEachIndexed { index, bucket ->
                val ratio = (bucket.minutes.toFloat() / maxMinutes.toFloat()).coerceIn(0f, 1f)
                val barHeight = if (bucket.minutes > 0) (size.height * ratio).coerceAtLeast(8f) else 4f
                val left = index * slotW + (slotW - barW) / 2f
                val top = size.height - barHeight
                val brush = if (bucket.minutes <= 0) {
                    Brush.verticalGradient(listOf(CyberBorder.copy(alpha = 0.45f), CyberBorder.copy(alpha = 0.25f)))
                } else if (bucket.isToday) {
                    Brush.verticalGradient(listOf(EmeraldBright, EmeraldActive.copy(alpha = 0.65f)))
                } else {
                    Brush.verticalGradient(listOf(accentColor, accentColor.copy(alpha = 0.45f)))
                }
                drawRoundRect(
                    brush = brush,
                    topLeft = Offset(left, top),
                    size = Size(barW, barHeight),
                    cornerRadius = CornerRadius(6f, 6f)
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            safeBuckets.forEach { bucket ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (bucket.minutes > 0) "${bucket.minutes}m" else "—",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = if (bucket.isToday) EmeraldBright else TextMuted,
                        maxLines = 1
                    )
                    Text(
                        text = bucket.dayLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = if (bucket.isToday) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (bucket.isToday) TextPrimary else TextSecondary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun WeekPlayTopGameSection(
    topGame: WeeklyGamePlayEntry?,
    topGames: List<WeeklyGamePlayEntry>,
    peekAppIcon: (String) -> ImageBitmap?,
    loadAppIconAsync: suspend (String) -> ImageBitmap?,
    onLaunchGame: (String) -> Unit,
    onNavigateAddApps: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = LocalTurboAccent.current.accent
    val shape = RoundedCornerShape(16.dp)

    Surface(
        modifier = modifier
            .testTag("profile_top_game_card")
            .fillMaxWidth()
            .border(1.dp, CyberBorder.copy(alpha = 0.75f), shape),
        shape = shape,
        color = MidnightSurface.copy(alpha = 0.92f)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = CyberAmber,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "WEEK PLAY TOP GAME",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = TextPrimary
                )
            }

            if (topGame == null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CyberSlate.copy(alpha = 0.65f))
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SportsEsports,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(32.dp)
                    )
                    Text(
                        text = "No games played this week yet",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary
                    )
                    Text(
                        text = "Launch any game from Turbo X or grant Usage Access to rank your #1 most-played game of the week.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    OutlinedButton(
                        onClick = onNavigateAddApps,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text("Manage Games", color = accent, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                // #1 Champion Card
                val iconBitmap by produceState<ImageBitmap?>(
                    initialValue = peekAppIcon(topGame.packageName),
                    key1 = topGame.packageName
                ) {
                    if (value == null) {
                        value = loadAppIconAsync(topGame.packageName)
                    }
                }
                val champShape = CutCornerShape(topStart = 14.dp, bottomEnd = 14.dp, topEnd = 6.dp, bottomStart = 6.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(champShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(CyberAmber.copy(alpha = 0.16f), CyberSlate.copy(alpha = 0.9f))
                            )
                        )
                        .border(1.dp, CyberAmber.copy(alpha = 0.7f), champShape)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(CyberElevated)
                            .border(1.dp, CyberAmber.copy(alpha = 0.7f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (iconBitmap != null) {
                            Image(
                                bitmap = iconBitmap!!,
                                contentDescription = topGame.appName,
                                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(8.dp))
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.SportsEsports,
                                contentDescription = topGame.appName,
                                tint = CyberAmber,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "#1 TOP GAME • ${topGame.sharePercent}% OF WEEK",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = CyberAmber
                        )
                        Text(
                            text = topGame.appName,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("profile_top_game_name")
                        )
                        val perfTag = buildString {
                            append(UserProfileEngine.formatPlayDuration(topGame.totalMinutes))
                            append(" • ${topGame.sessionCount} sessions")
                            topGame.avgFps?.let { append(" • ${it} FPS") }
                        }
                        Text(
                            text = perfTag,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Button(
                        onClick = { onLaunchGame(topGame.packageName) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyberAmber,
                            contentColor = ObsidianVoid
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("profile_top_game_launch_btn")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = "Play ${topGame.appName}", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("PLAY", fontWeight = FontWeight.Bold)
                    }
                }

                // Remaining Ranked Games
                if (topGames.size > 1) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        topGames.drop(1).take(4).forEachIndexed { idx, entry ->
                            val rankNum = idx + 2
                            val rowIcon by produceState<ImageBitmap?>(
                                initialValue = peekAppIcon(entry.packageName),
                                key1 = entry.packageName
                            ) {
                                if (value == null) {
                                    value = loadAppIconAsync(entry.packageName)
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(CyberSlate.copy(alpha = 0.65f))
                                    .clickable { onLaunchGame(entry.packageName) }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "#$rankNum",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = RajdhaniFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = ElectricCyan
                                )
                                if (rowIcon != null) {
                                    Image(
                                        bitmap = rowIcon!!,
                                        contentDescription = entry.appName,
                                        modifier = Modifier.size(28.dp).clip(RoundedCornerShape(6.dp))
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.SportsEsports,
                                        contentDescription = entry.appName,
                                        tint = TextSecondary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = entry.appName,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "${UserProfileEngine.formatPlayDuration(entry.totalMinutes)} (${entry.sharePercent}%)",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontFamily = RajdhaniFontFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = TextSecondary
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    LinearProgressIndicator(
                                        progress = { (entry.sharePercent / 100f).coerceIn(0.05f, 1f) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(4.dp)
                                            .clip(RoundedCornerShape(3.dp)),
                                        color = accent,
                                        trackColor = MidnightSurface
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

@Composable
fun CareerAndDeviceStatsCard(
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    profileStats: UserProfileStatsSnapshot,
    remainingTurboSeconds: Long,
    modifier: Modifier = Modifier
) {
    val accent = LocalTurboAccent.current.accent
    val shape = RoundedCornerShape(16.dp)

    Surface(
        modifier = modifier
            .testTag("profile_career_device_card")
            .fillMaxWidth()
            .border(1.dp, CyberBorder.copy(alpha = 0.75f), shape),
        shape = shape,
        color = MidnightSurface.copy(alpha = 0.92f)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Speed,
                    contentDescription = null,
                    tint = EmeraldBright,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "GAMER CAREER & DEVICE SPECS",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = TextPrimary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompactStatBox(
                    label = "RAM BOOSTS",
                    value = "${profileStats.lifetimeBoosts}",
                    accent = accent,
                    modifier = Modifier.weight(1f)
                )
                CompactStatBox(
                    label = "TURBO TIME",
                    value = if (remainingTurboSeconds > 0L) {
                        formatCompactTurboClock(remainingTurboSeconds)
                    } else "Expired",
                    accent = if (remainingTurboSeconds > 0L) EmeraldBright else CyberAmber,
                    modifier = Modifier.weight(1f)
                )
                CompactStatBox(
                    label = "BEST AVG FPS",
                    value = profileStats.bestAvgFps?.let { "$it FPS" } ?: "${telemetry.actualFps} FPS",
                    accent = ElectricCyan,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompactStatBox(
                    label = "ADDED GAMES",
                    value = "${settings.addedGamePackages.size}",
                    accent = ElectricCyan,
                    modifier = Modifier.weight(1f)
                )
                CompactStatBox(
                    label = "MATCH LOGS",
                    value = "${profileStats.totalMatchesLogged}",
                    accent = accent,
                    modifier = Modifier.weight(1f)
                )
                CompactStatBox(
                    label = "STABILITY",
                    value = profileStats.bestStabilityScore?.let { "$it%" } ?: "—",
                    accent = EmeraldBright,
                    modifier = Modifier.weight(1f)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CyberSlate.copy(alpha = 0.65f))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DeviceSpecRow(Icons.Rounded.PhoneAndroid, "Device", telemetry.deviceModel)
                DeviceSpecRow(Icons.Rounded.Memory, "Memory & OS", "${telemetry.ramTotalMb} MB RAM • Android ${telemetry.androidVersion}")
                DeviceSpecRow(Icons.Rounded.Speed, "Display & GPU", "${telemetry.displayRefreshRateHz}Hz • ${telemetry.gpuRenderer}")
            }
        }
    }
}

@Composable
private fun CompactStatBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(CyberSlate.copy(alpha = 0.7f))
            .border(1.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = TextMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = RajdhaniFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DeviceSpecRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(icon, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun EditUserProfileDialog(
    initialName: String,
    initialTitle: String,
    initialDailyGoalMinutes: Int,
    initialAvatarPreset: Int,
    initialAvatarUri: String?,
    onDismiss: () -> Unit,
    onSave: (displayName: String, gamerTitle: String, dailyGoalMinutes: Int, avatarPreset: Int, avatarUri: String?) -> Unit
) {
    val context = LocalContext.current
    val accent = LocalTurboAccent.current.accent
    var name by remember { mutableStateOf(initialName) }
    var gamerTitle by remember { mutableStateOf(initialTitle) }
    var dailyGoal by remember { mutableIntStateOf(initialDailyGoalMinutes) }
    var avatarPreset by remember { mutableIntStateOf(initialAvatarPreset) }
    var avatarUri by remember { mutableStateOf(initialAvatarUri) }

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            avatarUri = uri.toString()
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = MidnightSurface,
            shape = RoundedCornerShape(22.dp),
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .widthIn(max = 460.dp)
                .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Edit Gamer Profile",
                    style = MaterialTheme.typography.headlineSmall.copy(fontFamily = RajdhaniFontFamily),
                    color = TextPrimary
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ProfileAvatarBadge(avatarPreset = avatarPreset, avatarUri = avatarUri, size = 56.dp)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            OutlinedButton(
                                onClick = {
                                    avatarPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Pick Photo")
                            }
                            if (!avatarUri.isNullOrBlank()) {
                                TextButton(onClick = { avatarUri = null }) {
                                    Text("Use Cyber Crest Instead", color = TextSecondary)
                                }
                            }
                        }
                    }

                    // Cyber Crest Picker
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        AVATAR_CRESTS.forEachIndexed { idx, (icon, color) ->
                            val selected = avatarPreset == idx && avatarUri.isNullOrBlank()
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) color.copy(alpha = 0.22f) else CyberSlate)
                                    .border(1.5.dp, if (selected) color else CyberBorder, CircleShape)
                                    .clickable {
                                        avatarPreset = idx
                                        avatarUri = null
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, contentDescription = "Crest ${idx + 1}", tint = color, modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    OutlinedTextField(
                        value = name,
                        onValueChange = { if (it.length <= 36) name = it },
                        label = { Text("Player Name") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_edit_name_input")
                    )

                    Text(
                        text = "Gamer Title",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        UserProfileEngine.DEFAULT_GAMER_TITLES.forEach { presetTitle ->
                            val sel = gamerTitle == presetTitle
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (sel) accent.copy(alpha = 0.2f) else CyberSlate)
                                    .border(1.dp, if (sel) accent else CyberBorder, RoundedCornerShape(10.dp))
                                    .clickable { gamerTitle = presetTitle }
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = presetTitle,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (sel) TextPrimary else TextSecondary
                                )
                            }
                        }
                    }

                    Text(
                        text = "Daily Game Time Goal",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        UserProfileEngine.DAILY_GOAL_OPTIONS.forEach { mins ->
                            val sel = dailyGoal == mins
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (sel) ElectricCyan.copy(alpha = 0.2f) else CyberSlate)
                                    .border(1.dp, if (sel) ElectricCyan else CyberBorder, RoundedCornerShape(10.dp))
                                    .clickable { dailyGoal = mins }
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = UserProfileEngine.formatPlayDuration(mins),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (sel) ElectricCyan else TextSecondary
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("profile_edit_cancel_btn")
                    ) {
                        Text("Cancel", color = TextSecondary)
                    }
                    Button(
                        onClick = { onSave(name, gamerTitle, dailyGoal, avatarPreset, avatarUri) },
                        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = ObsidianVoid),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("profile_edit_save_btn")
                    ) {
                        Text("Save Profile", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
