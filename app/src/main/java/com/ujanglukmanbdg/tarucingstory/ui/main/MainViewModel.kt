package com.ujanglukmanbdg.tarucingstory.ui.main

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import com.ujanglukmanbdg.tarucingstory.data.local.model.UserModelStory
import com.ujanglukmanbdg.tarucingstory.utils.helpers.UserPreference

class MainViewModel(
    private val pref: UserPreference
) : ViewModel() {

    fun getUser(): LiveData<UserModelStory> {
        return pref.getUser().asLiveData()
    }
}