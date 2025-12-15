package com.ujanglukmanbdg.tarucingstory.ui.liststories

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.updatePadding
import androidx.lifecycle.ViewModelProvider
import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadState
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.ujanglukmanbdg.tarucingstory.R
import com.ujanglukmanbdg.tarucingstory.data.local.database.paging.LoadingStateAdapter
import com.ujanglukmanbdg.tarucingstory.data.local.model.UserModelStory
import com.ujanglukmanbdg.tarucingstory.databinding.ActivityListStoriesBinding
import com.ujanglukmanbdg.tarucingstory.ui.create.CreateStoryActivity
import com.ujanglukmanbdg.tarucingstory.ui.main.MainActivity
import com.ujanglukmanbdg.tarucingstory.ui.mapstory.MapsStoryActivity
import com.ujanglukmanbdg.tarucingstory.ui.mapstory.maps.MapsActivity
import com.ujanglukmanbdg.tarucingstory.ui.user.profile.UserProfileActivity
import com.ujanglukmanbdg.tarucingstory.utils.adapter.ListStoryAdapter
import com.ujanglukmanbdg.tarucingstory.utils.helpers.NetworkUtils.isNetworkAvailable
import com.ujanglukmanbdg.tarucingstory.utils.helpers.UserPreference
import com.ujanglukmanbdg.tarucingstory.utils.helpers.ViewModelFactory
import com.ujanglukmanbdg.tarucingstory.utils.helpers.dataStore

