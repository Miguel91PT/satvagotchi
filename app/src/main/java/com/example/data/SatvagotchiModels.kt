package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class EvolutionStage(
    val title: String,
    val radiusRangeLabel: String,
    val description: String
) {
    COSMIC_EGG(
        title = "Cosmic Egg",
        radiusRangeLabel = "Radius 86–100",
        description = "A luminous seed of potential awakening to the rhythm of the 16 Points."
    ),
    SPARK(
        title = "Spark",
        radiusRangeLabel = "Radius 66–85",
        description = "First sparks of Samkalpa and daily discipline illuminating the garden."
    ),
    SEEKER(
        title = "Seeker",
        radiusRangeLabel = "Radius 41–65",
        description = "Steadily churning the mind through Sadhana, service, and Sattvika living."
    ),
    GLOWING_LOTUS(
        title = "Glowing Lotus",
        radiusRangeLabel = "Radius 16–40",
        description = "Petals unfolding in balanced Annamaya, Manomaya, and Atman harmony."
    ),
    RADIANT_STAR(
        title = "Radiant Star",
        radiusRangeLabel = "Radius 0–15",
        description = "Approaching nuclear perfection beside the glowing Cosmic Nucleus."
    );

    companion object {
        fun fromRadius(radius: Int): EvolutionStage = when {
            radius >= 86 -> COSMIC_EGG
            radius >= 66 -> SPARK
            radius >= 41 -> SEEKER
            radius >= 16 -> GLOWING_LOTUS
            else -> RADIANT_STAR
        }
    }
}

enum class CompanionActionState {
    IDLE,
    WATER_SPLASH,
    EATING_SATTVIKA,
    UPAVASA_STILLNESS,
    LOTUS_MEDITATION,
    KIIRTANA_DANCE,
    DHARMACAKRA_HARMONY,
    STARDUST_REBIRTH,
    EGG_HATCHING
}

