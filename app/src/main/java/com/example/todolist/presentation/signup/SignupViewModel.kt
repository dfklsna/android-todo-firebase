package com.example.todolist.presentation.signup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todolist.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SignupViewModel(
    private val repository: AuthRepository = AuthRepository()
) : ViewModel() {
    private val _signupState = MutableStateFlow<SignupState>(SignupState.Idle)
    val signupState: StateFlow<SignupState> = _signupState.asStateFlow()

    fun checkEmailDuplicate(email: String) {
        if (email.isEmpty()) {
            _signupState.value = SignupState.Error("이메일을 입력하세요.")
            return
        }

        viewModelScope.launch {
            _signupState.value = SignupState.EmailChecking
            repository.checkEmailDuplicate(email).fold(
                onSuccess = { isDuplicate ->
                    _signupState.value = if (isDuplicate) {
                        SignupState.EmailDuplicate
                    } else {
                        SignupState.EmailAvailable
                    }
                },
                onFailure = { error ->
                    _signupState.value = SignupState.Error(
                        error.localizedMessage ?: "이메일 중복 확인에 실패했습니다."
                    )
                }
            )
        }
    }

    fun signUp(email: String, password: String) {
        if (email.isEmpty() || password.isEmpty()) {
            _signupState.value = SignupState.Error("모든 항목을 입력하세요.")
            return
        }

        viewModelScope.launch {
            _signupState.value = SignupState.Loading
            repository.signUp(email, password).fold(
                onSuccess = { _signupState.value = SignupState.Success },
                onFailure = { error ->
                    _signupState.value = SignupState.Error(
                        error.localizedMessage ?: "회원가입에 실패했습니다."
                    )
                }
            )
        }
    }
}
