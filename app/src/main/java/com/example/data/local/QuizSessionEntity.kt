package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quiz_sessions")
data class QuizSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val modeName: String,
    val topicId: Int,
    val totalQuestions: Int,
    val correctAnswers: Int,
    val score: Int,
    val maxStreak: Int,
    val durationSeconds: Int,
    val completedAt: Long = System.currentTimeMillis(),
    val detailsJson: String = ""
)
