package com.ujanglukmanbdg.tarucingstory.utils.helpers

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.ujanglukmanbdg.tarucingstory.di.Injection
import com.ujanglukmanbdg.tarucingstory.ui.mapstory.maps.MapStoriesViewModel
import com.ujanglukmanbdg.tarucingstory.ui.create.CreateStoryViewModel
import com.ujanglukmanbdg.tarucingstory.ui.liststories.ListStoriesViewModel
import com.ujanglukmanbdg.tarucingstory.ui.main.MainViewModel
import com.ujanglukmanbdg.tarucingstory.ui.user.login.LoginViewModel

class ViewModelFactory(
    private val pref: UserPreference,
    private val context: Context
): ViewModelProvider.NewInstanceFactory() {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(MainViewModel::class.java) -> {
                MainViewModel(pref) as T
            }
            modelClass.isAssignableFrom(ListStoriesViewModel::class.java) -> {
                ListStoriesViewModel(pref, Injection.provideRepository(context),) as T
            }
            modelClass.isAssignableFrom(LoginViewModel::class.java) -> {
                LoginViewModel(pref) as T
            }
            modelClass.isAssignableFrom(CreateStoryViewModel::class.java) -> {
                CreateStoryViewModel(pref) as T
            }
            modelClass.isAssignableFrom(MapStoriesViewModel::class.java) -> {
                MapStoriesViewModel(pref) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: " + modelClass.name)
        }
    }
}