package com.sandeepmaxpayne.sandeep.findmyage.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sandeepmaxpayne.sandeep.findmyage.domain.PlaceOption
import com.sandeepmaxpayne.sandeep.findmyage.ui.FindMyAgeUiState
import com.sandeepmaxpayne.sandeep.findmyage.ui.components.CardHeader
import com.sandeepmaxpayne.sandeep.findmyage.ui.components.InfoPill
import com.sandeepmaxpayne.sandeep.findmyage.ui.components.SectionCard
import com.sandeepmaxpayne.sandeep.findmyage.ui.components.SectionTitle
import java.text.NumberFormat
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IdentityScreen(
    state: FindMyAgeUiState,
    onPlaceSelected: (String, PlaceOption?) -> Unit,
    onShare: () -> Unit
) {
    val report = state.identity
    val numberFormat = remember { NumberFormat.getIntegerInstance() }
    val dateFmt = remember { DateTimeFormatter.ofPattern("MMMM d, yyyy") }
    var showPlaceDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    SectionTitle(
                        title = "Birth Identity Explorer",
                        subtitle = "${state.birthDate.format(dateFmt)} · ${report.horoscope.birthSeason}"
                    )
                }
                OutlinedButton(onClick = onShare, shape = RoundedCornerShape(12.dp)) {
                    Icon(Icons.Rounded.Share, contentDescription = "Share birth identity", modifier = Modifier.size(18.dp))
                }
            }
        }

        // Optional Place-Based Horoscope Card
        item {
            SectionCard(accentColor = MaterialTheme.colorScheme.tertiary) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Horoscope & Place Insight",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    InfoPill(
                        text = if (report.horoscope.isPlaceEnhanced) "Place Active" else "Optional",
                        containerColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f),
                        contentColor = MaterialTheme.colorScheme.tertiary
                    )
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    text = report.horoscope.headline,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = report.horoscope.dailyInsight,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    InfoPill("Focus: ${report.horoscope.focusArea}")
                    InfoPill("Mood: ${report.horoscope.moodLabel}")
                    InfoPill("Window: ${report.horoscope.luckyTimeWindow}")
                }

                Spacer(Modifier.height(10.dp))
                if (report.horoscope.placeContextNote != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = report.horoscope.placeContextNote,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    OutlinedButton(onClick = { showPlaceDialog = true }, shape = RoundedCornerShape(12.dp)) {
                        Text("Change Birth Place")
                    }
                } else {
                    Button(onClick = { showPlaceDialog = true }, shape = RoundedCornerShape(12.dp)) {
                        Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Add Optional Birth Place")
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "For reflection and entertainment only · 100% offline.",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f)
                )
            }
        }

        // Western Zodiac
        item {
            val z = report.zodiac
            val accent = Color(z.accentColorHex)
            SectionCard(accentColor = accent) {
                CardHeader(
                    badgeText = z.symbol,
                    title = "${z.name} · Western Zodiac",
                    subtitle = "${z.dateRange} · ${z.element} · ${z.modality}",
                    accentColor = accent
                )
                Spacer(Modifier.height(10.dp))
                Text(z.summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    InfoPill("Ruler: ${z.rulingPlanet}", accent.copy(alpha = 0.14f), accent)
                    z.strengths.forEach { InfoPill(it) }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Compatible: ${z.compatibleSigns.joinToString(" · ")}   |   Lucky: ${z.luckyNumbers.joinToString(", ")}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Birth Color
        item {
            val c = report.birthColor
            val swatch = Color(c.colorValue)
            SectionCard(accentColor = swatch) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(swatch)
                            .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Birth Color · ${c.colorName}",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "${c.hexCode} · ${c.monthlyFamily}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(c.meaning, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    InfoPill(c.emotionalTone, swatch.copy(alpha = 0.16f), swatch)
                    Spacer(Modifier.weight(1f))
                    c.paletteComplements.forEach { comp ->
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(Color(comp))
                        )
                    }
                }
            }
        }

        // Birthstone
        item {
            val s = report.birthstone
            val stoneColor = Color(s.colorHex)
            SectionCard(accentColor = stoneColor) {
                CardHeader(
                    badgeText = "◆",
                    title = "${s.primaryStone} · Birthstone",
                    subtitle = "${s.monthName} · ${s.colorName}",
                    accentColor = stoneColor
                )
                Spacer(Modifier.height(10.dp))
                Text(s.meaning, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(4.dp))
                Text(s.lore, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    s.alternateStones.forEach { InfoPill("Alt: $it") }
                }
            }
        }

        // Birth Flower
        item {
            val f = report.birthFlower
            val flowerColor = Color(f.colorHex)
            SectionCard(accentColor = flowerColor) {
                CardHeader(
                    badgeText = "❀",
                    title = "${f.primaryFlower} · Birth Flower",
                    subtitle = "${f.monthName} · Secondary: ${f.secondaryFlower}",
                    accentColor = flowerColor
                )
                Spacer(Modifier.height(10.dp))
                Text(f.symbolism, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(4.dp))
                Text(f.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                InfoPill(f.seasonNote, flowerColor.copy(alpha = 0.14f), flowerColor)
            }
        }

        // Chinese Zodiac (Lunar-Aware)
        item {
            val cz = report.chineseZodiac
            val accent = MaterialTheme.colorScheme.primary
            SectionCard(accentColor = accent) {
                CardHeader(
                    badgeText = cz.symbol,
                    title = "${cz.element} ${cz.animal} · Chinese Zodiac",
                    subtitle = "Lunar Year ${cz.lunarYear} · ${cz.polarity}",
                    accentColor = accent
                )
                Spacer(Modifier.height(10.dp))
                Text(cz.summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    cz.traits.forEach { InfoPill(it) }
                    InfoPill("Lucky: ${cz.luckyColors.joinToString("/")}")
                    InfoPill("Numbers: ${cz.luckyNumbers.joinToString(", ")}")
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Harmony with: ${cz.compatibleAnimals.joinToString(" · ")}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Birth Generation
        item {
            val g = report.generation
            SectionCard {
                CardHeader(
                    badgeText = "GEN",
                    title = g.name,
                    subtitle = "Born ${g.yearRange}",
                    accentColor = MaterialTheme.colorScheme.secondary
                )
                Spacer(Modifier.height(10.dp))
                Text(g.tagline, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (g.microGeneration != null) {
                    Spacer(Modifier.height(8.dp))
                    InfoPill("Micro-generation: ${g.microGeneration}", MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f), MaterialTheme.colorScheme.secondary)
                }
                Spacer(Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    g.characteristics.forEach { InfoPill(it) }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Cultural touchstones: ${g.culturalTouchstones.joinToString(" · ")}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Birth Weekday
        item {
            val w = report.weekday
            SectionCard {
                CardHeader(
                    badgeText = w.dayName.take(2).uppercase(),
                    title = "Born on a ${w.dayName}",
                    subtitle = "Planetary ruler: ${w.planetaryRuler}",
                    accentColor = MaterialTheme.colorScheme.tertiary
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "“${w.traditionalRhyme}”",
                    style = MaterialTheme.typography.bodyMedium,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(6.dp))
                Text(w.funFact, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                InfoPill("You've experienced ~${numberFormat.format(w.occurrencesLived)} ${w.dayName}s!")
            }
        }

        // Historical Events on Your Birthday
        item {
            SectionCard {
                Text(
                    text = "Historical Events Around Your Birthday",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Curated offline timeline for ${state.birthDate.month.name.lowercase().replaceFirstChar { it.uppercase() }} & your birth era",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
            }
        }

        items(report.historicalEvents) { event ->
            SectionCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${event.year}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    InfoPill("${event.category} · ${event.matchType}")
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (event != report.historicalEvents.last()) {
                    Spacer(Modifier.height(4.dp))
                    HorizontalDivider(color = Color.Transparent)
                }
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
