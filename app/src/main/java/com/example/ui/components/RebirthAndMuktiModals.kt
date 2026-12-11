package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Brightness3
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.CompanionProfile
import com.example.data.QuotesBank
import com.example.data.SixteenPointInfo
import com.example.ui.theme.CosmicIndigo
import com.example.ui.theme.FrauncesFontFamily
import com.example.ui.theme.MarigoldGold
import com.example.ui.theme.SilkscreenFontFamily
import com.example.ui.theme.SunriseSaffron
import com.example.ui.theme.UpavasaGlow

@Composable
fun RebirthModal(
    profile: CompanionProfile,
    onBeginNewLife: () -> Unit
) {
    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = CosmicIndigo,
            border = BorderStroke(2.dp, MarigoldGold.copy(alpha = 0.7f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("rebirth_modal")
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = CircleShape,
                    color = UpavasaGlow.copy(alpha = 0.22f),
                    border = BorderStroke(1.5.dp, Color(0xFFFDE68A)),
                    modifier = Modifier.size(64.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Brightness3,
                            contentDescription = "Samskara Rebirth",
                            tint = Color(0xFFFDE68A),
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "SAMSKARA REBIRTH",
                    fontFamily = SilkscreenFontFamily,
                    fontSize = 12.sp,
                    color = Color(0xFFFDE68A),
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "${profile.companionName} Dissolves Into Stardust",
                    fontFamily = FrauncesFontFamily,
                    fontSize = 21.sp,
                    color = Color(0xFFFFF8F0),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Body changes, Atman never dies — only samskaras carry forward. Every rebirth is a fresh human opportunity.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFE0E7FF),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Verbatim Quote #28
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, MarigoldGold.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "“${QuotesBank.rebirthFeaturedQuote.text}”",
                        fontFamily = FrauncesFontFamily,
                        fontStyle = FontStyle.Italic,
                        fontSize = 13.5.sp,
                        lineHeight = 19.sp,
                        color = Color(0xFFFDE68A),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(14.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Incarnation summary recorded to Past Lives
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ModalStatChip(label = "LIFE", value = "#${profile.incarnationNumber}")
                    ModalStatChip(label = "DAYS", value = "${profile.daysLivedInCurrentLife}")
                    ModalStatChip(label = "CLOSEST", value = "R:${profile.closestRadiusInCurrentLife}")
                    ModalStatChip(label = "SADHANAS", value = "${profile.sadhanasInCurrentLife}")
                }

                Spacer(modifier = Modifier.height(22.dp))

                Button(
                    onClick = onBeginNewLife,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SunriseSaffron,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("begin_new_life_button")
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(19.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Begin New Life (Life #${profile.incarnationNumber + 1})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun CosmicMergerModal(
    profile: CompanionProfile,
    onBeginSadvipraCycle: () -> Unit
) {
    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color(0xFF2B1D14),
            border = BorderStroke(2.5.dp, MarigoldGold),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("cosmic_merger_modal")
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = CircleShape,
                    color = MarigoldGold.copy(alpha = 0.25f),
                    border = BorderStroke(2.dp, Color(0xFFFDE68A)),
                    modifier = Modifier.size(72.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Spa,
                            contentDescription = "Lotus Crown Earned",
                            tint = Color(0xFFFDE68A),
                            modifier = Modifier.size(38.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "RADIUS 0 • COSMIC MERGER (MUKTI)",
                    fontFamily = SilkscreenFontFamily,
                    fontSize = 10.5.sp,
                    color = Color(0xFFFDE68A),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Lotus Crown #${profile.lotusCrowns + 1} Unlocked!",
                    fontFamily = FrauncesFontFamily,
                    fontSize = 23.sp,
                    color = Color(0xFFFFF8F0),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "${profile.companionName} has journeyed from electronic imperfection to nuclear perfection at the center of the Cosmic Nucleus.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFFFEDD5),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, MarigoldGold.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "“What is spiritual advancement? It is the march from electronic imperfection towards nuclear perfection.”",
                        fontFamily = FrauncesFontFamily,
                        fontStyle = FontStyle.Italic,
                        fontSize = 13.5.sp,
                        lineHeight = 19.sp,
                        color = Color(0xFFFDE68A),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(14.dp)
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                Button(
                    onClick = onBeginSadvipraCycle,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MarigoldGold,
                        contentColor = CosmicIndigo
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("begin_sadvipra_cycle_button")
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(19.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Begin New Sadvipra Cycle",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun ModalStatChip(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontFamily = SilkscreenFontFamily,
            fontSize = 12.sp,
            color = Color.White
        )
        Text(
            text = label,
            fontFamily = SilkscreenFontFamily,
            fontSize = 8.sp,
            color = Color(0xFFC7C2E8)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SixteenPointGuideSheet(
    point: SixteenPointInfo,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 8.dp)
                .testTag("point_guide_sheet_${point.number}"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "POINT ${point.number} • ${point.cadence.label.uppercase()}",
                fontFamily = SilkscreenFontFamily,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = point.title,
                style = MaterialTheme.typography.displayMedium
            )
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "HOW TO PRACTICE",
                        fontFamily = SilkscreenFontFamily,
                        fontSize = 9.5.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = point.howGuide,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "WHY IT MATTERS",
                        fontFamily = SilkscreenFontFamily,
                        fontSize = 9.5.sp,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = point.whyGuide,
                        fontFamily = FrauncesFontFamily,
                        fontSize = 14.5.sp,
                        lineHeight = 21.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
