package com.sandeepmaxpayne.sandeep.findmyage.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sandeepmaxpayne.sandeep.findmyage.BuildConfig
import com.sandeepmaxpayne.sandeep.findmyage.domain.BirthIdentityEngine
import com.sandeepmaxpayne.sandeep.findmyage.domain.BirthProfile
import com.sandeepmaxpayne.sandeep.findmyage.ui.FindMyAgeUiState
import com.sandeepmaxpayne.sandeep.findmyage.ui.components.InfoPill
import com.sandeepmaxpayne.sandeep.findmyage.ui.components.SectionCard
import com.sandeepmaxpayne.sandeep.findmyage.ui.components.SectionTitle
import java.time.format.DateTimeFormatter

@Composable
fun ProfilesScreen(
    state: FindMyAgeUiState,
    onSaveCurrent: () -> Unit,
    onLoadProfile: (BirthProfile) -> Unit,
    onDeleteProfile: (String) -> Unit
) {
    val dateFmt = remember { DateTimeFormatter.ofPattern("MMM d, yyyy") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionTitle(
                title = "Saved Profiles",
                subtitle = "Keep family & friends ready for quick switching — stored strictly offline"
            )
        }

        item {
            Button(
                onClick = onSaveCurrent,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Save Current Profile (${state.profileName.ifBlank { "My Profile" }})")
            }
        }

        if (state.savedProfiles.isEmpty()) {
            item {
                SectionCard {
                    Text(
                        text = "No saved profiles yet",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Save birthdays locally on this device to revisit age milestones and birth identities with one tap.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(state.savedProfiles, key = { it.id }) { profile ->
                val zodiac = remember(profile.birthDate) { BirthIdentityEngine.getWesternZodiac(profile.birthDate) }
                SectionCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(profile.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${profile.birthDate.format(dateFmt)} · ${zodiac.symbol} ${zodiac.name}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (profile.birthPlace.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                InfoPill(profile.birthPlace)
                            }
                        }
                        OutlinedButton(
                            onClick = { onLoadProfile(profile) },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Load")
                        }
                        IconButton(onClick = { onDeleteProfile(profile.id) }) {
                            Icon(
                                Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete profile",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        item {
            SectionCard(accentColor = MaterialTheme.colorScheme.secondary) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.PrivacyTip,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Privacy & Offline Guarantee", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Find My Age v${BuildConfig.VERSION_NAME} works 100% offline. It requests zero location, contacts, or media permissions, contains no ads or analytics SDKs, and never sends your birth details off your device.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
