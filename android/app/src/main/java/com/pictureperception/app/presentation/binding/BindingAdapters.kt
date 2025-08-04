package com.pictureperception.app.presentation.binding

import android.content.res.ColorStateList
import android.view.View
import android.widget.ImageView
import android.widget.ProgressBar
import androidx.core.content.ContextCompat
import androidx.core.widget.ImageViewCompat
import androidx.databinding.BindingAdapter
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.google.android.material.button.MaterialButton
import com.google.android.material.floatingactionbutton.FloatingActionButton
import android.widget.TextView
import com.pictureperception.app.R

object BindingAdapters {
    
    @JvmStatic
    @BindingAdapter("imageUrl")
    fun loadImage(imageView: ImageView, url: String?) {
        url?.let {
            val imageSource = when {
                // Handle asset URLs
                it.startsWith("file:///android_asset/") -> {
                    val assetPath = it.removePrefix("file:///android_asset/")
                    "file:///android_asset/$assetPath"
                }
                // Handle other local file URLs
                it.startsWith("file://") -> it
                // Handle network URLs
                else -> it
            }
            
            Glide.with(imageView.context)
                .load(imageSource)
                .placeholder(R.drawable.ic_image_placeholder)
                .error(R.drawable.ic_image_placeholder)
                .transition(DrawableTransitionOptions.withCrossFade())
                .centerCrop()
                .into(imageView)
        }
    }
    
    @JvmStatic
    @BindingAdapter("visible")
    fun setVisible(view: View, visible: Boolean) {
        view.visibility = if (visible) View.VISIBLE else View.GONE
    }
    
    @JvmStatic
    @BindingAdapter("visibleOrInvisible")
    fun setVisibleOrInvisible(view: View, visible: Boolean) {
        view.visibility = if (visible) View.VISIBLE else View.INVISIBLE
    }
    
    @JvmStatic
    @BindingAdapter("progressTintColor")
    fun setProgressTintColor(progressBar: ProgressBar, colorRes: Int?) {
        if (colorRes != null && colorRes != 0) {
            try {
                val color = ContextCompat.getColor(progressBar.context, colorRes)
                progressBar.progressTintList = ColorStateList.valueOf(color)
            } catch (e: Exception) {
                // Fallback to clearing progress tint if color resource can't be resolved
                progressBar.progressTintList = null
            }
        } else {
            // Clear progress tint if colorRes is null or 0
            progressBar.progressTintList = null
        }
    }
    
    @JvmStatic
    @BindingAdapter("tint")
    fun setImageTint(imageView: ImageView, colorRes: Int?) {
        if (colorRes != null && colorRes != 0) {
            try {
                val color = ContextCompat.getColor(imageView.context, colorRes)
                ImageViewCompat.setImageTintList(imageView, ColorStateList.valueOf(color))
            } catch (e: Exception) {
                // Fallback to clearing tint if color resource can't be resolved
                ImageViewCompat.setImageTintList(imageView, null)
            }
        } else {
            // Clear tint if colorRes is null or 0
            ImageViewCompat.setImageTintList(imageView, null)
        }
    }
    
    @JvmStatic
    @BindingAdapter("backgroundTint")
    fun setFabBackgroundTint(fab: FloatingActionButton, colorRes: Int?) {
        if (colorRes != null && colorRes != 0) {
            try {
                val color = ContextCompat.getColor(fab.context, colorRes)
                fab.backgroundTintList = ColorStateList.valueOf(color)
            } catch (e: Exception) {
                // Fallback to clearing background tint if color resource can't be resolved
                fab.backgroundTintList = null
            }
        } else {
            // Clear background tint if colorRes is null or 0
            fab.backgroundTintList = null
        }
    }
    
    @JvmStatic
    @BindingAdapter("difficultyLevel", "starPosition")
    fun setStarTint(imageView: ImageView, difficultyLevel: Int, starPosition: Int) {
        try {
            val colorRes = if (difficultyLevel >= starPosition) R.color.warning else R.color.text_disabled
            val color = ContextCompat.getColor(imageView.context, colorRes)
            ImageViewCompat.setImageTintList(imageView, ColorStateList.valueOf(color))
        } catch (e: Exception) {
            // Fallback to default tint
            ImageViewCompat.setImageTintList(imageView, null)
        }
    }
    
    @JvmStatic
    @BindingAdapter("isSelected", "selectedStyle")
    fun setButtonStyle(button: MaterialButton, isSelected: Boolean, selectedStyle: Boolean) {
        if (selectedStyle && isSelected) {
            // Apply filled style when selected
            button.setBackgroundColor(ContextCompat.getColor(button.context, R.color.primary))
            button.setTextColor(ContextCompat.getColor(button.context, R.color.text_on_primary))
            button.strokeWidth = 0
        } else {
            // Apply outlined style when not selected
            button.setBackgroundColor(ContextCompat.getColor(button.context, android.R.color.transparent))
            button.setTextColor(ContextCompat.getColor(button.context, R.color.primary))
            button.strokeWidth = button.context.resources.getDimensionPixelSize(R.dimen.button_stroke_width)
            button.strokeColor = ColorStateList.valueOf(ContextCompat.getColor(button.context, R.color.primary))
        }
    }
    
    @JvmStatic
    @BindingAdapter("wordCount")
    fun setWordCount(textView: TextView, count: Int?) {
        val wordCount = count ?: 0
        textView.text = textView.context.getString(R.string.word_count_format, wordCount)
    }
}