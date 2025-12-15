package com.ujanglukmanbdg.tarucingstory.ui.mapstory.maps

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import com.ujanglukmanbdg.tarucingstory.data.local.model.UserModelStory
import com.ujanglukmanbdg.tarucingstory.data.remote.response.AllStoriesResultResponse
import com.ujanglukmanbdg.tarucingstory.data.remote.retrofit.ApiConfig
import com.ujanglukmanbdg.tarucingstory.data.remote.response.ListItemStory
import com.ujanglukmanbdg.tarucingstory.utils.helpers.UserPreference
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MapStoriesViewModel(private val pref: UserPreference): ViewModel() {

    fun getStories(token: String): LiveData<List<ListItemStory>> {
        val client = ApiConfig.getApiService().getAllStories(token)
        val result = MutableLiveData<List<ListItemStory>>()

        Log.d("Story Maps init: ", "Msg")

        client.enqueue(object : Callback<AllStoriesResultResponse> {
            override fun onResponse(
                call: Call<AllStoriesResultResponse>,
                response: Response<AllStoriesResultResponse>
            ){
                val responseBody = response.body()
                if (response.isSuccessful) {
                    result.value = responseBody?.listStory
                    Log.d("Story Maps Success: ", responseBody?.listStory.toString())
                } else {
                    Log.d("Story Maps Error: ", "Msg")
                }
            }

            override fun onFailure(call: Call<AllStoriesResultResponse>, t: Throwable) {
                Log.d("Story Maps Error: ", t.message.toString())
            }
        })
        return result
    }

    fun getUser(): LiveData<UserModelStory> {
        return pref.getUser().asLiveData()
    }
}