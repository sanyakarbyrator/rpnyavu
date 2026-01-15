package com.example.kotlin.presentation.viewmodel

import app.cash.turbine.test
import com.example.kotlin.data.model.Task
import com.example.kotlin.data.repository.TaskRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TaskViewModelTest {
    
    private lateinit var repository: TaskRepository
    private lateinit var viewModel: TaskViewModel
    private val testDispatcher = StandardTestDispatcher()
    
    private val testTasks = listOf(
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
    
    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        
        repository = mockk()
        every { repository.getAllTasks() } returns flowOf(testTasks)
        coEvery { repository.addTask(any()) } returns Unit
        coEvery { repository.updateTask(any()) } returns Unit
        coEvery { repository.deleteTask(any()) } returns Unit
        coEvery { repository.toggleTaskCompletion(any()) } returns Unit
        
        viewModel = TaskViewModel(repository)
    }
    
    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }
    
    @Test
    fun `initial state loads tasks`() = runTest(testDispatcher) {
        advanceUntilIdle()
        
        viewModel.uiState.test {
            val initialState = awaitItem()
            assertFalse(initialState.isLoading)
            assertEquals(2, initialState.tasks.size)
            assertNull(initialState.error)
        }
    }
    
    @Test
    fun `addTask adds new task when title is not blank`() = runTest(testDispatcher) {
        viewModel.addTask("New Task", "New Description")
        advanceUntilIdle()
        
        coVerify { repository.addTask(any()) }
        
        viewModel.uiState.test {
            val state = awaitItem()
            assertNull(state.error)
        }
    }
    
    @Test
    fun `addTask shows error when title is blank`() = runTest(testDispatcher) {
        viewModel.addTask("", "Description")
        advanceUntilIdle()
        
        coVerify(exactly = 0) { repository.addTask(any()) }
        
        viewModel.uiState.test {
            val state = awaitItem()
            assertNotNull(state.error)
            assertEquals("Title cannot be empty", state.error)
        }
    }
    
    @Test
    fun `toggleTaskCompletion calls repository`() = runTest(testDispatcher) {
        viewModel.toggleTaskCompletion("1")
        advanceUntilIdle()
        
        coVerify { repository.toggleTaskCompletion("1") }
    }
    
    @Test
    fun `deleteTask calls repository`() = runTest(testDispatcher) {
        viewModel.deleteTask("1")
        advanceUntilIdle()
        
        coVerify { repository.deleteTask("1") }
    }
    
    @Test
    fun `clearError removes error from state`() = runTest(testDispatcher) {
        viewModel.uiState.test {
            // Пропускаем начальное состояние
            val initialState = awaitItem()
            
            // Вызываем addTask с пустым title для создания ошибки
            viewModel.addTask("", "Description")
            advanceUntilIdle()
            
            // Получаем состояние с ошибкой
            val stateWithError = awaitItem()
            assertNotNull(stateWithError.error)
            assertEquals("Title cannot be empty", stateWithError.error)
            
            // Очищаем ошибку
            viewModel.clearError()
            advanceUntilIdle()
            
            // Получаем состояние без ошибки
            val stateWithoutError = awaitItem()
            assertNull(stateWithoutError.error)
        }
    }
}

