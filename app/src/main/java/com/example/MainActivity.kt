package com.example

import android.content.res.Configuration
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.presentation.ApexHabitsViewModel
import com.example.presentation.navigation.ApexAppScaffold
import com.example.presentation.onboarding.OnboardingScreen
import com.example.presentation.settings.PinLockScreen
import com.example.ui.theme.AccentOption
import com.example.ui.theme.ApexHabitsTheme
import com.example.ui.theme.ThemeMode
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as ApexHabitsApplication
        val vm = ViewModelProvider(
            this,
            ApexHabitsViewModel.Factory(this, app.container)
        )[ApexHabitsViewModel::class.java]

        setContent {
            val state by vm.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(state.prefs.screenshotProtection) {
                if (state.prefs.screenshotProtection) {
                    window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                }
            }

            LaunchedEffect(state.prefs.languageCode) {
                applyLocaleIfNeeded(state.prefs.languageCode)
            }

            ApexHabitsTheme(
                themeMode = ThemeMode.fromKey(state.prefs.themeMode),
                accentOption = AccentOption.fromKey(state.prefs.accentColor),
                fontScale = state.prefs.fontScale,
                reducedMotion = state.prefs.reducedMotion
            ) {
                when {
                    state.isLoading -> {
                        Box(
                            modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                    !state.isUnlocked -> {
                        PinLockScreen(onVerifyPin = vm::tryUnlockWithPin)
                    }
                    !state.prefs.onboardingCompleted -> {
                        OnboardingScreen(
                            onComplete = { name, wake, bed, rem, fdow, picks ->
                                vm.completeOnboarding(name, wake, bed, rem, fdow, picks)
                            },
                            onSkip = vm::skipOnboarding
                        )
                    }
                    else -> {
                        ApexAppScaffold(state = state, viewModel = vm)
                    }
                }
            }
        }
    }

    private fun applyLocaleIfNeeded(code: String) {
        val current = resources.configuration.locales.get(0)?.language ?: "en"
        if (current != code) {
            val locale = Locale(code)
            Locale.setDefault(locale)
            val cfg = Configuration(resources.configuration)
            cfg.setLocale(locale)
            @Suppress("DEPRECATION")
            resources.updateConfiguration(cfg, resources.displayMetrics)
        }
    }
}
