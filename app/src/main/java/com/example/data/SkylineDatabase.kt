package com.example.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserProfile::class,
        Flight::class,
        Booking::class,
        BoardingPass::class,
        BaggageTrack::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SkylineDatabase : RoomDatabase() {
    abstract fun skylineDao(): SkylineDao
}
