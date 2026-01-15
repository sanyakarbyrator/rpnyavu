## Реализация требований ТЗ

### 1. Использование языка программирования Kotlin

**Статья:** https://habr.com/ru/articles/721084/

**Реализация:** Весь код проекта написан на Kotlin. Используются современные возможности языка:

**Файлы:**
- Все `.kt` файлы в проекте (10 файлов в `app/src/main/java`)
- `app/src/main/java/com/example/kotlin/data/model/Task.kt` - data class
- `app/src/main/java/com/example/kotlin/data/repository/TaskRepository.kt` - интерфейсы, sealed классы
- `app/src/main/java/com/example/kotlin/presentation/viewmodel/TaskViewModel.kt` - классы, функции расширения
- `app/src/main/java/com/example/kotlin/presentation/ui/screen/TaskListScreen.kt` - функции высшего порядка

**Используемые возможности Kotlin:**
- **Data classes**: `Task.kt` - модель данных с автоматическими методами
- **Sealed classes / Interfaces**: `TaskRepository` - интерфейс для репозитория
- **Extension functions**: `MutableStateFlow.update()` в `TaskViewModel.kt:103`
- **Lambda expressions**: обработка Flow, Compose функции
- **Null safety**: использование `?` и `!!` операторов
- **Smart casts**: автоматическое приведение типов
- **Delegated properties**: `by viewModel()` в `MainActivity.kt:17`
- **Coroutines**: `suspend` функции, `Flow`, `viewModelScope`

**Примеры кода:**
```kotlin
// Data class
data class Task(
    val id: String,
    val title: String,
    val description: String,
    val isCompleted: Boolean,
    val createdAt: Long
)

// Extension function
private fun MutableStateFlow<TaskUiState>.update(update: (TaskUiState) -> TaskUiState) {
    value = update(value)
}
```

---

### 2. Jetpack Compose для пользовательского интерфейса

**Реализация:** Весь UI построен на Jetpack Compose с использованием Material 3.

**Файлы:**
- `app/src/main/java/com/example/kotlin/presentation/ui/screen/TaskListScreen.kt` - главный экран
- `app/src/main/java/com/example/kotlin/presentation/ui/theme/Theme.kt` - тема приложения
- `app/src/main/java/com/example/kotlin/presentation/ui/theme/Color.kt` - цветовая схема
- `app/src/main/java/com/example/kotlin/presentation/ui/theme/Type.kt` - типографика
- `app/src/main/java/com/example/kotlin/MainActivity.kt` - точка входа с Compose

**Используемые компоненты Compose:**
- `Scaffold` - основная структура экрана
- `LazyColumn` - список задач
- `Card` - карточки задач
- `FloatingActionButton` - кнопка добавления
- `AlertDialog` - диалог добавления задачи
- `TopAppBar` - верхняя панель
- `MaterialTheme` - тема Material 3

**Конфигурация:**
- `app/build.gradle.kts:38-40` - включен Compose
- `app/build.gradle.kts:61-68` - зависимости Compose BOM

**Примеры кода:**
```kotlin
@Composable
fun TaskListScreen(viewModel: TaskViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    Scaffold(
        topBar = { TopAppBar(title = { Text("Список задач") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { /* ... */ }) {
                Icon(Icons.Default.Add, contentDescription = "Add task")
            }
        }
    ) { paddingValues ->
        LazyColumn(modifier = Modifier.padding(paddingValues)) {
            items(uiState.tasks) { task ->
                TaskItem(task = task)
            }
        }
    }
}
```

---

### 3. Kotlin Coroutines

**Статья:** https://nuancesprog.ru/p/21091/

**Реализация:** Все асинхронные операции используют Kotlin Coroutines.

**Файлы:**
- `app/src/main/java/com/example/kotlin/data/repository/TaskRepository.kt` - Flow и suspend функции
- `app/src/main/java/com/example/kotlin/presentation/viewmodel/TaskViewModel.kt` - viewModelScope и Flow

**Используемые возможности Coroutines:**

**1. Flow для реактивных потоков данных:**
```kotlin
// TaskRepository.kt:11, 41
fun getAllTasks(): Flow<List<Task>>
override fun getAllTasks(): Flow<List<Task>> = _tasks.asStateFlow()
```

**2. Suspend функции для асинхронных операций:**
```kotlin
// TaskRepository.kt:12-15, 43-62
suspend fun addTask(task: Task)
suspend fun updateTask(task: Task)
suspend fun deleteTask(taskId: String)
suspend fun toggleTaskCompletion(taskId: String)
```

