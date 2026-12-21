package com.lostf1sh.pixelplayeross.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lostf1sh.pixelplayeross.data.equalizer.ListeningGearType
import com.lostf1sh.pixelplayeross.data.equalizer.ListeningProfile
import com.lostf1sh.pixelplayeross.data.equalizer.suggestedGearType
import com.lostf1sh.pixelplayeross.presentation.viewmodel.AudioOutputDevice

/**
 * Compact Zen section shown at the top of the Equalizer screen for creating, switching,
 * and auto-binding per-device EQ profiles (TWS, IEM, headphones, USB DAC, speaker).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListeningProfilesSection(
    profiles: List<ListeningProfile>,
    activeProfileId: String?,
    activeDevice: AudioOutputDevice?,
    autoSwitchEnabled: Boolean,
    onApplyProfile: (ListeningProfile) -> Unit,
    onSaveProfile: (
        name: String,
        gearType: ListeningGearType,
        bindCurrentDevice: Boolean,
        bindKindOnly: Boolean,
        autoSwitch: Boolean,
    ) -> Unit,
    onDeleteProfile: (String) -> Unit,
    onToggleAutoSwitch: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var profileToDelete by remember { mutableStateOf<ListeningProfile?>(null) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Listening Profiles",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    val subtitle = activeDevice?.let { "Output: ${it.name}" } ?: "No output detected"
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "Auto",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Switch(
                        checked = autoSwitchEnabled,
                        onCheckedChange = onToggleAutoSwitch,
                    )
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items(profiles, key = { it.id }) { profile ->
                    val isSelected = profile.id == activeProfileId
                    FilterChip(
                        selected = isSelected,
                        onClick = { onApplyProfile(profile) },
                        label = {
                            val tag = if (profile.linkedDeviceName != null) {
                                profile.name
                            } else {
                                "${profile.name} (${profile.gearType.shortLabel})"
                            }
                            Text(
                                text = tag,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = gearIcon(profile.gearType),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                        trailingIcon = if (isSelected) {
                            {
                                IconButton(
                                    onClick = { profileToDelete = profile },
                                    modifier = Modifier.size(18.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Delete profile",
                                        modifier = Modifier.size(15.dp),
                                    )
                                }
                            }
                        } else {
                            null
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                    )
                }

                item(key = "add_profile") {
                    FilterChip(
                        selected = false,
                        onClick = { showCreateDialog = true },
                        label = { Text("Save current") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                    )
                }
            }
        }
    }

    if (showCreateDialog) {
        SaveListeningProfileDialog(
            activeDevice = activeDevice,
            onDismiss = { showCreateDialog = false },
            onSave = { name, gearType, bindDevice, bindKindOnly, autoSwitch ->
                onSaveProfile(name, gearType, bindDevice, bindKindOnly, autoSwitch)
                showCreateDialog = false
            },
        )
    }

    profileToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { profileToDelete = null },
            title = { Text("Delete \"${target.name}\"?") },
            text = { Text("This removes the saved listening profile and its device binding.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteProfile(target.id)
                        profileToDelete = null
                    }
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { profileToDelete = null }) { Text("Cancel") }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SaveListeningProfileDialog(
    activeDevice: AudioOutputDevice?,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        gearType: ListeningGearType,
        bindCurrentDevice: Boolean,
        bindKindOnly: Boolean,
        autoSwitch: Boolean,
    ) -> Unit,
) {
    val defaultGear = remember(activeDevice) { activeDevice?.suggestedGearType() ?: ListeningGearType.IEM }
    var name by remember(activeDevice) {
        mutableStateOf(activeDevice?.name ?: defaultGear.shortLabel)
    }
    var selectedGear by remember(defaultGear) { mutableStateOf(defaultGear) }
    var bindDevice by remember(activeDevice) { mutableStateOf(activeDevice != null) }
    var bindKindOnly by remember { mutableStateOf(false) }
    var autoSwitch by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Save Listening Profile") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Profile name") },
                    placeholder = { Text("e.g. Blessing 3, XM5, KA11") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                Text(
                    text = "Gear type",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ListeningGearType.entries) { gear ->
                        FilterChip(
                            selected = selectedGear == gear,
                            onClick = { selectedGear = gear },
                            label = { Text(gear.shortLabel) },
                        )
                    }
                }

                if (activeDevice != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Link to ${activeDevice.name}",
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = if (bindKindOnly) "Matches any ${activeDevice.kind.name.lowercase()} output" else "Auto-applies when this device connects",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(checked = bindDevice, onCheckedChange = { bindDevice = it })
                    }

                    if (bindDevice) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            FilterChip(
                                selected = !bindKindOnly,
                                onClick = { bindKindOnly = false },
                                label = { Text("Exact device") },
                            )
                            FilterChip(
                                selected = bindKindOnly,
                                onClick = { bindKindOnly = true },
                                label = { Text("Any ${activeDevice.kind.name.lowercase()}") },
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("Auto-switch on connect", style = MaterialTheme.typography.bodyMedium)
                            Switch(checked = autoSwitch, onCheckedChange = { autoSwitch = it })
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Tip: Connect your TWS, IEM, or USB DAC first to auto-bind its device name.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(
                        name.ifBlank { selectedGear.shortLabel },
                        selectedGear,
                        bindDevice && activeDevice != null,
                        bindKindOnly,
                        autoSwitch,
                    )
                }
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

private fun gearIcon(type: ListeningGearType) = when (type) {
    ListeningGearType.USB_DAC -> Icons.Rounded.Usb
    ListeningGearType.SPEAKER -> Icons.Rounded.Speaker
    else -> Icons.Rounded.Headphones
}
