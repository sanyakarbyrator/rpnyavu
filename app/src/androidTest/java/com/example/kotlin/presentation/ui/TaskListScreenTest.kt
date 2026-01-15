package com.example.kotlin.presentation.ui

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.kotlin.MainActivity
import com.example.kotlin.data.model.Task
import com.example.kotlin.data.repository.TaskRepository
import com.example.kotlin.presentation.ui.screen.TaskListScreen
import com.example.kotlin.presentation.viewmodel.TaskViewModel
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TaskListScreenTest {
    
    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()
    
    @Test
    fun taskListScreen_displaysTasks() {
        val repository = mockk<TaskRepository>()
        val testTasks = listOf(
            Task(
                id = "1",
                title = "Test Task 1",
                description = "Description 1",
                isCompleted = false,
                createdAt = System.currentTimeMillis()
            ),
            Task(
                id = "2",
                title = "Test Task 2",
                description = "Description 2",
                isCompleted = true,
                createdAt = System.currentTimeMillis()
            )
        )
        
        every { repository.getAllTasks() } returns flowOf(testTasks)
        
        val viewModel = TaskViewModel(repository)
        
        composeTestRule.setContent {
            TaskListScreen(viewModel = viewModel)
        }
        
        composeTestRule.onNodeWithText("Список задач").assertExists()
        composeTestRule.onNodeWithText("Test Task 1").assertExists()
        composeTestRule.onNodeWithText("Test Task 2").assertExists()
    }
    
    @Test
    fun taskListScreen_displaysEmptyState() {
        val repository = mockk<TaskRepository>()
        every { repository.getAllTasks() } returns flowOf(emptyList())
        
        val viewModel = TaskViewModel(repository)
        
        composeTestRule.setContent {
            TaskListScreen(viewModel = viewModel)
        }
        
        composeTestRule.onNodeWithText("Нет задач").assertExists()
        composeTestRule.onNodeWithText("Нажмите + чтобы добавить задачу").assertExists()
    }
    
    @Test
    fun taskListScreen_addTaskButtonExists() {
        val repository = mockk<TaskRepository>()
        every { repository.getAllTasks() } returns flowOf(emptyList())
        
        val viewModel = TaskViewModel(repository)
        
        composeTestRule.setContent {
            TaskListScreen(viewModel = viewModel)
        }
        
        composeTestRule.onNodeWithContentDescription("Add task").assertExists()
    }
}


