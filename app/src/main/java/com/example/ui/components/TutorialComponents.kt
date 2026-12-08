package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.TutorialBilingualText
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
 * #9 Bilingual Tutorial Language Toggle (မြန်မာ / English)
 */
@Composable
fun TutorialLanguageSwitchPill(
    language: TutorialLanguage,
    onSelectLanguage: (TutorialLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = LocalTurboAccent.current.accent
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(CyberElevated)
            .border(1.dp, CyberBorder.copy(alpha = 0.85f), RoundedCornerShape(18.dp))
            .padding(3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Translate,
            contentDescription = "Tutorial language",
            tint = accent,
            modifier = Modifier
                .padding(start = 6.dp, end = 2.dp)
                .size(14.dp)
        )
        TutorialLanguage.entries.forEach { option ->
            val selected = option == language
            Box(
                modifier = Modifier
                    .testTag("tutorial_lang_${option.code}")
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (selected) accent else Color.Transparent)
                    .clickable { onSelectLanguage(option) }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = option.displayLabel,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (selected) Color.White else TextSecondary,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * #1 First-Launch 4-Step Interactive Onboarding Dialog
 */
@Composable
fun WelcomeOnboardingDialog(
    language: TutorialLanguage,
    onSelectLanguage: (TutorialLanguage) -> Unit,
    onComplete: () -> Unit,
    onOpenMissions: () -> Unit = onComplete
) {
    var currentStep by remember { mutableIntStateOf(0) }
    val slides = TutorialCatalog.onboardingSlides
    val slide = slides[currentStep.coerceIn(0, slides.lastIndex)]
    val slideAccent = Color(slide.accentHex)
    val isLast = currentStep == slides.lastIndex

    Dialog(
        onDismissRequest = onComplete,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.78f))
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            val isLandscape = maxWidth >= 560.dp && maxWidth > maxHeight
            val containerShape = CutCornerShape(topStart = 20.dp, bottomEnd = 20.dp, topEnd = 8.dp, bottomStart = 8.dp)

            Column(
                modifier = Modifier
                    .testTag("welcome_onboarding_dialog")
                    .widthIn(max = if (isLandscape) 660.dp else 460.dp)
                    .fillMaxWidth()
                    .clip(containerShape)
                    .background(MidnightSurface)
                    .border(1.5.dp, slideAccent.copy(alpha = 0.85f), containerShape)
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header: Brand + Language Switch + Skip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TutorialLanguageSwitchPill(
                        language = language,
                        onSelectLanguage = onSelectLanguage
                    )
                    TextButton(
                        onClick = onComplete,
                        modifier = Modifier
                            .testTag("onboarding_skip_btn")
                            .minimumInteractiveComponentSize()
                    ) {
                        Text(
                            text = if (language == TutorialLanguage.MYANMAR) "ကျော်မည်" else "Skip",
                            color = TextSecondary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Animated Slide Content
                AnimatedContent(
                    targetState = slide,
                    transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) },
                    label = "onboarding_slide"
                ) { activeSlide ->
                    val activeAccent = Color(activeSlide.accentHex)
                    val slideIcon = when (activeSlide.id) {
                        "games_booster" -> Icons.Rounded.RocketLaunch
                        "fps_engine" -> Icons.Rounded.Speed
                        "floating_hud" -> Icons.Rounded.Layers
                        else -> Icons.Rounded.SportsEsports
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(activeAccent.copy(alpha = 0.16f))
                                    .border(1.2.dp, activeAccent.copy(alpha = 0.85f), RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = slideIcon,
                                    contentDescription = null,
                                    tint = activeAccent,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = activeSlide.badge.resolve(language),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = RajdhaniFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp
                                    ),
                                    color = activeAccent
                                )
                                Text(
                                    text = activeSlide.title.resolve(language),
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = TextPrimary
                                )
                            }
                        }

                        Text(
                            text = activeSlide.subtitle.resolve(language),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            activeSlide.bullets.forEach { bullet ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(CyberElevated)
                                        .border(1.dp, CyberBorder.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = activeAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = bullet.resolve(language),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }

                // Step Indicator Dots
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    slides.forEachIndexed { idx, s ->
                        val active = idx == currentStep
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .height(7.dp)
                                .width(if (active) 24.dp else 8.dp)
                                .clip(CircleShape)
                                .background(if (active) Color(s.accentHex) else CyberBorder)
                        )
                    }
                }

                // Footer Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (currentStep > 0) {
                        OutlinedButton(
                            onClick = { currentStep = (currentStep - 1).coerceAtLeast(0) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .testTag("onboarding_back_btn")
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (language == TutorialLanguage.MYANMAR) "နောက်သို့" else "Back")
                        }
                    } else {
                        OutlinedButton(
                            onClick = onOpenMissions,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .testTag("onboarding_missions_btn")
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = CyberAmber, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (language == TutorialLanguage.MYANMAR) "Missions" else "Missions",
                                color = TextPrimary,
                                maxLines = 1
                            )
                        }
                    }

                    Button(
                        onClick = {
                            if (isLast) onComplete() else currentStep = (currentStep + 1).coerceAtMost(slides.lastIndex)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = slideAccent),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .testTag("onboarding_next_btn")
                            .weight(1.5f)
                            .height(48.dp)
                    ) {
                        Text(
                            text = when {
                                isLast && language == TutorialLanguage.MYANMAR -> "စတင်အသုံးပြုမည်"
                                isLast -> "Get Started"
                                language == TutorialLanguage.MYANMAR -> "ရှေ့ဆက်မည်"
                                else -> "Next"
                            },
                            fontWeight = FontWeight.Bold,
                            color = if (slideAccent == CyberAmber || slideAccent == ElectricCyan) ObsidianVoid else Color.White
                        )
                        if (!isLast) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = if (slideAccent == CyberAmber || slideAccent == ElectricCyan) ObsidianVoid else Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * #4 X-Game Space 3-Zone Quick Tour Dialog
 */
@Composable
fun XSpaceTourDialog(
    language: TutorialLanguage,
    onSelectLanguage: (TutorialLanguage) -> Unit,
    onComplete: () -> Unit
) {
    var zoneIndex by remember { mutableIntStateOf(0) }
    val zones = TutorialCatalog.xSpaceTourZones
    val zone = zones[zoneIndex.coerceIn(0, zones.lastIndex)]
    val zoneAccent = Color(zone.accentHex)
    val isLast = zoneIndex == zones.lastIndex

    Dialog(
        onDismissRequest = onComplete,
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
            val isLandscape = maxWidth >= 560.dp && maxWidth > maxHeight
            val shape = CutCornerShape(topStart = 18.dp, bottomEnd = 18.dp, topEnd = 6.dp, bottomStart = 6.dp)

            Column(
                modifier = Modifier
                    .testTag("xspace_tour_dialog")
                    .widthIn(max = if (isLandscape) 660.dp else 460.dp)
                    .fillMaxWidth()
                    .clip(shape)
                    .background(MidnightSurface)
                    .border(1.5.dp, zoneAccent.copy(alpha = 0.85f), shape)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (language == TutorialLanguage.MYANMAR) "X-GAME SPACE လမ်းညွှန်" else "X-GAME SPACE 3-ZONE TOUR",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = zoneAccent,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        TutorialLanguageSwitchPill(language = language, onSelectLanguage = onSelectLanguage)
                        IconButton(
                            onClick = onComplete,
                            modifier = Modifier
                                .testTag("xspace_tour_close_btn")
                                .minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close X-Space tour", tint = TextPrimary)
                        }
                    }
                }

                // Live 3-Zone Visual Map
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ObsidianVoid)
                        .border(1.dp, CyberBorder, RoundedCornerShape(12.dp))
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    zones.forEachIndexed { idx, item ->
                        val active = idx == zoneIndex
                        val c = Color(item.accentHex)
                        val weight = if (idx == 1) 0.44f else 0.28f
                        Box(
                            modifier = Modifier
                                .weight(weight)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) c.copy(alpha = 0.24f) else CyberSlate.copy(alpha = 0.45f))
                                .border(
                                    width = if (active) 1.5.dp else 1.dp,
                                    color = if (active) c else CyberBorder.copy(alpha = 0.4f),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { zoneIndex = idx },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = when (idx) {
                                    0 -> "ZONE 1\nTelemetry"
                                    1 -> "ZONE 2\nHangar & Boost"
                                    else -> "ZONE 3\nPresets"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = RajdhaniFontFamily,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                    lineHeight = 13.sp
                                ),
                                color = if (active) TextPrimary else TextMuted,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = zone.zoneCode,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = zoneAccent
                    )
                    Text(
                        text = zone.title.resolve(language),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Text(
                        text = zone.description.resolve(language),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    zone.highlights.forEach { line ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(CyberElevated)
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Bolt, contentDescription = null, tint = zoneAccent, modifier = Modifier.size(16.dp))
                            Text(line.resolve(language), style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            if (zoneIndex > 0) zoneIndex-- else onComplete()
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .testTag("xspace_tour_prev_btn")
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text(
                            text = when {
                                zoneIndex > 0 && language == TutorialLanguage.MYANMAR -> "နောက်သို့"
                                zoneIndex > 0 -> "Back"
                                language == TutorialLanguage.MYANMAR -> "ကျော်မည်"
                                else -> "Skip"
                            }
                        )
                    }
                    Button(
                        onClick = {
                            if (isLast) onComplete() else zoneIndex++
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = zoneAccent),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .testTag(if (isLast) "xspace_tour_done_btn" else "xspace_tour_next_btn")
                            .weight(1.4f)
                            .height(48.dp)
                    ) {
                        Text(
                            text = when {
                                isLast && language == TutorialLanguage.MYANMAR -> "ပြီးပါပြီ"
                                isLast -> "Got It"
                                language == TutorialLanguage.MYANMAR -> "နောက် Zone"
                                else -> "Next Zone"
                            },
                            fontWeight = FontWeight.Bold,
                            color = if (zoneAccent == ElectricCyan) ObsidianVoid else Color.White
                        )
                    }
                }
            }
        }
    }
}

