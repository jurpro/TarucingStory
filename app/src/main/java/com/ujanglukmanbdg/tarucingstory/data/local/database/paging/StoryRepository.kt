package com.ujanglukmanbdg.tarucingstory.data.local.database.paging

import androidx.lifecycle.LiveData
import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.liveData
import com.ujanglukmanbdg.tarucingstory.data.local.database.credentials.ListStoryItem
import com.ujanglukmanbdg.tarucingstory.data.local.database.credentials.TarucingDatabase
import com.ujanglukmanbdg.tarucingstory.data.remote.retrofit.ApiService

class StoryRepository(
    private val tarucingDatabase: TarucingDatabase,
    private val apiService: ApiService,
) {
    @ExperimentalPagingApi
    fun find(
        token: String
    ): LiveData<PagingData<ListStoryItem>> {
        return Pager(
            config = PagingConfig(pageSize = 5),
            remoteMediator = StoryRemoteMediator(tarucingDatabase, apiService, "Bearer $token"),
            pagingSourceFactory = {
                tarucingDatabase.storyDao().getAllStory()
            }
        ).liveData
    }

    suspend fun getData(): List<ListStoryItem> {
        return tarucingDatabase.storyDao().findAll()
    }

    companion object {
        const val EXTRA_TOKEN = "extra_token"
    }
}