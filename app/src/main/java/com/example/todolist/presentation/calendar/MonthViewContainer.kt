package com.example.todolist.presentation.calendar

import android.view.View
import android.widget.TextView
import com.example.todolist.R
import com.kizitonwose.calendarview.ui.ViewContainer

class MonthViewContainer(view: View) : ViewContainer(view) {
    val tvMonth: TextView = view.findViewById(R.id.tvMonthHeader)
}
