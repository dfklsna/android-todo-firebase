package com.example.todolist.presentation.calendar

import android.view.View
import android.widget.TextView
import com.example.todolist.R
import com.kizitonwose.calendarview.model.CalendarDay
import com.kizitonwose.calendarview.model.DayOwner
import com.kizitonwose.calendarview.ui.ViewContainer

class DayViewContainer(view: View, val onDayClicked: (CalendarDay) -> Unit) :
    ViewContainer(view) {

    val tvDay = view.findViewById<TextView>(R.id.tvDay)
    val dot = view.findViewById<View>(R.id.dotView)

    lateinit var day: CalendarDay

    init {
        view.setOnClickListener {
            if (day.owner == DayOwner.THIS_MONTH) {
                onDayClicked(day)
            }
        }
    }
}
