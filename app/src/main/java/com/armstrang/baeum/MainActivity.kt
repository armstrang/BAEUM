package com.armstrang.baeum

import androidx.compose.runtime.remember
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.semantics.semantics
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import androidx.lifecycle.lifecycleScope
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.armstrang.baeum.data.audio.KoreanAudioController
import com.armstrang.baeum.data.local.BaeumDatabase
import com.armstrang.baeum.data.notifications.StudyReminderScheduler
import com.armstrang.baeum.data.repository.BaeumRepository
import com.armstrang.baeum.data.repository.DataStoreUserPreferencesRepository
import com.armstrang.baeum.ui.navigation.BaeumAppRoot
import com.armstrang.baeum.ui.theme.BaeumTheme
import com.armstrang.baeum.ui.theme.ThemeMode
import com.armstrang.baeum.viewmodel.BaeumViewModel
import com.armstrang.baeum.viewmodel.FlashcardFsrsViewModel

@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
class MainActivity : ComponentActivity() {

    private lateinit var viewModel: BaeumViewModel
    private lateinit var flashcardViewModel: FlashcardFsrsViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        val db = BaeumDatabase.getInstance(applicationContext)
        val userPreferencesRepository = DataStoreUserPreferencesRepository.create(applicationContext)
        val repository = BaeumRepository(db, userPreferencesRepository, applicationContext.assets)
        StudyReminderScheduler.ensureNotificationChannel(applicationContext)

        viewModel = ViewModelProvider(
            this,
            BaeumViewModel.Factory(
                repository = repository,
                audioControllerFactory = { KoreanAudioController(applicationContext) },
                userPreferencesRepository = userPreferencesRepository,
                reminderScheduler = { enabled, hour, minute, isId ->
                    if (enabled) {
                        StudyReminderScheduler.scheduleDailyReminder(applicationContext, hour, minute, isId)
                    } else {
                        StudyReminderScheduler.cancelDailyReminder(applicationContext)
                    }
                },
                testReminderPoster = { dueCount, todayWords, dailyGoal, streakDays, isId ->
                    StudyReminderScheduler.postStudyReminderNotification(
                        context = applicationContext,
                        dueCount = dueCount,
                        todayWords = todayWords,
                        dailyGoal = dailyGoal,
                        streakDays = streakDays,
                        isIndonesian = isId
                    )
                }
            )
        )[BaeumViewModel::class.java]

        flashcardViewModel = ViewModelProvider(
            this,
            FlashcardFsrsViewModel.Factory(repository, userPreferencesRepository)
        )[FlashcardFsrsViewModel::class.java]

        // Tells Android (and Play vitals / Macrobenchmark TTFD) when the app is truly usable.
        lifecycleScope.launch {
            viewModel.isInitialized.first { it }
            reportFullyDrawn()
        }

        setContent {
            val themePrefs by viewModel.themePreferences.collectAsStateWithLifecycle()
            val systemAnimationsOff = remember {
                android.provider.Settings.Global.getFloat(
                    contentResolver, android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1f
                ) == 0f
            }
            val systemDark = isSystemInDarkTheme()
            val isDark = when (themePrefs.themeMode) {
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
                ThemeMode.SYSTEM -> systemDark
            }

            LaunchedEffect(isDark) {
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.isAppearanceLightStatusBars = !isDark
                controller.isAppearanceLightNavigationBars = !isDark
            }

            BaeumTheme(
                themeMode = themePrefs.themeMode,
                fontScale = themePrefs.fontScale,
                // Honour both the in-app toggle and Android's "Remove animations" setting.
                reducedMotion = themePrefs.reducedMotion || systemAnimationsOff
            ) {
                // Exposes Compose testTags as resource ids for UiAutomator (Baseline Profile + Macrobenchmark).
                androidx.compose.foundation.layout.Box(
                    androidx.compose.ui.Modifier.semantics { testTagsAsResourceId = true }
                ) {
                    BaeumAppRoot(
                        viewModel = viewModel,
                        flashcardViewModel = flashcardViewModel
                    )
                }
            }
        }
        ViewCompat.requestApplyInsets(window.decorView)
    }

    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations && ::viewModel.isInitialized) {
            viewModel.onHostStop()
        }
    }
}
