package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.QuizSettings
import com.example.model.StudyGoalState
import com.example.model.UserProfile
import java.util.Calendar
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "triet_quiz_prefs")

data class GamificationStats(
    val totalXp: Int = 0,
    val bestStreakAllTime: Int = 0,
    val dailyStreak: Int = 0,
    val full300LastIndex: Int = 0
)

class UserPreferencesDataStore(private val context: Context) {

    private object Keys {
        val TIMER_ENABLED = booleanPreferencesKey("timer_enabled")
        val SECONDS_PER_QUESTION = intPreferencesKey("seconds_per_question")
        val SHUFFLE_QUESTIONS = booleanPreferencesKey("shuffle_questions")
        val SHUFFLE_OPTIONS = booleanPreferencesKey("shuffle_options")
        val AUTO_SHOW_EXPLANATION = booleanPreferencesKey("auto_show_explanation")
        val HAPTIC_FEEDBACK = booleanPreferencesKey("haptic_feedback")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val THEME_MODE = intPreferencesKey("theme_mode")

        val TOTAL_XP = intPreferencesKey("total_xp")
        val BEST_STREAK_ALL_TIME = intPreferencesKey("best_streak_all_time")
        val DAILY_STREAK = intPreferencesKey("daily_streak")
        val LAST_PRACTICE_EPOCH_DAY = longPreferencesKey("last_practice_epoch_day")
        val FULL_300_LAST_INDEX = intPreferencesKey("full_300_last_index")

        val USER_FULL_NAME = androidx.datastore.preferences.core.stringPreferencesKey("user_full_name")
        val USER_FACULTY = androidx.datastore.preferences.core.stringPreferencesKey("user_faculty")
        val USER_CLASS_NAME = androidx.datastore.preferences.core.stringPreferencesKey("user_class_name")
        val USER_AVATAR_PATH = androidx.datastore.preferences.core.stringPreferencesKey("user_avatar_path")
        val USER_IS_ONBOARDED = booleanPreferencesKey("user_is_onboarded")

        val STUDY_GOAL_MINUTES = intPreferencesKey("study_goal_minutes")
        val DAILY_STUDY_SECONDS = intPreferencesKey("daily_study_seconds")
        val DAILY_STUDY_LOCAL_DAY = longPreferencesKey("daily_study_local_day")
        val TOTAL_STUDY_SECONDS = longPreferencesKey("total_study_seconds")
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val REMINDER_SOUND_ENABLED = booleanPreferencesKey("reminder_sound_enabled")
    }

    val settingsFlow: Flow<QuizSettings> = context.dataStore.data.map { prefs ->
        QuizSettings(
            timerEnabled = prefs[Keys.TIMER_ENABLED] ?: false,
            secondsPerQuestion = prefs[Keys.SECONDS_PER_QUESTION] ?: 25,
            shuffleQuestions = true,
            shuffleOptions = true,
            autoShowExplanation = prefs[Keys.AUTO_SHOW_EXPLANATION] ?: true,
            hapticFeedback = prefs[Keys.HAPTIC_FEEDBACK] ?: true,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            themeMode = prefs[Keys.THEME_MODE] ?: 1
        )
    }

    val gamificationFlow: Flow<GamificationStats> = context.dataStore.data.map { prefs ->
        GamificationStats(
            totalXp = prefs[Keys.TOTAL_XP] ?: 0,
            bestStreakAllTime = prefs[Keys.BEST_STREAK_ALL_TIME] ?: 0,
            dailyStreak = prefs[Keys.DAILY_STREAK] ?: 0,
            full300LastIndex = prefs[Keys.FULL_300_LAST_INDEX] ?: 0
        )
    }

