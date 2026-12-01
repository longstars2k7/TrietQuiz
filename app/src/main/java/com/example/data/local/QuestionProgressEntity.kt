package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "question_progress")
data class QuestionProgressEntity(
    @PrimaryKey val questionId: Int,
    val attempts: Int = 0,
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
    val isMastered: Boolean = false,
    val isBookmarked: Boolean = false,
    val lastAnsweredAt: Long = 0L,
    val lastWasCorrect: Boolean = false
)
