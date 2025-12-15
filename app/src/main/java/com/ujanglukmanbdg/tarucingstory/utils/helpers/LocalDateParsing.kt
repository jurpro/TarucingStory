package com.ujanglukmanbdg.tarucingstory.utils.helpers

import java.text.SimpleDateFormat
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

class LocalDateParsing(dateTimeString: String?) {

    val timeServerFormatter = DateTimeFormatter.ofPattern(PATTERN_DATETIME_SERVER, Locale.ENGLISH)
    val utcDateTime = LocalDateTime.parse(dateTimeString, timeServerFormatter).atZone(ZoneId.of(INPUT_ZONE_SERVER))
    val localDateTime = utcDateTime.withZoneSameInstant(ZoneId.systemDefault())

    fun getLocalDate(
        outputPattern: String = OUTPUT_LOCAL_DATE
    ): String {
        return try {

            val localFormatter = DateTimeFormatter.ofPattern(outputPattern, Locale.ENGLISH)

            localDateTime.format(localFormatter)

        } catch (e: Exception) {
            e.printStackTrace()
            NOT_KNOWN_DATE
        }
    }

    fun getLocalTime(
        outputPattern: String = OUTPUT_LOCAL_TIME
    ): String {
        return try {

            val localFormatter = DateTimeFormatter.ofPattern(outputPattern, Locale.ENGLISH)

            localDateTime.format(localFormatter)

        } catch (e: Exception) {
            e.printStackTrace()
            NOT_KNOWN_DATE
        }
    }

    fun getTimeStampStory(timestamp: String): String {

        val dateFormat = SimpleDateFormat(PATTERN_DATETIME_SERVER, Locale.getDefault())
        dateFormat.timeZone = TimeZone.getTimeZone(INPUT_ZONE_SERVER)
        val date = dateFormat.parse(timestamp)
        val now = Date()

        val diffInMillis = now.time.minus(date?.time ?: PARSE_SECOND.toLong())
        val minutes = TimeUnit.MILLISECONDS.toMinutes(diffInMillis)
        val hours = TimeUnit.MILLISECONDS.toHours(diffInMillis)

        return when {
            minutes < 1 -> PARSE_TIME_LESS_MINUTE
            minutes < PARSE_MINUTE -> "$minutes $PARSE_TIME_MINUTE $PARSE_TIME_AGO"
            hours < PARSE_HOURS -> "$hours $PARSE_TIME_HOUR $PARSE_TIME_AGO"
            else -> getLocalDate() + ", " + PARSE_TIME_HOUR + " " + getLocalTime() + TIME_WIB
        }
    }

    companion object {
        const val PATTERN_DATETIME_SERVER = "yyyy-MM-dd'T'HH:mm:ss.SSSXXX"
        const val INPUT_ZONE_SERVER = "UTC"
        const val OUTPUT_LOCAL_DATE = "dd MMMM yyyy"
        const val OUTPUT_LOCAL_TIME = "HH:mm"

        const val PARSE_SECOND = 0
        const val PARSE_MINUTE = 60
        const val PARSE_HOURS = 12

        const val PARSE_TIME_AGO = " lalu"
        const val PARSE_TIME_LESS_MINUTE = "baru saja"
        const val PARSE_TIME_MINUTE = "menit"
        const val PARSE_TIME_HOUR = "jam"
        const val TIME_WIB = " WIB"

        const val NOT_KNOWN_DATE = "Not Known Date"
    }
}