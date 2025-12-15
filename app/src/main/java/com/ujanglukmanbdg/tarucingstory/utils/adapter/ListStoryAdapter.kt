package com.ujanglukmanbdg.tarucingstory.utils.adapter

import android.app.Activity
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.app.ActivityOptionsCompat
import androidx.core.util.Pair
import androidx.paging.ExperimentalPagingApi
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.ujanglukmanbdg.tarucingstory.R
import com.ujanglukmanbdg.tarucingstory.data.local.database.credentials.ListStoryItem
import com.ujanglukmanbdg.tarucingstory.databinding.ItemStoryHomeBannerBinding
import com.ujanglukmanbdg.tarucingstory.ui.detail.DetailStoryActivity

@ExperimentalPagingApi
class ListStoryAdapter: PagingDataAdapter<ListStoryItem, ListStoryAdapter.ListViewHolder>(DIFF_CALLBACK)  {

    private lateinit var binding: ItemStoryHomeBannerBinding

    override fun onCreateViewHolder(view: ViewGroup, viewType: Int): ListViewHolder {

        binding = ItemStoryHomeBannerBinding.inflate(LayoutInflater.from(view.context),view,false)
        return ListViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ListViewHolder, position: Int) {
        val storyData = getItem(position)
        if (storyData != null) {
            holder.bind(storyData)
        }
    }

    class ListViewHolder(private var binding:ItemStoryHomeBannerBinding): RecyclerView.ViewHolder(binding.root) {
        fun bind(listStoryItem: ListStoryItem){
            binding.apply {
                tvItemName.text = listStoryItem.name

                Glide.with(itemView.context)
                    .load(listStoryItem.photoUrl)
                    .override(100, 100)
                    .centerCrop()
                    .into(imgItemMediaStory)

                val photoUser = R.drawable.tarucing_logo
                Glide.with(itemView.context)
                    .load(photoUser)
                    .circleCrop()
                    .into(imgUserStory)

                itemView.setOnClickListener {
                    val intent = Intent(itemView.context, DetailStoryActivity::class.java)
                    intent.putExtra(DetailStoryActivity.EXTRA_DATA, listStoryItem)

                    val optionsCompat: ActivityOptionsCompat =
                        ActivityOptionsCompat.makeSceneTransitionAnimation(
                            itemView.context as Activity,
                            Pair(imgItemMediaStory,"imageStory"),
                            Pair(tvItemName,"nameStory")
                        )

                    itemView.context.startActivity(intent, optionsCompat.toBundle())
                }
            }
        }
    }

    companion object {
            val DIFF_CALLBACK = object : DiffUtil.ItemCallback<ListStoryItem>() {
            override fun areItemsTheSame(oldItem: ListStoryItem, newItem: ListStoryItem): Boolean {
                return oldItem == newItem
            }
            override fun areContentsTheSame(oldItem: ListStoryItem, newItem: ListStoryItem): Boolean {
                return oldItem.id == newItem.id
            }
        }
    }
}