/**
 * #5 Floating HUD & In-Game Gesture Guide Dialog (with Animated Drag/Expand Demo Canvas)
 */
@Composable
fun FloatingHudGuideDialog(
    language: TutorialLanguage,
    onSelectLanguage: (TutorialLanguage) -> Unit,
    onTryFloatingHud: () -> Unit,
    onDismiss: () -> Unit
) {
    var selectedStep by remember { mutableIntStateOf(0) }
    val steps = TutorialCatalog.floatingHudGuideSteps
    val active = steps[selectedStep.coerceIn(0, steps.lastIndex)]
    val accent = Color(active.accentHex)

    val infinite = rememberInfiniteTransition(label = "hud_gesture_demo")
    val dragPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hud_drag_phase"
    )
    val panelExpand by animateFloatAsState(
        targetValue = if (selectedStep == 1) 1f else 0.2f,
        animationSpec = tween(320),
        label = "hud_panel_expand"
    )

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
            val isLandscape = maxWidth >= 560.dp && maxWidth > maxHeight
            val shape = CutCornerShape(topStart = 18.dp, bottomEnd = 18.dp, topEnd = 6.dp, bottomStart = 6.dp)

            Column(
                modifier = Modifier
                    .testTag("floating_hud_guide_dialog")
                    .widthIn(max = if (isLandscape) 680.dp else 480.dp)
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (language == TutorialLanguage.MYANMAR) "FLOATING HUD အသုံးပြုနည်း" else "FLOATING HUD & GESTURES",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            ),
                            color = accent
                        )
                        Text(
                            text = if (language == TutorialLanguage.MYANMAR) {
                                "ဂိမ်းထဲမှ HUD ရွှေ့နည်းနှင့် Tools ဖွင့်နည်း"
                            } else {
                                "Drag pill, expand dual-wing HUD & control pro tools"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TutorialLanguageSwitchPill(language = language, onSelectLanguage = onSelectLanguage)
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .testTag("hud_guide_close_btn")
                                .minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close HUD Guide", tint = TextPrimary)
                        }
                    }
                }

                // Interactive Animated Mini-Phone Canvas Demo
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(104.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(ObsidianVoid)
                        .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                        .padding(10.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        // Simulated landscape game frame
                        drawRoundRect(
                            color = Color(0xFF141B2D),
                            cornerRadius = CornerRadius(14f, 14f),
                            size = Size(w, h)
                        )
                        drawRoundRect(
                            color = accent.copy(alpha = 0.35f),
                            cornerRadius = CornerRadius(14f, 14f),
                            style = Stroke(width = 2.5f),
                            size = Size(w, h)
                        )
                        // Drag track guide line
                        drawLine(
                            color = accent.copy(alpha = 0.25f),
                            start = Offset(28f, h * 0.25f),
                            end = Offset(w - 40f, h * 0.72f),
                            strokeWidth = 3f
                        )
                        // Animated floating pill position
                        val pillX = if (selectedStep == 0) {
                            24f + (w - 92f) * dragPhase
                        } else {
                            20f
                        }
                        val pillY = if (selectedStep == 0) {
                            16f + (h - 46f) * dragPhase
                        } else {
                            h * 0.34f
                        }
                        drawRoundRect(
                            brush = Brush.horizontalGradient(listOf(accent, ElectricCyan)),
                            topLeft = Offset(pillX, pillY),
                            size = Size(68f, 24f),
                            cornerRadius = CornerRadius(12f, 12f)
                        )
                        // Simulated Dual-Wing Expanded Overlay on step 1 or pro tools
                        if (selectedStep >= 1) {
                            val panelW = (w * 0.54f) * panelExpand.coerceAtLeast(0.45f)
                            drawRoundRect(
                                color = Color(0xCC0D1322),
                                topLeft = Offset((w - panelW) * 0.56f, 12f),
                                size = Size(panelW, h - 24f),
                                cornerRadius = CornerRadius(12f, 12f)
                            )
                            drawRoundRect(
                                color = accent.copy(alpha = 0.75f),
                                topLeft = Offset((w - panelW) * 0.56f, 12f),
                                size = Size(panelW, h - 24f),
                                cornerRadius = CornerRadius(12f, 12f),
                                style = Stroke(width = 2f)
                            )
                        }
                        // Crosshair preview on step 2
                        if (selectedStep == 2) {
                            val cx = w * 0.56f
                            val cy = h * 0.5f
                            drawCircle(color = EmeraldBright, radius = 14f, center = Offset(cx, cy), style = Stroke(2.2f))
                            drawCircle(color = accent, radius = 3.5f, center = Offset(cx, cy))
                        }
                    }
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MidnightSurface.copy(alpha = 0.88f))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.TouchApp, contentDescription = null, tint = accent, modifier = Modifier.size(14.dp))
                        Text(
                            text = active.gestureHint.resolve(language),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Step Selector Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    steps.forEachIndexed { idx, item ->
                        val selected = idx == selectedStep
                        val c = Color(item.accentHex)
                        Box(
                            modifier = Modifier
                                .testTag("hud_guide_step_$idx")
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) c.copy(alpha = 0.22f) else CyberSlate)
                                .border(1.dp, if (selected) c else CyberBorder, RoundedCornerShape(10.dp))
                                .clickable { selectedStep = idx }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "0${idx + 1}",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = RajdhaniFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (selected) c else TextSecondary
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CyberElevated)
                        .border(1.dp, CyberBorder.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = active.tag.resolve(language),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = accent
                    )
                    Text(
                        text = active.title.resolve(language),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Text(
                        text = active.description.resolve(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text(if (language == TutorialLanguage.MYANMAR) "ပိတ်မည်" else "Close")
                    }
                    Button(
                        onClick = onTryFloatingHud,
                        colors = ButtonDefaults.buttonColors(containerColor = accent),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .testTag("hud_guide_try_btn")
                            .weight(1.4f)
                            .height(48.dp)
                    ) {
                        Text(
                            text = if (language == TutorialLanguage.MYANMAR) "HUD စမ်းဖွင့်မည်" else "Preview In-App HUD",
                            fontWeight = FontWeight.Bold,
                            color = if (accent == ElectricCyan || accent == CyberAmber) ObsidianVoid else Color.White
                        )
                    }
                }
            }
        }
    }
}

