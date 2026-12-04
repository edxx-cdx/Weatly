package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        SavedCityEntity::class,
        WeatherCacheEntity::class,
        RadarCacheEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class WeatlyDatabase : RoomDatabase() {
    abstract fun weatlyDao(): WeatlyDao

    companion object {
        @Volatile
        private var INSTANCE: WeatlyDatabase? = null

        fun getInstance(context: Context): WeatlyDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    WeatlyDatabase::class.java,
                    "weatly_cache.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
