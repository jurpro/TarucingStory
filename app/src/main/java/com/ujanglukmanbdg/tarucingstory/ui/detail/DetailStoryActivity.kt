package com.ujanglukmanbdg.tarucingstory.ui.detail

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.ujanglukmanbdg.tarucingstory.R
import com.ujanglukmanbdg.tarucingstory.data.local.database.credentials.ListStoryItem
import com.ujanglukmanbdg.tarucingstory.databinding.ActivityDetailStoryBinding
import com.ujanglukmanbdg.tarucingstory.ui.create.CreateStoryActivity
import com.ujanglukmanbdg.tarucingstory.ui.liststories.ListStoriesActivity
import com.ujanglukmanbdg.tarucingstory.utils.helpers.LocalDateParsing
import com.ujanglukmanbdg.tarucingstory.utils.helpers.ParsingLocationMaps
import java.time.LocalDate

class DetailStoryActivity : AppCompatActivity(), OnMapReadyCallback {
    private lateinit var binding: ActivityDetailStoryBinding
    private lateinit var detailMap: GoogleMap

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityDetailStoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.detail_main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setDetailStory()
    }

    private fun setDetailStory(){
        val userData = intent.getParcelableExtra<ListStoryItem>(EXTRA_DATA) as ListStoryItem
        Glide.with(this)
            .load(userData.photoUrl)
            .into(binding.detailStoryImage)
        binding.apply {
            detailStoryName.text = userData.name
            detailStoryDescription.text = userData.description
            detailStoryButtonCreate.setOnClickListener { switchToCreateStory() }
            detailStoryButtonBack.setOnClickListener { switchToListActivity() }
            getStoryLocation(userData)
            setLocalDateAndTime(userData)
            setMapsLocation()
        }
    }

    private fun getStoryLocation(userData: ListStoryItem) {
        binding.detailStoryCreateFrom.apply {
            val latStoryDetail: Double = userData.lat
            val lonStoryDetail: Double = userData.lon

            val fromThis = this@DetailStoryActivity
            text = ParsingLocationMaps(fromThis).getTexLocationDetailStory(latStoryDetail, lonStoryDetail)

        }
    }

    private fun setLocalDateAndTime(userData: ListStoryItem){
        binding.apply {
            detailStoryCreateAt.apply {
                val todayDate = LocalDate.now().toString()
                val dateCreateParsing = LocalDateParsing(userData.createdAt).getLocalDate()
                if (dateCreateParsing == todayDate) {
                    text = resources.getString(R.string.story_date_create_today)
                } else {
                    text = dateCreateParsing
                }
            }

            detailStoryCreateAtHour.apply{
                val hourStoryParsing = LocalDateParsing(userData.createdAt).getLocalTime()
                text = buildString {
                    append(hourStoryParsing)
                    append(" ")
                    append(resources.getString(R.string.story_time_hour_wib))
                }
            }
        }
    }

    private fun setMapsLocation(){
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.detail_story_map_locations) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(googleMap: GoogleMap) {
        detailMap = googleMap

        detailMap.uiSettings.apply {
            isZoomControlsEnabled = true
            isIndoorLevelPickerEnabled = true
            isCompassEnabled = true
            isMapToolbarEnabled  = true
            isScrollGesturesEnabled = true
        }

        val userData = intent.getParcelableExtra<ListStoryItem>(EXTRA_DATA) as ListStoryItem
        val latStoryDetail: Double = userData.lat
        val lonStoryDetail: Double = userData.lon
        val userStoryLocation = LatLng(latStoryDetail, lonStoryDetail)

        detailMap.addMarker(
            MarkerOptions()
                .position(userStoryLocation)
                .title(userData.name)
                .snippet(ParsingLocationMaps(this).getTexLocationMapsStory(latStoryDetail, lonStoryDetail))
                .visible(true)
        )
        detailMap.animateCamera(CameraUpdateFactory.newLatLngZoom(userStoryLocation, 10F))
        detailMap.isTrafficEnabled = false
    }

    private fun switchToCreateStory(){
        intent = Intent(this, CreateStoryActivity::class.java)
        startActivity(intent)
    }

    private fun switchToListActivity(){
        val intentToHome = Intent(this, ListStoriesActivity::class.java)
        startActivity(intentToHome)
        finish()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        finish()
        return super.onSupportNavigateUp()
    }

    companion object {
        const val EXTRA_DATA = "extra_data"
    }
}