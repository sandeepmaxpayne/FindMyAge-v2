package com.sandeepmaxpayne.sandeep.findmyage.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sandeepmaxpayne.sandeep.findmyage.domain.BirthIdentityEngine
import com.sandeepmaxpayne.sandeep.findmyage.domain.PlaceOption
import com.sandeepmaxpayne.sandeep.findmyage.ui.FindMyAgeUiState
import com.sandeepmaxpayne.sandeep.findmyage.ui.components.InfoPill
import com.sandeepmaxpayne.sandeep.findmyage.ui.components.SectionCard
import com.sandeepmaxpayne.sandeep.findmyage.ui.components.StatTile
import java.text.NumberFormat
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AgeScreen(
    state: FindMyAgeUiState,
    onDateSelected: (LocalDate) -> Unit,
    onTimeSelected: (LocalTime?) -> Unit,
    onNameChanged: (String) -> Unit,
    onPlaceSelected: (String, PlaceOption?) -> Unit,
    onClearPlace: () -> Unit,
    onSaveProfile: () -> Unit,
    onShare: () -> Unit,
    onOpenIdentity: () -> Unit
) {
    val context = LocalContext.current
    val numberFormat = remember { NumberFormat.getIntegerInstance() }
    val dateFormatter = remember { DateTimeFormatter.ofPattern("MMM d, yyyy") }
    var showPlaceDialog by remember { mutableStateOf(false) }

    val progressAnimated by animateFloatAsState(
        targetValue = state.nextBirthday.progressFraction.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 600),
        label = "birthday_progress"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Live Age Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                color = Color.Transparent
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(26.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF1F2251),
                                    Color(0xFF2D1F5A),
                                    Color(0xFF134E4A)
                                )
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = state.profileName.ifBlank { "Find My Age" },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color(0xFFE2E8F0)
                                )
                                Text(
                                    text = if (state.age.isFuture) "Countdown to Birth" else "Exact Live Age",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFF99F6E4)
                                )
                            }
                            InfoPill(
                                text = "${state.identity.zodiac.symbol} ${state.identity.zodiac.name}",
                                containerColor = Color.White.copy(alpha = 0.14f),
                                contentColor = Color(0xFFFDE68A)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            HeroUnit(value = "${state.age.years}", label = "Years", modifier = Modifier.weight(1f))
                            HeroUnit(value = "${state.age.months}", label = "Months", modifier = Modifier.weight(1f))
                            HeroUnit(value = "${state.age.days}", label = "Days", modifier = Modifier.weight(1f))
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.Black.copy(alpha = 0.24f))
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            LiveClockItem("HRS", state.age.hours)
                            LiveClockItem("MIN", state.age.minutes)
                            LiveClockItem("SEC", state.age.seconds)
                            Text(
                                text = state.identity.weekday.dayName.take(3).uppercase(),
                                color = Color(0xFFFBBF24),
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.align(Alignment.CenterVertically)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onOpenIdentity,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Rounded.Explore, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Explore Identity")
                            }
                            OutlinedButton(
                                onClick = onShare,
                                shape = RoundedCornerShape(14.dp),
                                colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = "Share summary", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }

        // Inputs Card
        item {
            SectionCard {
                Text(
                    text = "Birth Details",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = state.profileName,
                    onValueChange = onNameChanged,
                    label = { Text("Profile Label") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            DatePickerDialog(
                                context,
                                { _, year, month, dayOfMonth ->
                                    onDateSelected(LocalDate.of(year, month + 1, dayOfMonth))
                                },
                                state.birthDate.year,
                                state.birthDate.monthValue - 1,
                                state.birthDate.dayOfMonth
                            ).show()
                        },
                        modifier = Modifier.weight(1.25f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(state.birthDate.format(dateFormatter), maxLines = 1)
                    }

                    OutlinedButton(
                        onClick = {
                            val current = state.birthTime ?: LocalTime.of(9, 0)
                            TimePickerDialog(
                                context,
                                { _, hour, minute -> onTimeSelected(LocalTime.of(hour, minute)) },
                                current.hour,
                                current.minute,
                                false
                            ).show()
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            state.birthTime?.format(DateTimeFormatter.ofPattern("hh:mm a")) ?: "Time (opt)",
                            maxLines = 1
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Optional Birth Place Selector
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { showPlaceDialog = true },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = state.identity.resolvedPlaceLabel ?: "Add Birth Place (Optional)",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (state.identity.resolvedPlaceLabel != null) {
                                    "Unlocks ${state.identity.resolvedHemisphere.label} season & horoscope context"
                                } else {
                                    "Optional — unlocks place-tailored horoscope & birth season"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (state.identity.resolvedPlaceLabel != null) {
                            IconButton(onClick = onClearPlace, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear place", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onSaveProfile,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Save Profile Offline")
                    }
                    if (state.birthTime != null) {
                        TextButton(onClick = { onTimeSelected(null) }) {
                            Text("Clear Time")
                        }
                    }
                }
            }
        }

        // Next Birthday Card
        item {
            SectionCard(accentColor = MaterialTheme.colorScheme.secondary) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(86.dp)) {
                        CircularProgressIndicator(
                            progress = { 1f },
                            modifier = Modifier.size(86.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            strokeWidth = 7.dp
                        )
                        CircularProgressIndicator(
                            progress = { progressAnimated },
                            modifier = Modifier.size(86.dp),
                            color = MaterialTheme.colorScheme.secondary,
                            strokeWidth = 7.dp,
                            strokeCap = StrokeCap.Round
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${(progressAnimated * 100).toInt()}%",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "cycle",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = if (state.nextBirthday.isBirthdayToday) "Happy Birthday!" else "Next Birthday",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (state.nextBirthday.isBirthdayToday) {
                                "Turning ${state.nextBirthday.turningAge} today!"
                            } else {
                                "Turning ${state.nextBirthday.turningAge} in ${state.nextBirthday.monthsRemaining}m ${state.nextBirthday.remainingDaysAfterMonths}d"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${state.nextBirthday.nextBirthdayDate.format(dateFormatter)} · ${
                                state.nextBirthday.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.ENGLISH)
                            }",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (!state.nextBirthday.isBirthdayToday) {
                            Text(
                                text = "${numberFormat.format(state.nextBirthday.daysRemaining)} days remaining",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Lifetime Totals Grid
        item {
            SectionCard {
                Text(
                    text = "Life in Numbers",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatTile("Total Months", numberFormat.format(state.stats.totalMonths), MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                        StatTile("Total Weeks", numberFormat.format(state.stats.totalWeeks), MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatTile("Total Days", numberFormat.format(state.stats.totalDays), MaterialTheme.colorScheme.tertiary, Modifier.weight(1f))
                        StatTile("Total Hours", numberFormat.format(state.stats.totalHours), MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatTile("Total Minutes", numberFormat.format(state.stats.totalMinutes), MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
                        StatTile("Leap Days Lived", "${state.stats.leapYearsLived}", MaterialTheme.colorScheme.tertiary, Modifier.weight(1f))
                    }
                }
                Spacer(Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    InfoPill("≈ ${numberFormat.format(state.stats.estimatedHeartbeats / 1_000_000)}M heartbeats")
                    InfoPill("≈ ${numberFormat.format(state.stats.estimatedBreaths / 1_000_000)}M breaths")
                    InfoPill("≈ ${numberFormat.format(state.stats.estimatedSleepDays)} days asleep")
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Biological counts are average estimates for curiosity and entertainment.",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )
            }
        }
    }

    if (showPlaceDialog) {
        PlacePickerDialog(
            currentPlace = state.birthPlace,
            onDismiss = { showPlaceDialog = false },
            onSelectPreset = { option ->
                onPlaceSelected("${option.city}, ${option.country}", option)
                showPlaceDialog = false
            },
            onSaveCustom = { text ->
                onPlaceSelected(text, null)
                showPlaceDialog = false
            }
        )
    }
}

@Composable
private fun HeroUnit(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.1f))
            .padding(vertical = 12.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = Color(0xFFCBD5E1)
        )
    }
}

@Composable
private fun LiveClockItem(label: String, value: Int) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = String.format(Locale.ENGLISH, "%02d", value),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = Color(0xFF94A3B8)
        )
    }
}

@Composable
fun PlacePickerDialog(
    currentPlace: String,
    onDismiss: () -> Unit,
    onSelectPreset: (PlaceOption) -> Unit,
    onSaveCustom: (String) -> Unit
) {
    var query by remember { mutableStateOf(currentPlace) }
    val matches = remember(query) {
        if (query.isBlank()) BirthIdentityEngine.curatedPlaces
        else BirthIdentityEngine.curatedPlaces.filter {
            it.city.contains(query, ignoreCase = true) || it.country.contains(query, ignoreCase = true)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Birth Place (Optional)") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Used strictly on-device to adjust birth season (hemisphere) and add regional context to your horoscope.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("City or country") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                ) {
                    items(matches, key = { it.id }) { place ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectPreset(place) }
                                .padding(vertical = 10.dp)
                        ) {
                            Text(
                                text = "${place.city}, ${place.country}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "${place.hemisphere.label} · ${place.utcOffsetLabel}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSaveCustom(query.trim()) },
                enabled = query.trim().isNotEmpty()
            ) {
                Text("Use Custom")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
