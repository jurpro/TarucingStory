package com.ujanglukmanbdg.tarucingstory.di

import android.content.Context
import com.ujanglukmanbdg.tarucingstory.data.local.database.credentials.TarucingDatabase
import com.ujanglukmanbdg.tarucingstory.data.remote.retrofit.ApiConfig
import com.ujanglukmanbdg.tarucingstory.data.local.database.paging.StoryRepository

object Injection {
    fun provideRepository(context: Context): StoryRepository {
        val database = context.let { TarucingDatabase.getDatabase(it) }
        val apiService = ApiConfig.getApiService()
        return StoryRepository(database, apiService)
    }
}