    val profileFlow: Flow<UserProfile> = context.dataStore.data.map { prefs ->
        val rawFaculty = prefs[Keys.USER_FACULTY]
        val faculty = when {
            rawFaculty.isNullOrBlank() -> "Khoa Công nghệ thông tin"
            rawFaculty == "Công nghệ thông tin" -> "Khoa Công nghệ thông tin"
            else -> rawFaculty
        }
        val rawClass = prefs[Keys.USER_CLASS_NAME]
        val className = if (rawClass.isNullOrBlank()) "DH11TT03A" else rawClass

        UserProfile(
            fullName = prefs[Keys.USER_FULL_NAME] ?: "",
            faculty = faculty,
            className = className,
            avatarPath = prefs[Keys.USER_AVATAR_PATH] ?: "",
            isOnboarded = prefs[Keys.USER_IS_ONBOARDED] ?: false
        )
    }

    val studyGoalFlow: Flow<StudyGoalState> = context.dataStore.data.map { prefs ->
        val todayKey = currentLocalDayKey()
        val storedDay = prefs[Keys.DAILY_STUDY_LOCAL_DAY] ?: -1L
        val todaySec = if (storedDay == todayKey) {
            (prefs[Keys.DAILY_STUDY_SECONDS] ?: 0).coerceAtLeast(0)
        } else {
            0
        }
        StudyGoalState(
            dailyTargetMinutes = (prefs[Keys.STUDY_GOAL_MINUTES] ?: 30).coerceIn(30, 120),
            todayStudySeconds = todaySec,
            totalStudySeconds = (prefs[Keys.TOTAL_STUDY_SECONDS] ?: 0L).coerceAtLeast(0L),
            reminderEnabled = prefs[Keys.REMINDER_ENABLED] ?: false,
            reminderHour = (prefs[Keys.REMINDER_HOUR] ?: 20).coerceIn(0, 23),
            reminderMinute = (prefs[Keys.REMINDER_MINUTE] ?: 0).coerceIn(0, 59),
            reminderSoundEnabled = prefs[Keys.REMINDER_SOUND_ENABLED] ?: true
        )
    }

