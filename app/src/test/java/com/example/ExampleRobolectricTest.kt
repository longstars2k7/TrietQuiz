package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.repository.QuizRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Triết Quiz", appName)
    }

    @Test
    fun `load all 300 philosophy questions cleanly`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repository = QuizRepository(context)
        val questions = repository.getAllQuestions()

        assertEquals(300, questions.size)
        assertEquals((1..300).toList(), questions.map { it.id })
        assertTrue(questions.all { it.options.size == 4 })
        assertTrue(questions.all { it.correctIndex in 0..3 })
        assertTrue(questions.all { it.topic in 1..3 })
        assertTrue(questions.all { it.question.isNotBlank() && it.explanation.isNotBlank() && it.hint.isNotBlank() })
    }
}
