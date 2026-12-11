package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CompanionProfile
import com.example.data.PointCadence
import com.example.data.SadhanaClock
import com.example.data.SixteenPointInfo
import com.example.data.SixteenPointsCatalog
import com.example.data.VitalityDomain
import com.example.ui.theme.LocalSatvagotchiColors
import com.example.ui.theme.SilkscreenFontFamily

@Composable
fun SixteenPointsTab(
    profile: CompanionProfile,
    onOpenPointGuide: (SixteenPointInfo) -> Unit,
    onBackToHome: () -> Unit
) {
    BackHandler { onBackToHome() }

    val ext = LocalSatvagotchiColors.current
    var selectedCadence by remember { mutableStateOf<PointCadence?>(null) }
    val currentWeek = remember { SadhanaClock.currentIsoWeekKey() }

    val visiblePoints = remember(profile.includeMalePoints, selectedCadence) {
        val base = SixteenPointsCatalog.visiblePoints(profile.includeMalePoints)
        if (selectedCadence == null) base else base.filter { it.cadence == selectedCadence }
    }

    fun isPointCompleted(num: Int): Boolean = when (num) {
        1 -> profile.waterHygieneDone
        2, 3, 4, 10, 11, 12, 13, 14 -> profile.samkalpaDone
        5 -> profile.vyapakaSlots.size == 4
        6 -> profile.fullBathDone
        7 -> profile.sentientFoodDone || profile.fastingModeActive
        8 -> profile.fastingModeActive
        9 -> profile.morningSadhanaDone && profile.eveningSadhanaDone
        15 -> profile.attendedDharmacakraThisWeek(currentWeek)
        16 -> profile.csdkConductDone && profile.csdkSeminarDone && profile.csdkDutyDone && profile.csdkKiirtanaDone
        else -> false
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "The Sixteen Points",
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tap any point for authentic How & Why guidance. Complete daily check-ins on the Daily Care tab.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedCadence == null,
                        onClick = { selectedCadence = null },
                        label = { Text("All (${SixteenPointsCatalog.visiblePoints(profile.includeMalePoints).size})") },
                        modifier = Modifier.testTag("filter_points_all")
                    )
                    PointCadence.entries.forEach { cadence ->
                        FilterChip(
                            selected = selectedCadence == cadence,
                            onClick = { selectedCadence = cadence },
                            label = { Text(cadence.label) },
                            modifier = Modifier.testTag("filter_points_${cadence.name.lowercase()}")
                        )
                    }
                }
            }

            items(visiblePoints, key = { it.number }) { point ->
                val done = isPointCompleted(point.number)
                val accent = when (point.primaryDomain) {
                    VitalityDomain.PHYSICAL -> ext.physical
                    VitalityDomain.PSYCHIC -> ext.psychic
                    VitalityDomain.SPIRITUAL -> ext.spiritual
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (done) accent.copy(alpha = 0.10f) else MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(
                        width = if (done) 1.4.dp else 1.dp,
                        color = if (done) accent.copy(alpha = 0.6f) else ext.cardBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onOpenPointGuide(point) }
                        .testTag("sixteen_point_card_${point.number}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (done) accent else accent.copy(alpha = 0.16f),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (done) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Completed",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                } else {
                                    Text(
                                        text = "${point.number}",
                                        fontFamily = SilkscreenFontFamily,
                                        fontSize = 12.sp,
                                        color = accent
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = point.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Text(
                                text = point.shortSummary,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = accent.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = point.primaryDomain.label,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontSize = 10.sp,
                                        color = accent,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainer
                                ) {
                                    Text(
                                        text = point.cadence.label,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Icon(
                            imageVector = Icons.Outlined.MenuBook,
                            contentDescription = "Open How and Why Guide",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}
