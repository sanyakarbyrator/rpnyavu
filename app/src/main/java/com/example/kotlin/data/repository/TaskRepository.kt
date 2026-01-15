package com.example.kotlin.data.repository

import com.example.kotlin.data.model.Task
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

interface TaskRepository {
    fun getAllTasks(): Flow<List<Task>>
    suspend fun addTask(task: Task)
    suspend fun updateTask(task: Task)
    suspend fun deleteTask(taskId: String)
    suspend fun toggleTaskCompletion(taskId: String)
}

class TaskRepositoryImpl : TaskRepository {
    private val _tasks = MutableStateFlow<List<Task>>(emptyList())
    
    init {
        // Initialize with sample data
        _tasks.value = listOf(
            Task(
                id = "1",
                title = "Изучить Kotlin",
                description = "Прочитать статью на Habr",
                isCompleted = false,
                createdAt = System.currentTimeMillis()
            ),
            Task(
                id = "2",
                title = "Изучить Coroutines",
                description = "Изучить статью на nuancesprog",
                isCompleted = false,
                createdAt = System.currentTimeMillis()
            )
        )
    }
    
    override fun getAllTasks(): Flow<List<Task>> = _tasks.asStateFlow()
    
    override suspend fun addTask(task: Task) {
        delay(300) // Simulate network delay
        _tasks.update { currentTasks ->
            currentTasks + task
        }
    }
    
    override suspend fun updateTask(task: Task) {
        delay(200)
        _tasks.update { currentTasks ->
            currentTasks.map { if (it.id == task.id) task else it }
        }
    }
    
    override suspend fun deleteTask(taskId: String) {
        delay(200)
        _tasks.update { currentTasks ->
            currentTasks.filter { it.id != taskId }
        }
    }
    
    override suspend fun toggleTaskCompletion(taskId: String) {
        delay(200)
        _tasks.update { currentTasks ->
            currentTasks.map { task ->
                if (task.id == taskId) {
                    task.copy(isCompleted = !task.isCompleted)
                } else {
                    task
                }
            }
        }
    }
}


