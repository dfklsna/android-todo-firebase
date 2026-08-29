package com.example.todolist.presentation.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todolist.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LoginViewModel(
    private val repository: AuthRepository = AuthRepository()
) : ViewModel() {
    private val _loginState = MutableStateFlow<LoginState>(LoginState.Idle)
    val loginState = _loginState.asStateFlow()

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _loginState.value = LoginState.Loading
            repository.login(email, password).fold(
                onSuccess = { uid -> _loginState.value = LoginState.Success(uid) },
                onFailure = { error ->
                    _loginState.value = LoginState.Error(
                        error.localizedMessage ?: "로그인에 실패했습니다."
                    )
                }
            )
        }
    }
}

sealed class LoginState {
    data object Idle : LoginState()
    data object Loading : LoginState()
    data class Success(val uid: String) : LoginState()
    data class Error(val message: String) : LoginState()
}
