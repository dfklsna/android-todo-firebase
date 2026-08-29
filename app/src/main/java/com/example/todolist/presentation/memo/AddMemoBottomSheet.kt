package com.example.todolist.presentation.memo

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.todolist.data.local.entity.MemoEntity
import com.example.todolist.databinding.BottomsheetAddMemoBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class AddMemoBottomSheet(
    private val origin: MemoEntity? = null,
    private val onSave: (String, String) -> Unit,
    private val onDelete: ((MemoEntity) -> Unit)? = null
) : BottomSheetDialogFragment() {

    private var _binding: BottomsheetAddMemoBinding? = null
    private val binding get() = requireNotNull(_binding)

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomsheetAddMemoBinding.inflate(inflater, container, false)

        setInitialValues()
        setupUI()

        return binding.root
    }

    private fun setInitialValues() {
        origin?.let { memo ->
            binding.etTitle.setText(memo.title)
            binding.etContent.setText(memo.content)

            binding.btnDelete.visibility = View.VISIBLE
            binding.btnDelete.setOnClickListener {
                onDelete?.invoke(memo)
                dismiss()
            }
        }
    }

    private fun setupUI() {
        binding.btnSave.setOnClickListener {
            val title = binding.etTitle.text.toString().trim()
            val content = binding.etContent.text.toString().trim()

            if (title.isNotEmpty()) {
                onSave(title, content)
                dismiss()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
