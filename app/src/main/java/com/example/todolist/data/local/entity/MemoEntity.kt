package com.example.todolist.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "memo")
data class MemoEntity(
    @PrimaryKey val id: String = "",
    val title: String = "",
    val content: String = "",
    val date: Long = System.currentTimeMillis()
)
