package com.example.todolist.presentation.memo

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.todolist.data.local.entity.MemoEntity
import com.example.todolist.databinding.ItemMemoBinding
import com.example.todolist.presentation.home.ThemeManager
import java.text.SimpleDateFormat
import java.util.Locale

class MemoAdapter(
    private val onItemClick: (MemoEntity) -> Unit
) : RecyclerView.Adapter<MemoAdapter.MemoViewHolder>() {

    private var memoList: List<MemoEntity> = emptyList()

    inner class MemoViewHolder(val binding: ItemMemoBinding)
        : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: MemoEntity) {

            val color = ThemeManager.loadTheme(binding.root.context)
            binding.root.setBackgroundColor(color)

            binding.tvTitle.text = item.title
            binding.tvContent.text = item.content

            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            binding.tvDate.text = sdf.format(item.date)

            binding.root.setOnClickListener {
                onItemClick(item)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MemoViewHolder {
        val binding = ItemMemoBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MemoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MemoViewHolder, position: Int) {
        holder.bind(memoList[position])
    }

    override fun getItemCount(): Int = memoList.size

    fun submitList(list: List<MemoEntity>) {
        memoList = list
        notifyDataSetChanged()
    }
}
