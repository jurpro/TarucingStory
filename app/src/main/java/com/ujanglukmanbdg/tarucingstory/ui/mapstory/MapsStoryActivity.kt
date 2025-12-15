package com.ujanglukmanbdg.tarucingstory.ui.mapstory

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.ViewModelProvider
import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadState
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.ujanglukmanbdg.tarucingstory.R
import com.ujanglukmanbdg.tarucingstory.data.local.database.credentials.ListStoryItem
import com.ujanglukmanbdg.tarucingstory.data.local.database.paging.LoadingStateAdapter
import com.ujanglukmanbdg.tarucingstory.data.local.model.UserModelStory
import com.ujanglukmanbdg.tarucingstory.databinding.ActivityMapsStoryBinding
import com.ujanglukmanbdg.tarucingstory.ui.create.CreateStoryActivity
import com.ujanglukmanbdg.tarucingstory.ui.liststories.ListStoriesActivity
import com.ujanglukmanbdg.tarucingstory.ui.liststories.ListStoriesActivity.Companion.EXTRA_TOKEN
import com.ujanglukmanbdg.tarucingstory.ui.liststories.ListStoriesViewModel
import com.ujanglukmanbdg.tarucingstory.ui.main.MainActivity
import com.ujanglukmanbdg.tarucingstory.ui.mapstory.maps.MapsActivity
import com.ujanglukmanbdg.tarucingstory.ui.user.profile.UserProfileActivity
import com.ujanglukmanbdg.tarucingstory.utils.adapter.MapsStoryAdapter
import com.ujanglukmanbdg.tarucingstory.utils.helpers.NetworkUtils.isNetworkAvailable
import com.ujanglukmanbdg.tarucingstory.utils.helpers.ParsingLocationMaps
import com.ujanglukmanbdg.tarucingstory.utils.helpers.UserPreference
import com.ujanglukmanbdg.tarucingstory.utils.helpers.ViewModelFactory
import com.ujanglukmanbdg.tarucingstory.utils.helpers.dataStore

@OptIn(ExperimentalPagingApi::class)
class MapsStoryActivity : AppCompatActivity(), OnMapReadyCallback {
    private lateinit var binding: ActivityMapsStoryBinding
    private lateinit var mapsStoryAdapter: MapsStoryAdapter
    private lateinit var mapsStoryViewModel: ListStoriesViewModel
    private lateinit var storyMap: GoogleMap
    private lateinit var userModelStory: UserModelStory

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMapsStoryBinding.inflate(layoutInflater)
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

