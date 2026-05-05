package com.zeninprod.lab_5_mobile.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [AirportEntity::class, FavoriteFlightEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class FlightSearchDatabase : RoomDatabase() {
    abstract fun flightSearchDao(): FlightSearchDao

    companion object {
        private const val DATABASE_NAME = "flight_search.db"

        @Volatile
        private var instance: FlightSearchDatabase? = null

        fun getInstance(context: Context): FlightSearchDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    FlightSearchDatabase::class.java,
                    DATABASE_NAME,
                )
                    .createFromAsset(DATABASE_NAME)
                    .fallbackToDestructiveMigration(false)
                    .build()
                    .also { instance = it }
            }
    }
}
