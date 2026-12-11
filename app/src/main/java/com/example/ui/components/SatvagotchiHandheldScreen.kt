package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CompanionActionState
import com.example.data.CompanionProfile
import com.example.data.EvolutionStage
import com.example.data.SkyPhase
import com.example.ui.theme.CosmicIndigo
import com.example.ui.theme.FrauncesFontFamily
import com.example.ui.theme.LocalSatvagotchiColors
import com.example.ui.theme.LotusCream
import com.example.ui.theme.MarigoldGold
import com.example.ui.theme.PhysicalEmerald
import com.example.ui.theme.PsychicSky
import com.example.ui.theme.SilkscreenFontFamily
import com.example.ui.theme.SpiritualAmethyst
import com.example.ui.theme.SunriseSaffron
import com.example.ui.theme.UpavasaGlow
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SatvagotchiHandheldScreen(
    profile: CompanionProfile,
    actionState: CompanionActionState,
    skyPhase: SkyPhase,
    speechBubbleText: String?,
    speechBubbleSource: String?,
    onNextQuoteClick: () -> Unit,
    onPetCompanionClick: () -> Unit,
    onToggleUpavasaClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalSatvagotchiColors.current
    val infinite = rememberInfiniteTransition(label = "satvagotchi_loop")
    val breathPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 2f * PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "breath"
    )
    val sparklePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sparkle"
    )

    val effectiveAction = if (actionState == CompanionActionState.IDLE && profile.fastingModeActive) {
        CompanionActionState.UPAVASA_STILLNESS
    } else {
        actionState
    }

    // Tactile Tamagotchi Handheld Shell
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(14.dp, RoundedCornerShape(34.dp), ambientColor = SunriseSaffron.copy(alpha = 0.28f))
            .testTag("satvagotchi_handheld_shell"),
        shape = RoundedCornerShape(34.dp),
        color = Color.Transparent,
        border = BorderStroke(2.5.dp, MarigoldGold.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        colors = listOf(ext.shellTop, ext.shellBottom)
                    )
                )
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top engraved handheld header strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Glowing Power / Sattva LED
                    val ledColor = when {
                        profile.rebirthPending -> Color(0xFFF43F5E)
                        profile.fastingModeActive -> UpavasaGlow
                        profile.lowVitalityInertia -> MarigoldGold
                        else -> Color(0xFF4ADE80)
                    }
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(ledColor)
                            .border(1.dp, Color.White.copy(alpha = 0.7f), CircleShape)
                    )
                    Text(
                        text = "SATVAGOTCHI",
                        fontFamily = SilkscreenFontFamily,
                        fontSize = 11.sp,
                        color = Color.White,
                        letterSpacing = 1.sp
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (profile.lotusCrowns > 0) {
                        Surface(
                            color = MarigoldGold.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, MarigoldGold)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "Lotus Crowns",
                                    tint = Color(0xFFFDE68A),
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "${profile.lotusCrowns}",
                                    fontFamily = SilkscreenFontFamily,
                                    fontSize = 10.sp,
                                    color = Color(0xFFFDE68A)
                                )
                            }
                        }
                    }
                    Text(
                        text = "LIFE #${profile.incarnationNumber}",
                        fontFamily = SilkscreenFontFamily,
                        fontSize = 10.5.sp,
                        color = Color.White.copy(alpha = 0.92f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Recessed Inner LCD Bezel
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(ext.bezel)
                    .border(2.dp, Color.Black.copy(alpha = 0.18f), RoundedCornerShape(22.dp))
                    .padding(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.42f)
                        .clip(RoundedCornerShape(15.dp))
                        .border(2.dp, CosmicIndigo.copy(alpha = 0.4f), RoundedCornerShape(15.dp))
                        .clickable { onPetCompanionClick() }
                        .semantics {
                            contentDescription = "${profile.companionName}, stage ${profile.evolutionStage.title}, orbital radius ${profile.orbitalRadius}"
                        }
                        .testTag("satvagotchi_pixel_canvas")
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawPixelSky(skyPhase, sparklePhase, effectiveAction)
                        drawJagrtiGarden(skyPhase, sparklePhase)
                        drawCompanionSprite(
                            stage = profile.evolutionStage,
                            action = effectiveAction,
                            lowVitality = profile.lowVitalityInertia,
                            breathPhase = breathPhase,
                            sparklePhase = sparklePhase
                        )
                        drawActionEffects(
                            action = effectiveAction,
                            breathPhase = breathPhase,
                            sparklePhase = sparklePhase
                        )
                        drawSubtlePixelScanlines()
                    }

                    // Top LCD HUD strip
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = CosmicIndigo.copy(alpha = 0.72f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "${profile.companionName.uppercase()} • ${profile.evolutionStage.title.uppercase()}",
                                fontFamily = SilkscreenFontFamily,
                                fontSize = 9.sp,
                                color = Color(0xFFFFF4E6),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                        Surface(
                            color = CosmicIndigo.copy(alpha = 0.72f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "R:${profile.orbitalRadius}",
                                fontFamily = SilkscreenFontFamily,
                                fontSize = 9.5.sp,
                                color = Color(0xFFFDE68A),
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }

                    // Action caption pill (bottom-left of LCD)
                    val actionCaption = when (effectiveAction) {
                        CompanionActionState.WATER_SPLASH -> "Cool Vyapaka Refresh!"
                        CompanionActionState.EATING_SATTVIKA -> "Sattvika Nourishment"
                        CompanionActionState.UPAVASA_STILLNESS -> "Upavasa Serenity"
                        CompanionActionState.LOTUS_MEDITATION -> "Golden Sadhana..."
                        CompanionActionState.KIIRTANA_DANCE -> "Baba Nam Kevalam ♪"
                        CompanionActionState.DHARMACAKRA_HARMONY -> "Dharmacakra Bliss!"
                        CompanionActionState.STARDUST_REBIRTH -> "Returning to Stardust..."
                        CompanionActionState.EGG_HATCHING -> "A Fresh Human Life!"
                        CompanionActionState.IDLE -> if (profile.lowVitalityInertia) "Needs Care (Tamoguna)" else skyPhase.label
                    }
                    Surface(
                        color = CosmicIndigo.copy(alpha = 0.68f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = actionCaption,
                            fontFamily = SilkscreenFontFamily,
                            fontSize = 8.5.sp,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }

                    // Contextual Companion Speech Bubble
                    this@Column.AnimatedVisibility(
                        visible = !speechBubbleText.isNullOrBlank(),
                        enter = fadeIn(tween(220)) + scaleIn(initialScale = 0.92f),
                        exit = fadeOut(tween(220)) + scaleOut(targetScale = 0.94f),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 34.dp, start = 10.dp, end = 10.dp)
                    ) {
                        Surface(
                            color = LotusCream.copy(alpha = 0.96f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.5.dp, MarigoldGold),
                            shadowElevation = 6.dp
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = "“${speechBubbleText.orEmpty()}”",
                                    fontFamily = FrauncesFontFamily,
                                    fontSize = 11.5.sp,
                                    lineHeight = 15.sp,
                                    color = CosmicIndigo,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (!speechBubbleSource.isNullOrBlank()) {
                                    Text(
                                        text = "— $speechBubbleSource",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontSize = 9.5.sp,
                                        fontStyle = FontStyle.Italic,
                                        color = SunriseSaffron,
                                        modifier = Modifier.align(Alignment.End)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Three Tactile Tamagotchi Hardware Buttons (A: Quote, B: Greet/Chime, C: Upavasa)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                HandheldPhysicalButton(
                    label = "QUOTE",
                    icon = Icons.Default.FormatQuote,
                    active = false,
                    tag = "handheld_btn_quote",
                    onClick = onNextQuoteClick
                )
                HandheldPhysicalButton(
                    label = "BLESS",
                    icon = Icons.Default.Favorite,
                    active = true,
                    tag = "handheld_btn_bless",
                    onClick = onPetCompanionClick
                )
                HandheldPhysicalButton(
                    label = if (profile.fastingModeActive) "FAST ON" else "UPAVASA",
                    icon = Icons.Default.DarkMode,
                    active = profile.fastingModeActive,
                    tag = "handheld_btn_upavasa",
                    onClick = onToggleUpavasaClick
                )
            }
        }
    }
}

@Composable
private fun HandheldPhysicalButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    active: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 2.dp)
            .testTag(tag)
    ) {
        Surface(
            modifier = Modifier.size(48.dp),
            shape = CircleShape,
            color = if (active) Color(0xFFFDE68A) else Color(0xFFFFF8F0).copy(alpha = 0.92f),
            border = BorderStroke(
                width = 2.dp,
                color = if (active) MarigoldGold else Color.White.copy(alpha = 0.8f)
            ),
            shadowElevation = 4.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (active) CosmicIndigo else Color(0xFF9A3412),
                    modifier = Modifier.size(21.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            fontFamily = SilkscreenFontFamily,
            fontSize = 8.5.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White.copy(alpha = 0.94f)
        )
    }
}

// ============================================================================
// Pixel-Art Jetpack Compose Canvas Engine
// ============================================================================

private fun DrawScope.drawPixel(gx: Int, gy: Int, px: Float, color: Color, gw: Int = 1, gh: Int = 1) {
    drawRect(
        color = color,
        topLeft = Offset(gx * px, gy * px),
        size = Size(gw * px + 0.6f, gh * px + 0.6f)
    )
}

private fun DrawScope.drawPixelSky(
    phase: SkyPhase,
    sparkle: Float,
    action: CompanionActionState
) {
    val skyColors = when {
        action == CompanionActionState.UPAVASA_STILLNESS -> listOf(Color(0xFF15123B), Color(0xFF2B246D), Color(0xFF4338CA))
        action == CompanionActionState.STARDUST_REBIRTH -> listOf(Color(0xFF0E0B29), Color(0xFF281C59), Color(0xFF4C1D95))
        phase == SkyPhase.BRAHMA_MUHURTA -> listOf(Color(0xFF1E1B4B), Color(0xFF6D28D9), Color(0xFFF97316), Color(0xFFFDE68A))
        phase == SkyPhase.DAYTIME -> listOf(Color(0xFF38BDF8), Color(0xFF7DD3FC), Color(0xFFFEF3C7))
        phase == SkyPhase.TWILIGHT -> listOf(Color(0xFF312E81), Color(0xFFBE185D), Color(0xFFF97316), Color(0xFFFBBF24))
        else -> listOf(Color(0xFF0B0924), Color(0xFF1E1B4B), Color(0xFF312E81))
    }

    drawRect(
        brush = Brush.verticalGradient(colors = skyColors),
        size = size
    )

    val px = size.width / 48f

    // Celestial bodies
    if (phase == SkyPhase.DAYTIME && action != CompanionActionState.UPAVASA_STILLNESS) {
        // Warm pixel sun
        drawPixel(38, 4, px, Color(0xFFFDE68A), 4, 4)
        drawPixel(39, 5, px, Color(0xFFF59E0B), 2, 2)
        // Pixel clouds
        val drift = (sparkle * 2f).toInt()
        drawPixel(7 + drift, 6, px, Color.White.copy(alpha = 0.85f), 6, 2)
        drawPixel(9 + drift, 5, px, Color.White.copy(alpha = 0.9f), 3, 1)
        drawPixel(24 - drift, 8, px, Color.White.copy(alpha = 0.8f), 5, 2)
    } else {
        // Twinkling pixel stars
        val stars = listOf(4 to 4, 11 to 7, 17 to 3, 25 to 5, 31 to 8, 42 to 5, 36 to 11, 8 to 12, 22 to 10)
        stars.forEachIndexed { idx, (sx, sy) ->
            val alpha = if (idx % 2 == 0) 0.45f + 0.55f * sparkle else 1f - 0.5f * sparkle
            drawPixel(sx, sy, px, Color(0xFFFFF8DC).copy(alpha = alpha), 1, 1)
        }
        // Crescent Moon
        drawPixel(39, 4, px, Color(0xFFFDE68A), 3, 4)
        drawPixel(40, 5, px, skyColors.first(), 2, 2)
    }
}

private fun DrawScope.drawJagrtiGarden(phase: SkyPhase, sparkle: Float) {
    val px = size.width / 48f
    val gridH = (size.height / px).toInt()
    val groundY = (gridH * 0.72f).toInt()

    val isNight = phase == SkyPhase.STARRY_NIGHT
    val hillBack = if (isNight) Color(0xFF1F3B3A) else Color(0xFF34D399)
    val hillFront = if (isNight) Color(0xFF14532D) else Color(0xFF10B981)
    val grassHighlight = if (isNight) Color(0xFF166534) else Color(0xFF6EE7B7)

    // Back gentle hill
    drawPixel(0, groundY - 2, px, hillBack, 18, 4)
    drawPixel(30, groundY - 3, px, hillBack, 18, 5)

    // Tiny pixel Jagrti pavilion silhouette on right hill
    val jx = 37
    val jy = groundY - 8
    val shrineWall = if (isNight) Color(0xFFD97706) else Color(0xFFFFF3E0)
    val shrineRoof = Color(0xFFEA580C)
    drawPixel(jx + 1, jy, px, MarigoldGold, 2, 1) // dome tip
    drawPixel(jx, jy + 1, px, shrineRoof, 4, 2)  // roof
    drawPixel(jx, jy + 3, px, shrineWall, 4, 3)  // pillars/walls
    drawPixel(jx + 1, jy + 4, px, Color(0xFFFDE68A).copy(alpha = 0.7f + 0.3f * sparkle), 2, 2) // warm lamp window

    // Foreground meadow
    drawPixel(0, groundY, px, hillFront, 48, gridH - groundY + 2)
    drawPixel(0, groundY, px, grassHighlight, 48, 1)

    // Tranquil Lotus Pond on left
    val pondColor = if (isNight) Color(0xFF1D4ED8) else Color(0xFF38BDF8)
    drawPixel(3, groundY + 2, px, pondColor, 11, 3)
    drawPixel(5, groundY + 3, px, Color.White.copy(alpha = 0.35f + 0.25f * sparkle), 4, 1)
    // Tiny pink pixel lotus in pond
    drawPixel(6, groundY + 2, px, Color(0xFFF472B6), 3, 1)
    drawPixel(7, groundY + 1, px, Color(0xFFFBCFE8), 1, 1)

    // Marigold pixel blossoms in garden
    drawPixel(32, groundY + 2, px, MarigoldGold, 1, 1)
    drawPixel(41, groundY + 3, px, SunriseSaffron, 1, 1)
    drawPixel(16, groundY + 4, px, Color(0xFFFDE68A), 1, 1)
}

private fun DrawScope.drawCompanionSprite(
    stage: EvolutionStage,
    action: CompanionActionState,
    lowVitality: Boolean,
    breathPhase: Float,
    sparklePhase: Float
) {
    val px = size.width / 48f
    val gridH = (size.height / px).toInt()

    val bob = when (action) {
        CompanionActionState.KIIRTANA_DANCE -> (sin(breathPhase * 2.5f) * 1.6f).toInt()
        CompanionActionState.LOTUS_MEDITATION, CompanionActionState.UPAVASA_STILLNESS -> (sin(breathPhase) * 0.7f).toInt()
        else -> (sin(breathPhase) * 1.0f).toInt()
    }
    val swayX = if (action == CompanionActionState.KIIRTANA_DANCE) (cos(breathPhase * 2.5f) * 2.2f).toInt() else 0

    val cx = 24 + swayX
    val cy = (gridH * 0.66f).toInt() + bob

    // Soft ground shadow
    drawPixel(cx - 4, (gridH * 0.73f).toInt(), px, Color.Black.copy(alpha = 0.22f), 8, 1)

    // Ambient aura glow behind companion
    val auraColor = when {
        action == CompanionActionState.UPAVASA_STILLNESS -> UpavasaGlow
        action == CompanionActionState.LOTUS_MEDITATION -> MarigoldGold
        action == CompanionActionState.KIIRTANA_DANCE -> SunriseSaffron
        lowVitality -> Color(0xFF94A3B8)
        else -> MarigoldGold
    }
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(auraColor.copy(alpha = 0.34f + 0.14f * sparklePhase), Color.Transparent),
            center = Offset(cx * px, (cy - 4) * px),
            radius = px * 11f
        ),
        radius = px * 11f,
        center = Offset(cx * px, (cy - 4) * px)
    )

    if (action == CompanionActionState.STARDUST_REBIRTH) {
        // Companion gently dissolving into golden stardust particles
        val starOffsets = listOf(-4 to -8, -1 to -10, 2 to -9, 5 to -6, -3 to -4, 0 to -6, 3 to -3, -2 to -12, 1 to -13)
        starOffsets.forEachIndexed { idx, (ox, oy) ->
            val lift = ((sparklePhase * 4f) + idx % 3).toInt()
            drawPixel(cx + ox, cy + oy - lift, px, Color(0xFFFDE68A).copy(alpha = 0.9f - sparklePhase * 0.4f), 1, 1)
        }
        return
    }

    val bodyMain = if (lowVitality) Color(0xFFD6D3D1) else Color(0xFFFFF8E7)
    val accentGold = if (lowVitality) Color(0xFFA8A29E) else MarigoldGold
    val saffron = if (lowVitality) Color(0xFF9CA3AF) else SunriseSaffron
    val eyeColor = Color(0xFF1E1B4B)
    val cheekColor = Color(0xFFFB7185)
    val meditatingEyes = action == CompanionActionState.LOTUS_MEDITATION || action == CompanionActionState.UPAVASA_STILLNESS

    when (stage) {
        EvolutionStage.COSMIC_EGG -> {
            // Luminous Cosmic Egg
            drawPixel(cx - 3, cy - 9, px, bodyMain, 6, 9)
            drawPixel(cx - 4, cy - 7, px, bodyMain, 8, 6)
            drawPixel(cx - 2, cy - 10, px, Color.White, 4, 1)
            // Golden lotus band on egg
            drawPixel(cx - 4, cy - 5, px, accentGold, 8, 1)
            drawPixel(cx - 1, cy - 6, px, saffron, 2, 2)
            if (action == CompanionActionState.EGG_HATCHING) {
                // Cracked radiant light seam
                drawPixel(cx - 3, cy - 6, px, Color(0xFFFDE68A), 2, 1)
                drawPixel(cx - 1, cy - 5, px, Color(0xFFFDE68A), 2, 1)
                drawPixel(cx + 1, cy - 6, px, Color(0xFFFDE68A), 2, 1)
            }
        }

        EvolutionStage.SPARK -> {
            // Cute luminous pixel spark sprite
            drawPixel(cx - 1, cy - 12, px, accentGold, 2, 2)
            drawPixel(cx - 2, cy - 10, px, saffron, 4, 2)
            drawPixel(cx - 4, cy - 8, px, bodyMain, 8, 7)
            drawPixel(cx - 3, cy - 1, px, accentGold, 6, 1)
            drawCuteFace(cx, cy - 5, px, eyeColor, cheekColor, meditatingEyes || lowVitality)
        }

        EvolutionStage.SEEKER -> {
            // Tiny saffron-robed pixel yogi sprite
            drawPixel(cx - 3, cy - 11, px, bodyMain, 6, 5) // head
            drawPixel(cx - 2, cy - 12, px, accentGold, 4, 1) // halo crown glow
            drawPixel(cx - 4, cy - 6, px, saffron, 8, 5) // saffron robe
            drawPixel(cx - 5, cy - 2, px, Color(0xFFEA580C), 10, 2) // lotus seated legs
            drawCuteFace(cx, cy - 9, px, eyeColor, cheekColor, meditatingEyes || lowVitality)
        }

        EvolutionStage.GLOWING_LOTUS -> {
            // Open glowing lotus cradle underneath sprite
            drawPixel(cx - 6, cy - 3, px, Color(0xFFF472B6), 12, 2)
            drawPixel(cx - 5, cy - 4, px, Color(0xFFFBCFE8), 10, 2)
            drawPixel(cx - 4, cy - 1, px, accentGold, 8, 1)
            // Luminous inner sprite
            drawPixel(cx - 3, cy - 11, px, bodyMain, 6, 7)
            drawPixel(cx - 4, cy - 9, px, bodyMain, 8, 4)
            drawPixel(cx - 2, cy - 13, px, accentGold, 4, 1) // radiant crown halo
            drawCuteFace(cx, cy - 8, px, eyeColor, cheekColor, meditatingEyes || lowVitality)
        }

        EvolutionStage.RADIANT_STAR -> {
            // Celestial golden star sprite with Lotus Crown
            drawPixel(cx - 1, cy - 14, px, Color(0xFFFDE68A), 2, 2) // top point
            drawPixel(cx - 2, cy - 12, px, accentGold, 4, 2)
            drawPixel(cx - 6, cy - 9, px, accentGold, 12, 3) // star arms
            drawPixel(cx - 4, cy - 10, px, bodyMain, 8, 7) // luminous core
            drawPixel(cx - 5, cy - 3, px, saffron, 3, 2) // left star foot
            drawPixel(cx + 2, cy - 3, px, saffron, 3, 2) // right star foot
            drawCuteFace(cx, cy - 7, px, eyeColor, cheekColor, meditatingEyes || lowVitality)
        }
    }

    // Sleepy Zzz indicator if dusty / low vitality
    if (lowVitality && action == CompanionActionState.IDLE) {
        val zLift = (sparklePhase * 2f).toInt()
        drawPixel(cx + 6, cy - 11 - zLift, px, Color(0xFFE2E8F0), 2, 1)
        drawPixel(cx + 8, cy - 13 - zLift, px, Color(0xFFE2E8F0).copy(alpha = 0.7f), 2, 1)
    }
}

