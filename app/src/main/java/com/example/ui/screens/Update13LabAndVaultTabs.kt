package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ScreenshotVaultItem
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberSlate
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.CrimsonTurbo
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale
import kotlin.math.hypot
import kotlin.math.roundToInt

/**
 * Tab 3: #13 Interactive Touch Smoothness + Real Gyroscope Calibration Lab & #14 Screenshot Match Vault
 */
@Composable
fun Update13LabAndVaultTab(
    screenshotVault: List<ScreenshotVaultItem>,
    accent: Color,
    onAddVaultPhotoUri: (Uri) -> Unit,
    onUpdateShotTag: (String, String) -> Unit,
    onDeleteShot: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current

    // #13 Real Hardware Gyroscope telemetry + Touch Smoothness Hz Tracker
    var gyroX by remember { mutableFloatStateOf(0f) }
    var gyroY by remember { mutableFloatStateOf(0f) }
    var gyroZ by remember { mutableFloatStateOf(0f) }
    var gyroAvailable by remember { mutableStateOf(false) }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val gyroSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
        gyroAvailable = gyroSensor != null
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                gyroX = event.values.getOrElse(0) { 0f }
                gyroY = event.values.getOrElse(1) { 0f }
                gyroZ = event.values.getOrElse(2) { 0f }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        if (sensorManager != null && gyroSensor != null) {
            runCatching { sensorManager.registerListener(listener, gyroSensor, SensorManager.SENSOR_DELAY_GAME) }
        }
        onDispose {
            runCatching { sensorManager?.unregisterListener(listener) }
        }
    }

    var pointerX by remember { mutableFloatStateOf(0.5f) }
    var pointerY by remember { mutableFloatStateOf(0.5f) }
    var lastEventMs by remember { mutableLongStateOf(0L) }
    var sampleHz by remember { mutableIntStateOf(0) }
    var touchSmoothScore by remember { mutableIntStateOf(100) }

    val vaultPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            onAddVaultPhotoUri(uri)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // #13 Touch & Gyro Calibration Lab
        HubSectionCard(title = "TOUCH SMOOTHNESS & GYRO LAB (#13)", accent = ElectricCyan) {
            Text(
                text = "Swipe inside the telemetry pad to measure input cadence, and tilt phone to verify live hardware gyroscope response.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF09101D))
                    .border(1.dp, ElectricCyan.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull() ?: continue
                                val now = System.currentTimeMillis()
                                if (lastEventMs > 0L) {
                                    val dt = (now - lastEventMs).coerceAtLeast(1L)
                                    val instantHz = (1000f / dt).roundToInt().coerceIn(30, 240)
                                    sampleHz = instantHz
                                    val dist = hypot(
                                        (change.position.x / size.width.coerceAtLeast(1)) - pointerX,
                                        (change.position.y / size.height.coerceAtLeast(1)) - pointerY
                                    )
                                    touchSmoothScore = (92 + (instantHz / 30) - (dist * 12).roundToInt()).coerceIn(65, 100)
                                }
                                lastEventMs = now
                                pointerX = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                pointerY = (change.position.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                            }
                        }
                    }
                    .testTag("touch_gyro_lab_pad")
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width * pointerX
                    val cy = size.height * pointerY
                    drawCircle(
                        color = ElectricCyan.copy(alpha = 0.25f),
                        radius = 24.dp.toPx(),
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = ElectricCyan,
                        radius = 7.dp.toPx(),
                        center = Offset(cx, cy)
                    )
                    val gCx = size.width - 44.dp.toPx()
                    val gCy = 44.dp.toPx()
                    drawCircle(
                        color = accent.copy(alpha = 0.4f),
                        radius = 26.dp.toPx(),
                        center = Offset(gCx, gCy),
                        style = Stroke(width = 2.dp.toPx())
                    )
                    val dotX = (gCx + (gyroY * 12f).coerceIn(-18f, 18f))
                    val dotY = (gCy + (gyroX * 12f).coerceIn(-18f, 18f))
                    drawCircle(color = EmeraldBright, radius = 5.dp.toPx(), center = Offset(dotX, dotY))
                }
                Text(
                    text = "Swipe Cadence: ${if (sampleHz > 0) "${sampleHz}Hz" else "Touch Pad"} • Smoothness $touchSmoothScore%",
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldBright,
                    modifier = Modifier.align(Alignment.BottomStart).padding(8.dp)
                )
            }
            Text(
                text = if (gyroAvailable) {
                    "Gyroscope Live: X=${String.format(Locale.US, "%+.2f", gyroX)} Y=${String.format(Locale.US, "%+.2f", gyroY)} Z=${String.format(Locale.US, "%+.2f", gyroZ)} rad/s"
                } else {
                    "Hardware Gyroscope not reported on this device — Touch smoothness calibration active."
                },
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }

        // #14 Screenshot & Match Vault Gallery
        HubSectionCard(title = "SCREENSHOT & MATCH VAULT (#14)", accent = accent) {
            OutlinedButton(
                onClick = {
                    vaultPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("btn_import_vault_photo")
            ) {
                Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add Highlight via Photo Picker")
            }

            if (screenshotVault.isEmpty()) {
                Text(
                    text = "Use Overlay Screenshot or Add Highlight above to save clutch moments with quick tags and sharing.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            } else {
                screenshotVault.take(12).forEach { shot ->
                    VaultShotCard(
                        shot = shot,
                        accent = accent,
                        onCycleTag = {
                            val tags = listOf("Highlight", "Clutch", "MVP", "Bug/FPS")
                            val nextTag = tags[(tags.indexOf(shot.tagNote) + 1) % tags.size]
                            onUpdateShotTag(shot.id, nextTag)
                        },
                        onShare = {
                            val ok = runCatching {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "image/png"
                                    putExtra(Intent.EXTRA_TEXT, "Turbo X Match Highlight (${shot.gameName}) [${shot.tagNote}]")
                                    if (shot.uriOrPath.startsWith("content://")) {
                                        putExtra(Intent.EXTRA_STREAM, Uri.parse(shot.uriOrPath))
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Share Highlight").apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                })
                                true
                            }.getOrDefault(false)
                            if (!ok) onShowMessage("Could not open share sheet for ${shot.displayName}")
                        },
                        onDelete = { onDeleteShot(shot.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun VaultShotCard(
    shot: ScreenshotVaultItem,
    accent: Color,
    onCycleTag: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    val thumb by produceState<ImageBitmap?>(initialValue = null, key1 = shot.uriOrPath) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                if (shot.uriOrPath.startsWith("content://")) {
                    context.contentResolver.openInputStream(Uri.parse(shot.uriOrPath))?.use { stream ->
                        BitmapFactory.decodeStream(stream)?.asImageBitmap()
                    }
                } else {
                    val f = File(shot.uriOrPath)
                    if (f.exists()) BitmapFactory.decodeFile(f.absolutePath)?.asImageBitmap() else null
                }
            }.getOrNull()
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(CyberSlate)
            .border(1.dp, CyberBorder.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF0A1220)),
            contentAlignment = Alignment.Center
        ) {
            if (thumb != null) {
                Image(
                    bitmap = thumb!!,
                    contentDescription = shot.displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text("IMG", style = MaterialTheme.typography.labelSmall, color = accent)
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(shot.gameName, style = MaterialTheme.typography.labelLarge, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(shot.displayName, style = MaterialTheme.typography.labelSmall, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(6.dp))
                    .background(accent.copy(alpha = 0.16f))
                    .clickable { onCycleTag() }
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(shot.tagNote, style = MaterialTheme.typography.labelSmall, color = accent)
            }
        }
        IconButton(onClick = onShare, modifier = Modifier.minimumInteractiveComponentSize()) {
            Icon(Icons.Rounded.Share, contentDescription = "Share highlight", tint = ElectricCyan)
        }
        IconButton(onClick = onDelete, modifier = Modifier.minimumInteractiveComponentSize()) {
            Icon(Icons.Rounded.Delete, contentDescription = "Delete highlight", tint = CrimsonTurbo)
        }
    }
}

/**
 * Tab 4: #20 Full Profile Backup & 1-Code Sync Export / Import
 */
@Composable
fun Update13BackupTab(
    accent: Color,
    onExportCode: () -> String,
    onImportCode: (String) -> Boolean
) {
    val clipboard = LocalClipboardManager.current
    var exportedCode by remember { mutableStateOf(onExportCode()) }
    var importInput by remember { mutableStateOf("") }
    var statusText by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        HubSectionCard(title = "EXPORT PROFILE SYNC CODE (#20)", accent = accent) {
            Text(
                text = "Generate one compact TX13 sync code containing Theme Studio, Auto-Rules, Crosshair Slots, 10-Band Voice EQ, and Plugins.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            OutlinedTextField(
                value = exportedCode,
                onValueChange = {},
                readOnly = true,
                maxLines = 4,
                label = { Text("Turbo X 1.3 Backup Code") },
                modifier = Modifier.fillMaxWidth().testTag("backup_export_code_field")
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { exportedCode = onExportCode() },
                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("btn_regen_backup")
                ) {
                    Text("Refresh")
                }
                Button(
                    onClick = {
                        clipboard.setText(AnnotatedString(exportedCode))
                        statusText = "Backup code copied to clipboard!"
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accent.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .border(1.dp, accent, RoundedCornerShape(10.dp))
                        .testTag("btn_copy_backup")
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Copy Code", color = TextPrimary)
                }
            }
        }

        HubSectionCard(title = "IMPORT & RESTORE SYNC CODE", accent = ElectricCyan) {
            OutlinedTextField(
                value = importInput,
                onValueChange = { importInput = it },
                maxLines = 4,
                label = { Text("Paste TX13:... backup code") },
                modifier = Modifier.fillMaxWidth().testTag("backup_import_field")
            )
            Button(
                onClick = {
                    val ok = onImportCode(importInput)
                    statusText = if (ok) "Restored all Turbo X 1.3 settings!" else "Invalid TX13 code. Check formatting."
                },
                enabled = importInput.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan.copy(alpha = 0.22f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .border(1.dp, ElectricCyan, RoundedCornerShape(10.dp))
                    .testTag("btn_import_backup")
            ) {
                Icon(Icons.Rounded.Download, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("RESTORE PROFILE", fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold, color = TextPrimary)
            }
            statusText?.let { msg ->
                Text(msg, style = MaterialTheme.typography.labelMedium, color = CyberAmber)
            }
        }
    }
}