@Keep
@IgnoreExtraProperties
data class CompanionProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val companionName: String = "Jyoti",
    val includeMalePoints: Boolean = false,
    val includePurnimaAmavasya: Boolean = false,
    val onboardingCompleted: Boolean = false,
    val physicalVitality: Int = 72,
    val psychicVitality: Int = 72,
    val spiritualVitality: Int = 72,
    val orbitalRadius: Int = 85,
    val dayStartPhysical: Int = 72,
    val dayStartPsychic: Int = 72,
    val dayStartSpiritual: Int = 72,
    val dayStartOrbitalRadius: Int = 85,
    val dayStartSadhanas: Int = 0,
    val incarnationNumber: Int = 1,
    val daysLivedInCurrentLife: Int = 1,
    val closestRadiusInCurrentLife: Int = 85,
    val sadhanasInCurrentLife: Int = 0,
    val currentStreak: Int = 0,
    val lotusCrowns: Int = 0,
    val rebirthPending: Boolean = false,
    val muktiPending: Boolean = false,
    val lastActiveDayKey: String = SadhanaClock.currentSadhanaDayKey(),
    val samkalpaDone: Boolean = false,
    val waterHygieneDone: Boolean = false,
    val vyapakaSlots: List<String> = emptyList(),
    val fullBathDone: Boolean = false,
    val sentientFoodDone: Boolean = false,
    val fastingModeActive: Boolean = false,
    val morningSadhanaDone: Boolean = false,
    val eveningSadhanaDone: Boolean = false,
    val csdkConductDone: Boolean = false,
    val csdkSeminarDone: Boolean = false,
    val csdkDutyDone: Boolean = false,
    val csdkKiirtanaDone: Boolean = false,
    val weeklyDharmacakraWeekKey: String = "",
    val dharmacakraToday: Boolean = false,
    val chimesEnabled: Boolean = true,
    val remindersEnabled: Boolean = false,
    val morningReminderHour: Int = 5,
    val morningReminderMinute: Int = 30,
    val eveningReminderHour: Int = 18,
    val eveningReminderMinute: Int = 30,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val evolutionStage: EvolutionStage
        get() = EvolutionStage.fromRadius(orbitalRadius)

    val averageVitality: Int
        get() = ((physicalVitality + psychicVitality + spiritualVitality) / 3).coerceIn(0, 100)

    val lowVitalityInertia: Boolean
        get() = averageVitality < 35

    fun attendedDharmacakraThisWeek(currentIsoWeekKey: String = SadhanaClock.currentIsoWeekKey()): Boolean =
        weeklyDharmacakraWeekKey == currentIsoWeekKey

    fun dailyCompletedCount(): Int {
        var count = 0
        if (samkalpaDone) count++
        if (waterHygieneDone) count++
        if (vyapakaSlots.isNotEmpty()) count++
        if (fullBathDone) count++
        if (fastingModeActive || sentientFoodDone) count++
        if (morningSadhanaDone) count++
        if (eveningSadhanaDone) count++
        if (csdkConductDone) count++
        if (csdkSeminarDone) count++
        if (csdkDutyDone) count++
        if (csdkKiirtanaDone) count++
        if (dharmacakraToday) count++
        return count
    }

    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "companionName" to companionName.trim().take(30).ifEmpty { "Jyoti" },
        "includeMalePoints" to includeMalePoints,
        "includePurnimaAmavasya" to includePurnimaAmavasya,
        "onboardingCompleted" to onboardingCompleted,
        "physicalVitality" to physicalVitality.coerceIn(0, 100),
        "psychicVitality" to psychicVitality.coerceIn(0, 100),
        "spiritualVitality" to spiritualVitality.coerceIn(0, 100),
        "orbitalRadius" to orbitalRadius.coerceIn(0, 100),
        "dayStartPhysical" to dayStartPhysical.coerceIn(0, 100),
        "dayStartPsychic" to dayStartPsychic.coerceIn(0, 100),
        "dayStartSpiritual" to dayStartSpiritual.coerceIn(0, 100),
        "dayStartOrbitalRadius" to dayStartOrbitalRadius.coerceIn(0, 100),
        "dayStartSadhanas" to dayStartSadhanas.coerceIn(0, 100000),
        "incarnationNumber" to incarnationNumber.coerceIn(1, 10000),
        "daysLivedInCurrentLife" to daysLivedInCurrentLife.coerceIn(0, 100000),
        "closestRadiusInCurrentLife" to closestRadiusInCurrentLife.coerceIn(0, 100),
        "sadhanasInCurrentLife" to sadhanasInCurrentLife.coerceIn(0, 100000),
        "currentStreak" to currentStreak.coerceIn(0, 100000),
        "lotusCrowns" to lotusCrowns.coerceIn(0, 10000),
        "rebirthPending" to rebirthPending,
        "muktiPending" to muktiPending,
        "lastActiveDayKey" to lastActiveDayKey.take(10),
        "samkalpaDone" to samkalpaDone,
        "waterHygieneDone" to waterHygieneDone,
        "vyapakaSlots" to vyapakaSlots.distinct().take(4),
        "fullBathDone" to fullBathDone,
        "sentientFoodDone" to sentientFoodDone,
        "fastingModeActive" to fastingModeActive,
        "morningSadhanaDone" to morningSadhanaDone,
        "eveningSadhanaDone" to eveningSadhanaDone,
        "csdkConductDone" to csdkConductDone,
        "csdkSeminarDone" to csdkSeminarDone,
        "csdkDutyDone" to csdkDutyDone,
        "csdkKiirtanaDone" to csdkKiirtanaDone,
        "weeklyDharmacakraWeekKey" to weeklyDharmacakraWeekKey.take(16),
        "dharmacakraToday" to dharmacakraToday,
        "chimesEnabled" to chimesEnabled,
        "remindersEnabled" to remindersEnabled,
        "morningReminderHour" to morningReminderHour.coerceIn(0, 23),
        "morningReminderMinute" to morningReminderMinute.coerceIn(0, 59),
        "eveningReminderHour" to eveningReminderHour.coerceIn(0, 23),
        "eveningReminderMinute" to eveningReminderMinute.coerceIn(0, 59),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toPracticeUpdateMap(): Map<String, Any> = mapOf(
        "physicalVitality" to physicalVitality.coerceIn(0, 100),
        "psychicVitality" to psychicVitality.coerceIn(0, 100),
        "spiritualVitality" to spiritualVitality.coerceIn(0, 100),
        "orbitalRadius" to orbitalRadius.coerceIn(0, 100),
        "dayStartPhysical" to dayStartPhysical.coerceIn(0, 100),
        "dayStartPsychic" to dayStartPsychic.coerceIn(0, 100),
        "dayStartSpiritual" to dayStartSpiritual.coerceIn(0, 100),
        "dayStartOrbitalRadius" to dayStartOrbitalRadius.coerceIn(0, 100),
        "dayStartSadhanas" to dayStartSadhanas.coerceIn(0, 100000),
        "incarnationNumber" to incarnationNumber.coerceIn(1, 10000),
        "daysLivedInCurrentLife" to daysLivedInCurrentLife.coerceIn(0, 100000),
        "closestRadiusInCurrentLife" to closestRadiusInCurrentLife.coerceIn(0, 100),
        "sadhanasInCurrentLife" to sadhanasInCurrentLife.coerceIn(0, 100000),
        "currentStreak" to currentStreak.coerceIn(0, 100000),
        "lotusCrowns" to lotusCrowns.coerceIn(0, 10000),
        "rebirthPending" to rebirthPending,
        "muktiPending" to muktiPending,
        "lastActiveDayKey" to lastActiveDayKey.take(10),
        "samkalpaDone" to samkalpaDone,
        "waterHygieneDone" to waterHygieneDone,
        "vyapakaSlots" to vyapakaSlots.distinct().take(4),
        "fullBathDone" to fullBathDone,
        "sentientFoodDone" to sentientFoodDone,
        "fastingModeActive" to fastingModeActive,
        "morningSadhanaDone" to morningSadhanaDone,
        "eveningSadhanaDone" to eveningSadhanaDone,
        "csdkConductDone" to csdkConductDone,
        "csdkSeminarDone" to csdkSeminarDone,
        "csdkDutyDone" to csdkDutyDone,
        "csdkKiirtanaDone" to csdkKiirtanaDone,
        "weeklyDharmacakraWeekKey" to weeklyDharmacakraWeekKey.take(16),
        "dharmacakraToday" to dharmacakraToday,
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toSettingsUpdateMap(): Map<String, Any> = mapOf(
        "companionName" to companionName.trim().take(30).ifEmpty { "Jyoti" },
        "includeMalePoints" to includeMalePoints,
        "includePurnimaAmavasya" to includePurnimaAmavasya,
        "onboardingCompleted" to onboardingCompleted,
        "chimesEnabled" to chimesEnabled,
        "remindersEnabled" to remindersEnabled,
        "morningReminderHour" to morningReminderHour.coerceIn(0, 23),
        "morningReminderMinute" to morningReminderMinute.coerceIn(0, 59),
        "eveningReminderHour" to eveningReminderHour.coerceIn(0, 23),
        "eveningReminderMinute" to eveningReminderMinute.coerceIn(0, 59),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class PastLifeRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val incarnationNumber: Int = 1,
    val companionName: String = "Jyoti",
    val daysLived: Int = 1,
    val closestRadiusReached: Int = 85,
    val totalSadhanas: Int = 0,
    val outcome: String = OUTCOME_REBIRTH,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    companion object {
        const val OUTCOME_REBIRTH = "rebirth"
        const val OUTCOME_COSMIC_MERGER = "cosmic_merger"
    }

    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "incarnationNumber" to incarnationNumber.coerceIn(1, 10000),
        "companionName" to companionName.trim().take(30).ifEmpty { "Jyoti" },
        "daysLived" to daysLived.coerceIn(0, 100000),
        "closestRadiusReached" to closestRadiusReached.coerceIn(0, 100),
        "totalSadhanas" to totalSadhanas.coerceIn(0, 100000),
        "outcome" to if (outcome == OUTCOME_COSMIC_MERGER) OUTCOME_COSMIC_MERGER else OUTCOME_REBIRTH,
        "createdAt" to FieldValue.serverTimestamp()
    )
}

