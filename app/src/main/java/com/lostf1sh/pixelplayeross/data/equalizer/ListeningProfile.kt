package com.lostf1sh.pixelplayeross.data.equalizer

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

/**
 * Type of listening gear associated with a user-defined [ListeningProfile].
 */
@Serializable
enum class ListeningGearType(val shortLabel: String) {
    TWS("TWS"),
    IEM("IEM"),
    HEADPHONES("Headphones"),
    USB_DAC("USB DAC"),
    SPEAKER("Speaker"),
    CUSTOM("Custom");
}

/**
 * Platform-independent output kind used for fallback device matching when an exact
 * Bluetooth/USB product name is unavailable or not bound.
 */
@Serializable
enum class ListeningOutputKind(val displayLabel: String) {
    PHONE_SPEAKER("Phone speaker"),
    WIRED("Wired"),
    USB("USB audio"),
    BLUETOOTH("Bluetooth"),
    HEARING_AID("Hearing aid"),
    OTHER("Other");
}

/**
 * User-created listening profile combining EQ/DSP settings with optional audio-device auto-switching.
 * Stored as JSON in DataStore via [com.lostf1sh.pixelplayeross.data.preferences.EqualizerPreferencesRepository].
 */
@Serializable
@Immutable
data class ListeningProfile(
    val id: String,
    val name: String,
    val gearType: ListeningGearType = ListeningGearType.CUSTOM,
    val linkedDeviceName: String? = null,
    val linkedOutputKind: ListeningOutputKind? = null,
    val autoSwitch: Boolean = true,
    val equalizerEnabled: Boolean = true,
    val bandLevelsDb: List<Int> = List(EqualizerDsp.BAND_COUNT) { 0 },
    val bassBoostEnabled: Boolean = false,
    val bassBoostStrength: Int = 0,
    val virtualizerEnabled: Boolean = false,
    val virtualizerStrength: Int = 0,
    val loudnessEnabled: Boolean = false,
    val loudnessGainMb: Int = 0,
) {
    /** Converts this profile into live DSP parameters consumable by [EqualizerManager]. */
    fun toAudioEffectsSettings(): AudioEffectsSettings = AudioEffectsSettings(
        equalizerEnabled = equalizerEnabled,
        bandLevelsDb = List(EqualizerDsp.BAND_COUNT) { idx ->
            bandLevelsDb.getOrElse(idx) { 0 }
                .coerceIn(-EqualizerDsp.MAX_BAND_DB, EqualizerDsp.MAX_BAND_DB)
        },
        bassBoostEnabled = bassBoostEnabled,
        bassBoostStrength = bassBoostStrength.coerceIn(0, 1000),
        virtualizerEnabled = virtualizerEnabled,
        virtualizerStrength = virtualizerStrength.coerceIn(0, 1000),
        loudnessEnabled = loudnessEnabled,
        loudnessGainMb = loudnessGainMb.coerceIn(0, 1000),
    )

    companion object {
        /**
         * Resolves the best auto-switch [ListeningProfile] for the currently active output.
         *
         * Matching precedence:
         * 1. Exact case-insensitive match on [linkedDeviceName].
         * 2. Fallback match on [linkedOutputKind] (only for profiles without a conflicting device name).
         */
        fun findBestMatch(
            profiles: List<ListeningProfile>,
            deviceName: String?,
            outputKind: ListeningOutputKind?,
        ): ListeningProfile? {
            val candidates = profiles.filter { it.autoSwitch }
            if (candidates.isEmpty()) return null

            val normalizedName = deviceName?.trim()?.takeIf { it.isNotEmpty() }
            if (normalizedName != null) {
                val exact = candidates.firstOrNull {
                    it.linkedDeviceName?.trim()?.equals(normalizedName, ignoreCase = true) == true
                }
                if (exact != null) return exact
            }

            if (outputKind != null) {
                return candidates.firstOrNull {
                    it.linkedDeviceName.isNullOrBlank() && it.linkedOutputKind == outputKind
                }
            }
            return null
        }

        fun fromSettings(
            id: String,
            name: String,
            gearType: ListeningGearType,
            settings: AudioEffectsSettings,
            linkedDeviceName: String? = null,
            linkedOutputKind: ListeningOutputKind? = null,
            autoSwitch: Boolean = true,
        ): ListeningProfile = ListeningProfile(
            id = id,
            name = name.trim().ifEmpty { gearType.shortLabel },
            gearType = gearType,
            linkedDeviceName = linkedDeviceName?.trim()?.takeIf { it.isNotEmpty() },
            linkedOutputKind = linkedOutputKind,
            autoSwitch = autoSwitch,
            equalizerEnabled = settings.equalizerEnabled,
            bandLevelsDb = List(EqualizerDsp.BAND_COUNT) { idx ->
                settings.bandLevelsDb.getOrElse(idx) { 0 }
                    .coerceIn(-EqualizerDsp.MAX_BAND_DB, EqualizerDsp.MAX_BAND_DB)
            },
            bassBoostEnabled = settings.bassBoostEnabled,
            bassBoostStrength = settings.bassBoostStrength.coerceIn(0, 1000),
            virtualizerEnabled = settings.virtualizerEnabled,
            virtualizerStrength = settings.virtualizerStrength.coerceIn(0, 1000),
            loudnessEnabled = settings.loudnessEnabled,
            loudnessGainMb = settings.loudnessGainMb.coerceIn(0, 1000),
        )
    }
}
