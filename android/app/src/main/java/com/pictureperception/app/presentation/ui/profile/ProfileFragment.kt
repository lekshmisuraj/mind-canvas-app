package com.pictureperception.app.presentation.ui.profile

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.pictureperception.app.databinding.FragmentProfileBinding
import com.pictureperception.app.presentation.base.BaseFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ProfileFragment : BaseFragment<FragmentProfileBinding>() {
    
    private val viewModel: ProfileViewModel by viewModels()
    private lateinit var evaluationHistoryAdapter: EvaluationHistoryAdapter
    
    override fun getViewBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): FragmentProfileBinding {
        return FragmentProfileBinding.inflate(inflater, container, false)
    }
    
    override fun setupView() {
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        
        setupRecyclerView()
        setupClickListeners()
    }
    
    override fun observeData() {
        viewModel.evaluations.observe(viewLifecycleOwner) { evaluations ->
            evaluationHistoryAdapter.submitList(evaluations)
            binding.layoutEmptyHistory.isVisible = evaluations.isEmpty()
            binding.recyclerViewHistory.isVisible = evaluations.isNotEmpty()
        }
        
        viewModel.error.observe(viewLifecycleOwner) { errorMessage ->
            errorMessage?.let {
                Snackbar.make(binding.root, it, Snackbar.LENGTH_LONG).show()
            }
        }
        
        viewModel.navigationEvent.observe(viewLifecycleOwner) { event ->
            when (event) {
                is ProfileNavigationEvent.NavigateToEvaluationResult -> {
                    findNavController().navigate(
                        ProfileFragmentDirections.actionProfileToEvaluationResult(event.evaluationId)
                    )
                }
                is ProfileNavigationEvent.NavigateToGallery -> {
                    findNavController().popBackStack()
                }
            }
        }
    }
    
    private fun setupRecyclerView() {
        evaluationHistoryAdapter = EvaluationHistoryAdapter { evaluation ->
            viewModel.onEvaluationClicked(evaluation)
        }
        
        binding.recyclerViewHistory.apply {
            adapter = evaluationHistoryAdapter
            layoutManager = LinearLayoutManager(context)
            setHasFixedSize(true)
        }
    }
    
    private fun setupClickListeners() {
        binding.buttonStartFirstEvaluation.setOnClickListener {
            viewModel.onStartFirstEvaluationClicked()
        }
    }
}