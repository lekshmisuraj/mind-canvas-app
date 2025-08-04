package com.pictureperception.app.presentation.ui.profile

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.pictureperception.app.databinding.ItemEvaluationHistoryBinding
import com.pictureperception.app.domain.model.Evaluation

class EvaluationHistoryAdapter(
    private val onEvaluationClick: (Evaluation) -> Unit
) : ListAdapter<Evaluation, EvaluationHistoryAdapter.EvaluationViewHolder>(EvaluationDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EvaluationViewHolder {
        val binding = ItemEvaluationHistoryBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return EvaluationViewHolder(binding, onEvaluationClick)
    }
    
    override fun onBindViewHolder(holder: EvaluationViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    class EvaluationViewHolder(
        private val binding: ItemEvaluationHistoryBinding,
        private val onEvaluationClick: (Evaluation) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(evaluation: Evaluation) {
            binding.evaluation = evaluation
            binding.onClickListener = View.OnClickListener { onEvaluationClick(evaluation) }
            
            // Format date (simple implementation)
            val daysAgo = (System.currentTimeMillis() - evaluation.createdAt) / (1000 * 60 * 60 * 24)
            binding.textDate.text = when {
                daysAgo == 0L -> "Today"
                daysAgo == 1L -> "Yesterday"
                daysAgo < 7 -> "${daysAgo} days ago"
                else -> "${daysAgo / 7} weeks ago"
            }
            
            binding.executePendingBindings()
        }
    }
    
    private class EvaluationDiffCallback : DiffUtil.ItemCallback<Evaluation>() {
        override fun areItemsTheSame(oldItem: Evaluation, newItem: Evaluation): Boolean {
            return oldItem.id == newItem.id
        }
        
        override fun areContentsTheSame(oldItem: Evaluation, newItem: Evaluation): Boolean {
            return oldItem == newItem
        }
    }
}