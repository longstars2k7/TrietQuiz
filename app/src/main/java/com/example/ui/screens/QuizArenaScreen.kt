package com.example.ui.screens

import android.app.Activity
import android.view.HapticFeedbackConstants
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.model.AnsweredRecord
import com.example.model.PhilosophyTopic
import com.example.model.QuizMode
import com.example.ui.components.MasteryRingCanvas
import com.example.ui.components.StreakFlamePill
import com.example.ui.components.WaygroundOptionTile
import com.example.ui.components.WaygroundTimerBar
import com.example.ui.theme.CorrectEmerald
import com.example.ui.theme.CorrectEmeraldDark
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LightOnBackground
import com.example.ui.theme.LightOnSurfaceVariant
import com.example.ui.theme.StreakFlame
import com.example.ui.theme.StreakGold
import com.example.ui.theme.StreakGoldDark
import com.example.ui.theme.TextbookCrimson
import com.example.ui.theme.TextbookIndigo
import com.example.ui.theme.TextbookIndigoMid
import com.example.ui.theme.TextbookLavender
import com.example.ui.theme.TextbookLavenderSoft
import com.example.ui.theme.WaygroundArenaEnd
import com.example.ui.theme.WaygroundArenaStart
import com.example.ui.theme.WaygroundViolet
import com.example.ui.theme.WrongCrimson
import com.example.viewmodel.QuizArenaUiState

