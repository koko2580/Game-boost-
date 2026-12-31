package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.firebase.CloudSyncUiState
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
fun AccountOnboardingScreen(
    cloudState: CloudSyncUiState,
    onSignInClick: () -> Unit,
    onContinueClick: () -> Unit,
    onSkipClick: () -> Unit
) {
    val accent = LocalTurboAccent.current.accent
    var contentVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        contentVisible = true
    }

    val cardShape = CutCornerShape(
        topStart = 18.dp,
        bottomEnd = 18.dp,
        topEnd = 6.dp,
        bottomStart = 6.dp
    )

    Box(
        modifier = Modifier
            .testTag("account_onboarding_root")
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF060B18),
                        ObsidianVoid,
                        Color(0xFF091224)
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Step indicator pill
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(CyberElevated.copy(alpha = 0.9f))
                            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(50))
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(EmeraldBright)
                        )
                        Text(
                            text = "STEP 2 OF 2 • ACCOUNT SETUP",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp
                            ),
                            color = accent
                        )
                    }

                    // Glowing crest icon
                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        accent.copy(alpha = 0.28f),
                                        accent.copy(alpha = 0.06f),
                                        Color.Transparent
                                    )
                                )
                            )
                            .border(1.5.dp, accent.copy(alpha = 0.65f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (cloudState.signedIn) {
                                Icons.Rounded.CheckCircle
                            } else {
                                Icons.Rounded.AccountCircle
                            },
                            contentDescription = "Turbo X Account",
                            tint = if (cloudState.signedIn) EmeraldBright else accent,
                            modifier = Modifier.size(48.dp)
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (cloudState.signedIn) "Account Connected" else "Sign in to Turbo X",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            ),
                            color = TextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (cloudState.signedIn) {
                                "Your Google account is ready for live cloud updates, notices, and +50 Turbo Coins bonus."
                            } else {
                                "Connect your Google account after setup to activate cloud sync, remote updates, and +50 Turbo Coins bonus."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }

                    AnimatedVisibility(
                        visible = contentVisible,
                        enter = fadeIn() + slideInVertically { it / 5 }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(cardShape)
                                .background(MidnightSurface.copy(alpha = 0.94f))
                                .border(1.dp, CyberBorder, cardShape)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AccountBenefitRow(
                                icon = Icons.Rounded.CloudSync,
                                title = "Instant Cloud Sync",
                                subtitle = "Link your device profile securely with Turbo X Cloud.",
                                accent = ElectricCyan
                            )
                            AccountBenefitRow(
                                icon = Icons.Rounded.Timer,
                                title = "+50 Turbo Coins Bonus",
                                subtitle = "Get +50 Coins on Google Sign-In plus Admin Coin rewards & Redeem Codes.",
                                accent = EmeraldBright
                            )
                            AccountBenefitRow(
                                icon = Icons.Rounded.NotificationsActive,
                                title = "Live Updates & Notices",
                                subtitle = "Stay notified about new versions, patches, and event alerts.",
                                accent = CyberAmber
                            )
                            AccountBenefitRow(
                                icon = Icons.Rounded.Security,
                                title = "Instant Auto-Launch",
                                subtitle = "Watch 1 short ad to unlock 60 min full boost and enter games smoothly.",
                                accent = accent
                            )
                        }
                    }

                    if (cloudState.signedIn && cloudState.user != null) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, EmeraldBright.copy(alpha = 0.6f), RoundedCornerShape(14.dp)),
                            shape = RoundedCornerShape(14.dp),
                            color = EmeraldBright.copy(alpha = 0.1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Connected",
                                    tint = EmeraldBright,
                                    modifier = Modifier.size(22.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = cloudState.user.displayName.ifBlank { "Google Account" },
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = cloudState.user.email,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = EmeraldBright
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = onContinueClick,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .minimumInteractiveComponentSize()
                                .testTag("account_onboarding_continue_btn"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldBright,
                                contentColor = ObsidianVoid
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "ENTER TURBO X",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = RajdhaniFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                            )
                        }
                    } else {
                        if (!cloudState.errorMessage.isNullOrBlank()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(CyberAmber.copy(alpha = 0.12f))
                                    .border(1.dp, CyberAmber.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WarningAmber,
                                    contentDescription = "Sign-in warning",
                                    tint = CyberAmber,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = cloudState.errorMessage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyberAmber,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        if (!cloudState.firebaseAvailable) {
                            Text(
                                text = "Cloud sign-in is unavailable on this build. You can continue now and play normally.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted,
                                textAlign = TextAlign.Center
                            )
                        }

                        Button(
                            onClick = onSignInClick,
                            enabled = !cloudState.authBusy && cloudState.firebaseAvailable,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .minimumInteractiveComponentSize()
                                .testTag("account_onboarding_google_btn"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accent,
                                contentColor = ObsidianVoid,
                                disabledContainerColor = CyberSlate,
                                disabledContentColor = TextMuted
                            )
                        ) {
                            if (cloudState.authBusy) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.5.dp,
                                    color = ObsidianVoid
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "CONNECTING...",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = RajdhaniFontFamily,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.AccountCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "CONTINUE WITH GOOGLE",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = RajdhaniFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.8.sp
                                    )
                                )
                            }
                        }

                        TextButton(
                            onClick = onSkipClick,
                            enabled = !cloudState.authBusy,
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("account_onboarding_skip_btn")
                        ) {
                            Text(
                                text = "Skip for now",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = RajdhaniFontFamily,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = TextSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Turbo X Game Space v1.5 • Google Sign-In powered by Firebase Auth",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun AccountBenefitRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(accent.copy(alpha = 0.14f))
                .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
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
