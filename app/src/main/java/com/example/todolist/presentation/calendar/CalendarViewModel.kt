package com.example.todolist.presentation.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todolist.data.local.entity.TodoEntity
import com.example.todolist.data.repository.TodoRepository
import com.example.todolist.util.DateTimeUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CalendarViewModel(
    private val repository: TodoRepository
) : ViewModel() {
    private val _allTodos = MutableStateFlow<List<TodoEntity>>(emptyList())
    val allTodos: StateFlow<List<TodoEntity>> = _allTodos.asStateFlow()

    private val _selectedTodos = MutableStateFlow<List<TodoEntity>>(emptyList())
    val selectedTodos: StateFlow<List<TodoEntity>> = _selectedTodos.asStateFlow()

    private val _selectedDate = MutableStateFlow<Long?>(null)

    private val _operationError = MutableStateFlow<String?>(null)
    val operationError = _operationError.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getAllTodos().collect { todos ->
                _allTodos.value = todos
                _selectedDate.value?.let(::filterTodosByDate)
            }
        }
    }

    fun selectDate(millis: Long) {
        _selectedDate.value = millis
        filterTodosByDate(millis)
    }

    fun updateTodo(todo: TodoEntity) {
        viewModelScope.launch {
            reportFailure(repository.updateTodo(todo), "Todo를 수정하지 못했습니다.")
        }
    }

    fun clearOperationError() {
        _operationError.value = null
    }

    private fun filterTodosByDate(millis: Long) {
        _selectedTodos.value = _allTodos.value.filter { todo ->
            todo.date?.let { DateTimeUtils.isSameDay(it, millis) } == true
        }
    }

    private fun reportFailure(result: Result<Unit>, fallbackMessage: String) {
        result.exceptionOrNull()?.let { error ->
            _operationError.value = error.localizedMessage ?: fallbackMessage
        }
    }
}
