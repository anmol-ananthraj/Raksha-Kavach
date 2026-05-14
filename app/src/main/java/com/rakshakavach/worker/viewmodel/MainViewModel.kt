package com.rakshakavach.worker.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rakshakavach.worker.data.local.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getDatabase(application).rakshaDao()

    val userProfile: StateFlow<UserProfile?> = dao.getUserProfile()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val tasks: StateFlow<List<TaskProgress>> = dao.getAllTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val incidents: StateFlow<List<Incident>> = dao.getAllIncidents()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        // Initialize UserProfile and Tasks if empty
        viewModelScope.launch {
            // Check Profile
            userProfile.first { it != null || true }.let { profile ->
                if (profile == null) {
                    dao.insertUserProfile(UserProfile(name = "Worker", safetyScore = 100))
                }
            }

            // Check Tasks
            tasks.take(1).collect {
                if (it.isEmpty()) {
                    val initialTasks = listOf(
                        TaskProgress("welding", "Welding", "Industrial", 0, 5),
                        TaskProgress("height", "Working at Height", "Safety", 0, 5),
                        TaskProgress("electrical", "Electrical Work", "Maintenance", 0, 4),
                        TaskProgress("concrete", "Concrete Work", "Construction", 0, 5),
                        TaskProgress("excavation", "Excavation", "Infrastructure", 0, 4)
                    )
                    dao.insertTasks(initialTasks)
                }
            }
        }
    }

    fun updateSafetyScore(change: Int) {
        viewModelScope.launch {
            userProfile.value?.let {
                val newScore = (it.safetyScore + change).coerceIn(0, 100)
                dao.updateUserProfile(it.copy(safetyScore = newScore))
            }
        }
    }

    fun logIncident(description: String, category: String) {
        viewModelScope.launch {
            dao.insertIncident(Incident(description = description, category = category))
        }
    }

    fun completeTaskStep(taskId: String) {
        viewModelScope.launch {
            val task = tasks.value.find { it.taskId == taskId }
            task?.let {
                val newCompletedSteps = it.completedSteps + 1
                val newStatus = if (newCompletedSteps >= it.totalSteps) "Completed" else "In Progress"
                dao.updateTaskProgress(it.copy(completedSteps = newCompletedSteps, status = newStatus))
                
                if (newStatus == "Completed") {
                    updateSafetyScore(10)
                }
            }
        }
    }

    fun submitQuizResult(taskId: String, score: Int, total: Int) {
        viewModelScope.launch {
            dao.insertQuizResult(QuizResult(taskId = taskId, score = score))
            // Update safety score based on performance
            if (score == total) {
                updateSafetyScore(10)
            } else if (score > 0) {
                val points = (score.toFloat() / total * 10).toInt()
                updateSafetyScore(points)
            }
        }
    }

    fun addTask(id: String, name: String, category: String) {
        viewModelScope.launch {
            dao.insertTasks(listOf(TaskProgress(id, name, category, 0, 5)))
        }
    }

    fun removeTask(taskId: String) {
        viewModelScope.launch {
            dao.deleteTaskById(taskId)
        }
    }
}
