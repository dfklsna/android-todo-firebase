package com.example.todolist.data.repository

import android.util.Log
import com.example.todolist.data.local.dao.MemoDao
import com.example.todolist.data.local.entity.MemoEntity
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class MemoRepository(
    private val local: MemoDao,
    remote: FirebaseFirestore,
    uid: String
) {
    private val memoRef = remote.collection("users")
        .document(uid)
        .collection("memos")

    fun getAllMemos() = local.getAllMemos()

    suspend fun insertMemo(memo: MemoEntity): Result<Unit> = runCatching {
        val document = if (memo.id.isEmpty()) memoRef.document() else memoRef.document(memo.id)
        val newMemo = memo.copy(id = document.id)

        document.set(newMemo).await()
        local.insert(newMemo)
    }.onFailure {
        Log.e(TAG, "Failed to insert memo", it)
    }

    suspend fun updateMemo(memo: MemoEntity): Result<Unit> = runCatching {
        memoRef.document(memo.id).set(memo).await()
        local.update(memo)
    }.onFailure {
        Log.e(TAG, "Failed to update memo", it)
    }

    suspend fun deleteMemo(memo: MemoEntity): Result<Unit> = runCatching {
        memoRef.document(memo.id).delete().await()
        local.delete(memo)
    }.onFailure {
        Log.e(TAG, "Failed to delete memo", it)
    }

    private companion object {
        const val TAG = "MemoRepository"
    }
}
