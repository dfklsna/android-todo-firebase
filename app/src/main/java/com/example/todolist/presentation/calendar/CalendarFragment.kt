package com.example.todolist.presentation.calendar

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.todolist.data.local.database.AppDatabase
import com.example.todolist.data.repository.TodoRepository
import com.example.todolist.data.sync.TodoSyncManager
import com.example.todolist.databinding.FragmentCalendarBinding
import com.example.todolist.presentation.home.ThemeManager
import com.example.todolist.presentation.home.TodoAdapter
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.kizitonwose.calendarview.model.CalendarDay
import com.kizitonwose.calendarview.model.CalendarMonth
import com.kizitonwose.calendarview.model.DayOwner
import com.kizitonwose.calendarview.ui.DayBinder
import com.kizitonwose.calendarview.ui.MonthHeaderFooterBinder
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import kotlinx.coroutines.launch

class CalendarFragment : Fragment() {
    private var _binding: FragmentCalendarBinding? = null
    private val binding get() = requireNotNull(_binding)

    private val today = LocalDate.now()
    private var selectedDate: LocalDate? = null
    private val deadlineDates = mutableSetOf<LocalDate>()

    private lateinit var viewModel: CalendarViewModel
    private lateinit var adapter: TodoAdapter
    private var syncManager: TodoSyncManager? = null
    private var contentInitialized = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCalendarBinding.inflate(inflater, container, false)
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return binding.root
        val database = AppDatabase.getInstance(requireContext())
        val todosRef = FirebaseFirestore.getInstance()
            .collection("users")
            .document(uid)
            .collection("todos")
        val repository = TodoRepository(
            context = requireContext().applicationContext,
            local = database.todoDao(),
            remote = todosRef
        )

        syncManager = TodoSyncManager(uid, database.todoDao()).also { it.startSync() }
        viewModel = ViewModelProvider(
            this,
            CalendarViewModelFactory(repository)
        )[CalendarViewModel::class.java]
        contentInitialized = true
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (!contentInitialized) return
        adapter = TodoAdapter(onCheckedChange = viewModel::updateTodo)
        binding.rvDeadlineList.layoutManager = LinearLayoutManager(requireContext())
        binding.rvDeadlineList.adapter = adapter

        setupCalendar()
        observeViewModel()
        applyTheme(ThemeManager.loadTheme(requireContext()))
    }

    private fun setupCalendar() {
        val calendarView = binding.calendarView
        calendarView.setup(
            YearMonth.from(today.minusMonths(12)),
            YearMonth.from(today.plusMonths(12)),
            DayOfWeek.SUNDAY
        )
        calendarView.scrollToMonth(YearMonth.from(today))

        calendarView.monthHeaderBinder =
            object : MonthHeaderFooterBinder<MonthViewContainer> {
                override fun create(view: View) = MonthViewContainer(view)

                override fun bind(container: MonthViewContainer, data: CalendarMonth) {
                    container.tvMonth.text = "${data.yearMonth.year}년 ${data.yearMonth.monthValue}월"
                }
            }

        calendarView.dayBinder = object : DayBinder<DayViewContainer> {
            override fun create(view: View) = DayViewContainer(view) { day ->
                selectedDate = day.date
                viewModel.selectDate(
                    day.date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
                )
                calendarView.notifyCalendarChanged()
            }

            override fun bind(container: DayViewContainer, data: CalendarDay) {
                val date = data.date
                container.day = data
                container.tvDay.text = date.dayOfMonth.toString()
                container.tvDay.setTextColor(Color.BLACK)
                container.tvDay.setBackgroundColor(Color.TRANSPARENT)
                container.dot.visibility = View.GONE

                if (data.owner != DayOwner.THIS_MONTH) {
                    container.tvDay.setTextColor(Color.GRAY)
                }
                if (date == today) {
                    container.tvDay.setTextColor(Color.BLUE)
                }
                if (selectedDate == date) {
                    container.tvDay.setBackgroundColor(Color.parseColor("#DDEEFF"))
                }
                if (deadlineDates.contains(date)) {
                    container.dot.visibility = View.VISIBLE
                }
            }
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.allTodos.collect { todos ->
                        deadlineDates.clear()
                        todos.forEach { todo ->
                            todo.date?.let { millis ->
                                deadlineDates += Instant.ofEpochMilli(millis)
                                    .atZone(ZoneId.systemDefault())
                                    .toLocalDate()
                            }
                        }
                        binding.calendarView.notifyCalendarChanged()
                    }
                }
                launch {
                    viewModel.selectedTodos.collect(adapter::submitList)
                }
                launch {
                    viewModel.operationError.collect { message ->
                        if (message != null) {
                            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                            viewModel.clearOperationError()
                        }
                    }
                }
            }
        }
    }

    private fun applyTheme(color: Int) {
        binding.toolbarCalendar.setBackgroundColor(color)
        binding.root.setBackgroundColor(color)
        binding.rvDeadlineList.setBackgroundColor(color)
        binding.calendarView.setBackgroundColor(color)
    }

    override fun onDestroyView() {
        syncManager?.close()
        syncManager = null
        contentInitialized = false
        _binding = null
        super.onDestroyView()
    }
}
