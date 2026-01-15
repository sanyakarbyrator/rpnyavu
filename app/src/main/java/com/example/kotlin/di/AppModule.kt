package com.example.kotlin.di

import com.example.kotlin.data.repository.TaskRepository
import com.example.kotlin.data.repository.TaskRepositoryImpl
import com.example.kotlin.presentation.viewmodel.TaskViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single<TaskRepository> { TaskRepositoryImpl() }
    viewModel { TaskViewModel(get()) }
}

