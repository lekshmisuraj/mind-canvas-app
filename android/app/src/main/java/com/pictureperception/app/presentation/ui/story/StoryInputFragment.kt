package com.pictureperception.app.presentation.ui.story

import android.Manifest
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.google.android.material.snackbar.Snackbar
import com.pictureperception.app.R
import com.pictureperception.app.databinding.FragmentStoryInputBinding
import com.pictureperception.app.presentation.base.BaseFragment
import dagger.hilt.android.AndroidEntryPoint
import pub.devrel.easypermissions.AfterPermissionGranted
import pub.devrel.easypermissions.EasyPermissions

@AndroidEntryPoint
class StoryInputFragment : BaseFragment<FragmentStoryInputBinding>(), EasyPermissions.PermissionCallbacks {
    
    private val viewModel: StoryInputViewModel by viewModels()
    private val args: StoryInputFragmentArgs by navArgs()
    
    private lateinit var backPressedCallback: OnBackPressedCallback
    
    override fun getViewBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): FragmentStoryInputBinding {
        return FragmentStoryInputBinding.inflate(inflater, container, false)
    }
    
    override fun setupView() {
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        
        viewModel.loadPicture(args.pictureId)
        setupClickListeners()
        setupBackNavigation()
    }
    
    override fun observeData() {
        viewModel.error.observe(viewLifecycleOwner) { errorMessage ->
            errorMessage?.let {
                Snackbar.make(binding.root, it, Snackbar.LENGTH_LONG).show()
            }
        }
        
        viewModel.navigationEvent.observe(viewLifecycleOwner) { event ->
            when (event) {
                is StoryInputNavigationEvent.NavigateToResults -> {
                    findNavController().navigate(
                        StoryInputFragmentDirections.actionStoryInputToEvaluationResult(event.evaluationId)
                    )
                }
            }
        }
    }
    
    private fun setupClickListeners() {
        binding.buttonVoiceInput.setOnClickListener {
            viewModel.setInputMethod(true)
        }
        
        binding.buttonTextInput.setOnClickListener {
            viewModel.setInputMethod(false)
        }
        
        binding.fabRecord.setOnClickListener {
            requestMicrophonePermission()
        }
        
        binding.buttonSubmit.setOnClickListener {
            viewModel.submitStory()
        }
        
        binding.buttonSubmitVoice.setOnClickListener {
            viewModel.submitStory()
        }
    }
    
    private fun setupBackNavigation() {
        backPressedCallback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                handleBackNavigation()
            }
        }
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, backPressedCallback)
    }
    
    private fun handleBackNavigation() {
        // Stop recording if in progress
        if (viewModel.isRecording.value == true) {
            android.util.Log.d("StoryInputFragment", "Stopping recording before back navigation")
            viewModel.stopRecordingPublic()
            return // Let user try back navigation again after recording stops
        }
        
        // Check if user has any meaningful content
        val textValue = viewModel.storyText.value
        val hasText = !textValue.isNullOrBlank()
        val hasRecording = viewModel.hasRecording.value == true
        
        android.util.Log.d("StoryInputFragment", "Back navigation check - Text: '$textValue', hasText: $hasText, hasRecording: $hasRecording")
        
        if (hasText || hasRecording) {
            // Show confirmation dialog if there's content to lose
            showDiscardChangesDialog()
        } else {
            // No content to lose, navigate back normally
            navigateBack()
        }
    }
    
    private fun showDiscardChangesDialog() {
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.discard_changes_title))
            .setMessage(getString(R.string.discard_changes_message))
            .setPositiveButton(getString(R.string.discard)) { _, _ ->
                // Clear story and recording
                viewModel.clearCurrentStory()
                navigateBack()
            }
            .setNegativeButton(getString(R.string.keep_editing)) { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }
    
    private fun navigateBack() {
        android.util.Log.d("StoryInputFragment", "Navigating back to gallery")
        findNavController().navigateUp()
    }
    
    @AfterPermissionGranted(RC_MICROPHONE_PERMISSION)
    private fun requestMicrophonePermission() {
        android.util.Log.d("StoryInputFragment", "=== requestMicrophonePermission() called ===")
        val perms = arrayOf(Manifest.permission.RECORD_AUDIO)
        val hasPermissions = EasyPermissions.hasPermissions(requireContext(), *perms)
        android.util.Log.d("StoryInputFragment", "Has RECORD_AUDIO permission: $hasPermissions")
        
        if (hasPermissions) {
            android.util.Log.d("StoryInputFragment", "Permission granted, calling toggleRecording()")
            viewModel.toggleRecording()
        } else {
            android.util.Log.d("StoryInputFragment", "Permission not granted, requesting permission")
            EasyPermissions.requestPermissions(
                this,
                getString(R.string.permission_microphone_message),
                RC_MICROPHONE_PERMISSION,
                *perms
            )
        }
    }
    
    override fun onPermissionsGranted(requestCode: Int, perms: MutableList<String>) {
        android.util.Log.d("StoryInputFragment", "=== onPermissionsGranted() called ===")
        android.util.Log.d("StoryInputFragment", "Request code: $requestCode, permissions: $perms")
        if (requestCode == RC_MICROPHONE_PERMISSION) {
            android.util.Log.d("StoryInputFragment", "Microphone permission granted, calling toggleRecording()")
            viewModel.toggleRecording()
        }
    }
    
    override fun onPermissionsDenied(requestCode: Int, perms: MutableList<String>) {
        if (requestCode == RC_MICROPHONE_PERMISSION) {
            Snackbar.make(
                binding.root,
                getString(R.string.permission_microphone_message),
                Snackbar.LENGTH_LONG
            ).show()
        }
    }
    
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        EasyPermissions.onRequestPermissionsResult(requestCode, permissions, grantResults, this)
    }
    
    override fun onDestroyView() {
        // Stop any ongoing recording when the fragment is destroyed
        if (viewModel.isRecording.value == true) {
            android.util.Log.d("StoryInputFragment", "Fragment destroyed while recording, stopping recording")
            viewModel.stopRecordingPublic()
        }
        super.onDestroyView()
    }
    
    companion object {
        private const val RC_MICROPHONE_PERMISSION = 123
    }
}