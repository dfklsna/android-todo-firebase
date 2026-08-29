package com.example.todolist.data.firebase

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await

class FirebaseAuthDataSource(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    suspend fun signUp(email: String, password: String): Result<String> {
        return try {
            auth.createUserWithEmailAndPassword(email, password).await()
            val uid = checkNotNull(auth.currentUser?.uid) {
                "Firebase Authentication did not return a user ID"
            }
            Result.success(uid)
        } catch (error: Exception) {
            Result.failure(error)
        }
    }

    suspend fun login(email: String, password: String): Result<String> {
        return try {
            auth.signInWithEmailAndPassword(email, password).await()
            val uid = checkNotNull(auth.currentUser?.uid) {
                "Firebase Authentication did not return a user ID"
            }
            Result.success(uid)
        } catch (error: Exception) {
            Result.failure(error)
        }
    }

    suspend fun deleteCurrentUser() {
        auth.currentUser?.delete()?.await()
    }
}
