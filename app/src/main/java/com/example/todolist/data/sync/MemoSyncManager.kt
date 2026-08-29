package com.example.todolist.data.sync

import android.util.Log
import com.example.todolist.data.local.dao.MemoDao
import com.example.todolist.data.local.entity.MemoEntity
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class MemoSyncManager(
    uid: String,
    private val localDao: MemoDao,
    firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) : AutoCloseable {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val memoRef = firestore.collection("users")
        .document(uid)
        .collection("memos")
    private var registration: ListenerRegistration? = null

    fun startSync() {
        if (registration != null) return

        registration = memoRef.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e(TAG, "Memo snapshot listener failed", error)
                return@addSnapshotListener
            }
            if (snapshot == null) return@addSnapshotListener

            val remoteList = runCatching {
                snapshot.documents.mapNotNull { document ->
                    document.toObject(MemoEntity::class.java)?.copy(id = document.id)
                }.sortedBy(MemoEntity::id)
            }.onFailure {
                Log.e(TAG, "Failed to parse memo snapshot", it)
            }.getOrElse { return@addSnapshotListener }

            scope.launch {
                runCatching {
                    val localList = localDao.getAllNow().sortedBy(MemoEntity::id)
                    if (localList != remoteList) {
                        localDao.replaceAll(remoteList)
                    }
                }.onFailure {
                    Log.e(TAG, "Failed to synchronize memos into Room", it)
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
        const val TAG = "MemoSyncManager"
    }
}
