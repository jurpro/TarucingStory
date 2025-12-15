package com.ujanglukmanbdg.tarucingstory.data.local.database.data

import com.ujanglukmanbdg.tarucingstory.data.local.database.credentials.ListStoryItem
import com.ujanglukmanbdg.tarucingstory.data.remote.response.ListItemStory

object DataMapUser {

    fun mapStoryResponseToStoryItem(input: List<ListItemStory>) : List<ListStoryItem> {
        val listStory = ArrayList<ListStoryItem>()
        input.map {
            val story = ListStoryItem(
                id = it.id,
                name = it.name,
                description = it.description,
                photoUrl = it.photoUrl,
                createdAt = it.createdAt,
                lon = it.lon,
                lat = it.lat
            )
            listStory.add(story)
        }
        return listStory
    }
}