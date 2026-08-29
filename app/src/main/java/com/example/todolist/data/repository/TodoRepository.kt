package com.example.todolist.data.repository

import android.content.Context
import android.util.Log
import com.example.todolist.data.local.dao.TodoDao
import com.example.todolist.data.local.entity.TodoEntity
import com.example.todolist.notification.NotificationScheduler
import com.google.firebase.firestore.CollectionReference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await

class TodoRepository(
    private val context: Context,
    private val local: TodoDao,
    private val remote: CollectionReference
) {
    fun getAllTodos(): Flow<List<TodoEntity>> = local.getAllTodos()

    suspend fun insertTodo(todo: TodoEntity): Result<Unit> = runCatching {
        val document = remote.document()
        val newTodo = todo.copy(id = document.id)

        document.set(newTodo).await()
        local.insert(newTodo)

        NotificationScheduler.scheduleTodoReminder(
            context = context,
            todoId = newTodo.id,
            title = newTodo.title,
            dateMillis = newTodo.date
        )
        Unit
    }.onFailure {
        Log.e(TAG, "Failed to insert todo", it)
    }

    suspend fun updateTodo(todo: TodoEntity): Result<Unit> = runCatching {
        remote.document(todo.id).set(todo).await()
        local.update(todo)

        if (todo.isDone) {
            NotificationScheduler.cancelTodoReminder(context, todo.id)
        } else {
            NotificationScheduler.rescheduleTodoReminder(
                context = context,
                todoId = todo.id,
                title = todo.title,
                dateMillis = todo.date
            )
        }
        Unit
    }.onFailure {
        Log.e(TAG, "Failed to update todo", it)
    }

    suspend fun deleteTodo(todo: TodoEntity): Result<Unit> = runCatching {
        remote.document(todo.id).delete().await()
        local.delete(todo)
        NotificationScheduler.cancelTodoReminder(context, todo.id)
        Unit
    }.onFailure {
        Log.e(TAG, "Failed to delete todo", it)
    }

    private companion object {
        const val TAG = "TodoRepository"
    }
}
