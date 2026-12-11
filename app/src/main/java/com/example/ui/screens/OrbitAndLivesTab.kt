package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CompanionProfile
import com.example.data.PastLifeRecord
import com.example.data.SadhanaClock
import com.example.ui.theme.CosmicIndigo
import com.example.ui.theme.LocalSatvagotchiColors
import com.example.ui.theme.MarigoldGold
import com.example.ui.theme.SilkscreenFontFamily
import com.example.ui.theme.SunriseSaffron
import com.example.ui.theme.UpavasaGlow
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun OrbitAndLivesTab(
    profile: CompanionProfile,
    pastLives: List<PastLifeRecord>,
    onToggleFastingMode: () -> Unit,
    onToggleWeeklyDharmacakra: () -> Unit,
    onBackToHome: () -> Unit
) {
    BackHandler { onBackToHome() }

    val ext = LocalSatvagotchiColors.current
    val currentWeek = remember { SadhanaClock.currentIsoWeekKey() }
    val attendedDharmacakra = profile.attendedDharmacakraThisWeek(currentWeek)
    val lunarHint = remember(profile.includePurnimaAmavasya) {
        SadhanaClock.computeLunarHint(includePurnimaAmavasya = profile.includePurnimaAmavasya)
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Decreasing the Radius",
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Every daily practice shrinks your orbit toward the Cosmic Nucleus (Radius 0 = Cosmic Merger).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Orbital Canvas Map
            item {
                OrbitalMapCard(profile = profile)
            }

            // Key Current Life Stats Grid
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatMiniCard(
                        title = "STREAK",
                        value = "${profile.currentStreak}d",
                        icon = Icons.Default.LocalFireDepartment,
                        tint = SunriseSaffron,
                        modifier = Modifier.weight(1f)
                    )
                    StatMiniCard(
                        title = "SADHANAS",
                        value = "${profile.sadhanasInCurrentLife}",
                        icon = Icons.Default.SelfImprovement,
                        tint = ext.spiritual,
                        modifier = Modifier.weight(1f)
                    )
                    StatMiniCard(
                        title = "CROWNS",
                        value = "${profile.lotusCrowns}",
                        icon = Icons.Default.AutoAwesome,
                        tint = MarigoldGold,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Weekly Dharmacakra (ISO Mon-Sun) + Lunar Ekadashi Hint
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, ext.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Weekly Dharmacakra status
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
                                    shape = CircleShape,
                                    color = MarigoldGold.copy(alpha = 0.18f),
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Groups,
                                            contentDescription = "Weekly Dharmacakra",
                                            tint = MarigoldGold,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = "Weekly Dharmacakra ($currentWeek)",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (attendedDharmacakra) {
                                            "Attended this Mon–Sun ISO week"
                                        } else {
                                            "Pending this Mon–Sun week (does not break daily streak)"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (!attendedDharmacakra) {
                                FilledTonalButton(
                                    onClick = onToggleWeeklyDharmacakra,
                                    modifier = Modifier.testTag("orbit_log_dharmacakra_button")
                                ) {
                                    Text("Log")
                                }
                            }
                        }

                        // Approximate Lunar Ekadashi Reminder Hint
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = CosmicIndigo.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, UpavasaGlow.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("lunar_ekadashi_hint_card")
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DarkMode,
                                        contentDescription = "Lunar Ekadashi Hint",
                                        tint = ext.upavasaAccent,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Column {
                                        Text(
                                            text = lunarHint.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = lunarHint.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                FilledTonalButton(
                                    onClick = onToggleFastingMode,
                                    modifier = Modifier.testTag("orbit_toggle_upavasa_button")
                                ) {
                                    Text(if (profile.fastingModeActive) "Fast On" else "Fast")
                                }
                            }
                        }
                    }
                }
            }

            // Past Lives / Samskara History Log Header
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "PAST LIVES & SAMSKARA LOG",
                        fontFamily = SilkscreenFontFamily,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (pastLives.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, ext.cardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("past_lives_empty_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Life #${profile.incarnationNumber} in Progress",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Your Samskara journal records every completed life — whether ascending to Cosmic Merger (Radius 0) or beginning anew through Rebirth. Nothing practiced is ever lost.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(pastLives, key = { it.id.ifBlank { "${it.incarnationNumber}_${it.daysLived}" } }) { life ->
                    val isMerger = life.outcome == PastLifeRecord.OUTCOME_COSMIC_MERGER
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(
                            1.dp,
                            if (isMerger) MarigoldGold else ext.cardBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("past_life_card_${life.incarnationNumber}")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "LIFE #${life.incarnationNumber}",
                                        fontFamily = SilkscreenFontFamily,
                                        fontSize = 10.sp,
                                        color = if (isMerger) MarigoldGold else MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = life.companionName,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${life.daysLived} days lived • Closest R:${life.closestRadiusReached} • ${life.totalSadhanas} Sadhanas",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isMerger) MarigoldGold.copy(alpha = 0.2f) else UpavasaGlow.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = if (isMerger) "MUKTI ★" else "REBIRTH",
                                    fontFamily = SilkscreenFontFamily,
                                    fontSize = 8.5.sp,
                                    color = if (isMerger) Color(0xFFB45309) else ext.upavasaAccent,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun OrbitalMapCard(profile: CompanionProfile) {
    val infinite = rememberInfiniteTransition(label = "orbit_spin")
    val angleDeg by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit_angle"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "nucleus_pulse"
    )

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = CosmicIndigo,
        border = BorderStroke(1.5.dp, MarigoldGold.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("orbital_map_canvas")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "LIFE #${profile.incarnationNumber} • ${profile.evolutionStage.title.uppercase()}",
                    fontFamily = SilkscreenFontFamily,
                    fontSize = 10.sp,
                    color = Color(0xFFFDE68A)
                )
                Text(
                    text = "RADIUS ${profile.orbitalRadius}/100",
                    fontFamily = SilkscreenFontFamily,
                    fontSize = 10.sp,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth(0.84f)
                    .aspectRatio(1f)
            ) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val maxR = size.minDimension * 0.44f

                // Background cosmic gradient
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF312E81), Color(0xFF1E1B4B), Color(0xFF0F0D2B)),
                        center = center,
                        radius = maxR * 1.15f
                    ),
                    radius = maxR * 1.1f,
                    center = center
                )

                // Concentric evolution rings (20, 40, 65, 85, 100)
                val rings = listOf(0.18f, 0.40f, 0.65f, 0.85f, 1.0f)
                val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                rings.forEachIndexed { idx, frac ->
                    drawCircle(
                        color = Color(0xFFC7C2E8).copy(alpha = if (idx == 0) 0.45f else 0.24f),
                        radius = maxR * frac,
                        center = center,
                        style = Stroke(width = 1.6f, pathEffect = if (idx > 0) dash else null)
                    )
                }

                // Glowing Cosmic Nucleus at center (R = 0)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White,
                            Color(0xFFFDE68A),
                            MarigoldGold.copy(alpha = 0.55f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = maxR * 0.20f * pulse
                    ),
                    radius = maxR * 0.20f * pulse,
                    center = center
                )
                drawCircle(
                    color = Color(0xFFFFFBEB),
                    radius = maxR * 0.06f,
                    center = center
                )

                // Companion orbiting dot at exact normalized orbitalRadius
                val orbitFraction = (profile.orbitalRadius.coerceIn(0, 100) / 100f)
                val currentR = maxR * (0.08f + 0.92f * orbitFraction)
                val rad = angleDeg * (PI / 180.0)
                val dotPos = Offset(
                    x = center.x + (cos(rad) * currentR).toFloat(),
                    y = center.y + (sin(rad) * currentR).toFloat()
                )

                // Line connecting companion to Cosmic Nucleus
                drawLine(
                    color = MarigoldGold.copy(alpha = 0.35f),
                    start = center,
                    end = dotPos,
                    strokeWidth = 2f
                )

                // Glowing companion orb
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(SunriseSaffron, SunriseSaffron.copy(alpha = 0.35f), Color.Transparent),
                        center = dotPos,
                        radius = 22f
                    ),
                    radius = 22f,
                    center = dotPos
                )
                drawCircle(
                    color = Color(0xFFFFF8F0),
                    radius = 7.5f,
                    center = dotPos
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Closest reached this life: R:${profile.closestRadiusInCurrentLife} • ${profile.evolutionStage.description}",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFE0E7FF)
            )
        }
    }
}

@Composable
private fun StatMiniCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    val ext = LocalSatvagotchiColors.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, ext.cardBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                fontFamily = SilkscreenFontFamily,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = title,
                fontFamily = SilkscreenFontFamily,
                fontSize = 8.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
