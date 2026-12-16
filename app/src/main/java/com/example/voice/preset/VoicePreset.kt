package com.example.voice.preset

import androidx.compose.runtime.Immutable
import com.example.voice.model.DspParameters
import org.json.JSONArray
import org.json.JSONObject

@Immutable
data class VoicePreset(
    val id: String,
    val name: String,
    val shortLabel: String,
    val description: String,
    val isCustom: Boolean = false,
    val pitchSemitones: Float = 0f,
    val formantShift: Float = 0f,
    val robotIntensity: Float = 0f,
    val monsterIntensity: Float = 0f,
    val alienIntensity: Float = 0f,
    val radioIntensity: Float = 0f,
    val distortionAmount: Float = 0f,
    val echoAmount: Float = 0f,
    val echoDelayMs: Float = 180f,
    val echoFeedback: Float = 0.25f,
    val reverbAmount: Float = 0f,
    val reverbRoomSize: Float = 0.45f,
    val noiseReductionEnabled: Boolean = true,
    val eqLowDb: Float = 0f,
    val eqMidDb: Float = 0f,
    val eqHighDb: Float = 0f,
    val wetDryMix: Float = 1.0f
) {
    fun applyTo(base: DspParameters): DspParameters = base.copy(
        presetId = id,
        pitchSemitones = pitchSemitones.coerceIn(-12f, 12f),
        formantShift = formantShift.coerceIn(-1f, 1f),
        robotIntensity = robotIntensity.coerceIn(0f, 1f),
        monsterIntensity = monsterIntensity.coerceIn(0f, 1f),
        alienIntensity = alienIntensity.coerceIn(0f, 1f),
        radioIntensity = radioIntensity.coerceIn(0f, 1f),
        distortionAmount = distortionAmount.coerceIn(0f, 1f),
        echoAmount = echoAmount.coerceIn(0f, 1f),
        echoDelayMs = echoDelayMs.coerceIn(50f, 550f),
        echoFeedback = echoFeedback.coerceIn(0f, 0.75f),
        reverbAmount = reverbAmount.coerceIn(0f, 1f),
        reverbRoomSize = reverbRoomSize.coerceIn(0.1f, 0.95f),
        noiseReductionEnabled = noiseReductionEnabled,
        eqLowDb = eqLowDb.coerceIn(-12f, 12f),
        eqMidDb = eqMidDb.coerceIn(-12f, 12f),
        eqHighDb = eqHighDb.coerceIn(-12f, 12f),
        wetDryMix = wetDryMix.coerceIn(0f, 1f)
    )

    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("name", name)
        put("shortLabel", shortLabel)
        put("description", description)
        put("isCustom", isCustom)
        put("pitchSemitones", pitchSemitones.toDouble())
        put("formantShift", formantShift.toDouble())
        put("robotIntensity", robotIntensity.toDouble())
        put("monsterIntensity", monsterIntensity.toDouble())
        put("alienIntensity", alienIntensity.toDouble())
        put("radioIntensity", radioIntensity.toDouble())
        put("distortionAmount", distortionAmount.toDouble())
        put("echoAmount", echoAmount.toDouble())
        put("echoDelayMs", echoDelayMs.toDouble())
        put("echoFeedback", echoFeedback.toDouble())
        put("reverbAmount", reverbAmount.toDouble())
        put("reverbRoomSize", reverbRoomSize.toDouble())
        put("noiseReductionEnabled", noiseReductionEnabled)
        put("eqLowDb", eqLowDb.toDouble())
        put("eqMidDb", eqMidDb.toDouble())
        put("eqHighDb", eqHighDb.toDouble())
        put("wetDryMix", wetDryMix.toDouble())
    }

    companion object {
        fun fromJson(obj: JSONObject): VoicePreset = VoicePreset(
            id = obj.optString("id").ifBlank { "custom_${System.currentTimeMillis()}" },
            name = obj.optString("name", "Custom Voice"),
            shortLabel = obj.optString("shortLabel", obj.optString("name", "Custom").take(10)),
            description = obj.optString("description", "User custom DSP profile"),
            isCustom = obj.optBoolean("isCustom", true),
            pitchSemitones = obj.optDouble("pitchSemitones", 0.0).toFloat(),
            formantShift = obj.optDouble("formantShift", 0.0).toFloat(),
            robotIntensity = obj.optDouble("robotIntensity", 0.0).toFloat(),
            monsterIntensity = obj.optDouble("monsterIntensity", 0.0).toFloat(),
            alienIntensity = obj.optDouble("alienIntensity", 0.0).toFloat(),
            radioIntensity = obj.optDouble("radioIntensity", 0.0).toFloat(),
            distortionAmount = obj.optDouble("distortionAmount", 0.0).toFloat(),
            echoAmount = obj.optDouble("echoAmount", 0.0).toFloat(),
            echoDelayMs = obj.optDouble("echoDelayMs", 180.0).toFloat(),
            echoFeedback = obj.optDouble("echoFeedback", 0.25).toFloat(),
            reverbAmount = obj.optDouble("reverbAmount", 0.0).toFloat(),
            reverbRoomSize = obj.optDouble("reverbRoomSize", 0.45).toFloat(),
            noiseReductionEnabled = obj.optBoolean("noiseReductionEnabled", true),
            eqLowDb = obj.optDouble("eqLowDb", 0.0).toFloat(),
            eqMidDb = obj.optDouble("eqMidDb", 0.0).toFloat(),
            eqHighDb = obj.optDouble("eqHighDb", 0.0).toFloat(),
            wetDryMix = obj.optDouble("wetDryMix", 1.0).toFloat()
        )

        fun encodeList(presets: List<VoicePreset>): String {
            val arr = JSONArray()
            presets.forEach { arr.put(it.toJson()) }
            return arr.toString()
        }

        fun decodeList(json: String): List<VoicePreset> {
            if (json.isBlank()) return emptyList()
            return runCatching {
                val arr = JSONArray(json)
                buildList {
                    for (i in 0 until arr.length()) {
                        arr.optJSONObject(i)?.let { add(fromJson(it)) }
                    }
                }
            }.getOrDefault(emptyList())
        }
    }
}
