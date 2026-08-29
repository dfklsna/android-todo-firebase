package com.example.todolist.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todolist.data.local.entity.TodoEntity
import com.example.todolist.data.repository.TodoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TodoViewModel(
    private val repository: TodoRepository
) : ViewModel() {
    private val _todoList = MutableStateFlow<List<TodoEntity>>(emptyList())
    val todoList = _todoList.asStateFlow()

    private val _operationError = MutableStateFlow<String?>(null)
    val operationError = _operationError.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getAllTodos().collect { _todoList.value = it }
        }
    }

    fun addTodo(title: String, date: Long?) {
        viewModelScope.launch {
            reportFailure(
                repository.insertTodo(TodoEntity(title = title, date = date)),
                "Todo를 저장하지 못했습니다."
            )
        }
    }

    fun updateTodo(todo: TodoEntity) {
        viewModelScope.launch {
            reportFailure(repository.updateTodo(todo), "Todo를 수정하지 못했습니다.")
        }
    }

    fun deleteTodo(todo: TodoEntity) {
        viewModelScope.launch {
            reportFailure(repository.deleteTodo(todo), "Todo를 삭제하지 못했습니다.")
        }
    }

    fun clearOperationError() {
        _operationError.value = null
    }

    private fun reportFailure(result: Result<Unit>, fallbackMessage: String) {
        result.exceptionOrNull()?.let { error ->
            _operationError.value = error.localizedMessage ?: fallbackMessage
        }
    }
}