@Composable
fun QuizArenaScreen(
    state: QuizArenaUiState,
    onSelectAnswer: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    onSkipRedemption: () -> Unit,
    onExamViolationDetected: (String) -> Unit,
    onExamScreenResumed: () -> Unit,
    onDismissExamLeaveWarning: () -> Unit,
    onSavePartialSessionOnExit: () -> Unit,
    onSetArenaForeground: (Boolean) -> Unit,
    onStopBgmOnExit: () -> Unit,
    onInAppDialogVisibleChange: (Boolean) -> Unit,
    onToggleBookmark: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleExplanation: () -> Unit,
    onRetryWrongQuestions: () -> Unit,
    onRetryNewSessionAttempt: () -> Unit,
    onReplayMode: () -> Unit,
    onExitArena: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showExitConfirm by remember { mutableStateOf(false) }
    var showTestLockedDialog by remember { mutableStateOf(false) }
    val view = LocalView.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val anyInAppDialogOpen = showExitConfirm || showTestLockedDialog || state.examLeaveWarningMessage != null
    SideEffect {
        onInAppDialogVisibleChange(anyInAppDialogOpen)
    }

    // Stop looping quiz BGM only when leaving the QuizArenaScreen destination
    DisposableEffect(Unit) {
        onSetArenaForeground(true)
        onDispose {
            onInAppDialogVisibleChange(false)
            onStopBgmOnExit()
        }
    }

    // Proctoring for Chế độ Kiểm tra & foreground BGM pause/resume
    DisposableEffect(lifecycleOwner, state.isFocusedExamLocked, state.pendingExamAlertOnResume) {
        val observer = LifecycleEventObserver { _, event ->
            val changingConfigs = (context as? Activity)?.isChangingConfigurations == true
            if (!changingConfigs) {
                when (event) {
                    Lifecycle.Event.ON_PAUSE,
                    Lifecycle.Event.ON_STOP -> {
                        onSetArenaForeground(false)
                        if (state.isFocusedExamLocked) {
                            onExamViolationDetected("chuyển đa nhiệm / rời màn hình")
                        }
                    }
                    Lifecycle.Event.ON_START,
                    Lifecycle.Event.ON_RESUME -> {
                        onSetArenaForeground(true)
                        onExamScreenResumed()
                    }
                    else -> Unit
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Haptic trigger on answer feedback
    LaunchedEffect(state.isAnswered, state.currentIndex, state.redemptionIndex) {
        if (state.hapticFeedbackEnabled && state.isAnswered) {
            view.performHapticFeedback(
                if (state.isCorrect) HapticFeedbackConstants.CONFIRM
                else HapticFeedbackConstants.REJECT
            )
        }
    }

    BackHandler(enabled = !state.isFinished && !state.isEmptySet && !state.isLoading) {
        when {
            state.isFocusedExamLocked -> showTestLockedDialog = true
            state.records.isEmpty() -> onExitArena()
            else -> showExitConfirm = true
        }
    }

    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    val arenaBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(WaygroundArenaStart, WaygroundArenaEnd, Color(0xFF140933))
        )
    } else {
        Brush.verticalGradient(
            0.0f to Color(0xFFDAD0EE),
            0.14f to Color(0xFFEEE8F9),
            0.30f to Color(0xFFFFFFFF),
            0.66f to Color(0xFFFCFAFF),
            0.85f to Color(0xFFE5DCF5),
            1.0f to Color(0xFFCBB8E8)
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(arenaBrush)
            .drawBehind {
                val w = size.width
                val h = size.height

                // Signature curved-left lavender banner ribbon near the top (from Giáo trình cover)
                val topRibbon = Path().apply {
                    moveTo(0f, h * 0.142f)
                    quadraticTo(w * 0.085f, h * 0.142f, w * 0.125f, h * 0.095f)
                    quadraticTo(w * 0.145f, h * 0.078f, w * 0.22f, h * 0.078f)
                    lineTo(w, h * 0.078f)
                    lineTo(w, h * 0.142f)
                    close()
                }
                drawPath(
                    path = topRibbon,
                    color = if (isDark) TextbookLavender.copy(alpha = 0.12f) else TextbookLavender.copy(alpha = 0.42f)
                )

                // Subtle top cover hairline accent
                drawLine(
                    color = if (isDark) TextbookLavender.copy(alpha = 0.18f) else TextbookIndigo.copy(alpha = 0.12f),
                    start = Offset(w * 0.22f, h * 0.056f),
                    end = Offset(w * 0.78f, h * 0.056f),
                    strokeWidth = 1.dp.toPx()
                )

                // Bottom Wave 1: Soft pastel lavender back sweep
                val waveBack = Path().apply {
                    moveTo(0f, h * 0.70f)
                    quadraticTo(w * 0.34f, h * 0.85f, w * 0.76f, h * 0.80f)
                    quadraticTo(w * 0.90f, h * 0.78f, w, h * 0.75f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(
                    path = waveBack,
                    color = if (isDark) TextbookLavender.copy(alpha = 0.10f) else Color(0xFFD5C6EE).copy(alpha = 0.65f)
                )

                // Bottom Wave 2: Signature sweeping lavender ribbon across lower third
                val waveMid = Path().apply {
                    moveTo(0f, h * 0.78f)
                    quadraticTo(w * 0.44f, h * 0.92f, w, h * 0.81f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(
                    path = waveMid,
                    color = if (isDark) TextbookLavender.copy(alpha = 0.14f) else TextbookLavender.copy(alpha = 0.72f)
                )

                // Bottom Wave 3: Richer lavender corner swell at bottom-right
                val waveFront = Path().apply {
                    moveTo(w * 0.12f, h)
                    quadraticTo(w * 0.62f, h * 0.86f, w, h * 0.89f)
                    lineTo(w, h)
                    close()
                }
                drawPath(
                    path = waveFront,
                    color = if (isDark) WaygroundViolet.copy(alpha = 0.26f) else Color(0xFFA790D1).copy(alpha = 0.56f)
                )

                // Crisp white swooshing highlight curve sweeping left -> bottom-right (cover signature)
                val swooshLine1 = Path().apply {
                    moveTo(0f, h * 0.68f)
                    quadraticTo(w * 0.26f, h * 0.91f, w * 0.78f, h)
                }
                drawPath(
                    path = swooshLine1,
                    color = Color.White.copy(alpha = if (isDark) 0.18f else 0.75f),
                    style = Stroke(width = 1.8.dp.toPx())
                )

                val swooshLine2 = Path().apply {
                    moveTo(0f, h * 0.85f)
                    quadraticTo(w * 0.52f, h * 0.77f, w, h * 0.83f)
                }
                drawPath(
                    path = swooshLine2,
                    color = Color.White.copy(alpha = if (isDark) 0.12f else 0.55f),
                    style = Stroke(width = 1.2.dp.toPx())
                )

                // Fine concentric bottom-right graphic rib lines
                for (i in 0..3) {
                    val yOffset = i * 6.dp.toPx()
                    val rib = Path().apply {
                        moveTo(w * 0.50f, h)
                        quadraticTo(w * 0.75f, h * 0.87f + yOffset, w, h * 0.90f + yOffset)
                    }
                    drawPath(
                        path = rib,
                        color = Color.White.copy(alpha = if (isDark) 0.08f else 0.36f),
                        style = Stroke(width = 0.9.dp.toPx())
                    )
                }
            }
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        when {
            state.isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = if (isDark) StreakGold else TextbookIndigo)
                }
            }
            state.isEmptySet -> {
                EmptyQuizSetView(isDark = isDark, onBack = onExitArena)
            }
            state.isFinished -> {
                QuizSummaryView(
                    state = state,
                    isDark = isDark,
                    onRetryWrong = onRetryWrongQuestions,
                    onRetryNewSessionAttempt = onRetryNewSessionAttempt,
                    onReplay = onReplayMode,
                    onExit = onExitArena
                )
            }
            else -> {
                val question = state.currentQuestion ?: return@Box
                val isBookmarked = state.bookmarkedIds.contains(question.id)
                val scrollState = rememberScrollState()

                // Auto-scroll to top on new question or entering redemption phase
                LaunchedEffect(state.currentIndex, state.isRedemptionPhase, state.redemptionIndex) {
                    scrollState.scrollTo(0)
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 840.dp)
                ) {
                    // 1. Arena Top HUD
                    ArenaHudBar(
                        currentNumber = state.activeQuestionNumber,
                        totalNumber = state.activeTotalNumber,
                        streak = state.streak,
                        multiplierLabel = state.streakMultiplierLabel,
                        isBookmarked = isBookmarked,
                        soundEnabled = state.soundEnabled,
                        isFocusedExamLocked = state.isFocusedExamLocked,
                        onToggleBookmark = onToggleBookmark,
                        onToggleSound = onToggleSound,
                        onCloseClick = {
                            when {
                                state.isFocusedExamLocked -> showTestLockedDialog = true
                                state.records.isEmpty() -> onExitArena()
                                else -> showExitConfirm = true
                            }
                        }
                    )

                    if (state.timerEnabled) {
                        WaygroundTimerBar(
                            remainingMillis = state.remainingMillis,
                            totalMillis = state.totalMillisPerQuestion,
                            isFrozen = false,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    // Mode-specific Status Strip (Redemption / Mastery Goal / Focused Exam / Retry)
                    ArenaModeStatusStrip(
                        state = state,
                        isDark = isDark,
                        onSkipRedemption = onSkipRedemption,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // 2. Scrollable Question + Options Area
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(scrollState)
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Question Card
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = if (isDark) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.95f),
                            border = BorderStroke(
                                width = if (isDark) 1.dp else 1.2.dp,
                                color = if (isDark) Color.White.copy(alpha = 0.14f) else TextbookLavender
                            ),
                            shadowElevation = if (isDark) 0.dp else 4.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = if (isDark) WaygroundViolet.copy(alpha = 0.45f) else TextbookLavenderSoft
                                    ) {
                                        Text(
                                            text = "Câu ${question.id} • ${PhilosophyTopic.fromId(question.topic).shortTitle}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (isDark) Color.White else TextbookIndigo,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }

                                    if (state.timerEnabled && !state.isAnswered) {
                                        val secLeft = ((state.remainingMillis + 999L) / 1000L).toInt()
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Rounded.Timer,
                                                contentDescription = null,
                                                tint = when {
                                                    secLeft <= 5 -> WrongCrimson
                                                    isDark -> Color.White.copy(alpha = 0.8f)
                                                    else -> TextbookIndigo
                                                },
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "${secLeft}s",
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontFamily = JetBrainsMonoFamily
                                                ),
                                                color = when {
                                                    secLeft <= 5 -> WrongCrimson
                                                    isDark -> Color.White
                                                    else -> TextbookIndigo
                                                }
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Text(
                                    text = question.question,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        lineHeight = 27.sp
                                    ),
                                    color = if (isDark) Color.White else LightOnBackground
                                )
                            }
                        }

                        // Looped-back question notice in Chế độ Câu đúng & Chế độ Thử lại
                        AnimatedVisibility(visible = !state.isAnswered && state.isCurrentQuestionLoopedBack) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isDark) WrongCrimson.copy(alpha = 0.2f) else Color(0xFFFEF2F2),
                                border = BorderStroke(1.dp, if (isDark) WrongCrimson else TextbookCrimson.copy(alpha = 0.55f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Replay,
                                        contentDescription = null,
                                        tint = if (isDark) WrongCrimson else TextbookCrimson,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Câu vòng lại (Lần ${state.currentQuestionAttempts}) — Chọn đáp án đúng để hoàn tất câu này!",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                        color = if (isDark) Color.White else TextbookCrimson
                                    )
                                }
                            }
                        }

                        // 4 Option Tiles (2x2 on tablets, stacked on phones)
                        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                            val useTwoColumns = maxWidth >= 580.dp
                            if (useTwoColumns) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        for (col in 0..1) {
                                            val opt = state.currentOptions.getOrNull(col)
                                            if (opt != null) {
                                                WaygroundOptionTile(
                                                    displayIndex = col,
                                                    label = opt.label,
                                                    text = opt.text,
                                                    isAnswered = state.isAnswered,
                                                    isCorrectOption = opt.originalIndex == question.correctIndex,
                                                    isSelectedOption = opt.originalIndex == state.selectedOriginalIndex,
                                                    isEliminated = false,
                                                    isWrongAttempted = false,
                                                    onClick = { onSelectAnswer(opt.originalIndex) },
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        for (col in 2..3) {
                                            val opt = state.currentOptions.getOrNull(col)
                                            if (opt != null) {
                                                WaygroundOptionTile(
                                                    displayIndex = col,
                                                    label = opt.label,
                                                    text = opt.text,
                                                    isAnswered = state.isAnswered,
                                                    isCorrectOption = opt.originalIndex == question.correctIndex,
                                                    isSelectedOption = opt.originalIndex == state.selectedOriginalIndex,
                                                    isEliminated = false,
                                                    isWrongAttempted = false,
                                                    onClick = { onSelectAnswer(opt.originalIndex) },
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                        }
                                    }
                                }
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    state.currentOptions.forEachIndexed { idx, opt ->
                                        WaygroundOptionTile(
                                            displayIndex = idx,
                                            label = opt.label,
                                            text = opt.text,
                                            isAnswered = state.isAnswered,
                                            isCorrectOption = opt.originalIndex == question.correctIndex,
                                            isSelectedOption = opt.originalIndex == state.selectedOriginalIndex,
                                            isEliminated = false,
                                            isWrongAttempted = false,
                                            onClick = { onSelectAnswer(opt.originalIndex) }
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    // 3. Bottom Feedback Banner + Explanation + Next Button
                    AnimatedVisibility(
                        visible = state.isAnswered,
                        enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(),
                        exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut()
                    ) {
                        val bannerBg = when {
                            isDark && state.isCorrect -> Color(0xFF0A3D2E)
                            isDark -> Color(0xFF471222)
                            state.isCorrect -> Color(0xFFECFDF5)
                            else -> Color(0xFFFEF2F2)
                        }
                        val accentColor = when {
                            isDark && state.isCorrect -> CorrectEmerald
                            isDark -> WrongCrimson
                            state.isCorrect -> CorrectEmeraldDark
                            else -> TextbookCrimson
                        }
                        val titleColor = if (isDark) Color.White else accentColor
                        val isLast = if (state.isRedemptionPhase) {
                            state.redemptionIndex == state.redemptionQuestions.lastIndex
                        } else {
                            state.currentIndex == state.questions.lastIndex
                        }
                        val hasPendingRedemption = state.hasPendingCheckpointRedemption
                        val isEndOfQuizAfterRedemption = state.isRedemptionPhase &&
                            isLast &&
                            state.currentIndex >= state.questions.lastIndex
                        val isFinalActionToSummary = (isLast && !state.isRedemptionPhase && !hasPendingRedemption) ||
                            isEndOfQuizAfterRedemption

                        Surface(
                            color = bannerBg,
                            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                            border = BorderStroke(1.2.dp, accentColor.copy(alpha = if (isDark) 0.65f else 0.45f)),
                            shadowElevation = if (isDark) 0.dp else 8.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = if (state.isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Close,
                                            contentDescription = null,
                                            tint = accentColor,
                                            modifier = Modifier.size(26.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = when {
                                                    state.isRedemptionPhase && state.isCorrect -> "Gỡ điểm thành công! +${state.lastPointsEarned} điểm"
                                                    state.isRedemptionPhase -> "Chưa gỡ được điểm câu này!"
                                                    state.isCorrect && state.supportsLoopUntilCorrect && state.currentQuestionAttempts > 1 ->
                                                        "Đã đúng sau ${state.currentQuestionAttempts} lần! +${state.lastPointsEarned} điểm"
                                                    state.isCorrect -> "Chính xác! +${state.lastPointsEarned} điểm"
                                                    state.selectedOriginalIndex == null -> "Hết thời gian!"
                                                    state.supportsLoopUntilCorrect -> "Chưa đúng! Sẽ vòng lại câu này sau"
                                                    else -> "Chưa đúng rồi!"
                                                },
                                                style = MaterialTheme.typography.titleMedium,
                                                color = titleColor
                                            )
                                            if (state.isCorrect && state.streak >= 2 && !state.isRedemptionPhase) {
                                                Text(
                                                    text = "Chuỗi đúng ${state.streak} câu liên tiếp 🔥 (${state.streakMultiplierLabel})",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = if (isDark) StreakGold else StreakGoldDark
                                                )
                                            }
                                        }
                                    }

                                    if (state.mode != QuizMode.TEST_EXAM) {
                                        TextButton(onClick = onToggleExplanation) {
                                            Text(
                                                text = if (state.showExplanationSheet) "Ẩn giải thích" else "Giải thích",
                                                color = if (isDark) Color.White.copy(alpha = 0.85f) else TextbookIndigo
                                            )
                                        }
                                    }
                                }

                                AnimatedVisibility(visible = state.showExplanationSheet && state.mode != QuizMode.TEST_EXAM) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (isDark) Color.Black.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.9f),
                                        border = if (isDark) null else BorderStroke(1.dp, accentColor.copy(alpha = 0.22f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 10.dp)
                                    ) {
                                        Text(
                                            text = question.explanation,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (isDark) Color.White.copy(alpha = 0.94f) else LightOnBackground,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Button(
                                    onClick = onNextQuestion,
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = accentColor,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("next_question_button")
                                ) {
                                    Text(
                                        text = when {
                                            hasPendingRedemption -> "Vào gỡ điểm (${state.pendingBlockWrongQuestions.size} câu sai)"
                                            isEndOfQuizAfterRedemption -> "Xem kết quả tổng kết"
                                            state.isRedemptionPhase && isLast -> "Tiếp tục chặng tiếp theo"
                                            state.isRedemptionPhase -> "Câu gỡ điểm tiếp theo"
                                            isLast -> "Xem kết quả tổng kết"
                                            else -> "Câu tiếp theo"
                                        },
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        imageVector = if (isFinalActionToSummary) Icons.Rounded.EmojiEvents else Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            title = { Text("Thoát phiên ôn tập?") },
            text = { Text("Các câu bạn vừa trả lời sẽ được lưu vào lịch sử và tiến độ ôn tập.") },
            confirmButton = {
                Button(
                    onClick = {
                        showExitConfirm = false
                        onSavePartialSessionOnExit()
                        onExitArena()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WrongCrimson)
                ) {
                    Text("Thoát")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitConfirm = false }) {
                    Text("Tiếp tục làm")
                }
            }
        )
    }

    if (showTestLockedDialog) {
        AlertDialog(
            onDismissRequest = { showTestLockedDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = TextbookCrimson
                )
            },
            title = { Text("Không thể thoát Chế độ Kiểm tra") },
            text = {
                Text("Bạn đang trong môi trường làm bài tập trung (16 câu, 60 giây/câu). Nếu thoát ra màn hình 2 lần sẽ có cảnh báo kèm âm thanh, đến lần thứ 3 bài kiểm tra sẽ dừng ngay lập tức và chốt kết quả.")
            },
            confirmButton = {
                Button(
                    onClick = { showTestLockedDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = TextbookIndigo)
                ) {
                    Text("Tiếp tục làm bài")
                }
            }
        )
    }

    state.examLeaveWarningMessage?.let { warningText ->
        AlertDialog(
            onDismissRequest = {},
            icon = {
                Icon(
                    imageVector = Icons.Rounded.WarningAmber,
                    contentDescription = null,
                    tint = TextbookCrimson
                )
            },
            title = {
                Text(
                    text = if (state.examLeaveCount >= 2) "CẢNH BÁO NGHIÊM TRỌNG (${state.examLeaveCount}/3)" else "Cảnh báo rời màn hình (${state.examLeaveCount}/3)",
                    color = TextbookCrimson
                )
            },
            text = { Text(warningText) },
            confirmButton = {
                Button(
                    onClick = onDismissExamLeaveWarning,
                    colors = ButtonDefaults.buttonColors(containerColor = TextbookCrimson),
                    modifier = Modifier.testTag("dismiss_exam_warning_button")
                ) {
                    Text("Tôi đã hiểu, tiếp tục làm bài")
                }
            }
        )
    }
}

@Composable
private fun ArenaModeStatusStrip(
    state: QuizArenaUiState,
    isDark: Boolean,
    onSkipRedemption: () -> Unit,
    modifier: Modifier = Modifier
) {
    when {
        state.isRedemptionPhase -> {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isDark) StreakGold.copy(alpha = 0.22f) else Color(0xFFFFF5DB),
                border = BorderStroke(1.dp, StreakGold),
                modifier = modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "🎯 Gỡ điểm Chặng ${state.currentBlockNumber} (${state.redemptionIndex + 1}/${state.redemptionQuestions.size})",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = if (isDark) StreakGold else Color(0xFF7C3A00)
                        )
                        Text(
                            text = "Hoàn thành gỡ điểm các câu sai chặng 10 câu để đi tiếp",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isDark) Color.White.copy(alpha = 0.85f) else LightOnSurfaceVariant
                        )
                    }
                    TextButton(onClick = onSkipRedemption) {
                        Text(
                            text = "Bỏ qua",
                            color = if (isDark) Color.White else TextbookIndigo
                        )
                    }
                }
            }
        }
        state.supportsCheckpointRedemption -> {
            val blockEnd = (((state.currentIndex / 10) + 1) * 10).coerceAtMost(state.questions.size)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isDark) Color.White.copy(alpha = 0.1f) else Color.White.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, if (isDark) TextbookLavender.copy(alpha = 0.35f) else TextbookLavender),
                modifier = modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "${state.mode.title} • Chặng ${state.currentBlockNumber} (đến câu $blockEnd)",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = if (isDark) Color.White else TextbookIndigo
                    )
                    Text(
                        text = if (state.pendingBlockWrongQuestions.isNotEmpty()) {
                            "Gỡ điểm: ${state.pendingBlockWrongQuestions.size} câu"
                        } else {
                            "Đúng hết chặng"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (state.pendingBlockWrongQuestions.isNotEmpty()) {
                            if (isDark) StreakGold else TextbookCrimson
                        } else {
                            if (isDark) CorrectEmerald else CorrectEmeraldDark
                        }
                    )
                }
            }
        }
        state.mode == QuizMode.CORRECT_MASTERY -> {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isDark) Color.White.copy(alpha = 0.1f) else Color.White.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, if (isDark) TextbookLavender.copy(alpha = 0.35f) else TextbookLavender),
                modifier = modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "Xong ${state.completedUniqueIds.size}/${state.activeTotalNumber} • Thông thạo ${state.masteryAccuracyPercent}%/${state.masteryTargetPercent}%",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = if (isDark) Color.White else TextbookIndigo
                    )
                    Text(
                        text = "Đang vòng: ${state.loopedWrongIds.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isDark) StreakGold else TextbookIndigoMid
                    )
                }
            }
        }
        state.mode == QuizMode.TEST_EXAM -> {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isDark) TextbookCrimson.copy(alpha = 0.28f) else Color(0xFFFEF2F2),
                border = BorderStroke(1.dp, if (isDark) WrongCrimson else TextbookCrimson.copy(alpha = 0.45f)),
                modifier = modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = if (isDark) WrongCrimson else TextbookCrimson,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Chế độ Kiểm tra • Không thoát màn hình",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                            color = if (isDark) Color.White else TextbookCrimson
                        )
                    }
                    Text(
                        text = "Thoát: ${state.examLeaveCount}/3",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = JetBrainsMonoFamily
                        ),
                        color = if (state.examLeaveCount > 0) {
                            if (isDark) WrongCrimson else TextbookCrimson
                        } else {
                            if (isDark) Color.White else TextbookIndigo
                        }
                    )
                }
            }
        }
        state.mode == QuizMode.RETRY_WRONG -> {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isDark) Color.White.copy(alpha = 0.1f) else Color.White.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, if (isDark) TextbookLavender.copy(alpha = 0.35f) else TextbookLavender),
                modifier = modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "Chế độ Thử lại • Hoàn thành ${state.completedUniqueIds.size}/${state.activeTotalNumber}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = if (isDark) Color.White else TextbookIndigo
                    )
                    Text(
                        text = "Sai sẽ vòng lại",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isDark) StreakGold else TextbookIndigoMid
                    )
                }
            }
        }
    }
}