@OptIn(ExperimentalPagingApi::class)
class ListStoriesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityListStoriesBinding
    private lateinit var listStoryAdapter: ListStoryAdapter
    private lateinit var listStoryViewModel: ListStoriesViewModel

    private lateinit var userModelStory: UserModelStory

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityListStoriesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.isAppearanceLightStatusBars = true
        controller.isAppearanceLightNavigationBars = true

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setEdgeToEdgeScreen()
        setupViewModel()

        isLoading(true)
        validateUser()
        setAdapter()

        setUtilityHome()

        addYourStory()
        btnClickItemDetail()
    }

    private fun setEdgeToEdgeScreen(){
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.isAppearanceLightStatusBars = true
        controller.isAppearanceLightNavigationBars = true

        val recyclerView = binding.rvListStories
         ViewCompat.setOnApplyWindowInsetsListener(recyclerView) { view, windowInsets ->
             val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
             view.updatePadding(bottom = insets.bottom)
             windowInsets
         }
    }

    private fun validateUser(){
        val owner = this
        listStoryViewModel.apply {
            listUser.observe(owner) {
                isLoading(false)
            }
            isLoading.observe(owner, ::isLoading)
            apiResponse.observe(owner) {
                Toast.makeText(owner, it.toString(), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupViewModel() {
        listStoryViewModel = ViewModelProvider(this,
            ViewModelFactory(UserPreference.getInstance(dataStore), this)
        )[ListStoriesViewModel::class.java]

        listStoryViewModel.getUser().observe(this) { user ->
            this.userModelStory = user
            if (user.isLogin) {
                isLoading(false)
                supportActionBar?.hide()
                listStoryViewModel.pagingStory(user.token).observe(this) {
                    listStoryAdapter.submitData(lifecycle, it)
                    Log.d(PAGING_STORY_SUCCESS, user.token )
                }
            } else {
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            }
        }
    }

    private fun setAdapter() {
        val ownerListStory = this@ListStoriesActivity
        binding.rvListStories.apply {
            layoutManager = if (applicationContext.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
                GridLayoutManager(ownerListStory, 3)
            } else {
                LinearLayoutManager(ownerListStory)
            }

            listStoryAdapter = ListStoryAdapter()

            adapter = listStoryAdapter.withLoadStateFooter(
                footer = LoadingStateAdapter { listStoryAdapter.retry() }
            )

            listStoryAdapter.addLoadStateListener { loadState ->
                binding.listProgressBar.visibility = if (loadState.refresh is LoadState.Loading) View.VISIBLE else View.GONE
                loadNetworkHandleState()
            }
        }
    }

    private fun addYourStory(){
        val btnAddStory: FloatingActionButton = binding.fabAddStory

        btnAddStory.setOnClickListener {
            listStoryViewModel.getUser().observe(this) { user ->
                    Intent(this, CreateStoryActivity::class.java).let {
                        it.putExtra(CreateStoryActivity.EXTRA_TOKEN, user.token)
                        startActivity(it)
                    }
            }
        }
    }

    private fun isLoading(value:Boolean){
        if (value) {
            binding.apply {
                listProgressBar.visibility = View.VISIBLE
            }
        } else {
            binding.apply {
                rvListStories.visibility = View.VISIBLE
                listProgressBar.visibility = View.GONE
            }
        }
    }

    private fun loadNetworkHandleState() {
        val networkState = isNetworkAvailable(this)
        val isEmpty = listStoryAdapter.itemCount == 0

        binding.apply {
            listEmptyDataMessage.apply {
                visibility = if (isEmpty) View.VISIBLE else View.GONE
                text = if (!networkState) getString(R.string.no_internet_connection) else getString(R.string.empty_data_story_available)
            }
            rvListStories.visibility = if (isEmpty) View.GONE else View.VISIBLE
        }
    }

    private fun setUtilityHome() {
        val memberPhoto = R.drawable.lukman_borobudur_sore
        binding.apply {
            Glide.with(this@ListStoriesActivity)
                .load(memberPhoto)
                .circleCrop()
                .into(includeGreetingsMemberHome.imgItemGreetingsPhotoMember)
        }
    }

    private fun btnClickItemDetail() {
        val ownerListStories = this
        binding.includeMenuHomeTop.apply {
            greetingsMenuInboxText.setOnClickListener {
                Toast.makeText(ownerListStories, R.string.menu_inbox, Toast.LENGTH_SHORT).show()
            }
            greetingsMenuMapsText.apply {
                setOnClickListener {
                    Toast.makeText(ownerListStories, R.string.menu_maps_all, Toast.LENGTH_SHORT).show()

                    listStoryViewModel.getUser().observe(ownerListStories) { user ->
                        Intent(ownerListStories, MapsStoryActivity::class.java).let {
                            it.putExtra(EXTRA_TOKEN, user.token)
                            startActivity(it)
                        }
                    }
                    setText(getString(R.string.menu_maps_all))
                }
            }
            greetingsMenuAllMapsText.apply {
                setOnClickListener {
                    Toast.makeText(ownerListStories, R.string.menu_maps, Toast.LENGTH_SHORT).show()

                    listStoryViewModel.getUser().observe(ownerListStories) { user ->
                        Intent(ownerListStories, MapsActivity::class.java).let {
                            it.putExtra(EXTRA_TOKEN, user.token)
                            startActivity(it)
                        }
                    }
                    setText(getString(R.string.menu_maps))
                }
            }
            greetingsMenuLogoutText.apply {
                setOnClickListener {
                    listStoryViewModel.logout()
                    Toast.makeText(ownerListStories, R.string.logout_success, Toast.LENGTH_SHORT).show()
                }
            }
            greetingsMenuProfileIcon.setOnClickListener {
                listStoryViewModel.getUser().observe(ownerListStories) { user ->
                    Intent(ownerListStories, UserProfileActivity::class.java).let {
                        it.putExtra(EXTRA_TOKEN, user.token)
                        startActivity(it)
                    }
                }
                Toast.makeText(ownerListStories, R.string.menu_profile, Toast.LENGTH_SHORT).show()
            }
        }
    }

    companion object {
        const val CAMERA_X_RESULT = 200
        const val EXTRA_TOKEN = "extra_token"
        const val PAGING_STORY_SUCCESS = "Paging Story Success: "
    }
}