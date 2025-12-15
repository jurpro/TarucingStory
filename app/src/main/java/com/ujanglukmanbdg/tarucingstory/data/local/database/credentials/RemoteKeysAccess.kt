package com.ujanglukmanbdg.tarucingstory.data.local.database.credentials

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "remote_keys_access")
data class RemoteKeysAccess(
    @PrimaryKey
    @field:SerializedName("id")
    val id: String,

    @field:SerializedName("prevKey")
    val prevKey: Int?,

    @field:SerializedName("nextKey")
    val nextKey: Int?
)