**3. viewModelScope для управления корутинами:**
```kotlin
// TaskViewModel.kt:4, 31, 61, 78, 88, 95
import androidx.lifecycle.viewModelScope
viewModelScope.launch { /* ... */ }
```

**4. MutableStateFlow и StateFlow:**
```kotlin
// TaskRepository.kt:19, 41
private val _tasks = MutableStateFlow<List<Task>>(emptyList())
override fun getAllTasks(): Flow<List<Task>> = _tasks.asStateFlow()

// TaskViewModel.kt:23-24
private val _uiState = MutableStateFlow(TaskUiState())
val uiState: StateFlow<TaskUiState> = _uiState.asStateFlow()
```

**5. Обработка ошибок с catch:**
```kotlin
// TaskViewModel.kt:34-42
taskRepository.getAllTasks()
    .catch { exception ->
        _uiState.update { 
            it.copy(
                isLoading = false,
                error = exception.message ?: "Unknown error"
            )
        }
    }
    .collect { tasks -> /* ... */ }
```

**Зависимости:**
- `gradle/libs.versions.toml:14` - версия coroutines 1.9.0
- `gradle/libs.versions.toml:46-48` - coroutines-core, coroutines-android, coroutines-test

---

### 4. Архитектурный паттерн MVVM

**Реализация:** Приложение строго следует паттерну MVVM.

**Структура MVVM:**

**Model (Модель данных):**
- **Файл:** `app/src/main/java/com/example/kotlin/data/model/Task.kt`
```kotlin
data class Task(
    val id: String,
    val title: String,
    val description: String,
    val isCompleted: Boolean,
    val createdAt: Long
)
```

**View (Представление):**
- **Файл:** `app/src/main/java/com/example/kotlin/presentation/ui/screen/TaskListScreen.kt`
- **Файл:** `app/src/main/java/com/example/kotlin/MainActivity.kt`
```kotlin
@Composable
fun TaskListScreen(viewModel: TaskViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    // UI компоненты
}
```

**ViewModel (Логика представления):**
- **Файл:** `app/src/main/java/com/example/kotlin/presentation/viewmodel/TaskViewModel.kt`
```kotlin
class TaskViewModel(
    private val taskRepository: TaskRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(TaskUiState())
    val uiState: StateFlow<TaskUiState> = _uiState.asStateFlow()
    
    fun addTask(title: String, description: String) { /* ... */ }
    fun toggleTaskCompletion(taskId: String) { /* ... */ }
    fun deleteTask(taskId: String) { /* ... */ }
}
```

**UI State:**
- **Файл:** `app/src/main/java/com/example/kotlin/presentation/viewmodel/TaskViewModel.kt:13-17`
```kotlin
data class TaskUiState(
    val tasks: List<Task> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)
```

**Связь компонентов:**
- View подписывается на StateFlow из ViewModel
- ViewModel получает данные из Repository
- ViewModel обновляет UI State, который автоматически обновляет View

---

### 5. UI тесты / Unit тесты

**Реализация:** Полное покрытие тестами на двух уровнях.

#### Unit тесты

**Файлы:**
- `app/src/test/java/com/example/kotlin/data/repository/TaskRepositoryTest.kt`
- `app/src/test/java/com/example/kotlin/presentation/viewmodel/TaskViewModelTest.kt`

**Технологии:**
- JUnit 4 для структуры тестов
- MockK для мокирования зависимостей
- Turbine для тестирования Flow
- Coroutines Test для тестирования корутин

**Примеры тестов:**

**TaskRepositoryTest:**
```kotlin
@Test
fun `getAllTasks returns initial tasks`() = runTest {
    val tasks = repository.getAllTasks().first()
    assertTrue(tasks.isNotEmpty())
    assertEquals(2, tasks.size)
}

@Test
fun `addTask adds new task to list`() = runTest {
    val newTask = Task(/* ... */)
    repository.addTask(newTask)
    val tasks = repository.getAllTasks().first()
    assertEquals(3, tasks.size)
}
```

**TaskViewModelTest:**
```kotlin
@Test
fun `initial state loads tasks`() = runTest(testDispatcher) {
    advanceUntilIdle()
    viewModel.uiState.test {
        val initialState = awaitItem()
        assertEquals(2, initialState.tasks.size)
    }
}
```

**Запуск:** `./gradlew test` или через Android Studio

#### UI тесты

