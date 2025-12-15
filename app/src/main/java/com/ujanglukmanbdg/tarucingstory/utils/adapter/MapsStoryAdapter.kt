package com.ujanglukmanbdg.tarucingstory.utils.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.paging.ExperimentalPagingApi
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.ujanglukmanbdg.tarucingstory.R
import com.ujanglukmanbdg.tarucingstory.data.local.database.credentials.ListStoryItem
import com.ujanglukmanbdg.tarucingstory.databinding.ItemMapsStoryBinding
import com.ujanglukmanbdg.tarucingstory.utils.helpers.LocalDateParsing

@ExperimentalPagingApi
class MapsStoryAdapter(): PagingDataAdapter<ListStoryItem, MapsStoryAdapter.ListViewHolder>(DIFF_CALLBACK) {
    private lateinit var binding: ItemMapsStoryBinding
    private var onClickListener: OnClickListener? = null

    override fun onCreateViewHolder(view: ViewGroup, viewType: Int): ListViewHolder {
        binding = ItemMapsStoryBinding.inflate(LayoutInflater.from(view.context),view,false)
        return ListViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ListViewHolder, position: Int) {
        val storyData = getItem(position)
        val storyHasCoordinate = storyData?.lat != null
        if (storyHasCoordinate) {
            holder.bind(storyData)

            holder.itemView.setOnClickListener {
                onClickListener?.onClick(position, storyData)
            }
        }
    }

    class ListViewHolder(
        private var binding: ItemMapsStoryBinding
    ): RecyclerView.ViewHolder(binding.root) {
        fun bind(listStoryItem: ListStoryItem){
            binding.apply {
                mapsStoryName.text = listStoryItem.name
                mapsStoryDescription.text = listStoryItem.description
                mapsStoryTimestamp.text = LocalDateParsing(listStoryItem.createdAt).getTimeStampStory(listStoryItem.createdAt)
                Glide.with(itemView.context)
                    .load(listStoryItem.photoUrl)
                    .override(75, 75)
                    .centerCrop()
                    .into(mapsStoryImage)

                val photoUser = R.drawable.lukman_borobudur_sore
                Glide.with(itemView.context)
                    .load(photoUser)
                    .circleCrop()
                    .into(mapsImgUserStory)
            }
        }
    }

    fun setOnClickListener(listener: OnClickListener?) {
        this.onClickListener = listener
    }

    interface OnClickListener {
        fun onClick(position: Int, model: ListStoryItem)
    }

    companion object {
        val DIFF_CALLBACK = object : DiffUtil.ItemCallback<ListStoryItem>() {
            override fun areItemsTheSame(oldItem: ListStoryItem, newItem: ListStoryItem): Boolean {
                return oldItem == newItem
            }
            override fun areContentsTheSame(oldItem: ListStoryItem, newItem: ListStoryItem): Boolean {
                return oldItem == newItem
            }
        }
    }
}