package com.ujanglukmanbdg.tarucingstory.data.local.database.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ujanglukmanbdg.tarucingstory.data.local.database.credentials.RemoteKeysAccess

@Dao
interface RemoteKeyDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(remoteKey: List<RemoteKeysAccess>)

    @Query("SELECT * FROM remote_keys_access WHERE id = :id")
    suspend fun getRemoteKeysId(id: String): RemoteKeysAccess?

    @Query("DELETE FROM remote_keys_access")
    suspend fun deleteRemoteKeys()
}