/**
 * Pure domain calculation engine implementing:
 * 1) Idempotent Clean Undo / Anti-Farming daily progression math from day-start baselines
 * 2) 4:00 AM Brahma Muhurta rollover with tuned -18 vitality per completely missed day
 *    (5-6 missed days -> Rebirth) and gentle partial-effort protection
 * 3) Rebirth and Cosmic Merger (Mukti) lifecycle resets
 */
object SatvagotchiEngine {
    const val MISSED_DAY_VITALITY_DECAY = 18
    const val PARTIAL_DAY_VITALITY_DECAY = 5
    const val MISSED_DAY_RADIUS_DRIFT = 5

    /**
     * Recomputes today's vitality meters, orbital radius, and sadhana count purely from dayStart*
     * baselines + today's checked set. Toggling any item OFF reverses its exact bonus with zero farming.
     */
    fun recalculateToday(profile: CompanionProfile): CompanionProfile {
        var physDelta = 0
        var psyDelta = 0
        var spirDelta = 0
        var radiusReduction = 0
        var todaySadhanas = 0

        if (profile.waterHygieneDone) {
            physDelta += 5
            radiusReduction += 1
        }
        val vyapakaCount = profile.vyapakaSlots.distinct().size.coerceIn(0, 4)
        physDelta += vyapakaCount * 4
        spirDelta += vyapakaCount * 1
        radiusReduction += vyapakaCount * 1

        if (profile.fullBathDone) {
            physDelta += 6
            radiusReduction += 1
        }
        if (profile.fastingModeActive) {
            // Upavasa replaces Point 7 meal and awards serene psychic & spiritual vitality
            physDelta += 5
            psyDelta += 8
            spirDelta += 10
            radiusReduction += 4
        } else if (profile.sentientFoodDone) {
            physDelta += 7
            psyDelta += 3
            radiusReduction += 2
        }

        if (profile.morningSadhanaDone) {
            spirDelta += 11
            psyDelta += 3
            radiusReduction += 3
            todaySadhanas += 1
        }
        if (profile.eveningSadhanaDone) {
            spirDelta += 11
            psyDelta += 3
            radiusReduction += 3
            todaySadhanas += 1
        }

        if (profile.samkalpaDone) {
            psyDelta += 10
            spirDelta += 4
            radiusReduction += 2
        }

        if (profile.csdkConductDone) {
            psyDelta += 5
            radiusReduction += 1
        }
        if (profile.csdkSeminarDone) {
            psyDelta += 5
            radiusReduction += 1
        }
        if (profile.csdkDutyDone) {
            psyDelta += 5
            spirDelta += 2
            radiusReduction += 1
        }
        if (profile.csdkKiirtanaDone) {
            spirDelta += 9
            psyDelta += 4
            radiusReduction += 3
        }

        if (profile.dharmacakraToday) {
            spirDelta += 12
            psyDelta += 6
            radiusReduction += 6
        }

        val newPhysical = (profile.dayStartPhysical + physDelta).coerceIn(0, 100)
        val newPsychic = (profile.dayStartPsychic + psyDelta).coerceIn(0, 100)
        val newSpiritual = (profile.dayStartSpiritual + spirDelta).coerceIn(0, 100)
        val newRadius = (profile.dayStartOrbitalRadius - radiusReduction).coerceIn(0, 100)
        val newSadhanas = (profile.dayStartSadhanas + todaySadhanas).coerceAtLeast(0)
        val newClosest = minOf(profile.closestRadiusInCurrentLife, newRadius)
        val reachedMukti = newRadius == 0 && !profile.rebirthPending

        return profile.copy(
            physicalVitality = newPhysical,
            psychicVitality = newPsychic,
            spiritualVitality = newSpiritual,
            orbitalRadius = newRadius,
            sadhanasInCurrentLife = newSadhanas,
            closestRadiusInCurrentLife = newClosest,
            muktiPending = profile.muktiPending || reachedMukti
        )
    }

