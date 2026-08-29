package com.example.todolist.presentation.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.todolist.databinding.BottomsheetThemeBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class ThemeBottomSheet(
    private val onThemeSelected: (Int) -> Unit
) : BottomSheetDialogFragment() {

    private lateinit var binding: BottomsheetThemeBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = BottomsheetThemeBinding.inflate(inflater, container, false)

        binding.color1.setOnClickListener { selectTheme(0xFF91B4F9.toInt()) }
        binding.color2.setOnClickListener { selectTheme(0xFF8BC6A0.toInt()) }
        binding.color3.setOnClickListener { selectTheme(0xFFFFFFFF.toInt()) }

        return binding.root
    }

    private fun selectTheme(color: Int) {
        onThemeSelected(color)
        dismiss()
    }
}
