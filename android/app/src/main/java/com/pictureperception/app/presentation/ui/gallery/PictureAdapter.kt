package com.pictureperception.app.presentation.ui.gallery

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.pictureperception.app.databinding.ItemPictureBinding
import com.pictureperception.app.domain.model.Picture

class PictureAdapter(
    private val onPictureClick: (Picture) -> Unit
) : ListAdapter<Picture, PictureAdapter.PictureViewHolder>(PictureDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PictureViewHolder {
        val binding = ItemPictureBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PictureViewHolder(binding, onPictureClick)
    }
    
    override fun onBindViewHolder(holder: PictureViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    class PictureViewHolder(
        private val binding: ItemPictureBinding,
        private val onPictureClick: (Picture) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(picture: Picture) {
            binding.picture = picture
            binding.onClickListener = View.OnClickListener { onPictureClick(picture) }
            binding.executePendingBindings()
        }
    }
    
    private class PictureDiffCallback : DiffUtil.ItemCallback<Picture>() {
        override fun areItemsTheSame(oldItem: Picture, newItem: Picture): Boolean {
            return oldItem.id == newItem.id
        }
        
        override fun areContentsTheSame(oldItem: Picture, newItem: Picture): Boolean {
            return oldItem == newItem
        }
    }
}