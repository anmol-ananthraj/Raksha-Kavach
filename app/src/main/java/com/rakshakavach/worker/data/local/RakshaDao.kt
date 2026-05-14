package com.rakshakavach.worker.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface RakshaDao {
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun getUserProfile(): Flow<UserProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(userProfile: UserProfile)

    @Update
    suspend fun updateUserProfile(userProfile: UserProfile)

    @Query("SELECT * FROM task_progress")
    fun getAllTasks(): Flow<List<TaskProgress>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<TaskProgress>)

    @Update
    suspend fun updateTaskProgress(taskProgress: TaskProgress)

    @Query("DELETE FROM task_progress WHERE taskId = :taskId")
    suspend fun deleteTaskById(taskId: String)

    @Query("SELECT * FROM incidents ORDER BY date DESC")
    fun getAllIncidents(): Flow<List<Incident>>

    @Insert
    suspend fun insertIncident(incident: Incident)

    @Query("SELECT * FROM quiz_results ORDER BY date DESC")
    fun getAllQuizResults(): Flow<List<QuizResult>>

    @Insert
    suspend fun insertQuizResult(quizResult: QuizResult)
}
