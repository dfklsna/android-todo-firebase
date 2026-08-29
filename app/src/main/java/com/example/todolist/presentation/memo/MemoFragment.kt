package com.example.todolist.presentation.memo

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
import com.example.todolist.data.local.entity.MemoEntity
import com.example.todolist.data.repository.MemoRepository
import com.example.todolist.data.sync.MemoSyncManager
import com.example.todolist.databinding.FragmentMemoBinding
import com.example.todolist.presentation.home.ThemeManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MemoFragment : Fragment() {
    private var _binding: FragmentMemoBinding? = null
    private val binding get() = requireNotNull(_binding)

    private lateinit var viewModel: MemoViewModel
    private lateinit var adapter: MemoAdapter
    private var syncManager: MemoSyncManager? = null
    private var contentInitialized = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMemoBinding.inflate(inflater, container, false)
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return binding.root
        val database = AppDatabase.getInstance(requireContext())

        val repository = MemoRepository(
            local = database.memoDao(),
            remote = FirebaseFirestore.getInstance(),
            uid = uid
        )
        syncManager = MemoSyncManager(uid, database.memoDao()).also { it.startSync() }
        viewModel = ViewModelProvider(
            this,
            MemoViewModelFactory(repository)
        )[MemoViewModel::class.java]
        contentInitialized = true
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (!contentInitialized) return
        setupRecyclerView()
        observeViewModel()
        setupFab()
        applyTheme()
    }

    private fun setupRecyclerView() {
        adapter = MemoAdapter(::openEditMemo)
        binding.rvMemo.layoutManager = LinearLayoutManager(requireContext())
        binding.rvMemo.adapter = adapter
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.memoList.collect(adapter::submitList)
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
            AddMemoBottomSheet(onSave = viewModel::addMemo)
                .show(parentFragmentManager, "AddMemo")
        }
    }

    private fun openEditMemo(memo: MemoEntity) {
        AddMemoBottomSheet(
            origin = memo,
            onSave = { title, content ->
                viewModel.updateMemo(memo.copy(title = title, content = content))
            },
            onDelete = ::showDeleteDialog
        ).show(parentFragmentManager, "EditMemo")
    }

    private fun showDeleteDialog(memo: MemoEntity) {
        AlertDialog.Builder(requireContext())
            .setTitle("삭제하시겠습니까?")
            .setMessage("‘${memo.title}’ 메모를 삭제합니다.")
            .setPositiveButton("삭제") { _, _ -> viewModel.deleteMemo(memo) }
            .setNegativeButton("취소", null)
            .show()
    }

    private fun applyTheme() {
        val color = ThemeManager.loadTheme(requireContext())
        binding.root.setBackgroundColor(color)
        binding.toolbarMemo.setBackgroundColor(color)
        binding.fabAdd.setBackgroundColor(color)
        binding.rvMemo.setBackgroundColor(color)
    }

    override fun onDestroyView() {
        syncManager?.close()
        syncManager = null
        contentInitialized = false
        _binding = null
        super.onDestroyView()
    }
}
