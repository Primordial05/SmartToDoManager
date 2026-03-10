package com.example.caexam.ui.task

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.example.caexam.data.model.Task
import com.example.caexam.data.repository.TaskRepository
import com.example.caexam.notification.NotificationHelper
import com.example.caexam.util.SingleLiveEvent
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.util.Calendar

class TaskViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = TaskRepository()

    private val currentUserId: String?
        get() = FirebaseAuth.getInstance()
            .currentUser?.uid

    private val _allTasks =
        MutableLiveData<List<Task>>()
    private val _isLoading =
        SingleLiveEvent<Boolean>()
    private val _operationResult =
        SingleLiveEvent<Result<Unit>>()
    private val _totalTasks =
        MutableLiveData<Int>()
    private val _completedTasks =
        MutableLiveData<Int>()
    private val _pendingTasks =
        MutableLiveData<Int>()
    private val _completionPercentage =
        MutableLiveData<Int>()
    private val _highPriorityCount =
        MutableLiveData<Int>()
    private val _mediumPriorityCount =
        MutableLiveData<Int>()
    private val _lowPriorityCount =
        MutableLiveData<Int>()
    private val _errorMessage =
        MutableLiveData<String>()

    private val _searchQuery =
        MutableLiveData<String>("")

    private val _activeFilter =
        MutableLiveData<String>("ALL")

    private val _filteredTasks =
        MutableLiveData<List<Task>>()

    val filteredTasks: LiveData<List<Task>> =
        _filteredTasks
    val searchQuery: LiveData<String> =
        _searchQuery
    val activeFilter: LiveData<String> =
        _activeFilter

    val allTasks: LiveData<List<Task>> = _allTasks
    val totalTasks: LiveData<Int> = _totalTasks
    val completedTasks: LiveData<Int> = _completedTasks
    val pendingTasks: LiveData<Int> = _pendingTasks
    val completionPercentage: LiveData<Int> = _completionPercentage
    val highPriorityCount: LiveData<Int> = _highPriorityCount
    val mediumPriorityCount: LiveData<Int> = _mediumPriorityCount
    val lowPriorityCount: LiveData<Int> = _lowPriorityCount
    val errorMessage: LiveData<String> = _errorMessage
    val isLoading: LiveData<Boolean> = _isLoading
    val operationResult: LiveData<Result<Unit>> = _operationResult

    init {
        _allTasks.value = emptyList()
        _isLoading.value = false
        _totalTasks.value = 0
        _completedTasks.value = 0
        _pendingTasks.value = 0
        _completionPercentage.value = 0
        _highPriorityCount.value = 0
        _mediumPriorityCount.value = 0
        _lowPriorityCount.value = 0
        loadTasks()
    }

    private fun loadTasks() {
        val uid = currentUserId
        if (uid == null) {
            _errorMessage.postValue("User not authenticated")
            return
        }

        viewModelScope.launch {
            repository.observeTasks(uid)
                .catch { e ->
                    _errorMessage.postValue(e.message ?: "Failed to load tasks")
                }
                .collect { taskList ->
                    val sorted = taskList.sortedWith(
                        compareBy(
                            { it.isCompleted },
                            { it.dueDateMillis }
                        )
                    )
                    updateStats(sorted)
                    _allTasks.postValue(sorted)
                    _filteredTasks.postValue(sorted)
                    applySearchAndFilter(sorted)
                }
        }
    }

    private fun updateStats(tasks: List<Task>) {
        val total = tasks.size
        val completed = tasks.count {
            it.isCompleted
        }
        val pending = tasks.count {
            !it.isCompleted
        }
        val percentage = if (total == 0) 0
        else (completed.toFloat() /
                total * 100).toInt()

        val pendingTasks = tasks.filter {
            !it.isCompleted
        }
        val high = pendingTasks.count {
            it.priority == Task.PRIORITY_HIGH
        }
        val medium = pendingTasks.count {
            it.priority == Task.PRIORITY_MEDIUM
        }
        val low = pendingTasks.count {
            it.priority == Task.PRIORITY_LOW
        }

        _totalTasks.postValue(total)
        _completedTasks.postValue(completed)
        _pendingTasks.postValue(pending)
        _completionPercentage.postValue(percentage)
        _highPriorityCount.postValue(high)
        _mediumPriorityCount.postValue(medium)
        _lowPriorityCount.postValue(low)
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
        applySearchAndFilter()
    }

    fun setFilter(filter: String) {
        _activeFilter.value = filter
        applySearchAndFilter()
    }

    fun clearSearchAndFilter() {
        _searchQuery.value = ""
        _activeFilter.value = "ALL"
        applySearchAndFilter()
    }

    private fun applySearchAndFilter(list: List<Task>? = null) {
        val tasks = list ?: _allTasks.value
            ?: emptyList()
        val query = _searchQuery.value
            ?.lowercase()?.trim() ?: ""
        val filter = _activeFilter.value ?: "ALL"

        var result = tasks

        if (query.isNotEmpty()) {
            result = result.filter { task ->
                task.title.lowercase()
                    .contains(query) ||
                task.description.lowercase()
                    .contains(query)
            }
        }

        result = when (filter) {
            "HIGH" -> result.filter {
                it.priority == Task.PRIORITY_HIGH
            }
            "MEDIUM" -> result.filter {
                it.priority == Task.PRIORITY_MEDIUM
            }
            "LOW" -> result.filter {
                it.priority == Task.PRIORITY_LOW
            }
            "PENDING" -> result.filter {
                !it.isCompleted
            }
            "COMPLETED" -> result.filter {
                it.isCompleted
            }
            else -> result
        }

        _filteredTasks.postValue(result)
    }

    fun addTask(task: Task) {
        val uid = currentUserId
        if (uid == null) {
            _errorMessage.postValue(
                "User not authenticated"
            )
            return
        }
        _isLoading.postValue(true)
        viewModelScope.launch {
            val taskWithUser =
                task.copy(userId = uid)
            val result =
                repository.addTask(taskWithUser)
            _isLoading.postValue(false)
            if (result.isSuccess) {
                _operationResult.postValue(
                    Result.success(Unit)
                )
            } else {
                val error =
                    result.exceptionOrNull()
                        ?.message
                        ?: "Failed to add task"
                _operationResult.postValue(
                    Result.failure(
                        Exception(error)
                    )
                )
            }
        }
    }

    fun updateTask(task: Task) {
        val currentList =
            _allTasks.value?.toMutableList()
                ?: mutableListOf()
        val index = currentList.indexOfFirst {
            it.id == task.id
        }
        if (index != -1) {
            currentList[index] = task
            val updatedList = currentList.toList()
            _allTasks.postValue(updatedList)
            updateStats(updatedList)
            applySearchAndFilter(updatedList)
        }

        _isLoading.postValue(true)
        viewModelScope.launch {
            val result = repository.updateTask(task)
            _isLoading.postValue(false)
            _operationResult.postValue(result)
        }
    }

    fun deleteTask(taskId: String) {
        val uid = currentUserId ?: return

        NotificationHelper.cancelReminder(
            getApplication(),
            taskId
        )

        val currentList =
            _allTasks.value?.toMutableList()
                ?: mutableListOf()
        currentList.removeAll { it.id == taskId }
        val updatedList = currentList.toList()
        _allTasks.postValue(updatedList)
        updateStats(updatedList)
        applySearchAndFilter(updatedList)

        viewModelScope.launch {
            repository.deleteTask(uid, taskId)
        }
    }

    fun toggleTaskCompletion(task: Task) {
        val currentList =
            _allTasks.value?.toMutableList()
                ?: mutableListOf()
        val index = currentList.indexOfFirst {
            it.id == task.id
        }
        if (index != -1) {
            currentList[index] = task.copy(
                isCompleted = !task.isCompleted
            )
            val updatedList =
                currentList.toList()
            _allTasks.postValue(updatedList)
            updateStats(updatedList)
            applySearchAndFilter(updatedList)
        }

        viewModelScope.launch {
            val updated = task.copy(
                isCompleted = !task.isCompleted
            )
            repository.updateTask(updated)
        }
    }

    fun getTasksForDate(dateMillis: Long): List<Task> {
        val tasks = _allTasks.value
        if (tasks.isNullOrEmpty()) return emptyList()
        val cal = Calendar.getInstance()
        return tasks.filter { task ->
            if (task.dueDateMillis == 0L) return@filter false
            cal.timeInMillis = task.dueDateMillis
            val taskDay = cal.get(Calendar.DAY_OF_YEAR)
            val taskYear = cal.get(Calendar.YEAR)
            cal.timeInMillis = dateMillis
            val selDay = cal.get(Calendar.DAY_OF_YEAR)
            val selYear = cal.get(Calendar.YEAR)
            taskDay == selDay && taskYear == selYear
        }
    }

    fun scheduleReminderIfNeeded(taskId: String, taskTitle: String, reminderMillis: Long) {
        if (reminderMillis > 0) {
            NotificationHelper.scheduleReminder(getApplication(), taskId, taskTitle, reminderMillis)
        }
    }

    fun cancelReminderForTask(taskId: String) {
        NotificationHelper.cancelReminder(getApplication(), taskId)
    }
}