    /**
     * Applies 4:00 AM Brahma Muhurta rollover across any elapsed days.
     * - Partial check-ins on the last active day soften decay rather than punishing effort.
     * - Each completely missed day applies -18 vitality across all 3 meters (~5-6 missed days to Rebirth).
     * - Weekly Dharmacakra (ISO Mon-Sun week) never breaks daily streaks mid-week.
     */
    fun applyBrahmaMuhurtaRollover(
        profile: CompanionProfile,
        todayKey: String = SadhanaClock.currentSadhanaDayKey()
    ): CompanionProfile {
        val elapsed = SadhanaClock.daysBetweenDayKeys(profile.lastActiveDayKey, todayKey)
        if (elapsed <= 0L) return profile

        val completedLastDay = profile.dailyCompletedCount()
        val gapMissedDays = (elapsed - 1L).coerceAtLeast(0L).toInt()

        val lastDayDecay = when {
            completedLastDay == 0 -> MISSED_DAY_VITALITY_DECAY
            completedLastDay <= 2 -> PARTIAL_DAY_VITALITY_DECAY
            else -> 0
        }
        val totalDecay = lastDayDecay + (gapMissedDays * MISSED_DAY_VITALITY_DECAY)
        val missedDaysForDrift = (if (completedLastDay == 0) 1 else 0) + gapMissedDays
        val totalRadiusDrift = missedDaysForDrift * MISSED_DAY_RADIUS_DRIFT

        val nextPhysical = (profile.physicalVitality - totalDecay).coerceIn(0, 100)
        val nextPsychic = (profile.psychicVitality - totalDecay).coerceIn(0, 100)
        val nextSpiritual = (profile.spiritualVitality - totalDecay).coerceIn(0, 100)
        val nextRadius = (profile.orbitalRadius + totalRadiusDrift).coerceIn(0, 100)

        val nextStreak = when {
            elapsed == 1L && completedLastDay >= 1 -> profile.currentStreak + 1
            else -> 0
        }

        val triggeredRebirth = nextPhysical == 0 && nextPsychic == 0 && nextSpiritual == 0

        return profile.copy(
            physicalVitality = nextPhysical,
            psychicVitality = nextPsychic,
            spiritualVitality = nextSpiritual,
            orbitalRadius = nextRadius,
            dayStartPhysical = nextPhysical,
            dayStartPsychic = nextPsychic,
            dayStartSpiritual = nextSpiritual,
            dayStartOrbitalRadius = nextRadius,
            dayStartSadhanas = profile.sadhanasInCurrentLife,
            daysLivedInCurrentLife = (profile.daysLivedInCurrentLife + elapsed.toInt()).coerceAtMost(100000),
            currentStreak = nextStreak,
            rebirthPending = profile.rebirthPending || triggeredRebirth,
            lastActiveDayKey = todayKey,
            samkalpaDone = false,
            waterHygieneDone = false,
            vyapakaSlots = emptyList(),
            fullBathDone = false,
            sentientFoodDone = false,
            fastingModeActive = false,
            morningSadhanaDone = false,
            eveningSadhanaDone = false,
            csdkConductDone = false,
            csdkSeminarDone = false,
            csdkDutyDone = false,
            csdkKiirtanaDone = false,
            dharmacakraToday = false
        )
    }

