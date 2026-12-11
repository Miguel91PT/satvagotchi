package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CompanionProfile
import com.example.data.SadhanaClock
import com.example.data.SixteenPointInfo
import com.example.data.SixteenPointsCatalog
import com.example.data.VyapakaSlot
import com.example.ui.theme.CosmicIndigo
import com.example.ui.theme.FrauncesFontFamily
import com.example.ui.theme.LocalSatvagotchiColors
import com.example.ui.theme.MarigoldGold
import com.example.ui.theme.SilkscreenFontFamily
import com.example.ui.theme.UpavasaGlow

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DailyChecklistSection(
    profile: CompanionProfile,
    onToggleSamkalpa: () -> Unit,
    onToggleWaterHygiene: () -> Unit,
    onToggleVyapakaSlot: (String) -> Unit,
    onToggleFullBath: () -> Unit,
    onToggleSentientFood: () -> Unit,
    onToggleFastingMode: () -> Unit,
    onToggleMorningSadhana: () -> Unit,
    onToggleEveningSadhana: () -> Unit,
    onToggleCsdkConduct: () -> Unit,
    onToggleCsdkSeminar: () -> Unit,
    onToggleCsdkDuty: () -> Unit,
    onToggleCsdkKiirtana: () -> Unit,
    onToggleWeeklyDharmacakra: () -> Unit,
    onOpenPointGuide: (SixteenPointInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalSatvagotchiColors.current
    val currentWeek = remember { SadhanaClock.currentIsoWeekKey() }
    val lunarHint = remember(profile.includePurnimaAmavasya) {
        SadhanaClock.computeLunarHint(includePurnimaAmavasya = profile.includePurnimaAmavasya)
    }

    fun point(num: Int): SixteenPointInfo = SixteenPointsCatalog.allPoints.first { it.number == num }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Morning Samkalpa (Iron Determination) Card
        MorningSamkalpaCard(
            done = profile.samkalpaDone,
            includeMalePoints = profile.includeMalePoints,
            onToggle = onToggleSamkalpa,
            onOpenPointGuide = onOpenPointGuide
        )

        // 2. Morning Rhythm
        RoutineGroupHeader(title = "Morning Rhythm", icon = Icons.Default.WbSunny)

        PracticeCheckRow(
            badge = "PT 1",
            title = "Water Hygiene",
            subtitle = "Cool water cleansing after urination",
            checked = profile.waterHygieneDone,
            accentColor = ext.physical,
            icon = Icons.Default.WaterDrop,
            tag = "checkin_water_hygiene",
            onToggle = onToggleWaterHygiene,
            onInfoClick = { onOpenPointGuide(point(1)) }
        )

        // Point 5: Vyapaka Shaoca (4 daily slots)
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(
                1.dp,
                if (profile.vyapakaSlots.size == 4) ext.physical.copy(alpha = 0.65f) else ext.cardBorder
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("checkin_vyapaka_card")
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ext.physical.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = "PT 5",
                                fontFamily = SilkscreenFontFamily,
                                fontSize = 9.sp,
                                color = ext.physical,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Vyapaka Shaoca (Half-Bath)",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "${profile.vyapakaSlots.size}/4 slots refreshed today",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(
                        onClick = { onOpenPointGuide(point(5)) },
                        modifier = Modifier.testTag("info_point_5")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = "Vyapaka Shaoca method",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    VyapakaSlot.allSlots.forEach { (slotId, slotLabel) ->
                        val active = profile.vyapakaSlots.contains(slotId)
                        Surface(
                            onClick = { onToggleVyapakaSlot(slotId) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) ext.physical.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(
                                1.2.dp,
                                if (active) ext.physical else ext.cardBorder
                            ),
                            modifier = Modifier.testTag("vyapaka_slot_$slotId")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (active) Icons.Default.Check else Icons.Default.WaterDrop,
                                    contentDescription = null,
                                    tint = if (active) ext.physical else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = slotLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontSize = 12.sp,
                                    color = if (active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        PracticeCheckRow(
            badge = "PT 6",
            title = "Full Bath",
            subtitle = "Daily bath as per prescribed yogic system",
            checked = profile.fullBathDone,
            accentColor = ext.physical,
            icon = Icons.Default.WaterDrop,
            tag = "checkin_full_bath",
            onToggle = onToggleFullBath,
            onInfoClick = { onOpenPointGuide(point(6)) }
        )

        PracticeCheckRow(
            badge = "PT 9",
            title = "Morning Sadhana",
            subtitle = "Regular meditation before breakfast",
            checked = profile.morningSadhanaDone,
            accentColor = ext.spiritual,
            icon = Icons.Default.SelfImprovement,
            tag = "checkin_morning_sadhana",
            onToggle = onToggleMorningSadhana,
            onInfoClick = { onOpenPointGuide(point(9)) }
        )

        // 3. Meals & Upavasa (Points 7 & 8)
        RoutineGroupHeader(title = "Meals & Upavasa", icon = Icons.Default.Restaurant)

        // Point 8 Upavasa toggle card
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = if (profile.fastingModeActive) {
                CosmicIndigo.copy(alpha = 0.12f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            },
            border = BorderStroke(
                1.2.dp,
                if (profile.fastingModeActive) UpavasaGlow else ext.cardBorder
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("checkin_upavasa_card")
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = UpavasaGlow.copy(alpha = 0.18f)
                        ) {
                            Text(
                                text = "PT 8",
                                fontFamily = SilkscreenFontFamily,
                                fontSize = 9.sp,
                                color = ext.upavasaAccent,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Ekadashi / Upavasa Mode",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = if (lunarHint.isFastingWindowToday) {
                                    "${lunarHint.title} • Sitting near Parama Purusa"
                                } else {
                                    "Toggle on fasting days for bonus Psychic & Spiritual glow"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (lunarHint.isFastingWindowToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onOpenPointGuide(point(8)) },
                            modifier = Modifier.testTag("info_point_8")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = "Upavasa guide",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = profile.fastingModeActive,
                            onCheckedChange = { onToggleFastingMode() },
                            modifier = Modifier.testTag("upavasa_mode_switch")
                        )
                    }
                }
            }
        }

        // Point 7: Sentient Food OR glowing Upavasa Serenity Badge when fasting
        if (profile.fastingModeActive) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CosmicIndigo.copy(alpha = 0.92f),
                border = BorderStroke(1.5.dp, MarigoldGold.copy(alpha = 0.75f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("upavasa_serenity_badge")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = UpavasaGlow.copy(alpha = 0.25f),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.DarkMode,
                                contentDescription = "Upavasa Serenity Active",
                                tint = Color(0xFFFDE68A),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "UPAVASA SERENITY ACTIVE",
                            fontFamily = SilkscreenFontFamily,
                            fontSize = 10.sp,
                            color = Color(0xFFFDE68A)
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "Digestive energy is freed for deeper Sadhana. Bonus Psychic (+8) & Spiritual (+10) vitality awarded today.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFE0E7FF)
                        )
                    }
                }
            }
        } else {
            PracticeCheckRow(
                badge = "PT 7",
                title = "Sentient (Sattvika) Food",
                subtitle = "Pure grains, fruits, veggies & dairy — no static foods",
                checked = profile.sentientFoodDone,
                accentColor = ext.physical,
                icon = Icons.Default.Restaurant,
                tag = "checkin_sentient_food",
                onToggle = onToggleSentientFood,
                onInfoClick = { onOpenPointGuide(point(7)) }
            )
        }

        // 4. Evening Rhythm
        RoutineGroupHeader(title = "Evening Rhythm", icon = Icons.Default.NightsStay)

        PracticeCheckRow(
            badge = "PT 9",
            title = "Evening Sadhana",
            subtitle = "Regular meditation before dinner",
            checked = profile.eveningSadhanaDone,
            accentColor = ext.spiritual,
            icon = Icons.Default.SelfImprovement,
            tag = "checkin_evening_sadhana",
            onToggle = onToggleEveningSadhana,
            onInfoClick = { onOpenPointGuide(point(9)) }
        )

        // 5. Anytime & Weekly (Points 16 & 15)
        RoutineGroupHeader(title = "Anytime & Weekly", icon = Icons.Default.AutoAwesome)

        // Point 16: C.S.D.K. Mini-toggles
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, ext.cardBorder),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("checkin_csdk_card")
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ext.psychic.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = "PT 16",
                                fontFamily = SilkscreenFontFamily,
                                fontSize = 9.sp,
                                color = ext.psychic,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Daily C.S.D.K.",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Conduct • Seminar • Duty • Kiirtana",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(
                        onClick = { onOpenPointGuide(point(16)) },
                        modifier = Modifier.testTag("info_point_16")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = "C.S.D.K. guide",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CsdkMiniChip(
                        letter = "C",
                        label = "Conduct",
                        checked = profile.csdkConductDone,
                        color = ext.psychic,
                        tag = "csdk_conduct_chip",
                        onClick = onToggleCsdkConduct,
                        modifier = Modifier.weight(1f)
                    )
                    CsdkMiniChip(
                        letter = "S",
                        label = "Seminar",
                        checked = profile.csdkSeminarDone,
                        color = ext.psychic,
                        tag = "csdk_seminar_chip",
                        onClick = onToggleCsdkSeminar,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CsdkMiniChip(
                        letter = "D",
                        label = "Duty",
                        checked = profile.csdkDutyDone,
                        color = ext.gold,
                        tag = "csdk_duty_chip",
                        onClick = onToggleCsdkDuty,
                        modifier = Modifier.weight(1f)
                    )
                    CsdkMiniChip(
                        letter = "K",
                        label = "Kiirtana ♪",
                        checked = profile.csdkKiirtanaDone,
                        color = ext.spiritual,
                        tag = "csdk_kiirtana_chip",
                        onClick = onToggleCsdkKiirtana,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Point 15: Weekly Dharmacakra (ISO Mon-Sun week)
        val attendedThisWeek = profile.attendedDharmacakraThisWeek(currentWeek)
        PracticeCheckRow(
            badge = "PT 15",
            title = "Weekly Dharmacakra",
            subtitle = if (attendedThisWeek) {
                "Attended for ISO week $currentWeek — collective bliss!"
            } else {
                "Collective meditation at Jagrti (ISO week $currentWeek)"
            },
            checked = attendedThisWeek,
            accentColor = ext.gold,
            icon = Icons.Default.Groups,
            tag = "checkin_weekly_dharmacakra",
            onToggle = onToggleWeeklyDharmacakra,
            onInfoClick = { onOpenPointGuide(point(15)) }
        )
    }
}

@Composable
private fun MorningSamkalpaCard(
    done: Boolean,
    includeMalePoints: Boolean,
    onToggle: () -> Unit,
    onOpenPointGuide: (SixteenPointInfo) -> Unit
) {
    val ext = LocalSatvagotchiColors.current
    var showTooltip by remember { mutableStateOf(false) }

    val samkalpaPoints = remember(includeMalePoints) {
        val nums = buildList {
            if (includeMalePoints) add(2)
            add(3)
            if (includeMalePoints) add(4)
            addAll(listOf(10, 11, 12, 13, 14))
        }
        SixteenPointsCatalog.allPoints.filter { it.number in nums }
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = if (done) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        border = BorderStroke(
            width = if (done) 1.5.dp else 1.dp,
            color = if (done) MaterialTheme.colorScheme.primary else ext.gold.copy(alpha = 0.65f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("morning_samkalpa_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = "Morning Samkalpa",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "Morning Samkalpa",
                            style = MaterialTheme.typography.titleLarge,
                            fontSize = 17.sp
                        )
                        Text(
                            text = "10-Second Iron Determination • Points ${samkalpaPoints.joinToString(", ") { it.number.toString() }}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(
                    onClick = { showTooltip = !showTooltip },
                    modifier = Modifier.testTag("samkalpa_tooltip_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "What is Samkalpa?",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            AnimatedVisibility(visible = showTooltip) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.75f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                ) {
                    Text(
                        text = SixteenPointsCatalog.SAMKALPA_TOOLTIP,
                        fontFamily = FrauncesFontFamily,
                        fontStyle = FontStyle.Italic,
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Compact clickable point chips inside Samkalpa card
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                samkalpaPoints.take(4).forEach { pt ->
                    Surface(
                        onClick = { onOpenPointGuide(pt) },
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, ext.cardBorder)
                    ) {
                        Text(
                            text = "#${pt.number} ${pt.title.substringBefore(" ")}",
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 10.5.sp,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                onClick = onToggle,
                shape = RoundedCornerShape(14.dp),
                color = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("samkalpa_affirm_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (done) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (done) Color.White else MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (done) "Samkalpa Affirmed Today (Tap to Undo)" else "Affirm Morning Samkalpa — I Will Do!",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (done) Color.White else MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    }
}

@Composable
private fun RoutineGroupHeader(
    title: String,
    icon: ImageVector
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(top = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = title.uppercase(),
            fontFamily = SilkscreenFontFamily,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PracticeCheckRow(
    badge: String,
    title: String,
    subtitle: String,
    checked: Boolean,
    accentColor: Color,
    icon: ImageVector,
    tag: String,
    onToggle: () -> Unit,
    onInfoClick: () -> Unit
) {
    val ext = LocalSatvagotchiColors.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (checked) accentColor.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            width = if (checked) 1.4.dp else 1.dp,
            color = if (checked) accentColor.copy(alpha = 0.7f) else ext.cardBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onToggle)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = if (checked) accentColor else MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (checked) Icons.Default.Check else icon,
                        contentDescription = title,
                        tint = if (checked) Color.White else accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = badge,
                        fontFamily = SilkscreenFontFamily,
                        fontSize = 8.5.sp,
                        color = accentColor
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onInfoClick) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = "$title guide",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun CsdkMiniChip(
    letter: String,
    label: String,
    checked: Boolean,
    color: Color,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalSatvagotchiColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (checked) color.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(
            width = if (checked) 1.5.dp else 1.dp,
            color = if (checked) color else ext.cardBorder
        ),
        modifier = modifier
            .height(48.dp)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Surface(
                shape = CircleShape,
                color = if (checked) color else color.copy(alpha = 0.16f),
                modifier = Modifier.size(24.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (checked) {
                        Icon(
                            imageVector = if (letter == "K") Icons.Default.MusicNote else Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    } else {
                        Text(
                            text = letter,
                            fontFamily = SilkscreenFontFamily,
                            fontSize = 10.sp,
                            color = color
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
