package com.example.todolist.presentation.home

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.todolist.data.local.entity.TodoEntity
import com.example.todolist.databinding.BottomsheetAddTodoBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddTodoBottomSheet(
    private val origin: TodoEntity? = null,
    private val onSave: (String, Long?) -> Unit,
    private val onDelete: ((TodoEntity) -> Unit)? = null
) : BottomSheetDialogFragment() {
    private var _binding: BottomsheetAddTodoBinding? = null
    private val binding get() = requireNotNull(_binding)
    private var selectedDate: Long? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomsheetAddTodoBinding.inflate(inflater, container, false)
        setInitialValues()
        setupUi()
        return binding.root
    }

    private fun setInitialValues() {
        origin?.let { todo ->
            binding.etTitle.setText(todo.title)
            selectedDate = todo.date
            updateDateDisplay()

            binding.btnDelete.visibility = View.VISIBLE
            binding.btnDelete.setOnClickListener {
                onDelete?.invoke(todo)
                dismiss()
            }
        }
    }

    private fun setupUi() {
        binding.layoutDate.setOnClickListener {
            val initialDate = Calendar.getInstance().apply {
                selectedDate?.let { timeInMillis = it }
            }
            DatePickerDialog(
                requireContext(),
                { _, year, month, day ->
                    selectedDate = Calendar.getInstance().apply {
                        clear()
                        set(year, month, day, 0, 0, 0)
                    }.timeInMillis
                    updateDateDisplay()
                },
                initialDate.get(Calendar.YEAR),
                initialDate.get(Calendar.MONTH),
                initialDate.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        binding.btnClearDate.setOnClickListener {
            selectedDate = null
            updateDateDisplay()
        }

        binding.btnSave.setOnClickListener {
            val title = binding.etTitle.text.toString().trim()
            if (title.isNotEmpty()) {
                onSave(title, selectedDate)
                dismiss()
            }
        }
    }

    private fun updateDateDisplay() {
        val date = selectedDate
        binding.tvDate.text = if (date == null) {
            "날짜 선택"
        } else {
            SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(date)
        }
        binding.btnClearDate.visibility = if (date == null) View.GONE else View.VISIBLE
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
