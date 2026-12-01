package com.example.data.repository

import android.content.Context
import android.net.Uri
import com.example.data.local.AppDatabase
import com.example.data.local.AvatarStorage
import com.example.data.local.GamificationStats
import com.example.data.local.QuestionProgressEntity
import com.example.data.local.QuizSessionEntity
import com.example.data.local.UserPreferencesDataStore
import com.example.model.AnsweredRecord
import com.example.model.Question
import com.example.model.QuizOptionDisplay
import com.example.model.QuizSettings
import com.example.model.StudyGoalState
import com.example.model.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class QuizRepository(private val context: Context) {

    private val dao = AppDatabase.getInstance(context).quizDao()
    private val prefs = UserPreferencesDataStore(context)

    @Volatile
    private var cachedQuestions: List<Question>? = null

    val progressFlow: Flow<List<QuestionProgressEntity>> = dao.observeAllProgress()
    val sessionsFlow: Flow<List<QuizSessionEntity>> = dao.observeRecentSessions()
    val settingsFlow: Flow<QuizSettings> = prefs.settingsFlow
    val gamificationFlow: Flow<GamificationStats> = prefs.gamificationFlow
    val profileFlow: Flow<UserProfile> = prefs.profileFlow
    val studyGoalFlow: Flow<StudyGoalState> = prefs.studyGoalFlow

    suspend fun getAllQuestions(): List<Question> = withContext(Dispatchers.IO) {
        cachedQuestions?.let { return@withContext it }
        val files = listOf(
            "questions_part1.json",
            "questions_part2.json",
            "questions_part3.json"
        )
        val loaded = mutableListOf<Question>()
        for (fileName in files) {
            val jsonText = context.assets.open(fileName).bufferedReader(Charsets.UTF_8).use {
                it.readText()
            }
            val array = JSONArray(jsonText)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val optsJson = obj.getJSONArray("options")
                val options = List(optsJson.length()) { idx -> optsJson.getString(idx) }
                loaded.add(
                    Question(
                        id = obj.getInt("id"),
                        topic = obj.getInt("topic"),
                        question = obj.getString("question"),
                        options = options,
                        correctIndex = obj.getInt("correctIndex"),
                        hint = obj.getString("hint"),
                        explanation = obj.getString("explanation")
                    )
                )
            }
        }
        val sorted = loaded.sortedBy { it.id }
        cachedQuestions = sorted
        sorted
    }

    suspend fun recordAnswer(questionId: Int, isCorrect: Boolean) {
        val existing = dao.getProgressById(questionId)
        val updated = if (existing == null) {
            QuestionProgressEntity(
                questionId = questionId,
                attempts = 1,
                correctCount = if (isCorrect) 1 else 0,
                wrongCount = if (isCorrect) 0 else 1,
                isMastered = isCorrect,
                isBookmarked = false,
                lastAnsweredAt = System.currentTimeMillis(),
                lastWasCorrect = isCorrect
            )
        } else {
            val newCorrect = existing.correctCount + if (isCorrect) 1 else 0
            val newWrong = existing.wrongCount + if (isCorrect) 0 else 1
            val mastered = isCorrect && newCorrect >= newWrong
            existing.copy(
                attempts = existing.attempts + 1,
                correctCount = newCorrect,
                wrongCount = newWrong,
                isMastered = mastered,
                lastAnsweredAt = System.currentTimeMillis(),
                lastWasCorrect = isCorrect
            )
        }
        dao.upsertProgress(updated)
    }

    suspend fun toggleBookmark(questionId: Int) {
        val existing = dao.getProgressById(questionId)
        val updated = existing?.copy(isBookmarked = !existing.isBookmarked)
            ?: QuestionProgressEntity(questionId = questionId, isBookmarked = true)
        dao.upsertProgress(updated)
    }

    suspend fun completeSession(
        modeName: String,
        topicId: Int,
        totalQuestions: Int,
        correctAnswers: Int,
        score: Int,
        maxStreak: Int,
        durationSeconds: Int,
        records: List<AnsweredRecord> = emptyList()
    ) {
        val encodedDetails = serializeSessionRecords(records)
        dao.insertSession(
            QuizSessionEntity(
                modeName = modeName,
                topicId = topicId,
                totalQuestions = totalQuestions,
                correctAnswers = correctAnswers,
                score = score,
                maxStreak = maxStreak,
                durationSeconds = durationSeconds,
                detailsJson = encodedDetails
            )
        )
        val xpEarned = (correctAnswers * 15) + (maxStreak * 5) + 10
        prefs.recordSessionRewards(xpEarned = xpEarned, sessionMaxStreak = maxStreak)
    }

    private fun serializeSessionRecords(records: List<AnsweredRecord>): String {
        if (records.isEmpty()) return ""
        return try {
            val arr = JSONArray()
            for (rec in records) {
                val obj = JSONObject().apply {
                    put("qId", rec.question.id)
                    put("selIdx", rec.selectedOriginalIndex ?: -1)
                    put("correct", rec.isCorrect)
                    put("pts", rec.pointsEarned)
                    put("redeemed", rec.wasRedeemed)
                    put("attempts", rec.attemptsOnQuestion)
                }
                arr.put(obj)
            }
            arr.toString()
        } catch (_: Throwable) {
            ""
        }
    }

    companion object {
        fun parseSessionRecords(
            detailsJson: String,
            questionsById: Map<Int, Question>
        ): List<AnsweredRecord> {
            if (detailsJson.isBlank()) return emptyList()
            return try {
                val arr = JSONArray(detailsJson)
                val labels = listOf("A", "B", "C", "D")
                buildList {
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        val qId = obj.getInt("qId")
                        val question = questionsById[qId] ?: continue
                        val selRaw = obj.optInt("selIdx", -1)
                        val selIdx = if (selRaw in 0..3) selRaw else null
                        val optionsDisplay = question.options.mapIndexed { idx, txt ->
                            QuizOptionDisplay(
                                originalIndex = idx,
                                label = labels.getOrElse(idx) { "?" },
                                text = txt
                            )
                        }
                        add(
                            AnsweredRecord(
                                question = question,
                                displayedOptions = optionsDisplay,
                                selectedOriginalIndex = selIdx,
                                isCorrect = obj.optBoolean("correct", false),
                                pointsEarned = obj.optInt("pts", 0),
                                wasRedeemed = obj.optBoolean("redeemed", false),
                                attemptsOnQuestion = obj.optInt("attempts", 1)
                            )
                        )
                    }
                }
            } catch (_: Throwable) {
                emptyList()
            }
        }
    }

    suspend fun saveFull300Index(index: Int) = prefs.updateFull300Index(index)

    suspend fun updateTimerEnabled(enabled: Boolean) = prefs.updateTimerEnabled(enabled)
    suspend fun updateSecondsPerQuestion(seconds: Int) = prefs.updateSecondsPerQuestion(seconds)
    suspend fun updateShuffleQuestions(shuffle: Boolean) = prefs.updateShuffleQuestions(shuffle)
    suspend fun updateShuffleOptions(shuffle: Boolean) = prefs.updateShuffleOptions(shuffle)
    suspend fun updateAutoShowExplanation(autoShow: Boolean) = prefs.updateAutoShowExplanation(autoShow)
    suspend fun updateHapticFeedback(enabled: Boolean) = prefs.updateHapticFeedback(enabled)
    suspend fun updateSoundEnabled(enabled: Boolean) = prefs.updateSoundEnabled(enabled)
    suspend fun updateThemeMode(mode: Int) = prefs.updateThemeMode(mode)

    suspend fun saveUserProfile(
        fullName: String,
        faculty: String = "Khoa Công nghệ thông tin",
        className: String = "DH11TT03A",
        avatarPath: String? = null
    ) = prefs.updateUserProfile(
        fullName = fullName,
        faculty = faculty,
        className = className,
        avatarPath = avatarPath,
        markOnboarded = true
    )

    suspend fun saveAvatarFromUri(uri: Uri): String? {
        val savedPath = AvatarStorage.saveAvatarFromUri(context, uri)
        if (savedPath != null) {
            prefs.updateAvatarPath(savedPath)
        }
        return savedPath
    }

    suspend fun clearAvatar() {
        AvatarStorage.clearAvatarFiles(context)
        prefs.updateAvatarPath("")
    }

    suspend fun addStudySeconds(deltaSeconds: Int) = prefs.addStudySeconds(deltaSeconds)

    suspend fun updateStudyGoalPreferences(
        dailyTargetMinutes: Int,
        reminderEnabled: Boolean,
        reminderHour: Int,
        reminderMinute: Int,
        reminderSoundEnabled: Boolean
    ) = prefs.updateStudyGoalPreferences(
        dailyTargetMinutes = dailyTargetMinutes,
        reminderEnabled = reminderEnabled,
        reminderHour = reminderHour,
        reminderMinute = reminderMinute,
        reminderSoundEnabled = reminderSoundEnabled
    )

    suspend fun resetAllProgress() {
        dao.clearAllProgress()
        dao.clearAllSessions()
        prefs.clearAllStats()
    }
}
