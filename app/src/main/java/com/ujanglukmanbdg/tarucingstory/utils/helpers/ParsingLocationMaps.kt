package com.ujanglukmanbdg.tarucingstory.utils.helpers

import android.content.Context
import android.location.Geocoder
import com.ujanglukmanbdg.tarucingstory.R
import java.util.Locale

class ParsingLocationMaps(private val context: Context) {

    var textLocation: String = OUTPUT_STORY_MAPS
    var textLocationDetail: String = OUTPUT_STORY_MAPS
    var provinceName: String? = null
    var stateCountryName: String? = null
    var cityName: String? = null
    var subUrbanName: String? = null

    val storyFrom = context.getString(R.string.created_from)
    val unknownLocationStory = context.getString(R.string.user_story_detail_map_unknown_location)

    val unknownLocationDefaultCoordinate = buildString {
        append(storyFrom)
        append(" ")
        append(unknownLocationStory)
    }

    fun getTexLocationMapsStory(latStory: Double, lonStory: Double): String {

        val defaultLocation = latStory != UNKNOWN_LOCATION && lonStory != UNKNOWN_LOCATION

        textLocation = if (defaultLocation) {
            if (latStory >= UNKNOWN_LOC_ERROR_SOUTH) {
                if (latStory <= UNKNOWN_LOC_ERROR_NORTH) {
                    if (lonStory >= UNKNOWN_LOC_ERROR_WEST) {
                        if (lonStory <= UNKNOWN_ERROR_LOC_EAST) {
                            val geoCoder = Geocoder(context, Locale.getDefault())
                            val address = geoCoder.getFromLocation(latStory,lonStory,5)

                            address?.get(0)?.apply {
                                if (adminArea != null) {provinceName = address[0]?.adminArea}
                                if (countryName != null) {stateCountryName = address[0]?.countryName}
                            }

                            buildString {
                                if ( provinceName != null) {
                                    append(storyFrom)
                                    append(" ")
                                    append(provinceName)
                                    append(", ")
                                    append(stateCountryName)
                                } else {
                                    append(storyFrom)
                                    append(" ")
                                    append(unknownLocationStory)
                                    append(", ")
                                    append(stateCountryName)
                                }
                            }
                        } else { unknownLocationDefaultCoordinate }
                    } else { unknownLocationDefaultCoordinate }
                } else { unknownLocationDefaultCoordinate }
            } else { unknownLocationDefaultCoordinate }
        } else { unknownLocationDefaultCoordinate }
        return textLocation
    }

    fun getTexLocationDetailStory(latStory: Double, lonStory: Double): String {

        val defaultLocation = latStory != UNKNOWN_LOCATION && lonStory != UNKNOWN_LOCATION

        textLocationDetail = if (defaultLocation) {
            if (latStory >= UNKNOWN_LOC_ERROR_SOUTH) {
                if (latStory <= UNKNOWN_LOC_ERROR_NORTH) {
                    if (lonStory >= UNKNOWN_LOC_ERROR_WEST) {
                        if (lonStory <= UNKNOWN_ERROR_LOC_EAST) {
                            val geoCoder = Geocoder(context, Locale.getDefault())
                            val address = geoCoder.getFromLocation(latStory, lonStory, 5)

                            address?.get(0)?.apply {
                                if (locality != null) {cityName = address[0]?.locality}
                                if (subAdminArea != null) {subUrbanName = address[0]?.subAdminArea}
                                if (adminArea != null) {provinceName = address[0]?.adminArea}
                                if (countryName != null) {stateCountryName = address[0]?.countryName}
                            }

                            buildString {
                                append(storyFrom)
                                append(" ")
                                if (cityName !== null) {
                                    if (subUrbanName !== null) {
                                        if ( provinceName !== null) {
                                            append(cityName)
                                            append(", ")
                                            append(subUrbanName)
                                            append(", ")
                                            append(provinceName)
                                            append(", ")
                                            append(stateCountryName)
                                        } else {
                                            append(subUrbanName)
                                            append(", ")
                                            append(stateCountryName)
                                        }
                                    } else {
                                        append(provinceName)
                                        append(", ")
                                        append(stateCountryName)
                                    }
                                } else {
                                    append(unknownLocationStory)
                                    append(", ")
                                    append(stateCountryName)
                                }
                            }
                        } else { unknownLocationDefaultCoordinate }
                    } else { unknownLocationDefaultCoordinate }
                } else { unknownLocationDefaultCoordinate }
            } else { unknownLocationDefaultCoordinate }
        } else { unknownLocationDefaultCoordinate }

        return textLocationDetail
    }

    companion object {
        const val OUTPUT_STORY_MAPS = "Koordinat"
        const val UNKNOWN_LOCATION = 0.0
        const val UNKNOWN_LOC_ERROR_SOUTH = -90.01
        const val UNKNOWN_LOC_ERROR_NORTH = 90.01
        const val UNKNOWN_LOC_ERROR_WEST = -180.01
        const val UNKNOWN_ERROR_LOC_EAST = 180.01
    }
}
