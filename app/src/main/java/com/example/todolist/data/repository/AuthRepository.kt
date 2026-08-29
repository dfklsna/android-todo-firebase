package com.example.todolist.data.repository

import com.example.todolist.data.firebase.FirebaseAuthDataSource
import com.example.todolist.data.firebase.UserDataSource

class AuthRepository(
    private val authDataSource: FirebaseAuthDataSource = FirebaseAuthDataSource(),
    private val userDataSource: UserDataSource = UserDataSource()
) {
    suspend fun checkEmailDuplicate(email: String): Result<Boolean> {
        return runCatching { userDataSource.isEmailDuplicate(email) }
    }

    suspend fun signUp(email: String, password: String): Result<String> {
        val authResult = authDataSource.signUp(email, password)
        val uid = authResult.getOrElse { return Result.failure(it) }

        return try {
            userDataSource.saveUser(email, uid)
            Result.success(uid)
        } catch (saveError: Exception) {
            runCatching { authDataSource.deleteCurrentUser() }
                .exceptionOrNull()
                ?.let(saveError::addSuppressed)
            Result.failure(saveError)
        }
    }

    suspend fun login(email: String, password: String): Result<String> {
        return authDataSource.login(email, password)
    }
}
