package com.nhmp.fpm.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [Incident::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun incidentDao(): IncidentDao
}