private fun DrawScope.drawCuteFace(
    cx: Int,
    eyeY: Int,
    px: Float,
    eyeColor: Color,
    cheekColor: Color,
    closedPeaceful: Boolean
) {
    if (closedPeaceful) {
        drawPixel(cx - 2, eyeY, px, eyeColor, 2, 1)
        drawPixel(cx + 1, eyeY, px, eyeColor, 2, 1)
    } else {
        drawPixel(cx - 2, eyeY, px, eyeColor, 1, 2)
        drawPixel(cx + 1, eyeY, px, eyeColor, 1, 2)
    }
    // Rosy cheeks
    drawPixel(cx - 3, eyeY + 1, px, cheekColor.copy(alpha = 0.65f), 1, 1)
    drawPixel(cx + 2, eyeY + 1, px, cheekColor.copy(alpha = 0.65f), 1, 1)
    // Gentle smile
    drawPixel(cx - 1, eyeY + 2, px, eyeColor, 2, 1)
}

private fun DrawScope.drawActionEffects(
    action: CompanionActionState,
    breathPhase: Float,
    sparklePhase: Float
) {
    val px = size.width / 48f
    val gridH = (size.height / px).toInt()
    val cx = 24
    val cy = (gridH * 0.62f).toInt()

    when (action) {
        CompanionActionState.WATER_SPLASH -> {
            val dropOffset = (sparklePhase * 3f).toInt()
            val drops = listOf(-8 to -6, -6 to -10, 6 to -9, 8 to -5, -10 to -2, 10 to -2)
            drops.forEachIndexed { i, (dx, dy) ->
                val y = cy + dy + if (i % 2 == 0) dropOffset else -dropOffset
                drawPixel(cx + dx, y, px, PsychicSky, 2, 2)
                drawPixel(cx + dx, y, px, Color.White.copy(alpha = 0.85f), 1, 1)
            }
        }

        CompanionActionState.EATING_SATTVIKA -> {
            // Vibrant Sattvika fruit & grain bowl right next to companion
            val bx = cx + 7
            val by = cy + 2
            drawPixel(bx, by, px, Color(0xFF92400E), 6, 2) // wooden bowl
            drawPixel(bx + 1, by + 2, px, Color(0xFF78350F), 4, 1)
            drawPixel(bx + 1, by - 1, px, Color(0xFFFDE68A), 4, 1) // golden grain
            drawPixel(bx + 2, by - 2, px, PhysicalEmerald, 1, 1) // green leaf
            drawPixel(bx + 3, by - 2, px, Color(0xFFF43F5E), 1, 1) // fresh fruit
            // Happy sparkle above bowl
            drawPixel(bx + 2, by - 4 - (sparklePhase * 2).toInt(), px, MarigoldGold, 1, 1)
        }

        CompanionActionState.UPAVASA_STILLNESS -> {
            // Concentric serene moon aura rings
            val ringRadius = px * (10f + sparklePhase * 3f)
            drawCircle(
                color = UpavasaGlow.copy(alpha = 0.35f * (1f - sparklePhase * 0.4f)),
                radius = ringRadius,
                center = Offset(cx * px, (cy - 4) * px),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = px * 0.6f)
            )
            drawPixel(cx - 1, cy - 15, px, Color(0xFFE0E7FF), 2, 2)
        }

        CompanionActionState.LOTUS_MEDITATION -> {
            // Rising golden prana motes
            val motes = listOf(-7 to -2, 7 to -3, -5 to -9, 5 to -10, 0 to -14)
            motes.forEachIndexed { idx, (mx, my) ->
                val rise = ((sparklePhase * 4f) + (idx % 2)).toInt()
                drawPixel(cx + mx, cy + my - rise, px, Color(0xFFFDE68A), 1, 1)
            }
        }

        CompanionActionState.KIIRTANA_DANCE -> {
            // Musical notes & radiant sparkles
            val bounce = (sin(breathPhase * 2f) * 2f).toInt()
            drawPixel(cx - 10, cy - 8 + bounce, px, Color(0xFFFDE68A), 1, 3)
            drawPixel(cx - 11, cy - 6 + bounce, px, SunriseSaffron, 2, 1)
            drawPixel(cx + 10, cy - 10 - bounce, px, Color(0xFFF472B6), 1, 3)
            drawPixel(cx + 9, cy - 8 - bounce, px, SpiritualAmethyst, 2, 1)
            drawPixel(cx - 6, cy - 13, px, Color.White, 1, 1)
            drawPixel(cx + 6, cy - 14, px, MarigoldGold, 1, 1)
        }

        CompanionActionState.DHARMACAKRA_HARMONY -> {
            // Ring of harmonizing spiritual sparks around companion
            for (i in 0 until 6) {
                val angle = (breathPhase + i * (PI.toFloat() / 3f))
                val ox = (cos(angle) * 11f).toInt()
                val oy = (sin(angle) * 5f).toInt()
                drawPixel(cx + ox, cy - 4 + oy, px, MarigoldGold, 2, 2)
                drawPixel(cx + ox, cy - 4 + oy, px, Color.White, 1, 1)
            }
        }

        CompanionActionState.EGG_HATCHING -> {
            // Golden sunburst rays
            val rays = listOf(-8 to -10, 8 to -10, -10 to -4, 10 to -4, 0 to -15)
            rays.forEach { (rx, ry) ->
                drawPixel(cx + rx, cy + ry, px, Color(0xFFFDE68A).copy(alpha = 0.6f + 0.4f * sparklePhase), 2, 2)
            }
        }

        else -> Unit
    }
}

private fun DrawScope.drawSubtlePixelScanlines() {
    var y = 0f
    while (y < size.height) {
        drawLine(
            color = Color.Black.copy(alpha = 0.045f),
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 1f
        )
        y += 6f
    }
}