        setupViewModel()
        setMapsLocation()
        isLoading(true)
        setAdapter()
        setUtilityHome()
        addYourStory()
        btnClickItemMaps()
        itemClickStory()
    }

    private fun setupViewModel() {
        mapsStoryViewModel = ViewModelProvider(this,
            ViewModelFactory(UserPreference.getInstance(dataStore), this)
        )[ListStoriesViewModel::class.java]

        mapsStoryViewModel.getUser().observe(this) { user ->
            this.userModelStory = user
            if (user.isLogin) {
                isLoading(false)
                supportActionBar?.hide()

                mapsStoryViewModel.pagingStory(user.token).observe(this) {
                    mapsStoryAdapter.submitData(lifecycle, it)
                    Log.d(PAGING_STORY_MAPS, user.token )
                }
            } else {
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            }
        }
    }

    private val requestPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) {
            isGranted: Boolean -> if (isGranted) { getMyLocation() }
    }

    private fun getMyLocation() {
        if (ContextCompat.checkSelfPermission(this.applicationContext, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            storyMap.isMyLocationEnabled = true
        } else {
            requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    private fun setAdapter() {
        val ownerListStory = this
        binding.rvListMapsStories.apply {
            layoutManager = if (applicationContext.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
                GridLayoutManager(ownerListStory, 3)
            } else {
                LinearLayoutManager(ownerListStory)
            }

            mapsStoryAdapter = MapsStoryAdapter()
            adapter = mapsStoryAdapter.withLoadStateFooter(
                footer = LoadingStateAdapter { mapsStoryAdapter.retry() }
            )

            mapsStoryAdapter.addLoadStateListener { loadState ->
                binding.listProgressBar.visibility = if (loadState.refresh is LoadState.Loading) View.VISIBLE else View.GONE
                loadNetworkHandleState()
            }
        }
    }

    private fun isLoading(value:Boolean){
        binding.rvListMapsStories.visibility = if (value) View.GONE else View.VISIBLE
    }

    private fun setMapsLocation(){
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.story_map_locations) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(googleMap: GoogleMap) {
        storyMap = googleMap

        storyMap.uiSettings.apply {
            isZoomControlsEnabled = true
            isIndoorLevelPickerEnabled = true
            isCompassEnabled = true
            isMapToolbarEnabled  = true
            isScrollGesturesEnabled = true
            isMyLocationButtonEnabled = true
            isMapToolbarEnabled = true
            isRotateGesturesEnabled = true
            isZoomGesturesEnabled = true
        }

        setMapStyle()
        setLocationStartPoint()
    }

    private fun setMapStyle(){
        try {
            val success = storyMap.setMapStyle(MapStyleOptions.loadRawResourceStyle(this, R.raw.map_style))
            if (!success) {
                Log.e(TAG, MAPS_STYLE_ERROR)
            }
        } catch (exception: Resources.NotFoundException) {
            Log.e(TAG, MAPS_STYLE_ERROR_MESSAGE, exception)
        }
    }

    private fun setLocationStartPoint() {
        val locationIKN = LatLng(LATITUDE_IKN, LONGITUDE_IKN)
        val marker: Marker? =
            storyMap.addMarker(MarkerOptions()
                .position(locationIKN)
                .title(LOCATION_START_POINT)
                .snippet(LOCATION_START_DESCRIPTION)
            )
        marker?.showInfoWindow()

        storyMap.moveCamera(CameraUpdateFactory.newLatLng(locationIKN))
        storyMap.animateCamera(CameraUpdateFactory.newLatLngZoom(locationIKN, 16F))
    }

    private fun itemClickStory(){
        mapsStoryAdapter.setOnClickListener (object :
            MapsStoryAdapter.OnClickListener {
            override fun onClick(position: Int, model: ListStoryItem) {
                val latStory: Double = model.lat
                val lonStory: Double = model.lon
                val userStoryLocation = LatLng(latStory, lonStory)
                val fromThis = this@MapsStoryActivity
                val marker: Marker? = storyMap.addMarker(MarkerOptions()
                    .position(userStoryLocation)
                    .title(model.name)
                    .snippet(ParsingLocationMaps(fromThis).getTexLocationMapsStory(latStory, lonStory))
                    .visible(true)
                )
                marker?.showInfoWindow()
                storyMap.moveCamera(CameraUpdateFactory.newLatLng(userStoryLocation))
                storyMap.animateCamera(CameraUpdateFactory.newLatLngZoom(userStoryLocation, 14F))
                storyMap.isTrafficEnabled = false
            }
        })
    }

    private fun addYourStory(){
        val btnAddStory: FloatingActionButton = binding.fabAddStory

        btnAddStory.setOnClickListener {
            mapsStoryViewModel.getUser().observe(this) { user ->
                Intent(this, CreateStoryActivity::class.java).let {
                    it.putExtra(CreateStoryActivity.EXTRA_TOKEN, user.token)
                    startActivity(it)
                }
            }
        }
    }

    private fun loadNetworkHandleState() {
        val networkState = isNetworkAvailable(this)
        val emptyStory = mapsStoryAdapter.itemCount == 0

        binding.apply {
            listEmptyDataMessage.apply {
                visibility = if (emptyStory) View.VISIBLE else View.GONE
                text = if (!networkState) getString(R.string.no_internet_connection) else getString(R.string.empty_data_story_available)
            }
            rvListMapsStories.visibility = if (emptyStory) View.GONE else View.VISIBLE
        }
    }

    private fun setUtilityHome() {
        val memberPhoto = R.drawable.lukman_borobudur_sore
        binding.apply {
            Glide.with(this@MapsStoryActivity)
                .load(memberPhoto)
                .circleCrop()
                .into(includeGreetingsMemberHome.imgItemGreetingsPhotoMember)
        }
    }

    private fun btnClickItemMaps() {
        val ownerMapsStories = this
        binding.includeMenuHomeTop.apply {
            greetingsMenuInboxText.setOnClickListener {
                Toast.makeText(ownerMapsStories, R.string.menu_inbox, Toast.LENGTH_SHORT).show()
            }
            greetingsMenuMapsText.apply{
                setOnClickListener {
                    Toast.makeText(ownerMapsStories, R.string.menu_list, Toast.LENGTH_SHORT).show()
                    mapsStoryViewModel.getUser().observe(ownerMapsStories) { user ->
                        Intent(ownerMapsStories, ListStoriesActivity::class.java).let {
                            it.putExtra(EXTRA_TOKEN, user.token)
                            startActivity(it)
                        }
                    }
                }
                setText(R.string.menu_list)
            }
            greetingsMenuAllMapsText.apply {
                setOnClickListener {
                    Toast.makeText(ownerMapsStories, R.string.menu_maps, Toast.LENGTH_SHORT).show()
                    mapsStoryViewModel.getUser().observe(ownerMapsStories) { user ->
                        Intent(ownerMapsStories, MapsActivity::class.java).let {
                            it.putExtra(EXTRA_TOKEN, user.token)
                            startActivity(it)
                        }
                    }
                    text = getString(R.string.menu_maps)
                }
            }
            greetingsMenuLogoutText.apply {
                setOnClickListener {
                    mapsStoryViewModel.logout()
                    Toast.makeText(ownerMapsStories, R.string.logout_success, Toast.LENGTH_SHORT).show()
                }
            }
            greetingsMenuProfileIcon.setOnClickListener {
                mapsStoryViewModel.getUser().observe(ownerMapsStories) { user ->
                    Intent(ownerMapsStories, UserProfileActivity::class.java).let {
                        it.putExtra(EXTRA_TOKEN, user.token)
                        startActivity(it)
                    }
                }
                Toast.makeText(ownerMapsStories, R.string.menu_profile, Toast.LENGTH_SHORT).show()
            }
        }
    }

    companion object {
        const val LOCATION_START_POINT = "IKN Nusantara"
        const val LOCATION_START_DESCRIPTION = "Istana Negara Ibu Kota Negara Nusantara"
        const val PAGING_STORY_MAPS = "Paging Story Success: "
        const val LATITUDE_IKN = -0.9606049109901842
        const val LONGITUDE_IKN = 116.69949276549401
        private const val TAG = "MapsStoryActivity"
        private const val MAPS_STYLE_ERROR = "Style parsing failed."
        private const val MAPS_STYLE_ERROR_MESSAGE = "Can't find style. Error: "
    }
}