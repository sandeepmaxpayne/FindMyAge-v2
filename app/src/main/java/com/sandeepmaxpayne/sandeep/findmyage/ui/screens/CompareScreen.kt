package com.sandeepmaxpayne.sandeep.findmyage.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sandeepmaxpayne.sandeep.findmyage.ui.FindMyAgeUiState
import com.sandeepmaxpayne.sandeep.findmyage.ui.components.InfoPill
import com.sandeepmaxpayne.sandeep.findmyage.ui.components.SectionCard
import com.sandeepmaxpayne.sandeep.findmyage.ui.components.SectionTitle
import com.sandeepmaxpayne.sandeep.findmyage.ui.components.StatTile
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.abs

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CompareScreen(
    state: FindMyAgeUiState,
    onUpdateCompare: (String, LocalDate) -> Unit
) {
    val context = LocalContext.current
    val dateFmt = remember { DateTimeFormatter.ofPattern("MMM d, yyyy") }
    val numFmt = remember { NumberFormat.getIntegerInstance() }
    val cmp = state.comparison

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionTitle(
                title = "Compare & Milestones",
                subtitle = "Age difference calculator, compatibility harmony, and life odometer"
            )
        }

        // Compare Card
        item {
            SectionCard(accentColor = MaterialTheme.colorScheme.primary) {
                Text("Compare Two Birthdays", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = state.compareName,
                    onValueChange = { onUpdateCompare(it, state.compareDate) },
                    label = { Text("Second Person / Event Label") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
                Spacer(Modifier.height(10.dp))

                OutlinedButton(
                    onClick = {
                        DatePickerDialog(
                            context,
                            { _, y, m, d -> onUpdateCompare(state.compareName, LocalDate.of(y, m + 1, d)) },
                            state.compareDate.year,
                            state.compareDate.monthValue - 1,
                            state.compareDate.dayOfMonth
                        ).show()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Second Date: ${state.compareDate.format(dateFmt)}")
                }

                Spacer(Modifier.height(14.dp))
                Text(
                    text = cmp.olderLabel,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatTile("Gap", "${cmp.gapYears}y ${cmp.gapMonths}m ${cmp.gapDays}d", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                    StatTile("Days Apart", numFmt.format(cmp.totalDaysApart), MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Cosmic Compatibility", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    Text("${cmp.compatibilityScore}%", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.secondary)
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { cmp.compatibilityScore / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    strokeCap = StrokeCap.Round,
                    color = MaterialTheme.colorScheme.secondary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                Text(cmp.compatibilityNote, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    InfoPill("${cmp.zodiacA.symbol} ${cmp.zodiacA.name} × ${cmp.zodiacB.symbol} ${cmp.zodiacB.name}")
                    InfoPill("${cmp.chineseA.symbol} ${cmp.chineseA.animal} × ${cmp.chineseB.symbol} ${cmp.chineseB.animal}")
                    InfoPill(if (cmp.sameGeneration) "Same Generation" else "Cross-Generation")
                }
            }
        }

        item {
            SectionTitle(
                title = "Life Milestones Timeline",
                subtitle = "Major day, second, and golden birthday checkpoints"
            )
        }

        items(state.milestones) { milestone ->
            val iconTint = if (milestone.isAchieved) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.tertiary
            SectionCard(accentColor = if (milestone.isAchieved) MaterialTheme.colorScheme.secondary else null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (milestone.isAchieved) Icons.Rounded.CheckCircle else Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = iconTint
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(milestone.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            milestone.subtitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    InfoPill(
                        text = if (milestone.isAchieved) "Achieved" else "Upcoming",
                        containerColor = iconTint.copy(alpha = 0.14f),
                        contentColor = iconTint
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        milestone.date.format(dateFmt),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    val deltaText = if (milestone.isAchieved) {
                        "${numFmt.format(abs(milestone.daysDelta))} days ago"
                    } else {
                        "in ${numFmt.format(milestone.daysDelta)} days"
                    }
                    Text(
                        deltaText,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
