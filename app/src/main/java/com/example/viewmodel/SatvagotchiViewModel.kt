package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.ChimeSynthesizer
import com.example.audio.ChimeTone
import com.example.data.BabaQuote
import com.example.data.CompanionActionState
import com.example.data.CompanionProfile
import com.example.data.PastLifeRecord
import com.example.data.QuoteCategory
import com.example.data.QuotesBank
import com.example.data.SadhanaClock
import com.example.data.SatvagotchiEngine
import com.example.data.SatvagotchiRepository
import com.example.data.SkyPhase
import com.example.reminders.ReminderPreferences
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ProfileUiState {
    data object Loading : ProfileUiState
    data object NeedsOnboarding : ProfileUiState
    data class Ready(val profile: CompanionProfile) : ProfileUiState
    data class Error(val message: String) : ProfileUiState
}

data class CompanionTransientState(
    val actionState: CompanionActionState = CompanionActionState.IDLE,
    val speechBubbleText: String? = null,
    val speechBubbleSource: String? = null,
    val bannerQuoteIndex: Int = 0,
    val skyPhase: SkyPhase = SadhanaClock.currentSkyPhase(),
    val statusMessage: String? = null
)

class SatvagotchiViewModel(
    private val repository: SatvagotchiRepository,
    private val currentUserId: String,
    private val onSyncReminders: (ReminderPreferences) -> Unit
) : ViewModel() {

    private val _transient = MutableStateFlow(
        CompanionTransientState(
            bannerQuoteIndex = (System.currentTimeMillis() / 86_400_000L).toInt().mod(QuotesBank.allQuotes.size),
            skyPhase = SadhanaClock.currentSkyPhase()
        )
    )
    val transient: StateFlow<CompanionTransientState> = _transient.asStateFlow()

    private var animationResetJob: Job? = null
    private var speechClearJob: Job? = null
    private var lastRolloverCheckedDay: String? = null
    private var lastSyncedReminderPrefs: ReminderPreferences? = null

    val profileState: StateFlow<ProfileUiState> = repository.observeProfile(currentUserId)
        .map { profile ->
            when {
                profile == null -> ProfileUiState.NeedsOnboarding
                !profile.onboardingCompleted -> ProfileUiState.NeedsOnboarding
                else -> {
                    syncRemindersIfChanged(profile)
                    checkAndApplyRolloverIfNeeded(profile)
                    ProfileUiState.Ready(profile)
                }
            }
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing profile", rootError)
            emit(ProfileUiState.Error(rootError.localizedMessage ?: "Unable to load Satvagotchi profile"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = ProfileUiState.Loading
        )

    val pastLives: StateFlow<List<PastLifeRecord>> = repository.observePastLives(currentUserId)
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Error observing past lives", firestoreError ?: error)
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    val currentBannerQuote: BabaQuote
        get() = QuotesBank.allQuotes[_transient.value.bannerQuoteIndex % QuotesBank.allQuotes.size]

    private fun currentReadyProfile(): CompanionProfile? =
        (profileState.value as? ProfileUiState.Ready)?.profile

    private fun syncRemindersIfChanged(profile: CompanionProfile) {
        val prefs = ReminderPreferences(
            enabled = profile.remindersEnabled,
            morningHour = profile.morningReminderHour,
            morningMinute = profile.morningReminderMinute,
            eveningHour = profile.eveningReminderHour,
            eveningMinute = profile.eveningReminderMinute,
            companionName = profile.companionName
        )
        if (prefs != lastSyncedReminderPrefs) {
            lastSyncedReminderPrefs = prefs
            onSyncReminders(prefs)
        }
    }

    private fun checkAndApplyRolloverIfNeeded(profile: CompanionProfile) {
        val todayKey = SadhanaClock.currentSadhanaDayKey()
        if (profile.lastActiveDayKey == todayKey || lastRolloverCheckedDay == todayKey) return
        val rolled = SatvagotchiEngine.applyBrahmaMuhurtaRollover(profile, todayKey)
        if (rolled != profile) {
            lastRolloverCheckedDay = todayKey
            repository.updatePracticeState(currentUserId, rolled)
            if (rolled.rebirthPending) {
                triggerTransientEffect(
                    action = CompanionActionState.STARDUST_REBIRTH,
                    quote = QuotesBank.rebirthFeaturedQuote,
                    chimeTone = ChimeTone.REBIRTH_STARS,
                    chimesEnabled = rolled.chimesEnabled,
                    durationMs = 5000L
                )
            }
        }
    }

    fun onAppResumed() {
        _transient.value = _transient.value.copy(skyPhase = SadhanaClock.currentSkyPhase())
        currentReadyProfile()?.let { profile ->
            checkAndApplyRolloverIfNeeded(profile)
            syncRemindersIfChanged(profile)
        }
    }

    fun completeOnboarding(
        companionName: String,
        includeMalePoints: Boolean,
        includePurnimaAmavasya: Boolean
    ) {
        val trimmedName = companionName.trim().take(30).ifEmpty { "Jyoti" }
        val todayKey = SadhanaClock.currentSadhanaDayKey()
        val initial = CompanionProfile(
            userId = currentUserId,
            companionName = trimmedName,
            includeMalePoints = includeMalePoints,
            includePurnimaAmavasya = includePurnimaAmavasya,
            onboardingCompleted = true,
            lastActiveDayKey = todayKey
        )
        val result = repository.createInitialProfile(currentUserId, initial)
        if (result.isSuccess) {
            triggerTransientEffect(
                action = CompanionActionState.EGG_HATCHING,
                quote = QuotesBank.randomForCategory(QuoteCategory.SIXTEEN_POINTS),
                chimeTone = ChimeTone.LOTUS_CHORD,
                chimesEnabled = true,
                durationMs = 3600L
            )
        } else {
            showStatus("Could not save profile: ${result.exceptionOrNull()?.localizedMessage ?: "try again"}")
        }
    }

    fun nextBannerQuote() {
        val next = QuotesBank.nextBannerQuote(_transient.value.bannerQuoteIndex)
        _transient.value = _transient.value.copy(bannerQuoteIndex = next)
        currentReadyProfile()?.let { ChimeSynthesizer.play(ChimeTone.SOFT_BELL, it.chimesEnabled) }
    }

    fun petCompanion() {
        val profile = currentReadyProfile() ?: return
        val quote = QuotesBank.randomForCategory(QuoteCategory.SERVICE_ENCOURAGEMENT)
        val action = if (profile.fastingModeActive) {
            CompanionActionState.UPAVASA_STILLNESS
        } else {
            CompanionActionState.KIIRTANA_DANCE
        }
        triggerTransientEffect(
            action = action,
            quote = quote,
            chimeTone = ChimeTone.SOFT_BELL,
            chimesEnabled = profile.chimesEnabled,
            durationMs = 2800L
        )
    }

    // --- Daily Check-in Toggles (100% Idempotent Clean Undo / Anti-Farming) ---

    fun toggleSamkalpa() {
        mutatePractice(
            transform = { it.copy(samkalpaDone = !it.samkalpaDone) },
            wasEnabled = { it.samkalpaDone },
            actionOnEnable = CompanionActionState.LOTUS_MEDITATION,
            quoteCategory = QuoteCategory.SAMKALPA,
            chimeTone = ChimeTone.LOTUS_CHORD
        )
    }

    fun toggleWaterHygiene() {
        mutatePractice(
            transform = { it.copy(waterHygieneDone = !it.waterHygieneDone) },
            wasEnabled = { it.waterHygieneDone },
            actionOnEnable = CompanionActionState.WATER_SPLASH,
            quoteCategory = QuoteCategory.FOOD_FASTING_HYGIENE,
            chimeTone = ChimeTone.WATER_DROP
        )
    }

    fun toggleVyapakaSlot(slotId: String) {
        mutatePractice(
            transform = { profile ->
                val current = profile.vyapakaSlots.toMutableList()
                if (current.contains(slotId)) current.remove(slotId) else current.add(slotId)
                profile.copy(vyapakaSlots = current.distinct().take(4))
            },
            wasEnabled = { it.vyapakaSlots.contains(slotId) },
            actionOnEnable = CompanionActionState.WATER_SPLASH,
            quoteCategory = QuoteCategory.FOOD_FASTING_HYGIENE,
            chimeTone = ChimeTone.WATER_DROP
        )
    }

    fun toggleFullBath() {
        mutatePractice(
            transform = { it.copy(fullBathDone = !it.fullBathDone) },
            wasEnabled = { it.fullBathDone },
            actionOnEnable = CompanionActionState.WATER_SPLASH,
            quoteCategory = QuoteCategory.FOOD_FASTING_HYGIENE,
            chimeTone = ChimeTone.WATER_DROP
        )
    }

    fun toggleSentientFood() {
        val current = currentReadyProfile() ?: return
        if (current.fastingModeActive) {
            showStatus("Upavasa Mode is active today — digestive energy is dedicated to Sadhana.")
            return
        }
        mutatePractice(
            transform = { it.copy(sentientFoodDone = !it.sentientFoodDone) },
            wasEnabled = { it.sentientFoodDone },
            actionOnEnable = CompanionActionState.EATING_SATTVIKA,
            quoteCategory = QuoteCategory.FOOD_FASTING_HYGIENE,
            chimeTone = ChimeTone.SOFT_BELL
        )
    }

    fun toggleFastingMode() {
        mutatePractice(
            transform = { profile ->
                val nextFast = !profile.fastingModeActive
                profile.copy(
                    fastingModeActive = nextFast,
                    sentientFoodDone = if (nextFast) false else profile.sentientFoodDone
                )
            },
            wasEnabled = { it.fastingModeActive },
            actionOnEnable = CompanionActionState.UPAVASA_STILLNESS,
            quoteCategory = QuoteCategory.FOOD_FASTING_HYGIENE,
            chimeTone = ChimeTone.LOTUS_CHORD
        )
    }

    fun toggleMorningSadhana() {
        mutatePractice(
            transform = { it.copy(morningSadhanaDone = !it.morningSadhanaDone) },
            wasEnabled = { it.morningSadhanaDone },
            actionOnEnable = CompanionActionState.LOTUS_MEDITATION,
            quoteCategory = QuoteCategory.SADHANA_KIIRTANA,
            chimeTone = ChimeTone.LOTUS_CHORD
        )
    }

    fun toggleEveningSadhana() {
        mutatePractice(
            transform = { it.copy(eveningSadhanaDone = !it.eveningSadhanaDone) },
            wasEnabled = { it.eveningSadhanaDone },
            actionOnEnable = CompanionActionState.LOTUS_MEDITATION,
            quoteCategory = QuoteCategory.SADHANA_KIIRTANA,
            chimeTone = ChimeTone.LOTUS_CHORD
        )
    }

    fun toggleCsdkConduct() {
        mutatePractice(
            transform = { it.copy(csdkConductDone = !it.csdkConductDone) },
            wasEnabled = { it.csdkConductDone },
            actionOnEnable = CompanionActionState.IDLE,
            quoteCategory = QuoteCategory.SIXTEEN_POINTS,
            chimeTone = ChimeTone.SOFT_BELL
        )
    }

    fun toggleCsdkSeminar() {
        mutatePractice(
            transform = { it.copy(csdkSeminarDone = !it.csdkSeminarDone) },
            wasEnabled = { it.csdkSeminarDone },
            actionOnEnable = CompanionActionState.LOTUS_MEDITATION,
            quoteCategory = QuoteCategory.SIXTEEN_POINTS,
            chimeTone = ChimeTone.SOFT_BELL
        )
    }

    fun toggleCsdkDuty() {
        mutatePractice(
            transform = { it.copy(csdkDutyDone = !it.csdkDutyDone) },
            wasEnabled = { it.csdkDutyDone },
            actionOnEnable = CompanionActionState.IDLE,
            quoteCategory = QuoteCategory.SERVICE_ENCOURAGEMENT,
            chimeTone = ChimeTone.SOFT_BELL
        )
    }

    fun toggleCsdkKiirtana() {
        mutatePractice(
            transform = { it.copy(csdkKiirtanaDone = !it.csdkKiirtanaDone) },
            wasEnabled = { it.csdkKiirtanaDone },
            actionOnEnable = CompanionActionState.KIIRTANA_DANCE,
            quoteCategory = QuoteCategory.SADHANA_KIIRTANA,
            chimeTone = ChimeTone.KIIRTANA_SPARKLE
        )
    }

    fun toggleWeeklyDharmacakra() {
        val profile = currentReadyProfile() ?: return
        val currentWeek = SadhanaClock.currentIsoWeekKey()
        val alreadyThisWeek = profile.weeklyDharmacakraWeekKey == currentWeek

        if (alreadyThisWeek && !profile.dharmacakraToday) {
            showStatus("Weekly Dharmacakra already recorded for ISO week $currentWeek.")
            return
        }

        val updated = if (alreadyThisWeek && profile.dharmacakraToday) {
            // Clean same-day undo
            profile.copy(weeklyDharmacakraWeekKey = "", dharmacakraToday = false)
        } else {
            profile.copy(weeklyDharmacakraWeekKey = currentWeek, dharmacakraToday = true)
        }
        val recalculated = SatvagotchiEngine.recalculateToday(updated)
        val result = repository.updatePracticeState(currentUserId, recalculated)
        if (result.isSuccess && recalculated.dharmacakraToday) {
            triggerTransientEffect(
                action = CompanionActionState.DHARMACAKRA_HARMONY,
                quote = QuotesBank.randomForCategory(QuoteCategory.SADHANA_KIIRTANA),
                chimeTone = ChimeTone.KIIRTANA_SPARKLE,
                chimesEnabled = recalculated.chimesEnabled,
                durationMs = 4200L
            )
        }
    }

    private fun mutatePractice(
        transform: (CompanionProfile) -> CompanionProfile,
        wasEnabled: (CompanionProfile) -> Boolean,
        actionOnEnable: CompanionActionState,
        quoteCategory: QuoteCategory,
        chimeTone: ChimeTone
    ) {
        val current = currentReadyProfile() ?: return
        if (current.rebirthPending || current.muktiPending) return

        val flipped = transform(current)
        val recalculated = SatvagotchiEngine.recalculateToday(flipped)
        val result = repository.updatePracticeState(currentUserId, recalculated)
        if (result.isFailure) {
            showStatus("Sync paused: ${result.exceptionOrNull()?.localizedMessage ?: "retry later"}")
            return
        }

        val enabledNow = wasEnabled(recalculated)
        if (enabledNow) {
            val quote = QuotesBank.randomForCategory(quoteCategory)
            triggerTransientEffect(
                action = if (actionOnEnable == CompanionActionState.IDLE && recalculated.fastingModeActive) {
                    CompanionActionState.UPAVASA_STILLNESS
                } else {
                    actionOnEnable
                },
                quote = quote,
                chimeTone = chimeTone,
                chimesEnabled = recalculated.chimesEnabled,
                durationMs = 3600L
            )
        } else if (recalculated.fastingModeActive) {
            _transient.value = _transient.value.copy(actionState = CompanionActionState.UPAVASA_STILLNESS)
        }
    }

    // --- Rebirth & Cosmic Merger (Mukti) Transitions ---

    fun simulateRebirthDemo() {
        val profile = currentReadyProfile() ?: return
        val demoState = profile.copy(
            physicalVitality = 0,
            psychicVitality = 0,
            spiritualVitality = 0,
            rebirthPending = true
        )
        repository.updatePracticeState(currentUserId, demoState)
        triggerTransientEffect(
            action = CompanionActionState.STARDUST_REBIRTH,
            quote = QuotesBank.rebirthFeaturedQuote,
            chimeTone = ChimeTone.REBIRTH_STARS,
            chimesEnabled = profile.chimesEnabled,
            durationMs = 5000L
        )
    }

    fun confirmBeginNewLife() {
        val profile = currentReadyProfile() ?: return
        val (fresh, archived) = SatvagotchiEngine.prepareNewLifeAfterRebirth(profile)
        val result = repository.archiveLifeAndReset(currentUserId, fresh, archived)
        if (result.isSuccess) {
            triggerTransientEffect(
                action = CompanionActionState.EGG_HATCHING,
                quote = QuotesBank.randomForCategory(QuoteCategory.REBIRTH_JOURNEY),
                chimeTone = ChimeTone.LOTUS_CHORD,
                chimesEnabled = fresh.chimesEnabled,
                durationMs = 4200L
            )
            showStatus("Life #${fresh.incarnationNumber} has begun from the luminous Cosmic Egg.")
        } else {
            showStatus("Could not begin new life: ${result.exceptionOrNull()?.localizedMessage ?: "try again"}")
        }
    }

    fun confirmBeginSadvipraCycle() {
        val profile = currentReadyProfile() ?: return
        val (fresh, archived) = SatvagotchiEngine.prepareSadvipraCycleAfterMukti(profile)
        val result = repository.archiveLifeAndReset(currentUserId, fresh, archived)
        if (result.isSuccess) {
            triggerTransientEffect(
                action = CompanionActionState.EGG_HATCHING,
                quote = QuotesBank.randomForCategory(QuoteCategory.REBIRTH_JOURNEY),
                chimeTone = ChimeTone.KIIRTANA_SPARKLE,
                chimesEnabled = fresh.chimesEnabled,
                durationMs = 4200L
            )
            showStatus("Lotus Crown #${fresh.lotusCrowns} earned! Sadvipra Cycle #${fresh.incarnationNumber} begins.")
        } else {
            showStatus("Could not start new cycle: ${result.exceptionOrNull()?.localizedMessage ?: "try again"}")
        }
    }

    // --- Settings Updates ---

    fun updateCompanionName(newName: String) {
        val profile = currentReadyProfile() ?: return
        val cleaned = newName.trim().take(30)
        if (cleaned.isEmpty()) {
            showStatus("Companion name cannot be empty.")
            return
        }
        val updated = profile.copy(companionName = cleaned)
        repository.updateSettings(currentUserId, updated)
        syncRemindersIfChanged(updated)
        showStatus("Companion renamed to $cleaned.")
    }

    fun updateMalePointsEnabled(enabled: Boolean) {
        val profile = currentReadyProfile() ?: return
        repository.updateSettings(currentUserId, profile.copy(includeMalePoints = enabled))
    }

    fun updatePurnimaAmavasyaEnabled(enabled: Boolean) {
        val profile = currentReadyProfile() ?: return
        repository.updateSettings(currentUserId, profile.copy(includePurnimaAmavasya = enabled))
    }

    fun updateChimesEnabled(enabled: Boolean) {
        val profile = currentReadyProfile() ?: return
        repository.updateSettings(currentUserId, profile.copy(chimesEnabled = enabled))
        if (enabled) ChimeSynthesizer.play(ChimeTone.SOFT_BELL, true)
    }

    fun updateReminders(
        enabled: Boolean,
        morningHour: Int? = null,
        morningMinute: Int? = null,
        eveningHour: Int? = null,
        eveningMinute: Int? = null
    ) {
        val profile = currentReadyProfile() ?: return
        val updated = profile.copy(
            remindersEnabled = enabled,
            morningReminderHour = (morningHour ?: profile.morningReminderHour).coerceIn(0, 23),
            morningReminderMinute = (morningMinute ?: profile.morningReminderMinute).coerceIn(0, 59),
            eveningReminderHour = (eveningHour ?: profile.eveningReminderHour).coerceIn(0, 23),
            eveningReminderMinute = (eveningMinute ?: profile.eveningReminderMinute).coerceIn(0, 59)
        )
        repository.updateSettings(currentUserId, updated)
        syncRemindersIfChanged(updated)
        showStatus(
            if (enabled) "Daily Sadhana reminders scheduled (reboot-safe)."
            else "Daily Sadhana reminders turned off."
        )
    }

    fun clearStatusMessage() {
        _transient.value = _transient.value.copy(statusMessage = null)
    }

    private fun showStatus(msg: String) {
        _transient.value = _transient.value.copy(statusMessage = msg)
    }

    private fun triggerTransientEffect(
        action: CompanionActionState,
        quote: BabaQuote,
        chimeTone: ChimeTone,
        chimesEnabled: Boolean,
        durationMs: Long
    ) {
        ChimeSynthesizer.play(chimeTone, chimesEnabled)
        _transient.value = _transient.value.copy(
            actionState = action,
            speechBubbleText = quote.text,
            speechBubbleSource = quote.source
        )

        animationResetJob?.cancel()
        animationResetJob = viewModelScope.launch {
            delay(durationMs)
            val fallback = if (currentReadyProfile()?.fastingModeActive == true) {
                CompanionActionState.UPAVASA_STILLNESS
            } else {
                CompanionActionState.IDLE
            }
            _transient.value = _transient.value.copy(actionState = fallback)
        }

        speechClearJob?.cancel()
        speechClearJob = viewModelScope.launch {
            delay(6500L)
            _transient.value = _transient.value.copy(
                speechBubbleText = null,
                speechBubbleSource = null
            )
        }
    }

    private companion object {
        const val TAG = "SatvagotchiVM"
    }
}
