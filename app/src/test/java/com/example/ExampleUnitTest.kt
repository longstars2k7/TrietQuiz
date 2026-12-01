package com.example

import com.example.model.PhilosophyTopic
import com.example.model.Question
import com.example.model.QuizMode
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `question bank assets contain all 300 valid questions`() {
        val moshi = Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()
        val listType = Types.newParameterizedType(List::class.java, Question::class.java)
        val adapter = moshi.adapter<List<Question>>(listType)

        val assetsDir = listOf(
            File("app/src/main/assets"),
            File("src/main/assets")
        ).first { it.exists() && it.isDirectory }

        val allQuestions = listOf(
            "questions_part1.json",
            "questions_part2.json",
            "questions_part3.json"
        ).flatMap { fileName ->
            val raw = File(assetsDir, fileName).readText(Charsets.UTF_8)
            adapter.fromJson(raw).orEmpty()
        }.sortedBy { it.id }

        assertEquals(300, allQuestions.size)
        assertEquals((1..300).toList(), allQuestions.map { it.id })
        assertTrue(allQuestions.all { it.options.size == 4 && it.options.all(String::isNotBlank) })
        assertTrue(allQuestions.all { it.correctIndex in 0..3 })
        assertTrue(allQuestions.all { it.topic in 1..3 })
        assertTrue(allQuestions.all { it.question.isNotBlank() && it.hint.isNotBlank() && it.explanation.isNotBlank() })
    }

    @Test
    fun `topics and quiz modes map cleanly`() {
        assertEquals(PhilosophyTopic.BASICS, PhilosophyTopic.fromId(1))
        assertEquals(PhilosophyTopic.DIALECTICS, PhilosophyTopic.fromId(2))
        assertEquals(PhilosophyTopic.HISTORICAL, PhilosophyTopic.fromId(3))
        assertEquals(300, QuizMode.PRACTICE.defaultQuestionCount)
        assertEquals(300, QuizMode.CORRECT_MASTERY.defaultQuestionCount)
        assertEquals(16, QuizMode.TEST_EXAM.defaultQuestionCount)
        assertEquals(300, QuizMode.RETRY_WRONG.defaultQuestionCount)
        val defaultSettings = com.example.model.QuizSettings()
        assertEquals(false, defaultSettings.timerEnabled)
        assertTrue(defaultSettings.soundEnabled)
        assertEquals(1, defaultSettings.themeMode)
        assertTrue(defaultSettings.shuffleQuestions)
        val profile = com.example.model.UserProfile()
        assertEquals("", profile.fullName)
        assertEquals("Khoa Công nghệ thông tin", profile.faculty)
        assertEquals("DH11TT03A", profile.className)
        assertEquals(false, profile.isOnboarded)
        assertEquals(10, com.example.model.FACULTY_OPTIONS.size)
        assertTrue(com.example.model.FACULTY_OPTIONS.contains("Bộ môn Kinh tế - Luật"))
    }

    @Test
    fun `chapter units cover all 300 questions across 3 chapters without overlap`() {
        val moshi = Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()
        val listType = Types.newParameterizedType(List::class.java, Question::class.java)
        val adapter = moshi.adapter<List<Question>>(listType)

        val assetsDir = listOf(
            File("app/src/main/assets"),
            File("src/main/assets")
        ).first { it.exists() && it.isDirectory }

        val allQuestions = listOf(
            "questions_part1.json",
            "questions_part2.json",
            "questions_part3.json"
        ).flatMap { fileName ->
            val raw = File(assetsDir, fileName).readText(Charsets.UTF_8)
            adapter.fromJson(raw).orEmpty()
        }

        val units = com.example.model.ChapterUnit.entries
        assertEquals(9, units.size)
        assertEquals(3, com.example.model.ChapterUnit.unitsForChapter(1).size)
        assertEquals(3, com.example.model.ChapterUnit.unitsForChapter(2).size)
        assertEquals(3, com.example.model.ChapterUnit.unitsForChapter(3).size)

        val countsByUnit = allQuestions.groupingBy { com.example.model.ChapterUnit.unitForQuestion(it) }.eachCount()
        assertEquals(9, countsByUnit.size)
        assertEquals(300, countsByUnit.values.sum())
        assertEquals(32, countsByUnit.filterKeys { it.chapterId == 1 }.values.sum())
        assertEquals(126, countsByUnit.filterKeys { it.chapterId == 2 }.values.sum())
        assertEquals(142, countsByUnit.filterKeys { it.chapterId == 3 }.values.sum())
    }

    @Test
    fun `study goal state computes progress ratio and daily completion accurately`() {
        val initial = com.example.model.StudyGoalState()
        assertEquals(30, initial.dailyTargetMinutes)
        assertEquals(1800, initial.dailyTargetSeconds)
        assertEquals(0f, initial.progressRatio, 0.0001f)
        assertEquals(false, initial.isGoalCompletedToday)
        assertTrue(initial.reminderSoundEnabled)

        val halfway = initial.copy(todayStudySeconds = 900)
        assertEquals(0.5f, halfway.progressRatio, 0.0001f)
        assertEquals(false, halfway.isGoalCompletedToday)

        val completed = initial.copy(todayStudySeconds = 2000)
        assertEquals(1.0f, completed.progressRatio, 0.0001f)
        assertTrue(completed.isGoalCompletedToday)
    }
}
