package com.pictureperception.app.presentation.ui.whatsnext

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.pictureperception.app.databinding.FragmentWhatsNextBinding
import com.pictureperception.app.presentation.base.BaseFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class WhatsNextFragment : BaseFragment<FragmentWhatsNextBinding>() {
    
    private val viewModel: WhatsNextViewModel by viewModels()
    
    override fun getViewBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): FragmentWhatsNextBinding {
        return FragmentWhatsNextBinding.inflate(inflater, container, false)
    }
    
    override fun setupView() {
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        
        setupClickListeners()
    }
    
    override fun observeData() {
        viewModel.navigationEvent.observe(viewLifecycleOwner) { event ->
            when (event) {
                is WhatsNextNavigationEvent.NavigateBack -> {
                    findNavController().navigateUp()
                }
                is WhatsNextNavigationEvent.NavigateToGallery -> {
                    // Navigate to gallery or wherever appropriate
                    findNavController().navigateUp()
                }
            }
        }
    }
    
    private fun setupClickListeners() {
        binding.buttonBackToExploring.setOnClickListener {
            viewModel.onBackToExploringClicked()
        }
        
        binding.buttonNotifyMe.setOnClickListener {
            viewModel.onNotifyMeClicked()
        }
    }
}

sealed class WhatsNextNavigationEvent {
    object NavigateBack : WhatsNextNavigationEvent()
    object NavigateToGallery : WhatsNextNavigationEvent()
}