@Composable
private fun ArenaHudBar(
    currentNumber: Int,
    totalNumber: Int,
    streak: Int,
    multiplierLabel: String,
    isBookmarked: Boolean,
    soundEnabled: Boolean,
    isFocusedExamLocked: Boolean,
    onToggleBookmark: () -> Unit,
    onToggleSound: () -> Unit,
    onCloseClick: () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val hudTint = if (isDark) Color.White else TextbookIndigo

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onCloseClick,
                modifier = Modifier.testTag("arena_close_button")
            ) {
                Icon(
                    imageVector = if (isFocusedExamLocked) Icons.Rounded.Lock else Icons.Rounded.Close,
                    contentDescription = if (isFocusedExamLocked) "Đang khóa bài kiểm tra" else "Thoát bài thi",
                    tint = if (isFocusedExamLocked) TextbookCrimson else hudTint
                )
            }

            Surface(
                shape = CircleShape,
                color = if (isDark) Color.White.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.88f),
                border = if (isDark) null else BorderStroke(1.dp, TextbookLavender)
            ) {
                Text(
                    text = "$currentNumber/$totalNumber",
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily),
                    color = hudTint,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            StreakFlamePill(streak = streak, multiplierLabel = multiplierLabel)

            IconButton(
                onClick = onToggleSound,
                modifier = Modifier.testTag("arena_sound_button")
            ) {
                Icon(
                    imageVector = if (soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                    contentDescription = if (soundEnabled) "Tắt âm thanh" else "Bật âm thanh",
                    tint = if (soundEnabled) hudTint.copy(alpha = 0.9f) else hudTint.copy(alpha = 0.42f)
                )
            }

            IconButton(
                onClick = onToggleBookmark,
                modifier = Modifier.testTag("arena_bookmark_button")
            ) {
                Icon(
                    imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    contentDescription = if (isBookmarked) "Bỏ lưu câu hỏi" else "Lưu câu hỏi",
                    tint = if (isBookmarked) {
                        if (isDark) StreakGold else StreakGoldDark
                    } else {
                        hudTint.copy(alpha = 0.85f)
                    }
                )
            }
        }
    }
}

