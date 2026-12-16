package com.example.voice.preset

import com.example.voice.model.DspParameters
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object VoicePresetCatalog {
    const val PRESET_NATURAL = "natural"
    const val PRESET_ROBOT = "robot"
    const val PRESET_MONSTER = "monster"
    const val PRESET_ALIEN = "alien"
    const val PRESET_RADIO = "radio"
    const val PRESET_DEEP_MALE = "deep_male"
    const val PRESET_HIGH_FEMALE_STYLE = "high_female_style"
    const val PRESET_ECHO = "echo"
    const val PRESET_CINEMATIC = "cinematic"
    const val PRESET_CUSTOM = "custom"

    val builtInPresets: List<VoicePreset> = listOf(
        VoicePreset(
            id = PRESET_NATURAL,
            name = "Natural Voice",
            shortLabel = "Natural",
            description = "Clean pass-through with optional noise suppression & EQ clarity",
            pitchSemitones = 0f,
            formantShift = 0f,
            noiseReductionEnabled = true,
            eqLowDb = 0f,
            eqMidDb = 1.0f,
            eqHighDb = 1.0f,
            wetDryMix = 1.0f
        ),
        VoicePreset(
            id = PRESET_ROBOT,
            name = "Robot Voice",
            shortLabel = "Robot",
            description = "Carrier ring-modulation with metallic comb resonance",
            pitchSemitones = -1.5f,
            formantShift = -0.15f,
            robotIntensity = 0.82f,
            distortionAmount = 0.25f,
            reverbAmount = 0.14f,
            reverbRoomSize = 0.30f,
            eqLowDb = -2.0f,
            eqMidDb = 3.5f,
            eqHighDb = 2.0f,
            wetDryMix = 0.92f
        ),
        VoicePreset(
            id = PRESET_MONSTER,
            name = "Deep Monster",
            shortLabel = "Monster",
            description = "Low pitch drop with sub-harmonic resonance & controlled grit",
            pitchSemitones = -7.0f,
            formantShift = -0.68f,
            monsterIntensity = 0.85f,
            distortionAmount = 0.32f,
            reverbAmount = 0.35f,
            reverbRoomSize = 0.72f,
            eqLowDb = 6.0f,
            eqMidDb = -1.5f,
            eqHighDb = -2.5f,
            wetDryMix = 0.95f
        ),
        VoicePreset(
            id = PRESET_ALIEN,
            name = "Alien Voice",
            shortLabel = "Alien",
            description = "LFO pitch shimmer & modulated sci-fi formant sweep",
            pitchSemitones = 3.5f,
            formantShift = 0.42f,
            alienIntensity = 0.85f,
            echoAmount = 0.22f,
            echoDelayMs = 120f,
            echoFeedback = 0.26f,
            reverbAmount = 0.30f,
            reverbRoomSize = 0.58f,
            eqLowDb = -2.5f,
            eqMidDb = 2.0f,
            eqHighDb = 4.0f,
            wetDryMix = 0.94f
        ),
        VoicePreset(
            id = PRESET_RADIO,
            name = "Radio Voice",
            shortLabel = "Radio",
            description = "Tactical squad comms bandpass filter, compression & crunch",
            pitchSemitones = 0f,
            formantShift = 0.08f,
            radioIntensity = 0.88f,
            distortionAmount = 0.28f,
            eqLowDb = -8.0f,
            eqMidDb = 5.5f,
            eqHighDb = -6.0f,
            wetDryMix = 0.95f
        ),
        VoicePreset(
            id = PRESET_DEEP_MALE,
            name = "Deep Male Effect",
            shortLabel = "Deep Male",
            description = "Warm chest resonance & subtle downward pitch shift",
            pitchSemitones = -3.8f,
            formantShift = -0.45f,
            monsterIntensity = 0.16f,
            eqLowDb = 4.2f,
            eqMidDb = 0.5f,
            eqHighDb = -1.5f,
            wetDryMix = 0.96f
        ),
        VoicePreset(
            id = PRESET_HIGH_FEMALE_STYLE,
            name = "High Female-Style Effect",
            shortLabel = "Bright High",
            description = "Upward pitch & bright vocal tract formant styling (stylized effect)",
            pitchSemitones = 5.2f,
            formantShift = 0.55f,
            eqLowDb = -3.5f,
            eqMidDb = 1.8f,
            eqHighDb = 3.2f,
            wetDryMix = 0.95f
        ),
        VoicePreset(
            id = PRESET_ECHO,
            name = "Echo Voice",
            shortLabel = "Echo",
            description = "Clean vocal with rhythmic tactical arena delay & room tail",
            pitchSemitones = 0f,
            formantShift = 0f,
            echoAmount = 0.62f,
            echoDelayMs = 230f,
            echoFeedback = 0.40f,
            reverbAmount = 0.26f,
            reverbRoomSize = 0.52f,
            eqMidDb = 1.5f,
            eqHighDb = 2.0f,
            wetDryMix = 0.90f
        ),
        VoicePreset(
            id = PRESET_CINEMATIC,
            name = "Cinematic Voice",
            shortLabel = "Cinematic",
            description = "Trailer announcer presence with lush hall reverb & tight low end",
            pitchSemitones = -2.2f,
            formantShift = -0.25f,
            echoAmount = 0.18f,
            echoDelayMs = 155f,
            echoFeedback = 0.20f,
            reverbAmount = 0.48f,
            reverbRoomSize = 0.78f,
            eqLowDb = 3.8f,
            eqMidDb = 1.5f,
            eqHighDb = 2.6f,
            wetDryMix = 0.92f
        ),
        VoicePreset(
            id = PRESET_CUSTOM,
            name = "Custom Voice",
            shortLabel = "Custom",
            description = "Editable custom DSP profile shaped by your live sliders",
            isCustom = false,
            pitchSemitones = 1.5f,
            formantShift = 0.12f,
            echoAmount = 0.12f,
            reverbAmount = 0.12f,
            wetDryMix = 1.0f
        )
    )
}

