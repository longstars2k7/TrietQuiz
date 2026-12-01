package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.GamificationStats
import com.example.data.local.QuestionProgressEntity
import com.example.data.local.QuizSessionEntity
import com.example.data.repository.QuizRepository
import com.example.model.BankFilter
import com.example.model.ChapterUnit
import com.example.model.PhilosophyTopic
import com.example.model.Question
import com.example.model.QuizMode
import com.example.model.QuizSettings
import com.example.model.QuizStartConfig
import com.example.model.StudyGoalState
import com.example.model.UserProfile
import com.example.notification.StudyReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProfileUiState(
    val isLoaded: Boolean = false,
    val profile: UserProfile = UserProfile()
)

data class ChapterUnitStat(
    val unit: ChapterUnit,
    val totalCount: Int,
    val masteredCount: Int,
    val attemptedCount: Int
)

data class TopicStat(
    val topic: PhilosophyTopic,
    val totalCount: Int,
    val masteredCount: Int,
    val attemptedCount: Int,
    val wrongCount: Int,
    val unitStats: List<ChapterUnitStat> = emptyList()
)

data class HomeDashboardUiState(
    val isLoading: Boolean = true,
    val totalQuestions: Int = 300,
    val masteredCount: Int = 0,
    val attemptedCount: Int = 0,
    val wrongReviewCount: Int = 0,
    val bookmarkedCount: Int = 0,
    val overallAccuracyPercent: Int = 0,
    val gamification: GamificationStats = GamificationStats(),
    val topicStats: List<TopicStat> = emptyList(),
    val recentSessions: List<QuizSessionEntity> = emptyList(),
    val questionsById: Map<Int, Question> = emptyMap(),
    val settings: QuizSettings = QuizSettings()
)

data class QuestionBankItem(
    val question: Question,
    val progress: QuestionProgressEntity?
)

