package com.ujanglukmanbdg.tarucingstory.data.local.database.credentials

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.ujanglukmanbdg.tarucingstory.data.local.database.room.RemoteKeyDao
import com.ujanglukmanbdg.tarucingstory.data.local.database.room.StoryDao

@Database(
    entities = [
        ListStoryItem::class,
        RemoteKeysAccess::class
               ],
    version = 1,
    exportSchema = false
)
abstract class TarucingDatabase : RoomDatabase() {

    abstract fun storyDao(): StoryDao
    abstract fun remoteKeysDao(): RemoteKeyDao

    companion object {
        @Volatile
        private var INSTANCE: TarucingDatabase? = null

        @JvmStatic
        fun getDatabase(context: Context): TarucingDatabase{
            if (INSTANCE == null) {
                synchronized(TarucingDatabase::class.java) {
                    INSTANCE = Room.databaseBuilder(context.applicationContext,
                        TarucingDatabase::class.java, "tarucing_story")
                        .build()
                }
            }
            return INSTANCE as TarucingDatabase
        }
    }
}