package com.rakshakavach.worker.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val safetyScore: Int = 100,
    val language: String = "English"
)

@Entity(tableName = "task_progress")
data class TaskProgress(
    @PrimaryKey val taskId: String,
    val name: String,
    val category: String,
    val completedSteps: Int = 0,
    val totalSteps: Int,
    val status: String = "Not Started" // "Not Started", "In Progress", "Completed"
)

@Entity(tableName = "incidents")
data class Incident(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val description: String,
    val category: String,
    val date: Long = System.currentTimeMillis()
)

@Entity(tableName = "quiz_results")
data class QuizResult(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val taskId: String,
    val score: Int,
    val date: Long = System.currentTimeMillis()
)
