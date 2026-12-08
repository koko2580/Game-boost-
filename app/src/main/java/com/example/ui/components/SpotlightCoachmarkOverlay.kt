package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector4D
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SpotlightCoachmarkStep
import com.example.data.TutorialLanguage
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberElevated
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.roundToInt

/**
 * #2 Interactive Spotlight Coachmarks Overlay
 * Cuts a glowing spotlight hole around real UI buttons using measured layout bounds
 * and explains each control step-by-step in Burmese & English.
 */
@Composable
fun SpotlightCoachmarkOverlay(
    visible: Boolean,
    steps: List<SpotlightCoachmarkStep>,
    currentStepIndex: Int,
    targetBoundsMap: Map<String, Rect>,
    containerOffsetInRoot: Offset,
    language: TutorialLanguage,
    onSelectLanguage: (TutorialLanguage) -> Unit,
    onStepSelected: (Int) -> Unit,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!visible || steps.isEmpty()) return

    val safeIndex = currentStepIndex.coerceIn(0, steps.lastIndex)
    val activeStep = steps[safeIndex]
    val isLast = safeIndex == steps.lastIndex
    val stepAccent = Color(activeStep.accentHex)
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current

    val rawTargetRect = targetBoundsMap[activeStep.targetId]
    val localTargetRect: Rect? = remember(rawTargetRect, containerOffsetInRoot) {
        rawTargetRect?.let { rect ->
            Rect(
                left = rect.left - containerOffsetInRoot.x,
                top = rect.top - containerOffsetInRoot.y,
                right = rect.right - containerOffsetInRoot.x,
                bottom = rect.bottom - containerOffsetInRoot.y
            )
        }
    }

    var hasSnappedInitial by remember(visible) { mutableStateOf(false) }
    val rectAnim: Animatable<Rect, AnimationVector4D> = remember(visible) {
        Animatable(localTargetRect ?: Rect.Zero, Rect.VectorConverter)
    }

    LaunchedEffect(visible, localTargetRect) {
        if (visible && localTargetRect != null) {
            if (!hasSnappedInitial) {
                hasSnappedInitial = true
                rectAnim.snapTo(localTargetRect)
            } else {
                rectAnim.animateTo(
                    targetValue = localTargetRect,
                    animationSpec = spring(
                        dampingRatio = 0.82f,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
        }
    }

    val infinite = rememberInfiniteTransition(label = "spotlight_pulse")
    val pulseFraction by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1250, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spotlight_ring_pulse"
    )
    val pointerBobFraction by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(720, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "spotlight_finger_bob"
    )

    val padPx = with(density) { 7.dp.toPx() }
    val cornerPx = with(density) { 14.dp.toPx() }
    val currentDisplayRect = if (localTargetRect != null) rectAnim.value else null
    val paddedCutout = currentDisplayRect?.let { r ->
        Rect(
            left = (r.left - padPx).coerceAtLeast(0f),
            top = (r.top - padPx).coerceAtLeast(0f),
            right = r.right + padPx,
            bottom = r.bottom + padPx
        )
    }

    val advanceOrFinish: () -> Unit = {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        if (isLast) onComplete() else onStepSelected(safeIndex + 1)
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .testTag("spotlight_coachmark_overlay")
    ) {
        val maxWidthPx = with(density) { maxWidth.toPx() }
        val maxHeightPx = with(density) { maxHeight.toPx() }
        val containerMaxHeight = maxHeight
        val isCompactHeight = containerMaxHeight < 500.dp
        val targetInTopHalf = paddedCutout != null && paddedCutout.center.y < maxHeightPx * 0.48f

        // Dark Scrim + Transparent Spotlight Cutout + Pulsing Ring
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                .pointerInput(safeIndex, isLast, paddedCutout) {
                    detectTapGestures { tapOffset ->
                        if (paddedCutout != null && paddedCutout.contains(tapOffset)) {
                            advanceOrFinish()
                        }
                    }
                }
        ) {
            drawRect(color = Color.Black.copy(alpha = 0.80f))

            if (paddedCutout != null && paddedCutout.width > 4f && paddedCutout.height > 4f) {
                val cutoutTopLeft = Offset(paddedCutout.left, paddedCutout.top)
                val cutoutSize = Size(paddedCutout.width, paddedCutout.height)

                // Clear cutout hole to reveal the real Home Screen button underneath
                drawRoundRect(
                    color = Color.Transparent,
                    topLeft = cutoutTopLeft,
                    size = cutoutSize,
                    cornerRadius = CornerRadius(cornerPx, cornerPx),
                    blendMode = BlendMode.Clear
                )

                // Animated expanding outer halo ring
                val haloExpand = with(density) { (12.dp * pulseFraction).toPx() }
                val haloAlpha = (1f - pulseFraction) * 0.65f
                drawRoundRect(
                    color = stepAccent.copy(alpha = haloAlpha),
                    topLeft = Offset(
                        paddedCutout.left - haloExpand,
                        paddedCutout.top - haloExpand
                    ),
                    size = Size(
                        paddedCutout.width + haloExpand * 2f,
                        paddedCutout.height + haloExpand * 2f
                    ),
                    cornerRadius = CornerRadius(cornerPx + haloExpand, cornerPx + haloExpand),
                    style = Stroke(width = with(density) { 2.dp.toPx() })
                )

                // Crisp illuminated focus ring around cutout
                drawRoundRect(
                    color = stepAccent,
                    topLeft = cutoutTopLeft,
                    size = cutoutSize,
                    cornerRadius = CornerRadius(cornerPx, cornerPx),
                    style = Stroke(width = with(density) { 2.5.dp.toPx() })
                )

                // Subtle dashed guide ray toward tooltip area
                val rayStartY = if (targetInTopHalf) paddedCutout.bottom + 4f else paddedCutout.top - 4f
                val rayEndY = if (targetInTopHalf) {
                    (paddedCutout.bottom + with(density) { 38.dp.toPx() }).coerceAtMost(size.height - 24f)
                } else {
                    (paddedCutout.top - with(density) { 38.dp.toPx() }).coerceAtLeast(24f)
                }
                drawLine(
                    color = stepAccent.copy(alpha = 0.85f),
                    start = Offset(paddedCutout.center.x, rayStartY),
                    end = Offset(paddedCutout.center.x, rayEndY),
                    strokeWidth = with(density) { 2.dp.toPx() },
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                )
            }
        }

        // Animated Touch Pointer Indicator next to the spotlight cutout
        if (paddedCutout != null && paddedCutout.width > 4f) {
            val pointerOffsetY = with(density) { (6.dp * pointerBobFraction).toPx() }
            val badgeWidthPx = with(density) { 42.dp.toPx() }
            val badgeHeightPx = with(density) { 32.dp.toPx() }
            val desiredX = (paddedCutout.center.x - badgeWidthPx / 2f)
                .coerceIn(with(density) { 12.dp.toPx() }, (maxWidthPx - badgeWidthPx - with(density) { 12.dp.toPx() }).coerceAtLeast(12f))
            val desiredY = if (targetInTopHalf) {
                (paddedCutout.bottom + with(density) { 8.dp.toPx() } + pointerOffsetY)
                    .coerceAtMost(maxHeightPx - badgeHeightPx - 12f)
            } else {
                (paddedCutout.top - badgeHeightPx - with(density) { 8.dp.toPx() } - pointerOffsetY)
                    .coerceAtLeast(12f)
            }

            Box(
                modifier = Modifier
                    .offset { IntOffset(desiredX.roundToInt(), desiredY.roundToInt()) }
                    .clip(RoundedCornerShape(16.dp))
                    .background(stepAccent)
                    .border(1.5.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.TouchApp,
                    contentDescription = "Highlighted control",
                    tint = if (stepAccent == ElectricCyan || stepAccent == CyberAmber) ObsidianVoid else Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // Bilingual Explanation Card docked safely away from the highlighted button
        val cardShape = CutCornerShape(topStart = 18.dp, bottomEnd = 18.dp, topEnd = 6.dp, bottomStart = 6.dp)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = if (isCompactHeight) 8.dp else 14.dp),
            contentAlignment = if (targetInTopHalf) Alignment.BottomCenter else Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .testTag("spotlight_card")
                    .widthIn(max = if (isCompactHeight) 560.dp else 460.dp)
                    .fillMaxWidth()
                    .heightIn(max = if (isCompactHeight) containerMaxHeight * 0.68f else containerMaxHeight * 0.56f)
                    .clip(cardShape)
                    .background(MidnightSurface.copy(alpha = 0.97f))
                    .border(1.5.dp, stepAccent.copy(alpha = 0.88f), cardShape)
                    .verticalScroll(rememberScrollState())
                    .padding(if (isCompactHeight) 12.dp else 16.dp),
                verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 8.dp else 10.dp)
            ) {
                // Header: Bilingual Switch + Step Counter + Skip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TutorialLanguageSwitchPill(
                        language = language,
                        onSelectLanguage = onSelectLanguage
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(stepAccent.copy(alpha = 0.16f))
                                .border(1.dp, stepAccent.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${safeIndex + 1} / ${steps.size}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = RajdhaniFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = stepAccent
                            )
                        }
                        TextButton(
                            onClick = onComplete,
                            modifier = Modifier
                                .testTag("spotlight_skip_btn")
                                .minimumInteractiveComponentSize()
                        ) {
                            Text(
                                text = if (language == TutorialLanguage.MYANMAR) "ကျော်မည်" else "Skip",
                                color = TextSecondary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // Animated Explanation Content
                AnimatedContent(
                    targetState = activeStep,
                    transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                    label = "spotlight_step_content"
                ) { step ->
                    val activeAccent = Color(step.accentHex)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = step.badge.resolve(language),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            ),
                            color = activeAccent
                        )
                        Text(
                            text = step.title.resolve(language),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = if (isCompactHeight) 18.sp else 20.sp
                            ),
                            color = TextPrimary
                        )
                        Text(
                            text = step.description.resolve(language),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(CyberElevated)
                                .border(1.dp, activeAccent.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = null,
                                tint = activeAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = step.actionHint.resolve(language),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = TextPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Interactive Step Dots
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    steps.forEachIndexed { idx, s ->
                        val active = idx == safeIndex
                        Box(
                            modifier = Modifier
                                .testTag("spotlight_step_dot_$idx")
                                .padding(horizontal = 3.dp)
                                .height(8.dp)
                                .width(if (active) 24.dp else 10.dp)
                                .clip(CircleShape)
                                .background(if (active) Color(s.accentHex) else CyberBorder)
                                .clickable { onStepSelected(idx) }
                        )
                    }
                }

                // Footer Navigation Buttons (48dp touch targets)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (safeIndex > 0) {
                        OutlinedButton(
                            onClick = { onStepSelected((safeIndex - 1).coerceAtLeast(0)) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .testTag("spotlight_back_btn")
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (language == TutorialLanguage.MYANMAR) "နောက်သို့" else "Back")
                        }
                    }
                    Button(
                        onClick = advanceOrFinish,
                        colors = ButtonDefaults.buttonColors(containerColor = stepAccent),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .testTag("spotlight_next_btn")
                            .weight(if (safeIndex > 0) 1.4f else 1f)
                            .height(48.dp)
                    ) {
                        val fg = if (stepAccent == ElectricCyan || stepAccent == CyberAmber) ObsidianVoid else Color.White
                        Text(
                            text = when {
                                isLast && language == TutorialLanguage.MYANMAR -> "ပြီးပါပြီ"
                                isLast -> "Finish"
                                language == TutorialLanguage.MYANMAR -> "ရှေ့ဆက်မည်"
                                else -> "Next"
                            },
                            fontWeight = FontWeight.Bold,
                            color = fg
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = if (isLast) Icons.Rounded.Check else Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = fg,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