**Файл:** `app/src/androidTest/java/com/example/kotlin/presentation/ui/TaskListScreenTest.kt`

**Технологии:**
- Compose Testing для тестирования UI
- `createAndroidComposeRule` для настройки тестовой среды
- `onNodeWithText`, `onNodeWithContentDescription` для поиска элементов

**Примеры тестов:**
```kotlin
@Test
fun taskListScreen_displaysTasks() {
    composeTestRule.setContent {
        TaskListScreen(viewModel = viewModel)
    }
    
    composeTestRule.onNodeWithText("Список задач").assertExists()
    composeTestRule.onNodeWithText("Test Task 1").assertExists()
}

@Test
fun taskListScreen_displaysEmptyState() {
    composeTestRule.setContent {
        TaskListScreen(viewModel = viewModel)
    }
    
    composeTestRule.onNodeWithText("Нет задач").assertExists()
}
```

**Запуск:** `./gradlew connectedAndroidTest` или через Android Studio

**Зависимости:**
- `app/build.gradle.kts:84-85` - mockk, turbine для unit тестов
- `app/build.gradle.kts:89-90` - compose-ui-test-junit4 для UI тестов

---

### 6. Dependency Injection

**Реализация:** Используется Koin для внедрения зависимостей.

**Файлы:**
- `app/src/main/java/com/example/kotlin/di/AppModule.kt` - модуль DI
- `app/src/main/java/com/example/kotlin/TodoApplication.kt` - инициализация Koin
- `app/src/main/java/com/example/kotlin/MainActivity.kt` - использование DI

**Настройка Koin:**

**1. Модуль зависимостей:**
```kotlin
// AppModule.kt:9-12
val appModule = module {
    single<TaskRepository> { TaskRepositoryImpl() }
    viewModel { TaskViewModel(get()) }
}
```

**2. Инициализация:**
```kotlin
// TodoApplication.kt:12-15
startKoin {
    androidContext(this@TodoApplication)
    modules(appModule)
}
```

**3. Использование в Activity:**
```kotlin
// MainActivity.kt:14, 17
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : ComponentActivity() {
    private val viewModel: TaskViewModel by viewModel()
}
```

**Зависимости:**
- `gradle/libs.versions.toml:15-16` - версия Koin 3.5.6
- `gradle/libs.versions.toml:52-54` - koin-android, koin-androidx-compose
- `app/build.gradle.kts:80-81` - подключение Koin

**Преимущества:**
- Автоматическое создание зависимостей
- Управление жизненным циклом (single, viewModel)
- Простота тестирования (легко подменять зависимости)

---

### 7. Kotlin Multiplatform

**Реализация:** Создан модуль `common` для общего кода между платформами.

**Структура:**
- `common/build.gradle.kts` - конфигурация KMP модуля
- `common/src/commonMain/kotlin/com/example/kotlin/common/Platform.kt` - expect класс
- `common/src/androidMain/kotlin/com/example/kotlin/common/Platform.android.kt` - actual реализация

**Конфигурация:**

**1. Настройка модуля:**
```kotlin
// common/build.gradle.kts:1-3, 16-23
plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.library)
}

kotlin {
    androidTarget {
        compilations.all {
            kotlinOptions {
                jvmTarget = "11"
            }
        }
    }
}
```

**2. Expect/Actual паттерн:**

**Expect (общий интерфейс):**
```kotlin
// common/src/commonMain/kotlin/com/example/kotlin/common/Platform.kt
expect class Platform() {
    val name: String
}
```

**Actual (платформенная реализация):**
```kotlin
// common/src/androidMain/kotlin/com/example/kotlin/common/Platform.android.kt
actual class Platform actual constructor() {
    actual val name: String = "Android"
}
```

**3. Зависимости:**
```kotlin
// common/build.gradle.kts:25-35
sourceSets {
    val commonMain by getting {
        dependencies {
            implementation(libs.coroutines.core)
        }
    }
    
    val androidMain by getting {
        dependencies {
            implementation(libs.coroutines.android)
        }
    }
}
```

**4. Подключение к app модулю:**
```kotlin
// app/build.gradle.kts:52
implementation(project(":common"))
```

**5. Настройка в settings:**
```kotlin
// settings.gradle.kts:23
include(":common")
```

**Преимущества:**
- Общий код для разных платформ (Android, iOS, Desktop)
- Типобезопасность через expect/actual
- Возможность расширения на другие платформы

---

## Лицензия

Этот проект создан в образовательных целях.