    fun prepareNewLifeAfterRebirth(
        profile: CompanionProfile,
        todayKey: String = SadhanaClock.currentSadhanaDayKey()
    ): Pair<CompanionProfile, PastLifeRecord> {
        val archived = PastLifeRecord(
            userId = profile.userId,
            incarnationNumber = profile.incarnationNumber,
            companionName = profile.companionName,
            daysLived = profile.daysLivedInCurrentLife.coerceAtLeast(1),
            closestRadiusReached = profile.closestRadiusInCurrentLife,
            totalSadhanas = profile.sadhanasInCurrentLife,
            outcome = PastLifeRecord.OUTCOME_REBIRTH
        )
        val fresh = profile.copy(
            physicalVitality = 75,
            psychicVitality = 75,
            spiritualVitality = 75,
            orbitalRadius = 92,
            dayStartPhysical = 75,
            dayStartPsychic = 75,
            dayStartSpiritual = 75,
            dayStartOrbitalRadius = 92,
            dayStartSadhanas = 0,
            incarnationNumber = (profile.incarnationNumber + 1).coerceAtMost(10000),
            daysLivedInCurrentLife = 1,
            closestRadiusInCurrentLife = 92,
            sadhanasInCurrentLife = 0,
            currentStreak = 0,
            rebirthPending = false,
            muktiPending = false,
            lastActiveDayKey = todayKey,
            samkalpaDone = false,
            waterHygieneDone = false,
            vyapakaSlots = emptyList(),
            fullBathDone = false,
            sentientFoodDone = false,
            fastingModeActive = false,
            morningSadhanaDone = false,
            eveningSadhanaDone = false,
            csdkConductDone = false,
            csdkSeminarDone = false,
            csdkDutyDone = false,
            csdkKiirtanaDone = false,
            dharmacakraToday = false
        )
        return fresh to archived
    }