data class QuestionBankUiState(
    val isLoading: Boolean = true,
    val searchQuery: String = "",
    val selectedTopicId: Int = 0,
    val selectedFilter: BankFilter = BankFilter.ALL,
    val items: List<QuestionBankItem> = emptyList(),
    val totalCount: Int = 300,
    val countsByFilter: Map<BankFilter, Int> = emptyMap()
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    val repository = QuizRepository(application.applicationContext)

    private val _questions = MutableStateFlow<List<Question>>(emptyList())
    private val _searchQuery = MutableStateFlow("")
    private val _bankTopicId = MutableStateFlow(0)
    private val _bankFilter = MutableStateFlow(BankFilter.ALL)
    private val _liveUnsavedStudySeconds = MutableStateFlow(0)

    val settingsState: StateFlow<QuizSettings> = repository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), QuizSettings())

    val profileState: StateFlow<ProfileUiState> = repository.profileFlow
        .map { ProfileUiState(isLoaded = true, profile = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ProfileUiState(isLoaded = false))

    val studyGoalState: StateFlow<StudyGoalState> = combine(
        repository.studyGoalFlow,
        _liveUnsavedStudySeconds
    ) { stored, unsaved ->
        stored.copy(
            todayStudySeconds = stored.todayStudySeconds + unsaved,
            totalStudySeconds = stored.totalStudySeconds + unsaved.toLong()
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StudyGoalState())

    val dashboardState: StateFlow<HomeDashboardUiState> = combine(
        _questions,
        repository.progressFlow,
        repository.sessionsFlow,
        repository.gamificationFlow,
        repository.settingsFlow
    ) { questions, progressList, sessions, gamification, settings ->
        if (questions.isEmpty()) {
            HomeDashboardUiState(isLoading = true, settings = settings)
        } else {
            val progressMap = progressList.associateBy { it.questionId }
            val masteredCount = progressList.count { it.isMastered }
            val attemptedCount = progressList.count { it.attempts > 0 }
            val wrongReviewCount = progressList.count { it.wrongCount > 0 && !it.isMastered }
            val bookmarkedCount = progressList.count { it.isBookmarked }

            val totalAttempts = progressList.sumOf { it.attempts }
            val totalCorrect = progressList.sumOf { it.correctCount }
            val accuracy = if (totalAttempts > 0) ((totalCorrect * 100f) / totalAttempts).toInt() else 0

            val topicStats = listOf(
                PhilosophyTopic.BASICS,
                PhilosophyTopic.DIALECTICS,
                PhilosophyTopic.HISTORICAL
            ).map { topic ->
                val qs = questions.filter { it.topic == topic.id }
                val units = ChapterUnit.unitsForChapter(topic.id).map { unit ->
                    val uqs = qs.filter { ChapterUnit.unitForQuestion(it) == unit }
                    ChapterUnitStat(
                        unit = unit,
                        totalCount = uqs.size,
                        masteredCount = uqs.count { progressMap[it.id]?.isMastered == true },
                        attemptedCount = uqs.count { (progressMap[it.id]?.attempts ?: 0) > 0 }
                    )
                }
                TopicStat(
                    topic = topic,
                    totalCount = qs.size,
                    masteredCount = qs.count { progressMap[it.id]?.isMastered == true },
                    attemptedCount = qs.count { (progressMap[it.id]?.attempts ?: 0) > 0 },
                    wrongCount = qs.count {
                        val p = progressMap[it.id]
                        p != null && p.wrongCount > 0 && !p.isMastered
                    },
                    unitStats = units
                )
            }

            HomeDashboardUiState(
                isLoading = false,
                totalQuestions = questions.size,
                masteredCount = masteredCount,
                attemptedCount = attemptedCount,
                wrongReviewCount = wrongReviewCount,
                bookmarkedCount = bookmarkedCount,
                overallAccuracyPercent = accuracy,
                gamification = gamification,
                topicStats = topicStats,
                recentSessions = sessions,
                questionsById = questions.associateBy { it.id },
                settings = settings
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeDashboardUiState())

    val bankState: StateFlow<QuestionBankUiState> = combine(
        _questions,
        repository.progressFlow,
        _searchQuery,
        _bankTopicId,
        _bankFilter
    ) { questions, progressList, query, topicId, filter ->
        if (questions.isEmpty()) {
            QuestionBankUiState(isLoading = true)
        } else {
            val progressMap = progressList.associateBy { it.questionId }
            val allItems = questions.map { QuestionBankItem(it, progressMap[it.id]) }

            val topicFiltered = if (topicId == 0) allItems else allItems.filter { it.question.topic == topicId }

            val counts = mapOf(
                BankFilter.ALL to topicFiltered.size,
                BankFilter.UNSEEN to topicFiltered.count { (it.progress?.attempts ?: 0) == 0 },
                BankFilter.WRONG to topicFiltered.count {
                    val p = it.progress
                    p != null && p.wrongCount > 0 && !p.isMastered
                },
                BankFilter.MASTERED to topicFiltered.count { it.progress?.isMastered == true },
                BankFilter.BOOKMARKED to topicFiltered.count { it.progress?.isBookmarked == true }
            )

            val byFilter = when (filter) {
                BankFilter.ALL -> topicFiltered
                BankFilter.UNSEEN -> topicFiltered.filter { (it.progress?.attempts ?: 0) == 0 }
                BankFilter.WRONG -> topicFiltered.filter {
                    val p = it.progress
                    p != null && p.wrongCount > 0 && !p.isMastered
                }
                BankFilter.MASTERED -> topicFiltered.filter { it.progress?.isMastered == true }
                BankFilter.BOOKMARKED -> topicFiltered.filter { it.progress?.isBookmarked == true }
            }

            val trimmed = query.trim().lowercase()
            val finalItems = if (trimmed.isEmpty()) {
                byFilter
            } else {
                byFilter.filter { item ->
                    val q = item.question
                    "câu ${q.id}".contains(trimmed) ||
                        q.id.toString() == trimmed ||
                        q.question.lowercase().contains(trimmed) ||
                        q.options.any { it.lowercase().contains(trimmed) } ||
                        q.explanation.lowercase().contains(trimmed)
                }
            }

            QuestionBankUiState(
                isLoading = false,
                searchQuery = query,
                selectedTopicId = topicId,
                selectedFilter = filter,
                items = finalItems,
                totalCount = questions.size,
                countsByFilter = counts
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), QuestionBankUiState())

    init {
        StudyReminderScheduler.ensureNotificationChannels(getApplication())
        viewModelScope.launch {
            _questions.value = repository.getAllQuestions()
        }
        viewModelScope.launch {
            val goal = repository.studyGoalFlow.first()
            if (goal.reminderEnabled) {
                StudyReminderScheduler.scheduleDailyReminder(
                    context = getApplication(),
                    enabled = true,
                    hour = goal.reminderHour,
                    minute = goal.reminderMinute
                )
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectBankTopic(topicId: Int) {
        _bankTopicId.value = topicId
    }

    fun selectBankFilter(filter: BankFilter) {
        _bankFilter.value = filter
    }

    fun toggleBookmark(questionId: Int) {
        viewModelScope.launch {
            repository.toggleBookmark(questionId)
        }
    }

    fun buildConfigForMode(
        mode: QuizMode,
        topicId: Int = 0,
        chapterUnitId: Int = 0,
        masteryTargetPercent: Int = 80,
        sessionAttempt: Int = 1
    ): QuizStartConfig {
        val questions = _questions.value
        return when (mode) {
            QuizMode.PRACTICE -> {
                val chosen = questions.shuffled()
                QuizStartConfig(
                    mode = mode,
                    questionIds = chosen.map { it.id },
                    sessionAttempt = sessionAttempt
                )
            }
            QuizMode.CORRECT_MASTERY -> {
                val chosen = questions.shuffled()
                QuizStartConfig(
                    mode = mode,
                    questionIds = chosen.map { it.id },
                    masteryTargetPercent = masteryTargetPercent,
                    sessionAttempt = sessionAttempt
                )
            }
            QuizMode.TEST_EXAM -> {
                // 16 questions balanced across all 3 topics, shuffled randomly
                val t1 = questions.filter { it.topic == 1 }.shuffled().take(4)
                val t2 = questions.filter { it.topic == 2 }.shuffled().take(6)
                val t3 = questions.filter { it.topic == 3 }.shuffled().take(6)
                val combined = (t1 + t2 + t3).shuffled()
                QuizStartConfig(
                    mode = mode,
                    questionIds = combined.map { it.id },
                    sessionAttempt = sessionAttempt
                )
            }
            QuizMode.RETRY_WRONG -> {
                QuizStartConfig(
                    mode = mode,
                    sessionAttempt = sessionAttempt
                )
            }
            QuizMode.BOOKMARKED -> {
                QuizStartConfig(mode = mode)
            }
            QuizMode.TOPIC_PRACTICE -> {
                val targetUnit = ChapterUnit.fromId(chapterUnitId)
                val filtered = when {
                    targetUnit != null -> questions.filter { ChapterUnit.unitForQuestion(it) == targetUnit }
                    topicId != 0 -> questions.filter { it.topic == topicId }
                    else -> questions
                }
                val chosen = filtered.shuffled()
                QuizStartConfig(
                    mode = mode,
                    topicId = targetUnit?.chapterId ?: topicId,
                    chapterUnitId = targetUnit?.id ?: 0,
                    questionIds = chosen.map { it.id }
                )
            }
            QuizMode.CUSTOM -> {
                val items = bankState.value.items.map { it.question.id }
                val ids = items.shuffled().take(40)
                QuizStartConfig(mode = mode, topicId = _bankTopicId.value, questionIds = ids)
            }
        }
    }

    fun updateTimerEnabled(enabled: Boolean) = viewModelScope.launch { repository.updateTimerEnabled(enabled) }
    fun updateSecondsPerQuestion(seconds: Int) = viewModelScope.launch { repository.updateSecondsPerQuestion(seconds) }
    fun updateShuffleQuestions(shuffle: Boolean) = viewModelScope.launch { repository.updateShuffleQuestions(shuffle) }
    fun updateShuffleOptions(shuffle: Boolean) = viewModelScope.launch { repository.updateShuffleOptions(shuffle) }
    fun updateAutoShowExplanation(autoShow: Boolean) = viewModelScope.launch { repository.updateAutoShowExplanation(autoShow) }
    fun updateHapticFeedback(enabled: Boolean) = viewModelScope.launch { repository.updateHapticFeedback(enabled) }
    fun updateSoundEnabled(enabled: Boolean) = viewModelScope.launch { repository.updateSoundEnabled(enabled) }
    fun updateThemeMode(mode: Int) = viewModelScope.launch { repository.updateThemeMode(mode) }

    fun saveUserProfile(
        fullName: String,
        faculty: String = "Khoa Công nghệ thông tin",
        className: String = "DH11TT03A"
    ) {
        viewModelScope.launch {
            repository.saveUserProfile(
                fullName = fullName,
                faculty = faculty,
                className = className
            )
        }
    }

    fun saveAvatarFromUri(uri: Uri) {
        viewModelScope.launch {
            repository.saveAvatarFromUri(uri)
        }
    }

    fun clearAvatar() {
        viewModelScope.launch {
            repository.clearAvatar()
        }
    }

    fun onActiveStudySecondTick() {
        val next = _liveUnsavedStudySeconds.value + 1
        _liveUnsavedStudySeconds.value = next
        if (next >= 5) {
            flushStudySeconds()
        }
    }

    fun flushStudySeconds() {
        val delta = _liveUnsavedStudySeconds.getAndUpdate { 0 }
        if (delta <= 0) return
        viewModelScope.launch {
            repository.addStudySeconds(delta)
        }
    }

    fun updateStudyGoalPreferences(
        dailyTargetMinutes: Int,
        reminderEnabled: Boolean,
        reminderHour: Int,
        reminderMinute: Int,
        reminderSoundEnabled: Boolean
    ) {
        viewModelScope.launch {
            repository.updateStudyGoalPreferences(
                dailyTargetMinutes = dailyTargetMinutes,
                reminderEnabled = reminderEnabled,
                reminderHour = reminderHour,
                reminderMinute = reminderMinute,
                reminderSoundEnabled = reminderSoundEnabled
            )
            StudyReminderScheduler.scheduleDailyReminder(
                context = getApplication(),
                enabled = reminderEnabled,
                hour = reminderHour,
                minute = reminderMinute
            )
        }
    }

    fun sendTestStudyReminderNotification(
        dailyTargetMinutes: Int,
        withSound: Boolean
    ): Boolean {
        return StudyReminderScheduler.showStudyReminderNotification(
            context = getApplication(),
            withSound = withSound,
            dailyTargetMinutes = dailyTargetMinutes,
            todayStudySeconds = studyGoalState.value.todayStudySeconds,
            isTest = true
        )
    }

    fun resetAllProgress() {
        _liveUnsavedStudySeconds.value = 0
        viewModelScope.launch { repository.resetAllProgress() }
    }
}
