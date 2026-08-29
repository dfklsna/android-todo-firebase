package com.example.todolist.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.firebase.firestore.PropertyName

@Entity(tableName = "todo")
data class TodoEntity(

    @PrimaryKey
    val id: String = "",

    val title: String = "",

    val date: Long? = null,

    // Firestore stores this property under the field name "done".
    @get:PropertyName("done")
    @set:PropertyName("done")
    var isDone: Boolean = false
)
