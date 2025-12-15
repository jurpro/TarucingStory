package com.ujanglukmanbdg.tarucingstory.ui.liststories

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import androidx.paging.ExperimentalPagingApi
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.ujanglukmanbdg.tarucingstory.data.local.database.credentials.ListStoryItem
import com.ujanglukmanbdg.tarucingstory.data.local.database.paging.StoryRepository
import com.ujanglukmanbdg.tarucingstory.data.local.model.UserModelStory
import com.ujanglukmanbdg.tarucingstory.data.remote.response.ListItemStory
import com.ujanglukmanbdg.tarucingstory.utils.helpers.UserPreference
import kotlinx.coroutines.launch

class ListStoriesViewModel(
    private val pref: UserPreference,
    private val provideRepository: StoryRepository
) : ViewModel() {

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _apiResponse = MutableLiveData<String>()
    val apiResponse: LiveData<String> = _apiResponse

    val listUser = MutableLiveData<ArrayList<ListItemStory>>()

    fun getUser(): LiveData<UserModelStory> {
        return pref.getUser().asLiveData()
    }

    fun logout() {
        viewModelScope.launch {
            pref.logout()
        }
    }

    @OptIn(ExperimentalPagingApi::class)
    fun pagingStory(token: String): LiveData<PagingData<ListStoryItem>> {
        return provideRepository.find(token).cachedIn(viewModelScope)
    }
}