    suspend fun updateTimerEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.TIMER_ENABLED] = enabled }
    }

    suspend fun updateSecondsPerQuestion(seconds: Int) {
        context.dataStore.edit { it[Keys.SECONDS_PER_QUESTION] = seconds }
    }

    suspend fun updateShuffleQuestions(shuffle: Boolean) {
        context.dataStore.edit { it[Keys.SHUFFLE_QUESTIONS] = shuffle }
    }

    suspend fun updateShuffleOptions(shuffle: Boolean) {
        context.dataStore.edit { it[Keys.SHUFFLE_OPTIONS] = shuffle }
    }

    suspend fun updateAutoShowExplanation(autoShow: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_SHOW_EXPLANATION] = autoShow }
    }

    suspend fun updateHapticFeedback(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HAPTIC_FEEDBACK] = enabled }
    }

    suspend fun updateSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun updateThemeMode(mode: Int) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode }
    }

    suspend fun updateFull300Index(index: Int) {
        context.dataStore.edit { it[Keys.FULL_300_LAST_INDEX] = index.coerceIn(0, 299) }
    }

    suspend fun updateUserProfile(
        fullName: String,
        faculty: String = "Khoa Công nghệ thông tin",
        className: String = "DH11TT03A",
        avatarPath: String? = null,
        markOnboarded: Boolean = true
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.USER_FULL_NAME] = fullName.trim()
            val cleanFaculty = if (faculty.trim() == "Công nghệ thông tin") "Khoa Công nghệ thông tin" else faculty.trim().ifBlank { "Khoa Công nghệ thông tin" }
            val cleanClass = className.trim().ifBlank { "DH11TT03A" }
            prefs[Keys.USER_FACULTY] = cleanFaculty
            prefs[Keys.USER_CLASS_NAME] = cleanClass
            if (avatarPath != null) {
                prefs[Keys.USER_AVATAR_PATH] = avatarPath
            }
            if (markOnboarded) {
                prefs[Keys.USER_IS_ONBOARDED] = true
            }
        }
    }

    suspend fun updateAvatarPath(avatarPath: String) {
        context.dataStore.edit { it[Keys.USER_AVATAR_PATH] = avatarPath }
    }

    suspend fun recordSessionRewards(xpEarned: Int, sessionMaxStreak: Int) {
        val todayEpochDay = System.currentTimeMillis() / 86_400_000L
        context.dataStore.edit { prefs ->
            val currentXp = prefs[Keys.TOTAL_XP] ?: 0
            prefs[Keys.TOTAL_XP] = currentXp + xpEarned

            val currentBest = prefs[Keys.BEST_STREAK_ALL_TIME] ?: 0
            if (sessionMaxStreak > currentBest) {
                prefs[Keys.BEST_STREAK_ALL_TIME] = sessionMaxStreak
            }

            val lastDay = prefs[Keys.LAST_PRACTICE_EPOCH_DAY] ?: -1L
            val currentDaily = prefs[Keys.DAILY_STREAK] ?: 0
            when {
                lastDay == todayEpochDay -> Unit
                lastDay == todayEpochDay - 1L -> {
                    prefs[Keys.DAILY_STREAK] = currentDaily + 1
                    prefs[Keys.LAST_PRACTICE_EPOCH_DAY] = todayEpochDay
                }
                else -> {
                    prefs[Keys.DAILY_STREAK] = 1
                    prefs[Keys.LAST_PRACTICE_EPOCH_DAY] = todayEpochDay
                }
            }
        }
    }

    suspend fun addStudySeconds(deltaSeconds: Int) {
        if (deltaSeconds <= 0) return
        val todayKey = currentLocalDayKey()
        context.dataStore.edit { prefs ->
            val storedDay = prefs[Keys.DAILY_STUDY_LOCAL_DAY] ?: -1L
            val existingToday = if (storedDay == todayKey) {
                (prefs[Keys.DAILY_STUDY_SECONDS] ?: 0).coerceAtLeast(0)
            } else {
                0
            }
            prefs[Keys.DAILY_STUDY_LOCAL_DAY] = todayKey
            prefs[Keys.DAILY_STUDY_SECONDS] = existingToday + deltaSeconds
            prefs[Keys.TOTAL_STUDY_SECONDS] = ((prefs[Keys.TOTAL_STUDY_SECONDS] ?: 0L).coerceAtLeast(0L)) + deltaSeconds
        }
    }

    suspend fun updateStudyGoalPreferences(
        dailyTargetMinutes: Int,
        reminderEnabled: Boolean,
        reminderHour: Int,
        reminderMinute: Int,
        reminderSoundEnabled: Boolean
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.STUDY_GOAL_MINUTES] = dailyTargetMinutes.coerceIn(5, 180)
            prefs[Keys.REMINDER_ENABLED] = reminderEnabled
            prefs[Keys.REMINDER_HOUR] = reminderHour.coerceIn(0, 23)
            prefs[Keys.REMINDER_MINUTE] = reminderMinute.coerceIn(0, 59)
            prefs[Keys.REMINDER_SOUND_ENABLED] = reminderSoundEnabled
        }
    }

    suspend fun clearAllStats() {
        context.dataStore.edit { prefs ->
            prefs[Keys.TOTAL_XP] = 0
            prefs[Keys.BEST_STREAK_ALL_TIME] = 0
            prefs[Keys.DAILY_STREAK] = 0
            prefs[Keys.LAST_PRACTICE_EPOCH_DAY] = -1L
            prefs[Keys.FULL_300_LAST_INDEX] = 0
            prefs[Keys.DAILY_STUDY_SECONDS] = 0
            prefs[Keys.DAILY_STUDY_LOCAL_DAY] = -1L
            prefs[Keys.TOTAL_STUDY_SECONDS] = 0L
        }
    }

    private fun currentLocalDayKey(): Long {
        val cal = Calendar.getInstance()
        return (cal.get(Calendar.YEAR) * 10000L) +
            ((cal.get(Calendar.MONTH) + 1) * 100L) +
            cal.get(Calendar.DAY_OF_MONTH)
    }
}
