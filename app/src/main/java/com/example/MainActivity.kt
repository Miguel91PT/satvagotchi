package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.SatvagotchiRepository
import com.example.reminders.SadhanaReminderScheduler
import com.example.ui.screens.AuthWelcomeScreen
import com.example.ui.screens.SatvagotchiMainScreen
import com.example.ui.theme.SatvagotchiTheme
import com.example.viewmodel.SatvagotchiViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Reboot-safe launch reschedule check for Morning & Evening Sadhana reminders
        SadhanaReminderScheduler.rescheduleIfEnabled(applicationContext)

        setContent {
            SatvagotchiTheme {
                SatvagotchiAppRoot()
            }
        }
    }
}

@Composable
fun SatvagotchiAppRoot() {
    val auth = Firebase.auth
    var currentUser by remember { mutableStateOf(auth.currentUser) }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        // Unauthenticated: show Google Sign-In welcome screen; no Firestore listeners attached.
        AuthWelcomeScreen(
            onAuthSuccess = { currentUser = Firebase.auth.currentUser }
        )
    } else {
        val uid = user.uid
        // Key both Compose tree and ViewModel by uid for strict multi-account isolation
        key(uid) {
            val viewModel: SatvagotchiViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) {
                            "APPLICATION_KEY missing from CreationExtras"
                        }
                        val repository = SatvagotchiRepository(app)
                        SatvagotchiViewModel(
                            repository = repository,
                            currentUserId = uid,
                            onSyncReminders = { prefs ->
                                SadhanaReminderScheduler.saveAndApply(app, prefs)
                            }
                        )
                    }
                }
            )
            SatvagotchiMainScreen(
                viewModel = viewModel,
                userEmail = user.email
            )
        }
    }
}