@Composable
private fun EmptyQuizSetView(isDark: Boolean, onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = if (isDark) CorrectEmerald else CorrectEmeraldDark,
            modifier = Modifier.size(72.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Không có câu hỏi nào trong mục này!",
            style = MaterialTheme.typography.headlineSmall,
            color = if (isDark) Color.White else TextbookIndigo,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Bạn đã hoàn thành hết hoặc chưa đánh dấu câu nào. Hãy chọn chế độ khác để tiếp tục luyện tập.",
            style = MaterialTheme.typography.bodyMedium,
            color = if (isDark) Color.White.copy(alpha = 0.8f) else LightOnSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onBack,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isDark) WaygroundViolet else TextbookIndigo
            )
        ) {
            Text("Quay lại Trang chủ")
        }
    }
}

@Composable
private fun QuizSummaryView(
    state: QuizArenaUiState,
    isDark: Boolean,
    onRetryWrong: () -> Unit,
    onRetryNewSessionAttempt: () -> Unit,
    onReplay: () -> Unit,
    onExit: () -> Unit
) {
    val total = state.records.size.coerceAtLeast(1)
    val accuracy = (state.correctCount * 100f / total).toInt()
    val wrongCount = state.records.count { !it.isCorrect }
    var showOnlyWrong by remember { mutableStateOf(false) }

    val displayedRecords = if (showOnlyWrong) state.records.filter { !it.isCorrect } else state.records

    val feedbackTitle = when {
        state.terminatedByLeavingApp -> "Bài kiểm tra đã bị khóa!"
        state.mode == QuizMode.CORRECT_MASTERY && state.isMasteryGoalAchieved ->
            "Đạt mục tiêu thông thạo ${state.masteryTargetPercent}%!"
        state.mode == QuizMode.CORRECT_MASTERY ->
            "Thông thạo ${state.masteryAccuracyPercent}% / Mục tiêu ${state.masteryTargetPercent}%"
        accuracy >= 90 -> "Xuất sắc! Bậc thầy Triết học"
        accuracy >= 75 -> "Rất tốt! Nắm chắc kiến thức"
        accuracy >= 50 -> "Khá ổn! Cố gắng thêm nhé"
        else -> "Cần ôn kỹ lại các khái niệm nhé!"
    }

    val primaryTextColor = if (isDark) Color.White else TextbookIndigo
    val secondaryTextColor = if (isDark) Color.White.copy(alpha = 0.75f) else LightOnSurfaceVariant

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
        if (state.terminatedByLeavingApp) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (isDark) WrongCrimson.copy(alpha = 0.24f) else Color(0xFFFEF2F2),
                    border = BorderStroke(1.5.dp, if (isDark) WrongCrimson else TextbookCrimson),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("test_terminated_banner")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = if (isDark) WrongCrimson else TextbookCrimson,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Bạn đã thoát khỏi màn hình kiểm tra đến lần thứ ${state.examLeaveCount.coerceAtLeast(3)}. Bài thi đã tự động dừng lại, không thể làm tiếp và đây là kết quả chính thức.",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = if (isDark) Color.White else TextbookCrimson
                        )
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = if (isDark) Color.White.copy(alpha = 0.1f) else Color.White.copy(alpha = 0.94f),
                border = BorderStroke(
                    width = if (isDark) 1.dp else 1.2.dp,
                    color = if (isDark) Color.White.copy(alpha = 0.18f) else TextbookLavender
                ),
                shadowElevation = if (isDark) 0.dp else 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (!state.terminatedByLeavingApp) {
                        Surface(
                            shape = CircleShape,
                            color = if (isDark) StreakGold.copy(alpha = 0.2f) else StreakGold.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, StreakGold.copy(alpha = 0.5f))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Celebration,
                                    contentDescription = null,
                                    tint = if (isDark) StreakGold else StreakGoldDark,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Chúc mừng bạn đã hoàn thành!",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (isDark) StreakGold else StreakGoldDark
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                    }
                    val displayedRingPercent = if (state.mode == QuizMode.CORRECT_MASTERY) {
                        state.masteryAccuracyPercent
                    } else {
                        accuracy
                    }
                    val displayedRingProgress = if (state.mode == QuizMode.CORRECT_MASTERY) {
                        state.firstTryCorrectCount.toFloat() / total.toFloat()
                    } else {
                        state.correctCount.toFloat() / total.toFloat()
                    }
                    MasteryRingCanvas(
                        progress = displayedRingProgress,
                        ringColor = when {
                            displayedRingPercent >= 50 && isDark -> CorrectEmerald
                            displayedRingPercent >= 50 -> CorrectEmeraldDark
                            isDark -> StreakGold
                            else -> StreakGoldDark
                        },
                        trackColor = if (isDark) Color.White.copy(alpha = 0.18f) else TextbookLavenderSoft,
                        strokeWidth = 11.dp,
                        modifier = Modifier.size(116.dp),
                        centerContent = {
                            Text(
                                text = "$displayedRingPercent%",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = JetBrainsMonoFamily
                                ),
                                color = primaryTextColor
                            )
                            Text(
                                text = if (state.mode == QuizMode.CORRECT_MASTERY) {
                                    "${state.firstTryCorrectCount}/$total lần đầu"
                                } else {
                                    "${state.correctCount}/$total"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = secondaryTextColor
                            )
                        }
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = feedbackTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        color = primaryTextColor,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = buildString {
                            append(state.mode.title)
                            if (state.supportsUnlimitedSessionAttempts) {
                                append(" • Phiên #${state.sessionAttempt}")
                            }
                            if (state.redeemedSuccessCount > 0) {
                                append(" • Gỡ điểm +${state.redeemedSuccessCount} câu")
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = secondaryTextColor
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SummaryStatChip(
                            label = "Điểm số",
                            value = "${state.score}",
                            accent = if (isDark) StreakGold else StreakGoldDark,
                            isDark = isDark,
                            modifier = Modifier.weight(1f)
                        )
                        SummaryStatChip(
                            label = "Chuỗi max",
                            value = "${state.maxStreak} 🔥",
                            accent = if (isDark) Color(0xFFFF8A5B) else StreakFlame,
                            isDark = isDark,
                            modifier = Modifier.weight(1f)
                        )
                        SummaryStatChip(
                            label = "Thời gian",
                            value = "${state.sessionDurationSeconds}s",
                            accent = if (isDark) Color(0xFF7DD3FC) else TextbookIndigoMid,
                            isDark = isDark,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (state.supportsUnlimitedSessionAttempts) {
                        Button(
                            onClick = onRetryNewSessionAttempt,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (state.mode == QuizMode.CORRECT_MASTERY && !state.isMasteryGoalAchieved) {
                                    TextbookCrimson
                                } else {
                                    TextbookIndigo
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("retry_session_attempt_button")
                        ) {
                            Icon(Icons.Rounded.Replay, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (state.mode == QuizMode.CORRECT_MASTERY && !state.isMasteryGoalAchieved) {
                                    "Thử lại phiên #${state.sessionAttempt + 1} để đạt ${state.masteryTargetPercent}%"
                                } else {
                                    "Thực hành lại phiên mới (#${state.sessionAttempt + 1})"
                                }
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    } else if (wrongCount > 0 && !state.terminatedByLeavingApp) {
                        Button(
                            onClick = onRetryWrong,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isDark) WrongCrimson else TextbookCrimson
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("retry_wrong_button")
                        ) {
                            Icon(Icons.Rounded.Replay, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Thử lại ngay $wrongCount câu sai")
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (!state.terminatedByLeavingApp) {
                            OutlinedButton(
                                onClick = onReplay,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (isDark) Color.White.copy(alpha = 0.35f) else TextbookIndigo
                                ),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = primaryTextColor
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text("Làm đề mới")
                            }
                        }
                        Button(
                            onClick = onExit,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isDark) WaygroundViolet else TextbookIndigo
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("summary_home_button")
                        ) {
                            Text("Trang chủ")
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Chi tiết bài làm",
                    style = MaterialTheme.typography.titleLarge,
                    color = primaryTextColor
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !showOnlyWrong,
                        onClick = { showOnlyWrong = false },
                        label = { Text("Tất cả ($total)") },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = if (isDark) Color.Transparent else Color.White.copy(alpha = 0.85f),
                            selectedContainerColor = if (isDark) WaygroundViolet else TextbookIndigo,
                            selectedLabelColor = Color.White,
                            labelColor = if (isDark) Color.White.copy(alpha = 0.8f) else TextbookIndigo
                        )
                    )
                    if (wrongCount > 0) {
                        FilterChip(
                            selected = showOnlyWrong,
                            onClick = { showOnlyWrong = true },
                            label = { Text("Câu sai ($wrongCount)") },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = if (isDark) Color.Transparent else Color.White.copy(alpha = 0.85f),
                                selectedContainerColor = if (isDark) WrongCrimson else TextbookCrimson,
                                selectedLabelColor = Color.White,
                                labelColor = if (isDark) Color.White.copy(alpha = 0.8f) else TextbookCrimson
                            )
                        )
                    }
                }
            }
        }

        itemsIndexed(displayedRecords) { _, rec ->
            ReviewRecordCard(record = rec, isDark = isDark)
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
        }

        if (!state.terminatedByLeavingApp) {
            FireworksCelebrationOverlay(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("summary_fireworks_overlay")
            )
        }
    }
}

