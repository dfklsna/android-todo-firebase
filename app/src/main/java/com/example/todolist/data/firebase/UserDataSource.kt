package com.example.todolist.data.firebase

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class UserDataSource(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val users = db.collection("users")

    suspend fun isEmailDuplicate(email: String): Boolean {
        return !users.whereEqualTo("email", email).get().await().isEmpty
    }

    suspend fun saveUser(email: String, uid: String) {
        val user = mapOf(
            "uid" to uid,
            "email" to email,
            "createdAt" to System.currentTimeMillis()
        )
        users.document(uid).set(user).await()
    }
}
