package com.example.cloud

import android.annotation.SuppressLint
import android.content.Context
import android.provider.Settings
import java.security.MessageDigest
import java.util.UUID

object DeviceIdentityHelper {
    private const val PREFS_NAME = "turbo_x_device_identity"
    private const val KEY_FALLBACK_ID = "fallback_device_id"
    private const val KNOWN_BAD_ANDROID_ID = "9774d56d682e549c"
    private val DEVICE_ID_REGEX = Regex("^[A-Z0-9-]{4,64}$")

    @SuppressLint("HardwareIds")
    fun resolveDeviceId(context: Context): String {
        val appContext = context.applicationContext
        val androidId = runCatching {
            Settings.Secure.getString(appContext.contentResolver, Settings.Secure.ANDROID_ID)
        }.getOrNull()?.trim().orEmpty()

        if (androidId.length >= 6 && !androidId.equals(KNOWN_BAD_ANDROID_ID, ignoreCase = true)) {
            return formatFromSeed("${appContext.packageName}:$androidId")
        }

        val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val existing = prefs.getString(KEY_FALLBACK_ID, null)?.trim()?.uppercase()
        if (!existing.isNullOrBlank() && DEVICE_ID_REGEX.matches(existing)) {
            return existing
        }

        val generated = formatFromSeed("${appContext.packageName}:${UUID.randomUUID()}")
        prefs.edit().putString(KEY_FALLBACK_ID, generated).apply()
        return generated
    }

    internal fun formatFromSeed(seed: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(seed.toByteArray(Charsets.UTF_8))
        val hex = buildString(8) {
            for (i in 0 until 4) {
                val byteVal = digest[i].toInt() and 0xFF
                append(byteVal.toString(16).uppercase().padStart(2, '0'))
            }
        }
        return "TX-${hex.substring(0, 4)}-${hex.substring(4, 8)}"
    }
}
