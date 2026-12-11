package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.CompanionProfile
import com.example.ui.theme.LocalSatvagotchiColors
import com.example.ui.theme.SilkscreenFontFamily
import java.util.Locale

@Composable
fun SettingsTab(
    profile: CompanionProfile,
    userEmail: String?,
    onSaveCompanionName: (String) -> Unit,
    onToggleMalePoints: (Boolean) -> Unit,
    onTogglePurnimaAmavasya: (Boolean) -> Unit,
    onToggleChimes: (Boolean) -> Unit,
    onUpdateReminders: (enabled: Boolean, morningH: Int?, morningM: Int?, eveningH: Int?, eveningM: Int?) -> Unit,
    onSimulateRebirthDemo: () -> Unit,
    onSignOut: () -> Unit,
    onBackToHome: () -> Unit
) {
    BackHandler { onBackToHome() }

    val context = LocalContext.current
    val ext = LocalSatvagotchiColors.current
    var nameDraft by rememberSaveable(profile.companionName) { mutableStateOf(profile.companionName) }
    var advancedExpanded by rememberSaveable { mutableStateOf(false) }
    var notificationPermissionDenied by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            notificationPermissionDenied = false
            onUpdateReminders(true, null, null, null, null)
        } else {
            notificationPermissionDenied = true
            onUpdateReminders(false, null, null, null, null)
        }
    }

    fun requestEnableReminders(targetEnabled: Boolean) {
        if (!targetEnabled) {
            notificationPermissionDenied = false
            onUpdateReminders(false, null, null, null, null)
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val alreadyGranted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (alreadyGranted) {
                notificationPermissionDenied = false
                onUpdateReminders(true, null, null, null, null)
            } else {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            onUpdateReminders(true, null, null, null, null)
        }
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
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // Companion Identity Card
            item {
                SettingsCard(title = "COMPANION IDENTITY") {
                    OutlinedTextField(
                        value = nameDraft,
                        onValueChange = { nameDraft = it.take(30) },
                        label = { Text("Companion Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_companion_name_input")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { onSaveCompanionName(nameDraft) },
                        enabled = nameDraft.trim().isNotEmpty() && nameDraft.trim() != profile.companionName,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_save_name_button")
                    ) {
                        Text("Update Companion Name")
                    }
                }
            }

            // 16 Points Profile Preferences
            item {
                SettingsCard(title = "16 POINTS PROFILE") {
                    SettingsSwitchRow(
                        title = "Male-Specific Points (Points 2 & 4)",
                        subtitle = "Includes Point 2 (male hygiene) and Point 4 (kaopiina / langota) in Samkalpa & 16 Points.",
                        checked = profile.includeMalePoints,
                        tag = "settings_male_points_switch",
                        onCheckedChange = onToggleMalePoints
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    SettingsSwitchRow(
                        title = "Purnima & Amavasya Hints",
                        subtitle = "Adds Full Moon & New Moon lunar reminders alongside Ekadashi (for full-timers / sannyasiis).",
                        checked = profile.includePurnimaAmavasya,
                        tag = "settings_purnima_switch",
                        onCheckedChange = onTogglePurnimaAmavasya
                    )
                }
            }

            // Audio & Reboot-Safe Sadhana Reminders
            item {
                SettingsCard(title = "SOUND & SADHANA REMINDERS") {
                    SettingsSwitchRow(
                        title = "Gentle Audio Chimes",
                        subtitle = "Soft pentatonic bell chimes when completing practices or hatching a new life.",
                        checked = profile.chimesEnabled,
                        tag = "settings_chimes_switch",
                        onCheckedChange = onToggleChimes,
                        leadingIcon = Icons.Default.VolumeUp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    SettingsSwitchRow(
                        title = "Daily Sadhana Notifications",
                        subtitle = "Morning & Evening reminders that persist safely across device restarts.",
                        checked = profile.remindersEnabled,
                        tag = "settings_reminders_switch",
                        onCheckedChange = { requestEnableReminders(it) },
                        leadingIcon = Icons.Default.NotificationsActive
                    )

                    if (notificationPermissionDenied) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Notification permission was declined. Enable notifications for Satvagotchi in Android Settings to receive daily Sadhana alerts.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    AnimatedVisibility(visible = profile.remindersEnabled) {
                        Column(
                            modifier = Modifier.padding(top = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ReminderTimeStepperRow(
                                label = "Morning Sadhana",
                                hour = profile.morningReminderHour,
                                minute = profile.morningReminderMinute,
                                tagPrefix = "morning_reminder",
                                onStep = { deltaMin ->
                                    val total = (profile.morningReminderHour * 60 + profile.morningReminderMinute + deltaMin + 1440) % 1440
                                    onUpdateReminders(true, total / 60, total % 60, null, null)
                                }
                            )
                            ReminderTimeStepperRow(
                                label = "Evening Sadhana",
                                hour = profile.eveningReminderHour,
                                minute = profile.eveningReminderMinute,
                                tagPrefix = "evening_reminder",
                                onStep = { deltaMin ->
                                    val total = (profile.eveningReminderHour * 60 + profile.eveningReminderMinute + deltaMin + 1440) % 1440
                                    onUpdateReminders(true, null, null, total / 60, total % 60)
                                }
                            )
                        }
                    }
                }
            }

            // Account & Offline-First Sync Card
            item {
                SettingsCard(title = "CLOUD SYNC & ACCOUNT") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudDone,
                            contentDescription = "Offline-first cloud sync",
                            tint = ext.physical,
                            modifier = Modifier.size(22.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = userEmail ?: "Signed in with Google",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "Offline-first persistence active — log practices in airplane mode or retreats and sync automatically when online.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = onSignOut,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_sign_out_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Sign Out")
                    }
                }
            }

            // Collapsible Developer / Advanced Section with Simulate Rebirth (Demo)
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, ext.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { advancedExpanded = !advancedExpanded }
                                .padding(vertical = 4.dp)
                                .testTag("settings_advanced_toggle"),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "DEVELOPER / ADVANCED",
                                fontFamily = SilkscreenFontFamily,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Icon(
                                imageVector = if (advancedExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = "Toggle Advanced Section",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        AnimatedVisibility(visible = advancedExpanded) {
                            Column(modifier = Modifier.padding(top = 12.dp)) {
                                Text(
                                    text = "Test the Samskara Cycle Rebirth screen anytime without waiting 5–6 missed days. Your current incarnation will be preserved in Past Lives.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = onSimulateRebirthDemo,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.tertiary,
                                        contentColor = MaterialTheme.colorScheme.onTertiary
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("simulate_rebirth_demo_button")
                                ) {
                                    Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Simulate Rebirth (Demo)")
                                }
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
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit
) {
    val ext = LocalSatvagotchiColors.current
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, ext.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                fontFamily = SilkscreenFontFamily,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    tag: String,
    onCheckedChange: (Boolean) -> Unit,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column {
                Text(text = title, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag)
        )
    }
}

@Composable
private fun ReminderTimeStepperRow(
    label: String,
    hour: Int,
    minute: Int,
    tagPrefix: String,
    onStep: (Int) -> Unit
) {
    val formatted = remember(hour, minute) {
        val amPm = if (hour < 12) "AM" else "PM"
        val displayH = when (val h12 = hour % 12) {
            0 -> 12
            else -> h12
        }
        String.format(Locale.US, "%d:%02d %s", displayH, minute, amPm)
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(text = label, style = MaterialTheme.typography.labelLarge)
                Text(
                    text = formatted,
                    fontFamily = SilkscreenFontFamily,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { onStep(-15) },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("${tagPrefix}_minus")
                ) {
                    Text("-15m")
                }
                OutlinedButton(
                    onClick = { onStep(15) },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("${tagPrefix}_plus")
                ) {
                    Text("+15m")
                }
            }
        }
    }
}
