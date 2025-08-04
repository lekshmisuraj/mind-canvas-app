package com.pictureperception.app.presentation.base

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.viewbinding.ViewBinding

abstract class BaseActivity<VB : ViewBinding> : AppCompatActivity() {
    
    private var _binding: VB? = null
    protected val binding get() = _binding!!
    
    abstract fun getViewBinding(): VB
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = getViewBinding()
        setContentView(binding.root)
        setupView()
        observeData()
    }
    
    protected open fun setupView() {
        // Override in subclasses to setup views
    }
    
    protected open fun observeData() {
        // Override in subclasses to observe LiveData/Flow
    }
    
    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}