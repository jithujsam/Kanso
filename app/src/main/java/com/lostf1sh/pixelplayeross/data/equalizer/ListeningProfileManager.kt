package com.lostf1sh.pixelplayeross.data.equalizer

import com.lostf1sh.pixelplayeross.data.preferences.EqualizerPreferencesRepository
import com.lostf1sh.pixelplayeross.di.AppScope
import com.lostf1sh.pixelplayeross.presentation.viewmodel.AudioOutputDevice
import com.lostf1sh.pixelplayeross.presentation.viewmodel.AudioOutputKind
import com.lostf1sh.pixelplayeross.presentation.viewmodel.AudioOutputStateHolder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import timber.log.Timber
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Watches the active audio output device and automatically applies matching user-defined
 * [ListeningProfile] settings (TWS, IEM, USB DAC, headphones, speaker, etc.).
 */
@Singleton
class ListeningProfileManager @Inject constructor(
    private val equalizerManager: EqualizerManager,
    private val preferences: EqualizerPreferencesRepository,
    private val audioOutputStateHolder: AudioOutputStateHolder,
    @param:AppScope private val appScope: CoroutineScope,
) {
    private var watchJob: Job? = null
    private var lastHandledDeviceSignature: String? = null

    private val _profileSwitched = MutableSharedFlow<ListeningProfile>(extraBufferCapacity = 4)
    /** Emits whenever a profile is automatically applied on output device change. */
    val profileSwitched: SharedFlow<ListeningProfile> = _profileSwitched.asSharedFlow()

    fun start() {
        if (watchJob != null) return
        audioOutputStateHolder.startWatching()
        watchJob = appScope.launch {
            equalizerManager.restoreFromPreferences()
            combine(
                audioOutputStateHolder.activeDevice,
                preferences.listeningProfilesFlow,
                preferences.autoSwitchProfilesEnabledFlow,
            ) { device, profiles, autoSwitchEnabled ->
                Triple(device, profiles, autoSwitchEnabled)
            }
                .distinctUntilChanged()
                .collect { (device, profiles, autoSwitchEnabled) ->
                    if (!autoSwitchEnabled || device == null) return@collect
                    val signature = "${device.kind.name}:${device.name}"
                    if (signature == lastHandledDeviceSignature) return@collect
                    lastHandledDeviceSignature = signature

                    val matched = ListeningProfile.findBestMatch(
                        profiles = profiles,
                        deviceName = device.name,
                        outputKind = device.kind.toListeningOutputKind(),
                    ) ?: return@collect

                    applyProfileInternal(matched, emitEvent = true)
                }
        }
    }

    suspend fun applyProfile(profile: ListeningProfile) {
        applyProfileInternal(profile, emitEvent = false)
    }

    suspend fun saveCurrentAsProfile(
        name: String,
        gearType: ListeningGearType,
        bindCurrentDevice: Boolean,
        bindKindOnly: Boolean = false,
        autoSwitch: Boolean = true,
        existingId: String? = null,
    ): ListeningProfile {
        val active = audioOutputStateHolder.activeDevice.value
        val deviceName = if (bindCurrentDevice && !bindKindOnly) active?.name else null
        val outputKind = if (bindCurrentDevice) active?.kind?.toListeningOutputKind() else null

        val profile = ListeningProfile.fromSettings(
            id = existingId ?: UUID.randomUUID().toString(),
            name = name,
            gearType = gearType,
            settings = equalizerManager.settings.value,
            linkedDeviceName = deviceName,
            linkedOutputKind = outputKind,
            autoSwitch = autoSwitch,
        )
        preferences.saveListeningProfile(profile)
        preferences.setActiveListeningProfileId(profile.id)
        return profile
    }

    suspend fun deleteProfile(profileId: String) {
        preferences.deleteListeningProfile(profileId)
    }

    suspend fun setAutoSwitchEnabled(enabled: Boolean) {
        preferences.setAutoSwitchProfilesEnabled(enabled)
        if (enabled) {
            // Allow immediate re-match against the currently connected output.
            lastHandledDeviceSignature = null
        }
    }

    private suspend fun applyProfileInternal(profile: ListeningProfile, emitEvent: Boolean) {
        val settings = profile.toAudioEffectsSettings()
        equalizerManager.applySettings(settings)

        // Persist the applied state so EQ UI and process restarts stay in sync.
        preferences.setEqualizerEnabled(settings.equalizerEnabled)
        preferences.setEqualizerPreset("custom")
        preferences.setEqualizerCustomBands(settings.bandLevelsDb)
        preferences.setBassBoostEnabled(settings.bassBoostEnabled)
        preferences.setBassBoostStrength(settings.bassBoostStrength)
        preferences.setVirtualizerEnabled(settings.virtualizerEnabled)
        preferences.setVirtualizerStrength(settings.virtualizerStrength)
        preferences.setLoudnessEnhancerEnabled(settings.loudnessEnabled)
        preferences.setLoudnessEnhancerStrength(settings.loudnessGainMb)
        preferences.setActiveListeningProfileId(profile.id)

        Timber.tag(TAG).d("Applied listening profile '%s' (%s)", profile.name, profile.gearType)
        if (emitEvent) {
            _profileSwitched.tryEmit(profile)
        }
    }

    companion object {
        private const val TAG = "ListeningProfileManager"
    }
}

fun AudioOutputKind.toListeningOutputKind(): ListeningOutputKind = when (this) {
    AudioOutputKind.PhoneSpeaker -> ListeningOutputKind.PHONE_SPEAKER
    AudioOutputKind.Wired -> ListeningOutputKind.WIRED
    AudioOutputKind.Usb -> ListeningOutputKind.USB
    AudioOutputKind.Bluetooth -> ListeningOutputKind.BLUETOOTH
    AudioOutputKind.HearingAid -> ListeningOutputKind.HEARING_AID
    AudioOutputKind.Other -> ListeningOutputKind.OTHER
}

fun AudioOutputDevice.suggestedGearType(): ListeningGearType = when (kind) {
    AudioOutputKind.Bluetooth -> ListeningGearType.TWS
    AudioOutputKind.Wired -> ListeningGearType.IEM
    AudioOutputKind.Usb -> ListeningGearType.USB_DAC
    AudioOutputKind.PhoneSpeaker -> ListeningGearType.SPEAKER
    AudioOutputKind.HearingAid, AudioOutputKind.Other -> ListeningGearType.CUSTOM
}
