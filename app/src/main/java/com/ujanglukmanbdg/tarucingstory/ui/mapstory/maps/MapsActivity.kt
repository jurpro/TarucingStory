package com.ujanglukmanbdg.tarucingstory.ui.mapstory.maps

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Resources
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModelProvider
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.GoogleMapOptions
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.ujanglukmanbdg.tarucingstory.R
import com.ujanglukmanbdg.tarucingstory.data.local.model.UserModelStory
import com.ujanglukmanbdg.tarucingstory.data.remote.response.ListItemStory
import com.ujanglukmanbdg.tarucingstory.databinding.ActivityMapsBinding
import com.ujanglukmanbdg.tarucingstory.ui.liststories.ListStoriesActivity
import com.ujanglukmanbdg.tarucingstory.ui.main.MainActivity
import com.ujanglukmanbdg.tarucingstory.utils.helpers.UserPreference
import com.ujanglukmanbdg.tarucingstory.utils.helpers.ViewModelFactory
import com.ujanglukmanbdg.tarucingstory.utils.helpers.dataStore

class MapsActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var allStoriesMap: GoogleMap
    private lateinit var binding: ActivityMapsBinding

    private lateinit var mapsViewModel: MapStoriesViewModel

    private lateinit var userModelStory: UserModelStory
    private lateinit var token: String
    private var _stories = MutableLiveData<List<ListItemStory>?>()
    private var stories: LiveData<List<ListItemStory>?> = _stories

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMapsBinding.inflate(layoutInflater)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.isAppearanceLightStatusBars = true
        controller.isAppearanceLightNavigationBars = true

        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.map)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.story_all_map_locations) as SupportMapFragment
        mapFragment.getMapAsync(this)

        setupViewModel()
        btnClickItemMaps()
    }

    override fun onMapReady(googleMap: GoogleMap) {
        allStoriesMap = googleMap

        allStoriesMap.uiSettings.apply {
            isZoomControlsEnabled = true
            isIndoorLevelPickerEnabled = true
            isCompassEnabled = true
            isMapToolbarEnabled  = true
        }

        val options = GoogleMapOptions()

        options.mapType(GoogleMap.MAP_TYPE_SATELLITE)
            .compassEnabled(true)
            .zoomControlsEnabled(true)
            .rotateGesturesEnabled(false)

        setLocationStartPoint()
        setMapStyle()
    }

    private fun setupViewModel() {
        mapsViewModel = ViewModelProvider(this,
            ViewModelFactory(UserPreference.getInstance(dataStore), this)
        )[MapStoriesViewModel::class.java]

        mapsViewModel.getUser().observe(this) { user ->
            this.userModelStory = user
            if (user.isLogin) {
                token = intent.getStringExtra(EXTRA_TOKEN) as String

                mapsViewModel.getStories("Bearer $token").observe(this){
                    _stories.postValue(it)
                }

                supportActionBar?.title = resources.getString(R.string.maps_all_story_title)

                val textTitle = user.name + GREETING_TITLE_MAP_STORY
                binding.titleMapsHomeText.text = textTitle

            } else {
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            }
        }
    }

    private val requestPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) {
            isGranted: Boolean -> if (isGranted) { getMyLocation() }
    }

    private fun setMapStyle(){
        try {
            val success = allStoriesMap.setMapStyle(MapStyleOptions.loadRawResourceStyle(this, R.raw.map_style))
            if (!success) {
                Log.e(TAG, MAPS_STYLE_ERROR)
            }
        } catch (exception: Resources.NotFoundException) {
            Log.e(TAG, MAPS_STYLE_ERROR_MESSAGE, exception)
        }
    }

    private fun setLocationStartPoint() {
        stories.observe(this) {
            it?.map { story ->
                val latStory: Double = story.lat
                val lonStory: Double = story.lon

                val locStory = LatLng(latStory, lonStory)
                allStoriesMap.addMarker(MarkerOptions()
                    .position(locStory)
                    .title(story.name)
                    .snippet(story.description)
                )
                allStoriesMap.moveCamera(CameraUpdateFactory.newLatLng(locStory))
            }
        }

        val locationIKN = LatLng(LATITUDE_IKN, LONGITUDE_IKN)
        val marker: Marker? =
            allStoriesMap.addMarker(MarkerOptions()
                .position(locationIKN)
                .title(LOCATION_START_POINT)
                .snippet(LOCATION_START_DESCRIPTION)
            )
        marker?.showInfoWindow()

        allStoriesMap.moveCamera(CameraUpdateFactory.newLatLng(locationIKN))
        allStoriesMap.animateCamera(CameraUpdateFactory.newLatLngZoom(locationIKN, 16F))

    }

    private fun getMyLocation() {
        if (ContextCompat.checkSelfPermission(this.applicationContext, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            allStoriesMap.isMyLocationEnabled = true
        } else {
            requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.option_maps_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.normal_type -> {
                allStoriesMap.mapType = GoogleMap.MAP_TYPE_NORMAL
                true
            }
            R.id.satellite_type -> {
                allStoriesMap.mapType = GoogleMap.MAP_TYPE_SATELLITE
                true
            }
            R.id.terrain_type -> {
                allStoriesMap.mapType = GoogleMap.MAP_TYPE_TERRAIN
                true
            }
            R.id.hybrid_type -> {
                allStoriesMap.mapType = GoogleMap.MAP_TYPE_HYBRID
                true
            }
            else -> {
                super.onOptionsItemSelected(item)
            }
        }
    }

    private fun btnClickItemMaps() {
        val ownerMapsStories = this
        binding.menuMapsHomeCard.apply {
            setOnClickListener {
                Toast.makeText(ownerMapsStories, R.string.home_list_stories, Toast.LENGTH_SHORT).show()
                mapsViewModel.getUser().observe(ownerMapsStories) { user ->
                    Intent(ownerMapsStories, ListStoriesActivity::class.java).let {
                        it.putExtra(ListStoriesActivity.EXTRA_TOKEN, user.token)
                        startActivity(it)
                    }
                }
            }
        }
    }

    companion object {
        const val EXTRA_TOKEN = "extra_token"
        const val LOCATION_START_POINT = "IKN Nusantara"
        const val LOCATION_START_DESCRIPTION = "Istana Negara Ibu Kota Negara Nusantara"
        const val LATITUDE_IKN = -0.9606049109901842
        const val LONGITUDE_IKN = 116.69949276549401
        const val GREETING_TITLE_MAP_STORY = "\nThis is your all Maps Story"
        private const val TAG = "MapsActivity"
        private const val MAPS_STYLE_ERROR = "Style parsing failed."
        private const val MAPS_STYLE_ERROR_MESSAGE = "Can't find style. Error: "
    }
}