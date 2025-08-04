package com.pictureperception.app.presentation.ui.onboarding

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayoutMediator
import com.pictureperception.app.databinding.FragmentOnboardingBinding
import com.pictureperception.app.presentation.base.BaseFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class OnboardingFragment : BaseFragment<FragmentOnboardingBinding>() {
    
    private val viewModel: OnboardingViewModel by viewModels()
    private lateinit var onboardingAdapter: OnboardingAdapter
    
    override fun getViewBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): FragmentOnboardingBinding {
        return FragmentOnboardingBinding.inflate(inflater, container, false)
    }
    
    override fun setupView() {
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        
        setupViewPager()
        setupClickListeners()
    }
    
    override fun observeData() {
        viewModel.navigationEvent.observe(viewLifecycleOwner) { event ->
            when (event) {
                is OnboardingNavigationEvent.NavigateToGallery -> {
                    findNavController().navigate(
                        OnboardingFragmentDirections.actionOnboardingToGallery()
                    )
                }
            }
        }
        
        viewModel.currentPage.observe(viewLifecycleOwner) { page ->
            if (page != binding.viewPager.currentItem) {
                binding.viewPager.currentItem = page
            }
        }
    }
    
    private fun setupViewPager() {
        onboardingAdapter = OnboardingAdapter(viewModel.pages)
        binding.viewPager.adapter = onboardingAdapter
        
        // Setup page indicator
        TabLayoutMediator(binding.dotsIndicator, binding.viewPager) { _, _ ->
            // Empty implementation - dots are handled automatically
        }.attach()
        
        // Handle page changes
        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                viewModel.setCurrentPage(position)
            }
        })
    }
    
    private fun setupClickListeners() {
        binding.buttonNext.setOnClickListener {
            viewModel.onNextClicked()
        }
        
        binding.buttonSkip.setOnClickListener {
            viewModel.onSkipClicked()
        }
    }
}