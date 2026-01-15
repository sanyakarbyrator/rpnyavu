package com.example.kotlin.data.repository

import com.example.kotlin.data.model.Task
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class TaskRepositoryTest {
    
    private lateinit var repository: TaskRepository
    
    @Before
    fun setup() {
        repository = TaskRepositoryImpl()
    }
    
    @Test
    fun `getAllTasks returns initial tasks`() = runTest {
        val tasks = repository.getAllTasks().first()
        assertTrue(tasks.isNotEmpty())
        assertEquals(2, tasks.size)
    }
    
    @Test
    fun `addTask adds new task to list`() = runTest {
        val newTask = Task(
            id = "3",
            title = "Test Task",
            description = "Test Description",
            isCompleted = false,
            createdAt = System.currentTimeMillis()
        )
        
        repository.addTask(newTask)
        
        val tasks = repository.getAllTasks().first()
        assertEquals(3, tasks.size)
        assertTrue(tasks.contains(newTask))
    }
    
    @Test
    fun `updateTask updates existing task`() = runTest {
        val tasks = repository.getAllTasks().first()
        val taskToUpdate = tasks.first()
        val updatedTask = taskToUpdate.copy(title = "Updated Title")
        
        repository.updateTask(updatedTask)
        
        val updatedTasks = repository.getAllTasks().first()
        val foundTask = updatedTasks.find { it.id == updatedTask.id }
        assertNotNull(foundTask)
        assertEquals("Updated Title", foundTask?.title)
    }
    
    @Test
    fun `deleteTask removes task from list`() = runTest {
        val tasks = repository.getAllTasks().first()
        val taskToDelete = tasks.first()
        
        repository.deleteTask(taskToDelete.id)
        
        val remainingTasks = repository.getAllTasks().first()
        assertEquals(tasks.size - 1, remainingTasks.size)
        assertFalse(remainingTasks.contains(taskToDelete))
    }
    
    @Test
    fun `toggleTaskCompletion toggles task completion status`() = runTest {
        val tasks = repository.getAllTasks().first()
        val taskToToggle = tasks.first()
        val initialStatus = taskToToggle.isCompleted
        
        repository.toggleTaskCompletion(taskToToggle.id)
        
        val updatedTasks = repository.getAllTasks().first()
        val toggledTask = updatedTasks.find { it.id == taskToToggle.id }
        assertNotNull(toggledTask)
        assertEquals(!initialStatus, toggledTask?.isCompleted)
    }
}


