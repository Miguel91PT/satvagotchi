package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.data.BabaQuote
import com.example.data.CompanionProfile
import com.example.ui.theme.FrauncesFontFamily
import com.example.ui.theme.LocalSatvagotchiColors
import com.example.ui.theme.SilkscreenFontFamily

@Composable
fun VitalityMetersCard(
    profile: CompanionProfile,
    modifier: Modifier = Modifier
) {
    val ext = LocalSatvagotchiColors.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("vitality_meters_card"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, ext.cardBorder),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "TRIFARIOUS VITALITY",
                    fontFamily = SilkscreenFontFamily,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "STREAK ${profile.currentStreak}D • DAY ${profile.daysLivedInCurrentLife}",
                    fontFamily = SilkscreenFontFamily,
                    fontSize = 9.5.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            VitalityBarRow(
                label = "Physical",
                subtitle = "Annamaya",
                value = profile.physicalVitality,
                barColor = ext.physical,
                trackColor = ext.physicalTrack,
                icon = Icons.Default.Spa
            )
            VitalityBarRow(
                label = "Psychic",
                subtitle = "Manomaya",
                value = profile.psychicVitality,
                barColor = ext.psychic,
                trackColor = ext.psychicTrack,
                icon = Icons.Default.Psychology
            )
            VitalityBarRow(
                label = "Spiritual",
                subtitle = "Atman",
                value = profile.spiritualVitality,
                barColor = ext.spiritual,
                trackColor = ext.spiritualTrack,
                icon = Icons.Default.AutoAwesome
            )
        }
    }
}

@Composable
private fun VitalityBarRow(
    label: String,
    subtitle: String,
    value: Int,
    barColor: Color,
    trackColor: Color,
    icon: ImageVector
) {
    val animatedFraction by animateFloatAsState(
        targetValue = (value.coerceIn(0, 100) / 100f),
        animationSpec = tween(durationMillis = 450),
        label = "vitality_$label"
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = barColor,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.width(86.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontSize = 12.5.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .height(11.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(trackColor)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animatedFraction)
                    .clip(RoundedCornerShape(6.dp))
                    .background(barColor)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = "${value}%",
            fontFamily = SilkscreenFontFamily,
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.width(38.dp)
        )
    }
}

@Composable
fun DailyInspirationBanner(
    quote: BabaQuote,
    onNextQuote: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalSatvagotchiColors.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("daily_inspiration_banner"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, ext.gold.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.FormatQuote,
                        contentDescription = "Daily Inspiration",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = quote.category.label.uppercase(),
                        fontFamily = SilkscreenFontFamily,
                        fontSize = 9.5.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                TextButton(
                    onClick = onNextQuote,
                    modifier = Modifier.testTag("next_reminder_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Next Reminder",
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Next Reminder",
                        style = MaterialTheme.typography.labelLarge,
                        fontSize = 12.sp
                    )
                }
            }

            Text(
                text = "“${quote.text}”",
                fontFamily = FrauncesFontFamily,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (!quote.source.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "— ${quote.source}",
                    style = MaterialTheme.typography.bodySmall,
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .align(Alignment.End)
                        .padding(bottom = 4.dp)
                )
            } else {
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}