class VoicePresetManager(initialCustomJson: String = "") {

    private val _customPresets = MutableStateFlow<List<VoicePreset>>(
        VoicePreset.decodeList(initialCustomJson)
    )
    val customPresets: StateFlow<List<VoicePreset>> = _customPresets.asStateFlow()

    private val _allPresets = MutableStateFlow<List<VoicePreset>>(
        VoicePresetCatalog.builtInPresets + _customPresets.value
    )
    val allPresets: StateFlow<List<VoicePreset>> = _allPresets.asStateFlow()

    private fun syncAllPresets() {
        _allPresets.value = VoicePresetCatalog.builtInPresets + _customPresets.value
    }

    fun getAllPresets(): List<VoicePreset> = _allPresets.value

    fun findById(id: String): VoicePreset =
        getAllPresets().firstOrNull { it.id == id }
            ?: VoicePresetCatalog.builtInPresets.first()

    fun findByIdOrNull(id: String): VoicePreset? =
        getAllPresets().firstOrNull { it.id == id }

    fun loadCustomPresetsJson(json: String) {
        _customPresets.value = VoicePreset.decodeList(json)
        syncAllPresets()
    }

    fun loadCustomPresetsFromJson(json: String) {
        loadCustomPresetsJson(json)
    }

    fun exportCustomPresetsJson(): String = VoicePreset.encodeList(_customPresets.value)

    fun saveCustomPreset(
        name: String,
        params: DspParameters,
        editingId: String? = null
    ): VoicePreset {
        val cleanName = name.trim().ifBlank { "Custom Profile" }.take(28)
        val id = editingId?.takeIf { idVal ->
            _customPresets.value.any { it.id == idVal }
        } ?: "user_${System.currentTimeMillis()}"

        val created = VoicePreset(
            id = id,
            name = cleanName,
            shortLabel = cleanName.take(10),
            description = "Custom DSP preset",
            isCustom = true,
            pitchSemitones = params.pitchSemitones,
            formantShift = params.formantShift,
            robotIntensity = params.robotIntensity,
            monsterIntensity = params.monsterIntensity,
            alienIntensity = params.alienIntensity,
            radioIntensity = params.radioIntensity,
            distortionAmount = params.distortionAmount,
            echoAmount = params.echoAmount,
            echoDelayMs = params.echoDelayMs,
            echoFeedback = params.echoFeedback,
            reverbAmount = params.reverbAmount,
            reverbRoomSize = params.reverbRoomSize,
            noiseReductionEnabled = params.noiseReductionEnabled,
            eqLowDb = params.eqLowDb,
            eqMidDb = params.eqMidDb,
            eqHighDb = params.eqHighDb,
            wetDryMix = params.wetDryMix
        )

        val current = _customPresets.value.toMutableList()
        val existingIdx = current.indexOfFirst { it.id == id }
        if (existingIdx >= 0) {
            current[existingIdx] = created
        } else {
            current.add(created)
        }
        _customPresets.value = current
        syncAllPresets()
        return created
    }

    fun updateCustomPreset(presetId: String, newName: String, params: DspParameters): VoicePreset =
        saveCustomPreset(name = newName, params = params, editingId = presetId)

    fun deleteCustomPreset(presetId: String): Boolean {
        val current = _customPresets.value
        val next = current.filterNot { it.id == presetId }
        if (next.size == current.size) return false
        _customPresets.value = next
        syncAllPresets()
        return true
    }

    fun resetCustomPresets() {
        _customPresets.value = emptyList()
        syncAllPresets()
    }

    fun resetPresetParameters(presetId: String, currentParams: DspParameters): DspParameters {
        val preset = findById(presetId)
        return preset.applyTo(currentParams)
    }
}
