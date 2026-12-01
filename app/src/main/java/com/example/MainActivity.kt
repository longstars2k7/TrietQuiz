package com.example

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ai.configureAppCheck
import com.example.model.BankFilter
import com.example.model.ChapterUnit
import com.example.model.QuizMode
import com.example.model.QuizStartConfig
import com.example.ui.screens.FirstTimeOnboardingScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.QuestionBankScreen
import com.example.ui.screens.QuizArenaScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashOpeningScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.theme.TrietQuizTheme
import com.example.ui.theme.WrongCrimson
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.QuizViewModel
import kotlinx.coroutines.delay

private const val ROUTE_HOME = "home"
private const val ROUTE_BANK = "bank"
private const val ROUTE_STATS = "stats"
private const val ROUTE_SETTINGS = "settings"
private const val ROUTE_ARENA = "arena"

private data class TopLevelDestination(
    val route: String,
    val labelResId: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val TOP_DESTINATIONS = listOf(
    TopLevelDestination(
        route = ROUTE_HOME,
        labelResId = R.string.nav_home,
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_home_tab"
    ),
    TopLevelDestination(
        route = ROUTE_BANK,
        labelResId = R.string.nav_bank,
        selectedIcon = Icons.Rounded.MenuBook,
        unselectedIcon = Icons.Outlined.MenuBook,
        testTag = "nav_bank_tab"
    ),
    TopLevelDestination(
        route = ROUTE_STATS,
        labelResId = R.string.nav_stats,
        selectedIcon = Icons.Rounded.BarChart,
        unselectedIcon = Icons.Outlined.BarChart,
        testTag = "nav_stats_tab"
    ),
    TopLevelDestination(
        route = ROUTE_SETTINGS,
        labelResId = R.string.nav_settings,
        selectedIcon = Icons.Rounded.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        testTag = "nav_settings_tab"
    )
)

class MainActivity : ComponentActivity() {
    internal var isExamProctorActive: Boolean = false
    internal var isExamInAppDialogOpen: Boolean = false
    internal var onExternalExamViolation: ((String) -> Unit)? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        addOnPictureInPictureModeChangedListener { info ->
            if (info.isInPictureInPictureMode && isExamProctorActive && !isChangingConfigurations) {
                onExternalExamViolation?.invoke("chế độ hình trong hình (PiP)")
            }
        }
        addOnMultiWindowModeChangedListener { info ->
            if (info.isInMultiWindowMode && isExamProctorActive && !isChangingConfigurations) {
                onExternalExamViolation?.invoke("chia đôi màn hình / cửa sổ nổi")
            }
        }
        setContent {
            TrietQuizApp()
        }
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (isExamProctorActive && !isChangingConfigurations) {
            onExternalExamViolation?.invoke("nhấn nút Home / mở đa nhiệm")
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (!hasFocus && isExamProctorActive && !isExamInAppDialogOpen && !isChangingConfigurations) {
            onExternalExamViolation?.invoke("mở đa nhiệm / cửa sổ nổi hoặc thông báo ngoài")
        }
    }
}

private data class QuizLaunchRequest(
    val mode: QuizMode,
    val topicId: Int = 0,
    val masteryTargetPercent: Int = 80,
    val chapterUnitId: Int = 0
)

@Composable
fun TrietQuizApp(
    mainViewModel: MainViewModel = viewModel(),
    quizViewModel: QuizViewModel = viewModel()
) {
    val dashboardState by mainViewModel.dashboardState.collectAsStateWithLifecycle()
    val bankState by mainViewModel.bankState.collectAsStateWithLifecycle()
    val settingsState by mainViewModel.settingsState.collectAsStateWithLifecycle()
    val profileState by mainViewModel.profileState.collectAsStateWithLifecycle()
    val quizArenaState by quizViewModel.uiState.collectAsStateWithLifecycle()
    val studyGoalState by mainViewModel.studyGoalState.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var isAppInForeground by remember { mutableStateOf(true) }
    var splashDelayDone by remember { mutableStateOf(false) }
    var showExitAppDialog by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> isAppInForeground = true
                Lifecycle.Event.ON_PAUSE -> {
                    isAppInForeground = false
                    mainViewModel.flushStudySeconds()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mainViewModel.flushStudySeconds()
        }
    }

    LaunchedEffect(Unit) {
        delay(1200L)
        splashDelayDone = true
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ROUTE_HOME
    val isArena = currentRoute == ROUTE_ARENA

    val mainActivity = context as? MainActivity
    val examProctorActive = isArena && quizArenaState.isFocusedExamLocked
    DisposableEffect(mainActivity, examProctorActive) {
        if (mainActivity != null) {
            mainActivity.isExamProctorActive = examProctorActive
            mainActivity.onExternalExamViolation = if (examProctorActive) {
                { reason -> quizViewModel.onExamViolationDetected(reason) }
            } else {
                null
            }
        }
        onDispose {
            if (mainActivity != null) {
                mainActivity.isExamProctorActive = false
                mainActivity.onExternalExamViolation = null
            }
        }
    }

    var lastQuizRequest by remember {
        mutableStateOf(QuizLaunchRequest(QuizMode.PRACTICE))
    }

    fun launchQuiz(
        mode: QuizMode,
        topicId: Int = 0,
        masteryTargetPercent: Int = 80,
        chapterUnitId: Int = 0
    ) {
        lastQuizRequest = QuizLaunchRequest(
            mode = mode,
            topicId = topicId,
            masteryTargetPercent = masteryTargetPercent,
            chapterUnitId = chapterUnitId
        )
        val config: QuizStartConfig = mainViewModel.buildConfigForMode(
            mode = mode,
            topicId = topicId,
            masteryTargetPercent = masteryTargetPercent,
            chapterUnitId = chapterUnitId
        )
        quizViewModel.startQuiz(config)
        navController.navigate(ROUTE_ARENA) {
            launchSingleTop = true
        }
    }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    TrietQuizTheme(themeMode = settingsState.themeMode) {
        val showSplash = !splashDelayDone || !profileState.isLoaded
        val showOnboarding = !showSplash && !profileState.profile.isOnboarded

        // Only count study time when actively studying in Ôn luyện Arena modes or Ngân hàng 300 câu
        val isActivelyStudying = isAppInForeground &&
            !showSplash &&
            !showOnboarding &&
            (
                (currentRoute == ROUTE_BANK && !bankState.isLoading) ||
                (currentRoute == ROUTE_ARENA &&
                    !quizArenaState.isLoading &&
                    !quizArenaState.isEmptySet &&
                    !quizArenaState.isFinished &&
                    quizArenaState.examLeaveWarningMessage == null)
            )

        LaunchedEffect(isActivelyStudying) {
            while (isActivelyStudying) {
                delay(1000L)
                mainViewModel.onActiveStudySecondTick()
            }
        }

        DisposableEffect(isActivelyStudying) {
            onDispose {
                if (isActivelyStudying) {
                    mainViewModel.flushStudySeconds()
                }
            }
        }

        when {
            showSplash -> {
                BackHandler(enabled = !showExitAppDialog) {
                    showExitAppDialog = true
                }
                SplashOpeningScreen()
            }

            showOnboarding -> {
                BackHandler(enabled = !showExitAppDialog) {
                    showExitAppDialog = true
                }
                FirstTimeOnboardingScreen(
                    profile = profileState.profile,
                    onPickAvatar = mainViewModel::saveAvatarFromUri,
                    onClearAvatar = mainViewModel::clearAvatar,
                    onCompleteOnboarding = { fullName, faculty, className ->
                        mainViewModel.saveUserProfile(fullName, faculty, className)
                    }
                )
            }

            else -> {
                BackHandler(enabled = currentRoute == ROUTE_HOME && !showExitAppDialog) {
                    showExitAppDialog = true
                }

                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useNavRail = maxWidth >= 600.dp && !isArena

                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = MaterialTheme.colorScheme.background,
                        contentWindowInsets = if (isArena) WindowInsets(0) else WindowInsets.safeDrawing,
                        bottomBar = {
                            if (!isArena && !useNavRail) {
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    tonalElevation = 4.dp
                                ) {
                                    TOP_DESTINATIONS.forEach { dest ->
                                        val selected = currentRoute == dest.route
                                        val label = stringResource(dest.labelResId)
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { navigateTopLevel(dest.route) },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                    contentDescription = label
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = label,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                )
                                            },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                            ),
                                            modifier = Modifier.testTag(dest.testTag)
                                        )
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            if (!isArena && useNavRail) {
                                NavigationRail(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    windowInsets = WindowInsets(0)
                                ) {
                                    Spacer(modifier = Modifier.weight(1f))
                                    TOP_DESTINATIONS.forEach { dest ->
                                        val selected = currentRoute == dest.route
                                        val label = stringResource(dest.labelResId)
                                        NavigationRailItem(
                                            selected = selected,
                                            onClick = { navigateTopLevel(dest.route) },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                    contentDescription = label
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = label,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                )
                                            },
                                            colors = NavigationRailItemDefaults.colors(
                                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                            ),
                                            modifier = Modifier.testTag(dest.testTag)
                                        )
                                    }
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }

                            NavHost(
                                navController = navController,
                                startDestination = ROUTE_HOME,
                                enterTransition = { EnterTransition.None },
                                exitTransition = { ExitTransition.None },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            ) {
                                composable(ROUTE_HOME) {
                                    HomeScreen(
                                        state = dashboardState,
                                        profile = profileState.profile,
                                        onStartMode = { mode, topicId, masteryTarget ->
                                            launchQuiz(mode, topicId, masteryTarget, chapterUnitId = 0)
                                        },
                                        onStartChapterUnit = { unit: ChapterUnit ->
                                            launchQuiz(
                                                mode = QuizMode.TOPIC_PRACTICE,
                                                topicId = unit.chapterId,
                                                masteryTargetPercent = 80,
                                                chapterUnitId = unit.id
                                            )
                                        },
                                        onOpenBankWithWrongFilter = {
                                            mainViewModel.selectBankTopic(0)
                                            mainViewModel.selectBankFilter(BankFilter.WRONG)
                                            navigateTopLevel(ROUTE_BANK)
                                        },
                                        onToggleSound = {
                                            mainViewModel.updateSoundEnabled(!settingsState.soundEnabled)
                                        }
                                    )
                                }

                                composable(ROUTE_BANK) {
                                    QuestionBankScreen(
                                        state = bankState,
                                        onSearchChange = mainViewModel::updateSearchQuery,
                                        onSelectTopic = mainViewModel::selectBankTopic,
                                        onSelectFilter = mainViewModel::selectBankFilter,
                                        onToggleBookmark = mainViewModel::toggleBookmark
                                    )
                                }

                                composable(ROUTE_STATS) {
                                    StatsScreen(
                                        state = dashboardState,
                                        studyGoal = studyGoalState,
                                        onSaveStudyGoal = mainViewModel::updateStudyGoalPreferences,
                                        onSendTestNotification = mainViewModel::sendTestStudyReminderNotification
                                    )
                                }

                                composable(ROUTE_SETTINGS) {
                                    SettingsScreen(
                                        settings = settingsState,
                                        profile = profileState.profile,
                                        onPickAvatar = mainViewModel::saveAvatarFromUri,
                                        onClearAvatar = mainViewModel::clearAvatar,
                                        onSaveProfile = mainViewModel::saveUserProfile,
                                        onToggleTimer = mainViewModel::updateTimerEnabled,
                                        onSelectSeconds = mainViewModel::updateSecondsPerQuestion,
                                        onToggleShuffleQuestions = mainViewModel::updateShuffleQuestions,
                                        onToggleShuffle = mainViewModel::updateShuffleOptions,
                                        onToggleAutoExplanation = mainViewModel::updateAutoShowExplanation,
                                        onToggleSound = mainViewModel::updateSoundEnabled,
                                        onToggleHaptic = mainViewModel::updateHapticFeedback,
                                        onSelectThemeMode = mainViewModel::updateThemeMode,
                                        onResetProgress = mainViewModel::resetAllProgress
                                    )
                                }

                                composable(ROUTE_ARENA) {
                                    QuizArenaScreen(
                                        state = quizArenaState,
                                        onSelectAnswer = { originalIndex ->
                                            quizViewModel.submitAnswer(originalIndex)
                                        },
                                        onNextQuestion = quizViewModel::nextQuestion,
                                        onSkipRedemption = quizViewModel::skipRedemptionPhase,
                                        onExamViolationDetected = quizViewModel::onExamViolationDetected,
                                        onExamScreenResumed = quizViewModel::onExamScreenResumed,
                                        onDismissExamLeaveWarning = quizViewModel::dismissExamLeaveWarning,
                                        onSavePartialSessionOnExit = quizViewModel::savePartialSessionOnExit,
                                        onSetArenaForeground = quizViewModel::setArenaForeground,
                                        onStopBgmOnExit = quizViewModel::stopBgmOnArenaExit,
                                        onInAppDialogVisibleChange = { visible ->
                                            mainActivity?.isExamInAppDialogOpen = visible
                                        },
                                        onToggleBookmark = quizViewModel::toggleBookmarkCurrent,
                                        onToggleSound = quizViewModel::toggleSoundEnabled,
                                        onToggleExplanation = quizViewModel::toggleExplanationVisibility,
                                        onRetryWrongQuestions = quizViewModel::restartWithWrongQuestionsFromSummary,
                                        onRetryNewSessionAttempt = quizViewModel::retryNewSessionAttempt,
                                        onReplayMode = {
                                            launchQuiz(
                                                mode = lastQuizRequest.mode,
                                                topicId = lastQuizRequest.topicId,
                                                masteryTargetPercent = lastQuizRequest.masteryTargetPercent,
                                                chapterUnitId = lastQuizRequest.chapterUnitId
                                            )
                                        },
                                        onExitArena = {
                                            if (navController.currentBackStackEntry?.destination?.route == ROUTE_ARENA) {
                                                navController.popBackStack()
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showExitAppDialog) {
            AlertDialog(
                onDismissRequest = { showExitAppDialog = false },
                title = { Text("Xác nhận thoát ứng dụng") },
                text = {
                    Text("Bạn có chắc chắn muốn thoát ứng dụng Triết Quiz không? Toàn bộ tiến độ học tập của bạn đã được lưu.")
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showExitAppDialog = false
                            (context as? Activity)?.finish()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = WrongCrimson),
                        modifier = Modifier.testTag("exit_app_confirm_button")
                    ) {
                        Text("Thoát ứng dụng")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showExitAppDialog = false },
                        modifier = Modifier.testTag("exit_app_cancel_button")
                    ) {
                        Text("Ở lại")
                    }
                }
            )
        }
    }
}
