package com.example.todolist.presentation.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.todolist.data.local.database.AppDatabase
import com.example.todolist.data.local.entity.TodoEntity
import com.example.todolist.data.repository.TodoRepository
import com.example.todolist.data.sync.TodoSyncManager
import com.example.todolist.databinding.FragmentHomeBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = requireNotNull(_binding)

    private lateinit var viewModel: TodoViewModel
    private lateinit var adapter: TodoAdapter
    private var syncManager: TodoSyncManager? = null
    private var contentInitialized = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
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
            TodoViewModelFactory(repository)
        )[TodoViewModel::class.java]
        contentInitialized = true
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (!contentInitialized) return
        setupRecyclerView()
        observeViewModel()
        setupFab()
        setupThemeButton()
    }

    private fun setupRecyclerView() {
        adapter = TodoAdapter(
            onCheckedChange = viewModel::updateTodo,
            onItemClick = ::openEditBottomSheet
        )
        binding.rvTodo.layoutManager = LinearLayoutManager(requireContext())
        binding.rvTodo.adapter = adapter
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.todoList.collect { todos ->
                        adapter.submitList(todos)
                        updateProgress(todos)
                    }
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

    private fun setupFab() {
        binding.fabAdd.setOnClickListener {
            AddTodoBottomSheet(
                onSave = viewModel::addTodo
            ).show(parentFragmentManager, "AddTodo")
        }
    }

    private fun openEditBottomSheet(todo: TodoEntity) {
        AddTodoBottomSheet(
            origin = todo,
            onSave = { title, date ->
                viewModel.updateTodo(todo.copy(title = title, date = date))
            },
            onDelete = ::showDeleteDialog
        ).show(parentFragmentManager, "EditTodo")
    }

    private fun showDeleteDialog(todo: TodoEntity) {
        AlertDialog.Builder(requireContext())
            .setTitle("삭제하시겠습니까?")
            .setMessage("‘${todo.title}’ 을(를) 삭제합니다.")
            .setPositiveButton("삭제") { _, _ -> viewModel.deleteTodo(todo) }
            .setNegativeButton("취소", null)
            .show()
    }

    private fun updateProgress(todos: List<TodoEntity>) {
        val completedCount = todos.count(TodoEntity::isDone)
        val percentage = if (todos.isEmpty()) 0 else completedCount * 100 / todos.size
        binding.tvProgress.text = "달성률 : $percentage%"
        binding.progressBar.progress = percentage
    }

    private fun setupThemeButton() {
        binding.fabcolor.setOnClickListener {
            ThemeBottomSheet { color ->
                ThemeManager.saveTheme(requireContext(), color)
                applyTheme(color)
            }.show(parentFragmentManager, "ThemeSheet")
        }
        applyTheme(ThemeManager.loadTheme(requireContext()))
    }

    private fun applyTheme(color: Int) {
        binding.toolbarToDoList.setBackgroundColor(color)
        binding.fabAdd.setBackgroundColor(color)
        binding.fabcolor.setBackgroundColor(color)
        binding.root.setBackgroundColor(color)
    }

    override fun onDestroyView() {
        syncManager?.close()
        syncManager = null
        contentInitialized = false
        _binding = null
        super.onDestroyView()
    }
}
