package com.example.todolist.presentation.signup

sealed class SignupState {
    object Idle : SignupState()
    object EmailChecking : SignupState()
    object EmailAvailable : SignupState()
    object EmailDuplicate : SignupState()
    object Loading : SignupState()
    object Success : SignupState()
    data class Error(val message: String) : SignupState()
}