/**
 * #7 Contextual `?` Mini-Tip Icon Button & Bilingual Feature Tip Dialog
 */
@Composable
fun ContextualHelpIconButton(
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = ElectricCyan
) {
    IconButton(
        onClick = onClick,
        modifier = modifier.minimumInteractiveComponentSize()
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun ContextualTipDialog(
    tipId: String?,
    language: TutorialLanguage,
    onSelectLanguage: (TutorialLanguage) -> Unit,
    onDismiss: () -> Unit
) {
    val tip = tipId?.let { TutorialCatalog.contextualTips[it] } ?: return
    val accent = LocalTurboAccent.current.accent

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MidnightSurface,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (language == TutorialLanguage.MYANMAR) "အသုံးပြုနည်း Tip" else "FEATURE TIP",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = accent
                    )
                    TutorialLanguageSwitchPill(
                        language = language,
                        onSelectLanguage = onSelectLanguage
                    )
                }
                Text(
                    text = tip.title.resolve(language),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = tip.summary.resolve(language),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(EmeraldBright.copy(alpha = 0.12f))
                        .border(1.dp, EmeraldBright.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                        .padding(10.dp)
                ) {
                    Text(
                        text = tip.proTip.resolve(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("contextual_tip_ok_btn")
            ) {
                Text(if (language == TutorialLanguage.MYANMAR) "နားလည်ပါပြီ" else "Got It", color = accent)
            }
        }
    )
}