private data class FireworkBurstSpec(
    val cxFraction: Float,
    val cyFraction: Float,
    val launchDelaySec: Float,
    val primaryColor: Color,
    val secondaryColor: Color,
    val particleCount: Int = 26,
    val radiusScale: Float = 1f
)

@Composable
private fun FireworksCelebrationOverlay(modifier: Modifier = Modifier) {
    var elapsedSec by remember { mutableFloatStateOf(0f) }
    val totalDurationSec = 14f

    LaunchedEffect(Unit) {
        val startNanos = System.nanoTime()
        while (true) {
            withFrameNanos { frameNanos ->
                elapsedSec = ((frameNanos - startNanos) / 1_000_000_000f).coerceAtLeast(0f)
            }
            if (elapsedSec >= totalDurationSec) break
        }
    }

    if (elapsedSec >= totalDurationSec) return

    val bursts = remember {
        listOf(
            FireworkBurstSpec(0.22f, 0.22f, 0.05f, Color(0xFFFFD54F), Color(0xFFFF5252), 28, 1.05f),
            FireworkBurstSpec(0.78f, 0.20f, 0.35f, Color(0xFF34D399), Color(0xFF60A5FA), 26, 1.0f),
            FireworkBurstSpec(0.50f, 0.15f, 0.70f, Color(0xFFFF4081), Color(0xFFFFEA00), 32, 1.18f),
            FireworkBurstSpec(0.30f, 0.36f, 1.15f, Color(0xFFA78BFA), Color(0xFFF472B6), 24, 0.92f),
            FireworkBurstSpec(0.72f, 0.34f, 1.55f, Color(0xFF38BDF8), Color(0xFFFBBF24), 26, 0.96f),
            FireworkBurstSpec(0.52f, 0.24f, 2.05f, Color(0xFFFB7185), Color(0xFF4ADE80), 30, 1.10f)
        )
    }

    val cycleLengthSec = 3.4f
    val globalFade = if (elapsedSec > totalDurationSec - 1.5f) {
        ((totalDurationSec - elapsedSec) / 1.5f).coerceIn(0f, 1f)
    } else {
        1f
    }

    Canvas(modifier = modifier) {
        val maxRadius = size.minDimension * 0.22f
        val rocketDur = 0.34f
        val explodeDur = 1.45f

        for (cycle in 0..3) {
            val cycleOffset = cycle * cycleLengthSec
            bursts.forEachIndexed { burstIdx, spec ->
                val localT = elapsedSec - (cycleOffset + spec.launchDelaySec)
                if (localT < 0f || localT > rocketDur + explodeDur) return@forEachIndexed

                val cx = size.width * spec.cxFraction
                val cy = size.height * spec.cyFraction

                if (localT < rocketDur) {
                    val p = (localT / rocketDur).coerceIn(0f, 1f)
                    val easedP = 1f - (1f - p) * (1f - p)
                    val startY = size.height * 0.65f
                    val curY = startY + (cy - startY) * easedP
                    val tailY = curY + 34f * (1f - p * 0.5f)
                    drawLine(
                        color = spec.primaryColor.copy(alpha = 0.85f * globalFade),
                        start = Offset(cx, tailY),
                        end = Offset(cx, curY),
                        strokeWidth = 4.5f
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.95f * globalFade),
                        radius = 5f,
                        center = Offset(cx, curY)
                    )
                } else {
                    val expT = ((localT - rocketDur) / explodeDur).coerceIn(0f, 1f)
                    val easeOut = 1f - (1f - expT) * (1f - expT) * (1f - expT)
                    val alpha = (1f - expT).coerceIn(0f, 1f) * globalFade

                    // Central burst glow in first 0.25s
                    if (expT < 0.22f) {
                        val flashAlpha = (1f - expT / 0.22f) * 0.55f * globalFade
                        drawCircle(
                            color = Color.White.copy(alpha = flashAlpha),
                            radius = 28f * (1f + expT * 2f),
                            center = Offset(cx, cy)
                        )
                    }

                    val gravityOffset = 75f * expT * expT
                    val count = spec.particleCount
                    for (i in 0 until count) {
                        val angle = (2.0 * kotlin.math.PI * i / count) + (burstIdx * 0.31)
                        val speedFactor = if (i % 2 == 0) 1.0f else 0.72f
                        val dist = maxRadius * spec.radiusScale * speedFactor * easeOut
                        val px = cx + (kotlin.math.cos(angle) * dist).toFloat()
                        val py = cy + (kotlin.math.sin(angle) * dist).toFloat() + gravityOffset
                        val tailDist = dist * 0.82f
                        val tx = cx + (kotlin.math.cos(angle) * tailDist).toFloat()
                        val ty = cy + (kotlin.math.sin(angle) * tailDist).toFloat() + gravityOffset * 0.85f

                        val particleColor = if (i % 2 == 0) spec.primaryColor else spec.secondaryColor
                        drawLine(
                            color = particleColor.copy(alpha = alpha * 0.78f),
                            start = Offset(tx, ty),
                            end = Offset(px, py),
                            strokeWidth = if (i % 2 == 0) 3.6f else 2.6f
                        )
                        drawCircle(
                            color = particleColor.copy(alpha = alpha),
                            radius = if (i % 3 == 0) 5.2f else 3.8f,
                            center = Offset(px, py)
                        )
                    }

                    // Inner glittering ring
                    val innerCount = 10
                    for (j in 0 until innerCount) {
                        val angle = (2.0 * kotlin.math.PI * j / innerCount) + 0.15
                        val innerDist = maxRadius * 0.42f * spec.radiusScale * easeOut
                        val px = cx + (kotlin.math.cos(angle) * innerDist).toFloat()
                        val py = cy + (kotlin.math.sin(angle) * innerDist).toFloat() + gravityOffset * 0.7f
                        drawCircle(
                            color = Color.White.copy(alpha = alpha * 0.9f),
                            radius = 2.8f,
                            center = Offset(px, py)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryStatChip(
    label: String,
    value: String,
    accent: Color,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isDark) Color.Black.copy(alpha = 0.25f) else TextbookLavenderSoft.copy(alpha = 0.55f),
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
                color = accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (isDark) Color.White.copy(alpha = 0.72f) else LightOnSurfaceVariant
            )
        }
    }
}

@Composable
private fun ReviewRecordCard(record: AnsweredRecord, isDark: Boolean) {
    val q = record.question
    val correctColor = if (isDark) CorrectEmerald else CorrectEmeraldDark
    val wrongColor = if (isDark) WrongCrimson else TextbookCrimson
    val borderColor = if (record.isCorrect) correctColor.copy(alpha = 0.6f) else wrongColor.copy(alpha = 0.6f)
    val correctText = q.options.getOrElse(q.correctIndex) { "" }
    val selectedText = record.selectedOriginalIndex?.let { q.options.getOrNull(it) }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.94f)
        ),
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Câu ${q.id}",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isDark) StreakGold else TextbookIndigo
                )
                Text(
                    text = when {
                        record.wasRedeemed -> "Đã gỡ điểm (+${record.pointsEarned}đ)"
                        record.isCorrect && record.attemptsOnQuestion > 1 -> "Đúng sau ${record.attemptsOnQuestion} lần (+${record.pointsEarned}đ)"
                        record.isCorrect -> "Đúng (+${record.pointsEarned}đ)"
                        selectedText == null -> "Chưa làm / Hết giờ"
                        else -> "Sai"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (record.isCorrect) correctColor else wrongColor
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = q.question,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = if (isDark) Color.White else LightOnBackground
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (!record.isCorrect && selectedText != null) {
                Text(
                    text = "Bạn chọn: $selectedText",
                    style = MaterialTheme.typography.bodySmall,
                    color = wrongColor
                )
                Spacer(modifier = Modifier.height(4.dp))
            }

            Text(
                text = "Đáp án đúng: $correctText",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = correctColor
            )

            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isDark) Color.Black.copy(alpha = 0.24f) else TextbookLavenderSoft.copy(alpha = 0.48f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Giải thích: ${q.explanation}",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isDark) Color.White.copy(alpha = 0.86f) else LightOnBackground,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
    }
}
