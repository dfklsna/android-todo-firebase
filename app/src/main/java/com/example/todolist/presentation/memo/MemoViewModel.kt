package com.example.todolist.presentation.memo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todolist.data.local.entity.MemoEntity
import com.example.todolist.data.repository.MemoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MemoViewModel(
    private val repository: MemoRepository
) : ViewModel() {
    private val _memoList = MutableStateFlow<List<MemoEntity>>(emptyList())
    val memoList: StateFlow<List<MemoEntity>> = _memoList.asStateFlow()

    private val _operationError = MutableStateFlow<String?>(null)
    val operationError = _operationError.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getAllMemos().collect { _memoList.value = it }
        }
    }

    fun addMemo(title: String, content: String) {
        viewModelScope.launch {
            reportFailure(
                repository.insertMemo(MemoEntity(title = title, content = content)),
                "메모를 저장하지 못했습니다."
            )
        }
    }

    fun updateMemo(entity: MemoEntity) {
        viewModelScope.launch {
            reportFailure(repository.updateMemo(entity), "메모를 수정하지 못했습니다.")
        }
    }

    fun deleteMemo(entity: MemoEntity) {
        viewModelScope.launch {
            reportFailure(repository.deleteMemo(entity), "메모를 삭제하지 못했습니다.")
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
