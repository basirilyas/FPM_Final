package com.nhmp.fpm.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Master Database record (FPM.md §2B): a single fence-theft/damage event
 * on the Swat Expressway Right-of-Way.
 */
@Entity(tableName = "incidents")
data class Incident(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    /** KM marker where the segment was found cut, e.g. 6.5 */
    val kmSegment: Double,
    /** Total meters of fence stolen / destroyed */
    val metersLost: Int,
    /** Beat assignment: Beat 1–3 */
    val beat: String,
    /** Direction of travel: NB (Northbound) / SB (Southbound) */
    val direction: String,
    /** Local Police Station jurisdiction for FIR */
    val policeStation: String,
    /** epoch millis of discovery */
    val date: Long,
    /** Whether FIR has been registered at the local PS */
    val firRegistered: Boolean,
    val notes: String = ""
)

/** Dashboard aggregation row for hotspot analytics. */
data class KmHotspot(
    val km: Int,
    val cnt: Int,
    val totalMeters: Int
)
