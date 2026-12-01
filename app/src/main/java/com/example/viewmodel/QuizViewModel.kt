package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.QuizSoundManager
import com.example.data.repository.QuizRepository
import com.example.model.AnsweredRecord
import com.example.model.ChapterUnit
import com.example.model.PhilosophyTopic
import com.example.model.Question
import com.example.model.QuizMode
import com.example.model.QuizOptionDisplay
import com.example.model.QuizSettings
import com.example.model.QuizStartConfig
import kotlin.random.Random
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QuizArenaUiState(
    val isLoading: Boolean = true,
    val isEmptySet: Boolean = false,
    val mode: QuizMode = QuizMode.PRACTICE,
    val topicId: Int = 0,
    val chapterUnitId: Int = 0,
    val masteryTargetPercent: Int = 80,
    val sessionAttempt: Int = 1,
    val questions: List<Question> = emptyList(),
    val totalUniqueQuestions: Int = 0,
    val currentIndex: Int = 0,
    val currentOptions: List<QuizOptionDisplay> = emptyList(),
    val selectedOriginalIndex: Int? = null,
    val isAnswered: Boolean = false,
    val isCorrect: Boolean = false,
    val lastPointsEarned: Int = 0,
    val showExplanationSheet: Boolean = false,
    val score: Int = 0,
    val streak: Int = 0,
    val maxStreak: Int = 0,
    val correctCount: Int = 0,
    val firstTryCorrectCount: Int = 0,
    val completedUniqueIds: Set<Int> = emptySet(),
    val attemptedQuestionCounts: Map<Int, Int> = emptyMap(),
    val loopedWrongIds: Set<Int> = emptySet(),
    val currentQuestionAttempts: Int = 1,
    val lastLoopBackNotice: String? = null,
    val pendingBlockWrongQuestions: List<Question> = emptyList(),
    val isRedemptionPhase: Boolean = false,
    val redemptionQuestions: List<Question> = emptyList(),
    val redemptionIndex: Int = 0,
    val redeemedSuccessCount: Int = 0,
    val examLeaveCount: Int = 0,
    val isExamViolationActive: Boolean = false,
    val examLeaveWarningMessage: String? = null,
    val pendingExamAlertOnResume: Boolean = false,
    val timerEnabled: Boolean = false,
    val totalMillisPerQuestion: Long = 25_000L,
    val remainingMillis: Long = 25_000L,
    val bookmarkedIds: Set<Int> = emptySet(),
    val records: List<AnsweredRecord> = emptyList(),
    val isFinished: Boolean = false,
    val terminatedByLeavingApp: Boolean = false,
    val sessionDurationSeconds: Int = 0,
    val hasSavedSession: Boolean = false,
    val hapticFeedbackEnabled: Boolean = true,
    val soundEnabled: Boolean = true
) {
    val currentQuestion: Question?
        get() = if (isRedemptionPhase) {
            redemptionQuestions.getOrNull(redemptionIndex)
        } else {
            questions.getOrNull(currentIndex)
        }

    val supportsCheckpointRedemption: Boolean
        get() = mode == QuizMode.PRACTICE || mode == QuizMode.TOPIC_PRACTICE

    val supportsLoopUntilCorrect: Boolean
        get() = mode == QuizMode.CORRECT_MASTERY || mode == QuizMode.RETRY_WRONG

    val supportsUnlimitedSessionAttempts: Boolean
        get() = mode == QuizMode.CORRECT_MASTERY || mode == QuizMode.RETRY_WRONG

    val isFocusedExamLocked: Boolean
        get() = mode == QuizMode.TEST_EXAM && !isFinished && !isEmptySet && !isLoading

    val isCurrentQuestionLoopedBack: Boolean
        get() = supportsLoopUntilCorrect && (currentQuestion?.id?.let { loopedWrongIds.contains(it) } == true)

    val activeQuestionNumber: Int
        get() = when {
            isRedemptionPhase -> redemptionIndex + 1
            supportsLoopUntilCorrect -> completedUniqueIds.size.coerceAtMost(totalUniqueQuestions.coerceAtLeast(1))
            else -> currentIndex + 1
        }

    val activeTotalNumber: Int
        get() = when {
            isRedemptionPhase -> redemptionQuestions.size
            supportsLoopUntilCorrect -> totalUniqueQuestions.coerceAtLeast(questions.size)
            else -> questions.size
        }

    val currentBlockNumber: Int
        get() = (currentIndex / 10) + 1

    val masteryAccuracyPercent: Int
        get() {
            val denom = totalUniqueQuestions.coerceAtLeast(questions.size)
            return if (denom == 0) 0 else ((firstTryCorrectCount * 100f) / denom).toInt()
        }

    val isMasteryGoalAchieved: Boolean
        get() = masteryAccuracyPercent >= masteryTargetPercent

    val streakMultiplierLabel: String
        get() = when {
            streak >= 6 -> "2.0x"
            streak >= 4 -> "1.5x"
            streak >= 2 -> "1.25x"
            else -> "1.0x"
        }

    val hasPendingCheckpointRedemption: Boolean
        get() = supportsCheckpointRedemption &&
            !isRedemptionPhase &&
            pendingBlockWrongQuestions.isNotEmpty() &&
            (((currentIndex + 1) % 10 == 0) || (currentIndex == questions.lastIndex))
}

class QuizViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = QuizRepository(application.applicationContext)
    private val soundManager = QuizSoundManager(application.applicationContext)

    private val _uiState = MutableStateFlow(QuizArenaUiState())
    val uiState: StateFlow<QuizArenaUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var sessionStartMillis: Long = 0L
    private var cachedSettings: QuizSettings = QuizSettings()
    private var isArenaSessionActive: Boolean = false
    private var isArenaInForeground: Boolean = true

    init {
        viewModelScope.launch {
            repository.progressFlow.collect { list ->
                val bookmarked = list.filter { it.isBookmarked }.map { it.questionId }.toSet()
                _uiState.update { it.copy(bookmarkedIds = bookmarked) }
            }
        }
        viewModelScope.launch {
            repository.settingsFlow.collect { settings ->
                cachedSettings = settings
                _uiState.update {
                    it.copy(
                        soundEnabled = settings.soundEnabled,
                        hapticFeedbackEnabled = settings.hapticFeedback
                    )
                }
                updateBgmState()
            }
        }
    }

    fun setArenaForeground(inForeground: Boolean) {
        isArenaInForeground = inForeground
        updateBgmState()
    }

    fun stopBgmOnArenaExit() {
        isArenaSessionActive = false
        isArenaInForeground = false
        soundManager.stopBgm()
    }

    private fun updateBgmState() {
        val state = _uiState.value
        val shouldPlay = isArenaSessionActive &&
            isArenaInForeground &&
            !state.isLoading &&
            !state.isEmptySet &&
            !state.isFinished &&
            state.soundEnabled
        if (shouldPlay) {
            soundManager.startOrResumeBgm()
        } else if (!isArenaSessionActive || state.isFinished || state.isEmptySet) {
            soundManager.stopBgm()
        } else {
            soundManager.pauseBgm()
        }
    }

    fun startQuiz(config: QuizStartConfig) {
        timerJob?.cancel()
        isArenaSessionActive = false
        soundManager.stopBgm()
        viewModelScope.launch {
            _uiState.value = QuizArenaUiState(
                isLoading = true,
                mode = config.mode,
                topicId = config.topicId,
                chapterUnitId = config.chapterUnitId,
                masteryTargetPercent = config.masteryTargetPercent,
                sessionAttempt = config.sessionAttempt
            )
            val allQuestions = repository.getAllQuestions()
            val progressList = repository.progressFlow.first()
            val progressMap = progressList.associateBy { it.questionId }
            val settings = repository.settingsFlow.first()
            cachedSettings = settings

            val selectedQuestions: List<Question> = when (config.mode) {
                QuizMode.PRACTICE -> {
                    if (config.questionIds.isNotEmpty()) {
                        val map = allQuestions.associateBy { it.id }
                        config.questionIds.mapNotNull { map[it] }.shuffled()
                    } else {
                        allQuestions.shuffled()
                    }
                }
                QuizMode.CORRECT_MASTERY -> {
                    if (config.questionIds.isNotEmpty()) {
                        val map = allQuestions.associateBy { it.id }
                        config.questionIds.mapNotNull { map[it] }.shuffled()
                    } else {
                        allQuestions.shuffled()
                    }
                }
                QuizMode.TEST_EXAM -> {
                    if (config.questionIds.isNotEmpty()) {
                        val map = allQuestions.associateBy { it.id }
                        config.questionIds.mapNotNull { map[it] }.shuffled()
                    } else {
                        val t1 = allQuestions.filter { it.topic == 1 }.shuffled().take(4)
                        val t2 = allQuestions.filter { it.topic == 2 }.shuffled().take(6)
                        val t3 = allQuestions.filter { it.topic == 3 }.shuffled().take(6)
                        (t1 + t2 + t3).shuffled()
                    }
                }
                QuizMode.RETRY_WRONG -> {
                    val wrongOnes = allQuestions.filter { q ->
                        val p = progressMap[q.id]
                        p != null && p.wrongCount > 0 && !p.isMastered
                    }
                    wrongOnes.shuffled()
                }
                QuizMode.BOOKMARKED -> {
                    allQuestions.filter { progressMap[it.id]?.isBookmarked == true }.shuffled()
                }
                QuizMode.TOPIC_PRACTICE -> {
                    val unit = ChapterUnit.fromId(config.chapterUnitId)
                    val filtered = when {
                        unit != null -> allQuestions.filter { ChapterUnit.unitForQuestion(it) == unit }
                        config.topicId != 0 -> allQuestions.filter { it.topic == config.topicId }
                        else -> allQuestions
                    }
                    if (config.questionIds.isNotEmpty()) {
                        val map = filtered.associateBy { it.id }
                        config.questionIds.mapNotNull { map[it] }.shuffled()
                    } else {
                        filtered.shuffled()
                    }
                }
                QuizMode.CUSTOM -> {
                    if (config.questionIds.isNotEmpty()) {
                        val map = allQuestions.associateBy { it.id }
                        config.questionIds.mapNotNull { map[it] }.shuffled()
                    } else {
                        allQuestions.shuffled().take(config.mode.defaultQuestionCount)
                    }
                }
            }

            if (selectedQuestions.isEmpty()) {
                isArenaSessionActive = false
                _uiState.update { it.copy(isLoading = false, isEmptySet = true) }
                updateBgmState()
                return@launch
            }

            val effectiveTimerEnabled = when (config.mode) {
                QuizMode.PRACTICE, QuizMode.CORRECT_MASTERY, QuizMode.RETRY_WRONG, QuizMode.TOPIC_PRACTICE -> false
                QuizMode.TEST_EXAM -> true
                else -> settings.timerEnabled
            }
            val totalMs = when (config.mode) {
                QuizMode.TEST_EXAM -> 60_000L
                else -> settings.secondsPerQuestion * 1000L
            }

            sessionStartMillis = System.currentTimeMillis()
            val firstQuestion = selectedQuestions.first()

            _uiState.update { state ->
                state.copy(
                    isLoading = false,
                    isEmptySet = false,
                    mode = config.mode,
                    topicId = config.topicId,
                    chapterUnitId = config.chapterUnitId,
                    masteryTargetPercent = config.masteryTargetPercent,
                    sessionAttempt = config.sessionAttempt,
                    questions = selectedQuestions,
                    totalUniqueQuestions = selectedQuestions.size,
                    currentIndex = 0,
                    currentOptions = buildDisplayOptions(firstQuestion, shuffle = true),
                    timerEnabled = effectiveTimerEnabled,
                    totalMillisPerQuestion = totalMs,
                    remainingMillis = totalMs,
                    hapticFeedbackEnabled = settings.hapticFeedback,
                    soundEnabled = settings.soundEnabled
                )
            }
            isArenaSessionActive = true
            isArenaInForeground = true
            updateBgmState()
            startQuestionTimerIfNeeded()
        }
    }

    fun retryNewSessionAttempt() {
        val current = _uiState.value
        val uniqueQuestions = current.questions.distinctBy { it.id }.shuffled()
        if (uniqueQuestions.isEmpty()) return
        timerJob?.cancel()
        sessionStartMillis = System.currentTimeMillis()
        val first = uniqueQuestions.first()
        _uiState.value = QuizArenaUiState(
            isLoading = false,
            mode = current.mode,
            topicId = current.topicId,
            chapterUnitId = current.chapterUnitId,
            masteryTargetPercent = current.masteryTargetPercent,
            sessionAttempt = current.sessionAttempt + 1,
            questions = uniqueQuestions,
            totalUniqueQuestions = uniqueQuestions.size,
            currentIndex = 0,
            currentOptions = buildDisplayOptions(first, shuffle = true),
            timerEnabled = false,
            totalMillisPerQuestion = current.totalMillisPerQuestion,
            remainingMillis = current.totalMillisPerQuestion,
            bookmarkedIds = current.bookmarkedIds,
            hapticFeedbackEnabled = cachedSettings.hapticFeedback,
            soundEnabled = cachedSettings.soundEnabled
        )
        isArenaSessionActive = true
        isArenaInForeground = true
        updateBgmState()
    }

    fun restartWithWrongQuestionsFromSummary() {
        val wrongQuestions = _uiState.value.records.filter { !it.isCorrect }.map { it.question }.distinctBy { it.id }.shuffled()
        if (wrongQuestions.isEmpty()) return
        timerJob?.cancel()
        sessionStartMillis = System.currentTimeMillis()
        val first = wrongQuestions.first()
        _uiState.value = QuizArenaUiState(
            isLoading = false,
            mode = QuizMode.RETRY_WRONG,
            topicId = _uiState.value.topicId,
            sessionAttempt = 1,
            questions = wrongQuestions,
            totalUniqueQuestions = wrongQuestions.size,
            currentIndex = 0,
            currentOptions = buildDisplayOptions(first, shuffle = true),
            timerEnabled = false,
            totalMillisPerQuestion = cachedSettings.secondsPerQuestion * 1000L,
            remainingMillis = cachedSettings.secondsPerQuestion * 1000L,
            bookmarkedIds = _uiState.value.bookmarkedIds,
            hapticFeedbackEnabled = cachedSettings.hapticFeedback,
            soundEnabled = cachedSettings.soundEnabled
        )
        isArenaSessionActive = true
        isArenaInForeground = true
        updateBgmState()
    }

    private fun buildDisplayOptions(question: Question, shuffle: Boolean = true): List<QuizOptionDisplay> {
        val labels = listOf("A", "B", "C", "D")
        val indexed = question.options.mapIndexed { idx, text -> idx to text }
        val ordered = if (shuffle) indexed.shuffled() else indexed
        return ordered.mapIndexed { displayIdx, (origIdx, rawText) ->
            QuizOptionDisplay(
                originalIndex = origIdx,
                label = labels.getOrElse(displayIdx) { "?" },
                text = rawText
            )
        }
    }

    private fun startQuestionTimerIfNeeded() {
        timerJob?.cancel()
        val state = _uiState.value
        if (!state.timerEnabled || state.isAnswered || state.isFinished || state.examLeaveWarningMessage != null) return

        timerJob = viewModelScope.launch {
            while (true) {
                delay(100L)
                val current = _uiState.value
                if (current.isAnswered || current.isFinished || current.examLeaveWarningMessage != null) break
                val nextRemaining = (current.remainingMillis - 100L).coerceAtLeast(0L)
                _uiState.update { it.copy(remainingMillis = nextRemaining) }
                if (nextRemaining <= 0L) {
                    submitAnswer(selectedOriginalIndex = null)
                    break
                }
            }
        }
    }

    fun submitAnswer(selectedOriginalIndex: Int?) {
        val current = _uiState.value
        val question = current.currentQuestion ?: return
        if (current.isAnswered || current.isFinished || current.examLeaveWarningMessage != null) return

        // 1. Redemption phase handling for Chế độ Thực hành & Luyện theo chuyên đề (every 10 questions)
        if (current.isRedemptionPhase) {
            timerJob?.cancel()
            val isCorrect = selectedOriginalIndex != null && selectedOriginalIndex == question.correctIndex
            if (selectedOriginalIndex != null) {
                if (isCorrect) soundManager.playCorrect(current.soundEnabled)
                else soundManager.playWrong(current.soundEnabled)
            }
            val redeemedPoints = if (isCorrect) 100 else 0
            val updatedRecords = if (isCorrect) {
                current.records.map { rec ->
                    if (rec.question.id == question.id) {
                        rec.copy(
                            selectedOriginalIndex = selectedOriginalIndex,
                            isCorrect = true,
                            pointsEarned = redeemedPoints,
                            wasRedeemed = true,
                            attemptsOnQuestion = rec.attemptsOnQuestion + 1
                        )
                    } else rec
                }
            } else {
                current.records
            }

            _uiState.update { state ->
                state.copy(
                    selectedOriginalIndex = selectedOriginalIndex,
                    isAnswered = true,
                    isCorrect = isCorrect,
                    lastPointsEarned = redeemedPoints,
                    showExplanationSheet = cachedSettings.autoShowExplanation || !isCorrect,
                    score = state.score + redeemedPoints,
                    correctCount = state.correctCount + if (isCorrect) 1 else 0,
                    redeemedSuccessCount = state.redeemedSuccessCount + if (isCorrect) 1 else 0,
                    records = updatedRecords
                )
            }

            viewModelScope.launch {
                repository.recordAnswer(question.id, isCorrect)
            }
            return
        }

        // 2. Single choice per screen + loop-back until answered correctly (Chế độ Câu đúng & Chế độ Thử lại)
        if (current.supportsLoopUntilCorrect) {
            timerJob?.cancel()
            val isCorrect = selectedOriginalIndex != null && selectedOriginalIndex == question.correctIndex
            if (selectedOriginalIndex != null) {
                if (isCorrect) soundManager.playCorrect(current.soundEnabled)
                else soundManager.playWrong(current.soundEnabled)
            }

            val attemptNum = (current.attemptedQuestionCounts[question.id] ?: 0) + 1
            val updatedAttemptMap = current.attemptedQuestionCounts + (question.id to attemptNum)
            val firstTry = attemptNum == 1

            val newStreak = if (isCorrect) current.streak + 1 else 0
            val newMaxStreak = maxOf(current.maxStreak, newStreak)
            val multiplier = when {
                newStreak >= 6 -> 2.0f
                newStreak >= 4 -> 1.5f
                newStreak >= 2 -> 1.25f
                else -> 1.0f
            }
            val pointsEarned = if (isCorrect) {
                if (firstTry) ((100 + 20) * multiplier).toInt() else 50
            } else {
                0
            }

            val updatedQuestions = if (isCorrect) {
                current.questions
            } else {
                val mutable = current.questions.toMutableList()
                val remainingAhead = mutable.size - 1 - current.currentIndex
                val insertIndex = if (remainingAhead >= 6) {
                    (current.currentIndex + 4 + Random.nextInt(4)).coerceAtMost(mutable.size)
                } else {
                    mutable.size
                }
                mutable.add(insertIndex, question)
                mutable
            }

            val newCompletedIds = if (isCorrect) {
                current.completedUniqueIds + question.id
            } else {
                current.completedUniqueIds
            }
            val newLoopedWrongIds = if (isCorrect) {
                current.loopedWrongIds - question.id
            } else {
                current.loopedWrongIds + question.id
            }

            val newRecord = AnsweredRecord(
                question = question,
                displayedOptions = current.currentOptions,
                selectedOriginalIndex = selectedOriginalIndex,
                isCorrect = isCorrect,
                pointsEarned = pointsEarned,
                attemptsOnQuestion = attemptNum
            )
            val existingIdx = current.records.indexOfFirst { it.question.id == question.id }
            val updatedRecords = if (existingIdx >= 0) {
                current.records.toMutableList().apply { set(existingIdx, newRecord) }
            } else {
                current.records + newRecord
            }

            _uiState.update { state ->
                state.copy(
                    questions = updatedQuestions,
                    selectedOriginalIndex = selectedOriginalIndex,
                    isAnswered = true,
                    isCorrect = isCorrect,
                    lastPointsEarned = pointsEarned,
                    showExplanationSheet = cachedSettings.autoShowExplanation || !isCorrect,
                    score = state.score + pointsEarned,
                    streak = newStreak,
                    maxStreak = newMaxStreak,
                    correctCount = newCompletedIds.size,
                    firstTryCorrectCount = state.firstTryCorrectCount + if (isCorrect && firstTry) 1 else 0,
                    completedUniqueIds = newCompletedIds,
                    attemptedQuestionCounts = updatedAttemptMap,
                    loopedWrongIds = newLoopedWrongIds,
                    currentQuestionAttempts = attemptNum,
                    lastLoopBackNotice = if (isCorrect) null else {
                        "Chưa đúng (Lần $attemptNum) — Câu hỏi này sẽ vòng lại để bạn trả lời đến khi đúng!"
                    },
                    records = updatedRecords
                )
            }

            viewModelScope.launch {
                repository.recordAnswer(question.id, isCorrect)
            }
            return
        }

        // 3. Standard single-attempt (Chế độ Thực hành, Luyện theo chuyên đề, Chế độ Kiểm tra, Bookmarked, Custom)
        timerJob?.cancel()
        val isCorrect = selectedOriginalIndex != null && selectedOriginalIndex == question.correctIndex
        if (selectedOriginalIndex != null) {
            if (isCorrect) {
                soundManager.playCorrect(current.soundEnabled)
            } else {
                soundManager.playWrong(current.soundEnabled)
            }
        }
        val newStreak = if (isCorrect) current.streak + 1 else 0
        val newMaxStreak = maxOf(current.maxStreak, newStreak)

        val pointsEarned = if (isCorrect) {
            val base = 100
            val speedBonus = if (current.timerEnabled && current.totalMillisPerQuestion > 0L) {
                ((current.remainingMillis.toFloat() / current.totalMillisPerQuestion.toFloat()) * 50f).toInt()
            } else {
                20
            }
            val multiplier = when {
                newStreak >= 6 -> 2.0f
                newStreak >= 4 -> 1.5f
                newStreak >= 2 -> 1.25f
                else -> 1.0f
            }
            ((base + speedBonus) * multiplier).toInt()
        } else {
            0
        }

        val record = AnsweredRecord(
            question = question,
            displayedOptions = current.currentOptions,
            selectedOriginalIndex = selectedOriginalIndex,
            isCorrect = isCorrect,
            pointsEarned = pointsEarned
        )

        val updatedBlockWrong = if (!isCorrect && current.supportsCheckpointRedemption) {
            if (current.pendingBlockWrongQuestions.any { it.id == question.id }) {
                current.pendingBlockWrongQuestions
            } else {
                current.pendingBlockWrongQuestions + question
            }
        } else {
            current.pendingBlockWrongQuestions
        }

        _uiState.update { state ->
            state.copy(
                selectedOriginalIndex = selectedOriginalIndex,
                isAnswered = true,
                isCorrect = isCorrect,
                lastPointsEarned = pointsEarned,
                showExplanationSheet = if (state.mode == QuizMode.TEST_EXAM) {
                    false
                } else {
                    cachedSettings.autoShowExplanation || !isCorrect
                },
                score = state.score + pointsEarned,
                streak = newStreak,
                maxStreak = newMaxStreak,
                correctCount = state.correctCount + if (isCorrect) 1 else 0,
                firstTryCorrectCount = state.firstTryCorrectCount + if (isCorrect) 1 else 0,
                pendingBlockWrongQuestions = updatedBlockWrong,
                records = state.records + record
            )
        }

        viewModelScope.launch {
            repository.recordAnswer(question.id, isCorrect)
        }
    }

    fun nextQuestion() {
        val current = _uiState.value
        if (!current.isAnswered) return

        // Advancing within or finishing a 10-question checkpoint Redemption Phase
        if (current.isRedemptionPhase) {
            val nextRedIdx = current.redemptionIndex + 1
            if (nextRedIdx < current.redemptionQuestions.size) {
                val nextQ = current.redemptionQuestions[nextRedIdx]
                _uiState.update { state ->
                    state.copy(
                        redemptionIndex = nextRedIdx,
                        currentOptions = buildDisplayOptions(nextQ, shuffle = true),
                        selectedOriginalIndex = null,
                        isAnswered = false,
                        isCorrect = false,
                        lastPointsEarned = 0,
                        showExplanationSheet = false,
                        currentQuestionAttempts = 1,
                        lastLoopBackNotice = null
                    )
                }
            } else {
                advanceAfterCheckpointRedemption()
            }
            return
        }

        // Check 10-question block checkpoint for PRACTICE and TOPIC_PRACTICE
        val completed10Block = ((current.currentIndex + 1) % 10 == 0) || (current.currentIndex == current.questions.lastIndex)
        if (current.supportsCheckpointRedemption && completed10Block && current.pendingBlockWrongQuestions.isNotEmpty()) {
            val redemptionBatch = current.pendingBlockWrongQuestions.shuffled()
            val firstRedemption = redemptionBatch.first()
            _uiState.update { state ->
                state.copy(
                    isRedemptionPhase = true,
                    redemptionQuestions = redemptionBatch,
                    redemptionIndex = 0,
                    pendingBlockWrongQuestions = emptyList(),
                    currentOptions = buildDisplayOptions(firstRedemption, shuffle = true),
                    selectedOriginalIndex = null,
                    isAnswered = false,
                    isCorrect = false,
                    lastPointsEarned = 0,
                    showExplanationSheet = false,
                    currentQuestionAttempts = 1,
                    lastLoopBackNotice = null
                )
            }
            return
        }

        val nextIdx = current.currentIndex + 1
        if (nextIdx >= current.questions.size) {
            finishQuiz()
        } else {
            val nextQ = current.questions[nextIdx]
            val nextAttempts = (current.attemptedQuestionCounts[nextQ.id] ?: 0) + 1
            _uiState.update { state ->
                state.copy(
                    currentIndex = nextIdx,
                    currentOptions = buildDisplayOptions(nextQ, shuffle = true),
                    selectedOriginalIndex = null,
                    isAnswered = false,
                    isCorrect = false,
                    lastPointsEarned = 0,
                    showExplanationSheet = false,
                    remainingMillis = state.totalMillisPerQuestion,
                    currentQuestionAttempts = nextAttempts,
                    lastLoopBackNotice = null
                )
            }
            startQuestionTimerIfNeeded()
        }
    }

    private fun advanceAfterCheckpointRedemption() {
        val current = _uiState.value
        val nextIdx = current.currentIndex + 1
        if (nextIdx >= current.questions.size) {
            _uiState.update {
                it.copy(
                    isRedemptionPhase = false,
                    redemptionQuestions = emptyList(),
                    redemptionIndex = 0
                )
            }
            finishQuiz()
        } else {
            val nextQ = current.questions[nextIdx]
            _uiState.update { state ->
                state.copy(
                    isRedemptionPhase = false,
                    redemptionQuestions = emptyList(),
                    redemptionIndex = 0,
                    currentIndex = nextIdx,
                    currentOptions = buildDisplayOptions(nextQ, shuffle = true),
                    selectedOriginalIndex = null,
                    isAnswered = false,
                    isCorrect = false,
                    lastPointsEarned = 0,
                    showExplanationSheet = false,
                    remainingMillis = state.totalMillisPerQuestion,
                    currentQuestionAttempts = 1,
                    lastLoopBackNotice = null
                )
            }
            startQuestionTimerIfNeeded()
        }
    }

    fun skipRedemptionPhase() {
        if (_uiState.value.isRedemptionPhase && !_uiState.value.isFinished) {
            advanceAfterCheckpointRedemption()
        }
    }

    /**
     * Proctoring for Chế độ Kiểm tra (TEST_EXAM):
     * Detects leaving app, opening Recents/multitasking, PiP, split-screen, or external popups/focus loss.
     * Debounced via isExamViolationActive per leave event until dismissed by user.
     * - Violation 1: warning 1/3.
     * - Violation 2: warning 2/3 + play alert sound.
     * - Violation 3: immediately stop exam, show graded result + play alert sound.
     */
    fun onExamViolationDetected(reason: String = "") {
        val current = _uiState.value
        if (!current.isFocusedExamLocked || current.isExamViolationActive) return

        timerJob?.cancel()
        val nextLeaveCount = current.examLeaveCount + 1
        val detailSuffix = if (reason.isNotBlank()) " ($reason)" else ""

        when {
            nextLeaveCount == 1 -> {
                soundManager.playAlert(enabled = true)
                _uiState.update {
                    it.copy(
                        examLeaveCount = nextLeaveCount,
                        isExamViolationActive = true,
                        pendingExamAlertOnResume = true,
                        examLeaveWarningMessage = "Cảnh báo lần 1/3: Phát hiện bạn vừa rời màn hình làm bài$detailSuffix. Mở đa nhiệm, cửa sổ nổi, hình trong hình hoặc thoát ứng dụng đều bị tính là vi phạm. Quá 2 lần sẽ phát âm thanh cảnh báo, đến lần thứ 3 bài thi sẽ dừng ngay lập tức!"
                    )
                }
            }
            nextLeaveCount == 2 -> {
                soundManager.playAlert(enabled = true)
                _uiState.update {
                    it.copy(
                        examLeaveCount = nextLeaveCount,
                        isExamViolationActive = true,
                        pendingExamAlertOnResume = true,
                        examLeaveWarningMessage = "CẢNH BÁO LẦN 2/3! Bạn đã vi phạm rời màn hình kiểm tra 2 lần$detailSuffix. Nếu tiếp tục mở đa nhiệm, popup hoặc thoát khỏi màn hình lần thứ 3, bài thi sẽ dừng ngay lập tức và chốt kết quả!"
                    )
                }
            }
            else -> {
                soundManager.playAlert(enabled = true)
                _uiState.update {
                    it.copy(
                        examLeaveCount = nextLeaveCount,
                        isExamViolationActive = true,
                        pendingExamAlertOnResume = true,
                        examLeaveWarningMessage = null
                    )
                }
                forceTerminateExamOnLeave()
            }
        }
    }

    fun onExamScreenResumed() {
        val current = _uiState.value
        if (current.pendingExamAlertOnResume) {
            soundManager.playAlert(enabled = true)
            _uiState.update { it.copy(pendingExamAlertOnResume = false) }
        }
    }

    fun dismissExamLeaveWarning() {
        _uiState.update {
            it.copy(
                examLeaveWarningMessage = null,
                isExamViolationActive = false
            )
        }
        startQuestionTimerIfNeeded()
    }

    fun forceTerminateExamOnLeave() {
        val current = _uiState.value
        if (current.mode != QuizMode.TEST_EXAM || current.isFinished || current.isLoading || current.isEmptySet) {
            return
        }
        timerJob?.cancel()
        isArenaSessionActive = false
        soundManager.stopBgm()
        val answeredIds = current.records.map { it.question.id }.toSet()
        val remainingRecords = current.questions
            .filter { !answeredIds.contains(it.id) }
            .map { q ->
                AnsweredRecord(
                    question = q,
                    displayedOptions = buildDisplayOptions(q, shuffle = false),
                    selectedOriginalIndex = null,
                    isCorrect = false,
                    pointsEarned = 0
                )
            }
        val allRecords = current.records + remainingRecords
        val durationSec = ((System.currentTimeMillis() - sessionStartMillis) / 1000L).toInt().coerceAtLeast(1)

        _uiState.update { state ->
            state.copy(
                records = allRecords,
                isFinished = true,
                terminatedByLeavingApp = true,
                hasSavedSession = true,
                examLeaveWarningMessage = null,
                sessionDurationSeconds = durationSec
            )
        }

        if (!current.hasSavedSession) {
            viewModelScope.launch {
                repository.completeSession(
                    modeName = "${current.mode.title} (Dừng do vi phạm ${current.examLeaveCount} lần)",
                    topicId = current.topicId,
                    totalQuestions = allRecords.size.coerceAtLeast(1),
                    correctAnswers = current.correctCount,
                    score = current.score,
                    maxStreak = current.maxStreak,
                    durationSeconds = durationSec,
                    records = allRecords
                )
            }
        }
    }

    private fun resolveSessionModeName(current: QuizArenaUiState): String {
        if (current.mode == QuizMode.TOPIC_PRACTICE) {
            val unit = ChapterUnit.fromId(current.chapterUnitId)
            if (unit != null) return unit.title
            if (current.topicId in 1..3) return PhilosophyTopic.fromId(current.topicId).fullTitle
        }
        return current.mode.title
    }

    fun savePartialSessionOnExit() {
        val current = _uiState.value
        timerJob?.cancel()
        isArenaSessionActive = false
        soundManager.stopBgm()
        if (current.hasSavedSession || current.isFinished || current.records.isEmpty()) return
        val durationSec = ((System.currentTimeMillis() - sessionStartMillis) / 1000L).toInt().coerceAtLeast(1)
        val correctInRecords = current.records.count { it.isCorrect }
        _uiState.update { it.copy(hasSavedSession = true) }

        val baseTitle = resolveSessionModeName(current)
        viewModelScope.launch {
            repository.completeSession(
                modeName = "$baseTitle (Đã làm ${current.records.size} câu)",
                topicId = current.topicId,
                totalQuestions = current.records.size.coerceAtLeast(1),
                correctAnswers = correctInRecords,
                score = current.score,
                maxStreak = current.maxStreak,
                durationSeconds = durationSec,
                records = current.records
            )
        }
    }

    fun toggleExplanationVisibility() {
        _uiState.update { it.copy(showExplanationSheet = !it.showExplanationSheet) }
    }

    fun toggleBookmarkCurrent() {
        val q = _uiState.value.currentQuestion ?: return
        viewModelScope.launch {
            repository.toggleBookmark(q.id)
        }
    }

    fun toggleSoundEnabled() {
        val target = !_uiState.value.soundEnabled
        _uiState.update { it.copy(soundEnabled = target) }
        updateBgmState()
        viewModelScope.launch {
            repository.updateSoundEnabled(target)
        }
    }

    private fun finishQuiz() {
        timerJob?.cancel()
        isArenaSessionActive = false
        soundManager.stopBgm()
        val current = _uiState.value
        soundManager.playCelebration(current.soundEnabled)
        val durationSec = ((System.currentTimeMillis() - sessionStartMillis) / 1000L).toInt().coerceAtLeast(1)
        val savedAlready = current.hasSavedSession
        _uiState.update {
            it.copy(
                isFinished = true,
                hasSavedSession = true,
                sessionDurationSeconds = durationSec
            )
        }
        if (!savedAlready) {
            val modeTitle = resolveSessionModeName(current)
            viewModelScope.launch {
                repository.completeSession(
                    modeName = modeTitle,
                    topicId = current.topicId,
                    totalQuestions = current.records.size.coerceAtLeast(1),
                    correctAnswers = current.correctCount,
                    score = current.score,
                    maxStreak = current.maxStreak,
                    durationSeconds = durationSec,
                    records = current.records
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        soundManager.release()
    }
}
