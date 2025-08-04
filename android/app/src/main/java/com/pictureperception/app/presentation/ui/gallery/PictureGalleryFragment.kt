package com.pictureperception.app.presentation.ui.gallery

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.chip.Chip
import com.google.android.material.snackbar.Snackbar
import com.pictureperception.app.R
import com.pictureperception.app.databinding.FragmentPictureGalleryBinding
import com.pictureperception.app.domain.model.PictureCategory
import com.pictureperception.app.presentation.base.BaseFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class PictureGalleryFragment : BaseFragment<FragmentPictureGalleryBinding>() {
    
    private val viewModel: PictureGalleryViewModel by viewModels()
    private lateinit var pictureAdapter: PictureAdapter
    
    override fun getViewBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): FragmentPictureGalleryBinding {
        return FragmentPictureGalleryBinding.inflate(inflater, container, false)
    }
    
    override fun setupView() {
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        
        setupRecyclerView()
        setupCategoryFilters()
        setupClickListeners()
    }
    
    override fun observeData() {
        viewModel.pictures.observe(viewLifecycleOwner) { pictures ->
            pictureAdapter.submitList(pictures)
            binding.layoutEmptyState.isVisible = pictures.isEmpty() && !viewModel.isLoading.value!!
        }
        
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.isVisible = isLoading
            binding.recyclerViewPictures.isVisible = !isLoading
        }
        
        viewModel.error.observe(viewLifecycleOwner) { errorMessage ->
            errorMessage?.let {
                Snackbar.make(binding.root, it, Snackbar.LENGTH_LONG).show()
            }
        }
        
        viewModel.navigationEvent.observe(viewLifecycleOwner) { event ->
            event?.let {
                when (it) {
                    is PictureGalleryNavigationEvent.NavigateToStoryInput -> {
                        findNavController().navigate(
                            PictureGalleryFragmentDirections.actionGalleryToStoryInput(it.pictureId)
                        )
                    }
                    is PictureGalleryNavigationEvent.NavigateToProfile -> {
                        findNavController().navigate(
                            PictureGalleryFragmentDirections.actionGalleryToProfile()
                        )
                    }
                }
                viewModel.clearNavigationEvent()
            }
        }
    }
    
    private fun setupRecyclerView() {
        pictureAdapter = PictureAdapter { picture ->
            viewModel.onPictureClicked(picture)
        }
        
        binding.recyclerViewPictures.apply {
            adapter = pictureAdapter
            layoutManager = GridLayoutManager(context, 2)
            setHasFixedSize(true)
        }
    }
    
    private fun setupCategoryFilters() {
        // Add category chips dynamically
        val categories = listOf(
            null to getString(R.string.all_categories),
            PictureCategory.RELATIONSHIPS to getString(R.string.category_relationships),
            PictureCategory.CONFLICT to getString(R.string.category_conflict),
            PictureCategory.FAMILY to getString(R.string.category_family),
            PictureCategory.WORK to getString(R.string.category_work),
            PictureCategory.EMOTIONS to getString(R.string.category_emotions),
            PictureCategory.ABSTRACT to getString(R.string.category_abstract),
            PictureCategory.NATURE to getString(R.string.category_nature)
        )
        
        // Clear existing chips (keep only the first few from XML)
        binding.chipGroupCategories.removeAllViews()
        
        categories.forEach { (category, title) ->
            val chip = Chip(requireContext()).apply {
                text = title
                isCheckable = true
                isChecked = category == null // "All" is selected by default
                setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) {
                        viewModel.onCategorySelected(category)
                    }
                }
            }
            binding.chipGroupCategories.addView(chip)
        }
    }
    
    private fun setupClickListeners() {
        binding.buttonRandomPicture.setOnClickListener {
            viewModel.onRandomPictureClicked()
        }
        
        binding.buttonRetry.setOnClickListener {
            viewModel.refreshPictures()
        }
        
        binding.buttonWhatsNext.setOnClickListener {
            findNavController().navigate(
                PictureGalleryFragmentDirections.actionGalleryToWhatsNext()
            )
        }
    }
}