package com.trustify.app

import android.app.ActivityManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.trustify.app.security.DeadScreenWakeTarget
import com.trustify.app.ui.dashboard.DashboardScreen
import com.trustify.app.ui.deadscreen.FakeDeadScreen
import com.trustify.app.ui.decoy.DecoyPhoneScreen
import com.trustify.app.ui.lockscreen.UnifiedLockScreen
import com.trustify.app.ui.onboarding.OnboardingScreen
import com.trustify.app.ui.theme.TrustifyTheme

enum class AppMode {
    ONBOARDING,
    FAKE_DEAD,
    LOCKSCREEN,
    DECOY_PHONE,
    REAL_DASHBOARD
}

class MainActivity : ComponentActivity() {

    private var currentMode by mutableStateOf(AppMode.LOCKSCREEN)

    private val app: TrustifyApp
        get() = application as TrustifyApp

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        currentMode = resolveInitialMode(intent)
        applySystemBarsForMode(currentMode)

        setContent {
            TrustifyTheme {
                when (currentMode) {
                    AppMode.ONBOARDING -> {
                        OnboardingScreen(
                            onSetupComplete = { realPin, decoyPin, pattern ->
                                app.securityManager.completeSetup(realPin, decoyPin, pattern)
                                switchMode(AppMode.REAL_DASHBOARD)
                            }
                        )
                    }

                    AppMode.FAKE_DEAD -> {
                        FakeDeadScreen(
                            secretPattern = app.securityManager.getSecretPattern(),
                            hapticEnabled = app.securityManager.isHapticOnSecretWake(),
                            onPatternMatched = {
                                val next = when (app.securityManager.getDeadScreenWakeTarget()) {
                                    DeadScreenWakeTarget.LOCKSCREEN -> AppMode.LOCKSCREEN
                                    DeadScreenWakeTarget.REAL_DASHBOARD -> AppMode.REAL_DASHBOARD
                                }
                                switchMode(next)
                            }
                        )
                    }

                    AppMode.LOCKSCREEN -> {
                        UnifiedLockScreen(
                            onAuthenticate = { pin -> app.securityManager.authenticatePin(pin) },
                            onRealUnlock = {
                                exitScreenPinningIfActive()
                                switchMode(AppMode.REAL_DASHBOARD)
                            },
                            onDecoyUnlock = {
                                enterScreenPinningIfEnabled()
                                switchMode(AppMode.DECOY_PHONE)
                            },
                            onQuickDeadScreen = {
                                switchMode(AppMode.FAKE_DEAD)
                            }
                        )
                    }

                    AppMode.DECOY_PHONE -> {
                        DecoyPhoneScreen(
                            photos = app.decoyRepository.getPhotos(),
                            messageThreads = app.decoyRepository.getMessageThreads(),
                            notes = app.decoyRepository.getNotes(),
                            callLogs = app.decoyRepository.getCallLogs(),
                            onSecretExitRequested = {
                                switchMode(AppMode.LOCKSCREEN)
                            }
                        )
                    }

                    AppMode.REAL_DASHBOARD -> {
                        DashboardScreen(
                            securityManager = app.securityManager,
                            decoyRepository = app.decoyRepository,
                            onLaunchDecoyMode = {
                                enterScreenPinningIfEnabled()
                                switchMode(AppMode.DECOY_PHONE)
                            },
                            onLaunchFakeDead = {
                                enterScreenPinningIfEnabled()
                                switchMode(AppMode.FAKE_DEAD)
                            },
                            onLaunchLockscreen = {
                                switchMode(AppMode.LOCKSCREEN)
                            },
                            onReturnToRealPhone = {
                                exitScreenPinningIfActive()
                                moveTaskToBack(true)
                            }
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val next = resolveInitialMode(intent)
        switchMode(next)
    }

    private fun resolveInitialMode(intent: Intent?): AppMode {
        if (!app.securityManager.isSetupComplete()) {
            return AppMode.ONBOARDING
        }
        return when (intent?.action) {
            ACTION_DECOY_MODE -> {
                enterScreenPinningIfEnabled()
                AppMode.DECOY_PHONE
            }
            ACTION_FAKE_DEAD -> {
                enterScreenPinningIfEnabled()
                AppMode.FAKE_DEAD
            }
            ACTION_LOCKSCREEN -> AppMode.LOCKSCREEN
            else -> AppMode.LOCKSCREEN
        }
    }

    private fun switchMode(mode: AppMode) {
        currentMode = mode
        applySystemBarsForMode(mode)
    }

    private fun applySystemBarsForMode(mode: AppMode) {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

        when (mode) {
            AppMode.FAKE_DEAD -> {
                controller.hide(WindowInsetsCompat.Type.systemBars())
            }
            AppMode.DECOY_PHONE, AppMode.LOCKSCREEN -> {
                controller.hide(WindowInsetsCompat.Type.statusBars())
                controller.show(WindowInsetsCompat.Type.navigationBars())
            }
            AppMode.ONBOARDING, AppMode.REAL_DASHBOARD -> {
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    private fun enterScreenPinningIfEnabled() {
        if (!app.securityManager.isScreenPinningEnabled()) return
        runCatching {
            val am = getSystemService(ActivityManager::class.java)
            if (am != null && am.lockTaskModeState == ActivityManager.LOCK_TASK_MODE_NONE) {
                startLockTask()
            }
        }
    }

    private fun exitScreenPinningIfActive() {
        runCatching {
            val am = getSystemService(ActivityManager::class.java)
            if (am != null && am.lockTaskModeState != ActivityManager.LOCK_TASK_MODE_NONE) {
                stopLockTask()
            }
        }
    }

    companion object {
        const val ACTION_DECOY_MODE = "com.trustify.app.ACTION_DECOY_MODE"
        const val ACTION_FAKE_DEAD = "com.trustify.app.ACTION_FAKE_DEAD"
        const val ACTION_LOCKSCREEN = "com.trustify.app.ACTION_LOCKSCREEN"
    }
}
