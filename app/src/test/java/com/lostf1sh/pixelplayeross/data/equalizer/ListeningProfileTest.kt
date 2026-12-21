package com.lostf1sh.pixelplayeross.data.equalizer

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class ListeningProfileTest {

    private val twsExact = ListeningProfile(
        id = "1",
        name = "WF-1000XM5",
        gearType = ListeningGearType.TWS,
        linkedDeviceName = "WF-1000XM5",
        linkedOutputKind = ListeningOutputKind.BLUETOOTH,
        autoSwitch = true,
    )

    private val anyBt = ListeningProfile(
        id = "2",
        name = "Generic Bluetooth",
        gearType = ListeningGearType.TWS,
        linkedDeviceName = null,
        linkedOutputKind = ListeningOutputKind.BLUETOOTH,
        autoSwitch = true,
    )

    private val dacProfile = ListeningProfile(
        id = "3",
        name = "FiiO KA11",
        gearType = ListeningGearType.USB_DAC,
        linkedDeviceName = "FiiO KA11",
        linkedOutputKind = ListeningOutputKind.USB,
        autoSwitch = true,
    )

    private val manualOnly = ListeningProfile(
        id = "4",
        name = "Studio Flat",
        gearType = ListeningGearType.HEADPHONES,
        linkedDeviceName = "HD600",
        linkedOutputKind = ListeningOutputKind.WIRED,
        autoSwitch = false,
    )

    @Test
    fun exactDeviceName_takesPrecedenceOverOutputKindFallback() {
        val match = ListeningProfile.findBestMatch(
            profiles = listOf(anyBt, twsExact, dacProfile),
            deviceName = "wf-1000xm5",
            outputKind = ListeningOutputKind.BLUETOOTH,
        )
        assertEquals("1", match?.id)
    }

    @Test
    fun unknownBluetoothDevice_fallsBackToKindMatch() {
        val match = ListeningProfile.findBestMatch(
            profiles = listOf(anyBt, twsExact, dacProfile),
            deviceName = "AirPods Pro",
            outputKind = ListeningOutputKind.BLUETOOTH,
        )
        assertEquals("2", match?.id)
    }

    @Test
    fun profileWithAutoSwitchDisabled_isNeverMatchedAutomatically() {
        val match = ListeningProfile.findBestMatch(
            profiles = listOf(manualOnly),
            deviceName = "HD600",
            outputKind = ListeningOutputKind.WIRED,
        )
        assertNull(match)
    }

    @Test
    fun differentDeviceName_doesNotMatchSpecificProfileByKind() {
        val match = ListeningProfile.findBestMatch(
            profiles = listOf(dacProfile),
            deviceName = "Apple Dongle",
            outputKind = ListeningOutputKind.USB,
        )
        assertNull(match)
    }
}
