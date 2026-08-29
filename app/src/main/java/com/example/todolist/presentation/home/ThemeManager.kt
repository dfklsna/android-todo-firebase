package com.example.todolist.presentation.home

import android.content.Context

object ThemeManager {

    private const val PREF_NAME = "theme_pref"
    private const val KEY_COLOR = "theme_color"

    fun saveTheme(context: Context, color: Int) {
        val pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        pref.edit().putInt(KEY_COLOR, color).apply()
    }

    fun loadTheme(context: Context): Int {
        val pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return pref.getInt(KEY_COLOR, 0xFF91B4F9.toInt()) // 기본 색
    }
}
