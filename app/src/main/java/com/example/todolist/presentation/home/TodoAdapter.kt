package com.example.todolist.presentation.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.todolist.data.local.entity.TodoEntity
import com.example.todolist.databinding.ItemTodoBinding
import java.text.SimpleDateFormat
import java.util.Locale

class TodoAdapter(
    private val onCheckedChange: (TodoEntity) -> Unit = {},
    private val onItemClick: (TodoEntity) -> Unit = {}
) : RecyclerView.Adapter<TodoAdapter.TodoViewHolder>() {

    private var todoList: List<TodoEntity> = emptyList()

    inner class TodoViewHolder(val binding: ItemTodoBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: TodoEntity) {

            // Remove the previous listener before rebinding the recycled view.
            binding.checkTodo.setOnCheckedChangeListener(null)

            binding.checkTodo.isChecked = item.isDone
            binding.tvTitle.text = item.title

            if (item.date != null) {
                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                binding.tvDate.text = sdf.format(item.date)
            } else {
                binding.tvDate.text = "마감일 없음"
            }

            binding.checkTodo.setOnCheckedChangeListener { _, isChecked ->
                onCheckedChange(item.copy(isDone = isChecked))
            }

            binding.root.setOnClickListener {
                onItemClick(item)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TodoViewHolder {
        val binding = ItemTodoBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TodoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TodoViewHolder, position: Int) {
        holder.bind(todoList[position])
    }

    override fun getItemCount(): Int = todoList.size

    fun submitList(list: List<TodoEntity>) {
        todoList = list
        notifyDataSetChanged()
    }
}