    fun prepareSadvipraCycleAfterMukti(
        profile: CompanionProfile,
        todayKey: String = SadhanaClock.currentSadhanaDayKey()
    ): Pair<CompanionProfile, PastLifeRecord> {
        val archived = PastLifeRecord(
            userId = profile.userId,
            incarnationNumber = profile.incarnationNumber,
            companionName = profile.companionName,
            daysLived = profile.daysLivedInCurrentLife.coerceAtLeast(1),
            closestRadiusReached = 0,
            totalSadhanas = profile.sadhanasInCurrentLife,
            outcome = PastLifeRecord.OUTCOME_COSMIC_MERGER
        )
        val fresh = profile.copy(
            physicalVitality = 85,
            psychicVitality = 85,
            spiritualVitality = 85,
            orbitalRadius = 85,
            dayStartPhysical = 85,
            dayStartPsychic = 85,
            dayStartSpiritual = 85,
            dayStartOrbitalRadius = 85,
            dayStartSadhanas = 0,
            incarnationNumber = (profile.incarnationNumber + 1).coerceAtMost(10000),
            daysLivedInCurrentLife = 1,
            closestRadiusInCurrentLife = 85,
            sadhanasInCurrentLife = 0,
            lotusCrowns = (profile.lotusCrowns + 1).coerceAtMost(10000),
            rebirthPending = false,
            muktiPending = false,
            lastActiveDayKey = todayKey,
            samkalpaDone = false,
            waterHygieneDone = false,
            vyapakaSlots = emptyList(),
            fullBathDone = false,
            sentientFoodDone = false,
            fastingModeActive = false,
            morningSadhanaDone = false,
            eveningSadhanaDone = false,
            csdkConductDone = false,
            csdkSeminarDone = false,
            csdkDutyDone = false,
            csdkKiirtanaDone = false,
            dharmacakraToday = false
        )
        return fresh to archived
    }
}
