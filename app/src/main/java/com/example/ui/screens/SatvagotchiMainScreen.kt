package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.auth.signOutUser
import com.example.data.CompanionProfile
import com.example.data.QuotesBank
import com.example.data.SixteenPointInfo
import com.example.ui.components.CosmicMergerModal
import com.example.ui.components.DailyChecklistSection
import com.example.ui.components.DailyInspirationBanner
import com.example.ui.components.RebirthModal
import com.example.ui.components.SatvagotchiHandheldScreen
import com.example.ui.components.SixteenPointGuideSheet
import com.example.ui.components.VitalityMetersCard
import com.example.viewmodel.ProfileUiState
import com.example.viewmodel.SatvagotchiViewModel

enum class SatvagotchiTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
) {
    DAILY_CARE("Daily Care", Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder, "nav_daily_care"),
    SIXTEEN_POINTS("16 Points", Icons.Filled.Checklist, Icons.Outlined.Checklist, "nav_sixteen_points"),
    ORBIT_LIVES("Orbit & Lives", Icons.Filled.Public, Icons.Outlined.Public, "nav_orbit_lives"),
    SETTINGS("Settings", Icons.Filled.Settings, Icons.Outlined.Settings, "nav_settings")
}

@Composable
fun SatvagotchiMainScreen(
    viewModel: SatvagotchiViewModel,
    userEmail: String?
) {
    val profileUiState by viewModel.profileState.collectAsStateWithLifecycle()
    val pastLives by viewModel.pastLives.collectAsStateWithLifecycle()
    val transient by viewModel.transient.collectAsStateWithLifecycle()

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.onAppResumed()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(transient.statusMessage) {
        val msg = transient.statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    when (val state = profileUiState) {
        ProfileUiState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Awakening your Jagrti garden...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        ProfileUiState.NeedsOnboarding -> {
            OnboardingScreen(
                onCompleteOnboarding = { name, malePoints, purnima ->
                    viewModel.completeOnboarding(name, malePoints, purnima)
                }
            )
        }

        is ProfileUiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Connection Notice",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = { signOutUser(credentialManager, scope) }
                    ) {
                        Text("Sign Out & Retry")
                    }
                }
            }
        }

        is ProfileUiState.Ready -> {
            val profile = state.profile
            var selectedTab by rememberSaveable { mutableStateOf(SatvagotchiTab.DAILY_CARE) }
            var inspectedPoint by remember { mutableStateOf<SixteenPointInfo?>(null) }

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        SatvagotchiTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { selectedTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 1
                                    )
                                },
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (selectedTab) {
                        SatvagotchiTab.DAILY_CARE -> {
                            DailyCareTabContent(
                                profile = profile,
                                viewModel = viewModel,
                                onOpenPointGuide = { inspectedPoint = it }
                            )
                        }

                        SatvagotchiTab.SIXTEEN_POINTS -> {
                            SixteenPointsTab(
                                profile = profile,
                                onOpenPointGuide = { inspectedPoint = it },
                                onBackToHome = { selectedTab = SatvagotchiTab.DAILY_CARE }
                            )
                        }

                        SatvagotchiTab.ORBIT_LIVES -> {
                            OrbitAndLivesTab(
                                profile = profile,
                                pastLives = pastLives,
                                onToggleFastingMode = viewModel::toggleFastingMode,
                                onToggleWeeklyDharmacakra = viewModel::toggleWeeklyDharmacakra,
                                onBackToHome = { selectedTab = SatvagotchiTab.DAILY_CARE }
                            )
                        }

                        SatvagotchiTab.SETTINGS -> {
                            SettingsTab(
                                profile = profile,
                                userEmail = userEmail,
                                onSaveCompanionName = viewModel::updateCompanionName,
                                onToggleMalePoints = viewModel::updateMalePointsEnabled,
                                onTogglePurnimaAmavasya = viewModel::updatePurnimaAmavasyaEnabled,
                                onToggleChimes = viewModel::updateChimesEnabled,
                                onUpdateReminders = viewModel::updateReminders,
                                onSimulateRebirthDemo = viewModel::simulateRebirthDemo,
                                onSignOut = { signOutUser(credentialManager, scope) },
                                onBackToHome = { selectedTab = SatvagotchiTab.DAILY_CARE }
                            )
                        }
                    }
                }
            }

            // Rebirth Modal (Samskara Cycle)
            if (profile.rebirthPending) {
                RebirthModal(
                    profile = profile,
                    onBeginNewLife = viewModel::confirmBeginNewLife
                )
            } else if (profile.muktiPending) {
                // Cosmic Merger (Radius = 0) Celebration Modal
                CosmicMergerModal(
                    profile = profile,
                    onBeginSadvipraCycle = viewModel::confirmBeginSadvipraCycle
                )
            }

            // Interactive 16 Points "How & Why" Guide Sheet
            inspectedPoint?.let { point ->
                SixteenPointGuideSheet(
                    point = point,
                    onDismiss = { inspectedPoint = null }
                )
            }
        }
    }
}

@Composable
private fun DailyCareTabContent(
    profile: CompanionProfile,
    viewModel: SatvagotchiViewModel,
    onOpenPointGuide: (SixteenPointInfo) -> Unit
) {
    val transient by viewModel.transient.collectAsStateWithLifecycle()
    val bannerQuote = QuotesBank.allQuotes[transient.bannerQuoteIndex % QuotesBank.allQuotes.size]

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
                SatvagotchiHandheldScreen(
                    profile = profile,
                    actionState = transient.actionState,
                    skyPhase = transient.skyPhase,
                    speechBubbleText = transient.speechBubbleText,
                    speechBubbleSource = transient.speechBubbleSource,
                    onNextQuoteClick = viewModel::nextBannerQuote,
                    onPetCompanionClick = viewModel::petCompanion,
                    onToggleUpavasaClick = viewModel::toggleFastingMode
                )
            }

            item {
                VitalityMetersCard(profile = profile)
            }

            item {
                DailyInspirationBanner(
                    quote = bannerQuote,
                    onNextQuote = viewModel::nextBannerQuote
                )
            }

            item {
                DailyChecklistSection(
                    profile = profile,
                    onToggleSamkalpa = viewModel::toggleSamkalpa,
                    onToggleWaterHygiene = viewModel::toggleWaterHygiene,
                    onToggleVyapakaSlot = viewModel::toggleVyapakaSlot,
                    onToggleFullBath = viewModel::toggleFullBath,
                    onToggleSentientFood = viewModel::toggleSentientFood,
                    onToggleFastingMode = viewModel::toggleFastingMode,
                    onToggleMorningSadhana = viewModel::toggleMorningSadhana,
                    onToggleEveningSadhana = viewModel::toggleEveningSadhana,
                    onToggleCsdkConduct = viewModel::toggleCsdkConduct,
                    onToggleCsdkSeminar = viewModel::toggleCsdkSeminar,
                    onToggleCsdkDuty = viewModel::toggleCsdkDuty,
                    onToggleCsdkKiirtana = viewModel::toggleCsdkKiirtana,
                    onToggleWeeklyDharmacakra = viewModel::toggleWeeklyDharmacakra,
                    onOpenPointGuide = onOpenPointGuide
                )
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}
