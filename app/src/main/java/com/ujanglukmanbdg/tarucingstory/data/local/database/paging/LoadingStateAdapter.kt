package com.ujanglukmanbdg.tarucingstory.data.local.database.paging

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.paging.LoadState
import androidx.paging.LoadStateAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ujanglukmanbdg.tarucingstory.databinding.ItemLoadingListBinding

class LoadingStateAdapter(
    private val retry: () -> Unit
) : LoadStateAdapter<LoadingStateAdapter.LoadingStateViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, loadState: LoadState): LoadingStateViewHolder {
        val binding = ItemLoadingListBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return LoadingStateViewHolder(binding, retry)
    }

    override fun onBindViewHolder(holder: LoadingStateViewHolder, loadState: LoadState) {
        holder.bind(loadState)
    }

    class LoadingStateViewHolder(private val binding: ItemLoadingListBinding, retry: () -> Unit) : RecyclerView.ViewHolder(binding.root) {

        init {
            binding.loadingRetryButton.setOnClickListener { retry.invoke() }
        }

        fun bind(loadState: LoadState) {
            if (loadState is LoadState.Error) {
                binding.loadingErrorMessage.text = loadState.error.localizedMessage
            }
            binding.apply {
                loadingProgressBar.isVisible = loadState is LoadState.Loading
                loadingRetryButton.isVisible = loadState is LoadState.Error
                loadingErrorMessage.isVisible = loadState is LoadState.Error
            }
        }
    }
}