package com.nhmp.fpm.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface IncidentDao {

    @Query("SELECT * FROM incidents ORDER BY date DESC, id DESC")
    fun observeAll(): Flow<List<Incident>>

    @Insert
    suspend fun insert(incident: Incident): Long

    @Delete
    suspend fun delete(incident: Incident)

    @Query("SELECT COUNT(*) FROM incidents")
    suspend fun count(): Int

    @Query("SELECT COALESCE(SUM(metersLost), 0) FROM incidents")
    fun totalMeters(): Flow<Int>

    @Query("SELECT COUNT(*) FROM incidents WHERE firRegistered = 1")
    fun firCount(): Flow<Int>

    @Query(
        "SELECT CAST(kmSegment AS INTEGER) AS km, COUNT(*) AS cnt, " +
            "SUM(metersLost) AS totalMeters FROM incidents " +
            "GROUP BY CAST(kmSegment AS INTEGER) ORDER BY totalMeters DESC"
    )
    fun hotspots(): Flow<List<KmHotspot>>
}
