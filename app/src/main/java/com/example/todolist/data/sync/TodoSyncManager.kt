package com.example.todolist.data.sync

import android.util.Log
import com.example.todolist.data.local.dao.TodoDao
import com.example.todolist.data.local.entity.TodoEntity
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class TodoSyncManager(
    uid: String,
    private val localDao: TodoDao,
    firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) : AutoCloseable {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val todosRef = firestore.collection("users")
        .document(uid)
        .collection("todos")
    private var registration: ListenerRegistration? = null

    fun startSync() {
        if (registration != null) return

        registration = todosRef.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e(TAG, "Todo snapshot listener failed", error)
                return@addSnapshotListener
            }
            if (snapshot == null) return@addSnapshotListener

            val remoteList = runCatching {
                snapshot.documents.mapNotNull { document ->
                    document.toObject(TodoEntity::class.java)?.copy(id = document.id)
                }.sortedBy(TodoEntity::id)
            }.onFailure {
                Log.e(TAG, "Failed to parse todo snapshot", it)
            }.getOrElse { return@addSnapshotListener }

            scope.launch {
                runCatching {
                    val localList = localDao.getAllNow().sortedBy(TodoEntity::id)
                    if (localList != remoteList) {
                        localDao.replaceAll(remoteList)
                    }
                }.onFailure {
                    Log.e(TAG, "Failed to synchronize todos into Room", it)
                }
            }
        }
    }

    fun stopSync() {
        registration?.remove()
        registration = null
    }

    override fun close() {
        stopSync()
        scope.cancel()
    }

    private companion object {
        const val TAG = "TodoSyncManager"
    }
}
