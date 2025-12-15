package com.ujanglukmanbdg.tarucingstory.utils

import com.ujanglukmanbdg.tarucingstory.data.local.database.credentials.ListStoryItem
import com.ujanglukmanbdg.tarucingstory.data.remote.response.LoginResult
import com.ujanglukmanbdg.tarucingstory.data.remote.response.LoginResultResponse
import kotlin.collections.MutableList

object DataDummy {
    fun generateDummyStoriesResponse(): List<ListStoryItem> {
        val items: MutableList<ListStoryItem> = arrayListOf()
        for (i in 0..50) {
            val dataStory = ListStoryItem(
                id = i.toString(),
                name = "Name $i",
                description = "Description $i",
                photoUrl = "Photo URL $i",
                createdAt = "Created At $i",
                lat = i.toDouble(),
                lon = i.toDouble()
            )
            items.add(dataStory)
        }
        return items
    }

    fun generateDummyLoginResponse(): LoginResultResponse {
        return LoginResultResponse(
            error = false,
            message = "login success",
            loginResult = LoginResult(
                userId = "user-yj5pc_LARC_AgK61",
                name = "Nikita Mirzani",
                token = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ1c2VySWQiOiJ1c2VyLXlqNXBjX0xBUkNfQWdLNjEiLCJpYXQiOjE2NDE3OTk5NDl9.flEMaQ7zsdYkxuyGbiXjEDXO8kuDTcI__3UjCwt6R_I"
            )
        )
    }
}