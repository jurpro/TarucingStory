package com.ujanglukmanbdg.tarucingstory.data.local.database.room

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ujanglukmanbdg.tarucingstory.data.local.database.credentials.ListStoryItem

@Dao
interface StoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStory(story: List<ListStoryItem>)

    @Query("SELECT * FROM tarucing_story")
    fun getAllStory(): PagingSource<Int, ListStoryItem>

    @Query("DELETE FROM tarucing_story")
    suspend fun deleteAll()

    @Query("SELECT * FROM tarucing_story")
    suspend fun findAll(): List<ListStoryItem>
}