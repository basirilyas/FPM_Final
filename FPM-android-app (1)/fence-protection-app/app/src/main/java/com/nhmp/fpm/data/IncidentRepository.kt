package com.nhmp.fpm.data

import com.nhmp.fpm.data.db.Incident
import com.nhmp.fpm.data.db.IncidentDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class IncidentRepository(
    private val dao: IncidentDao,
    private val appScope: CoroutineScope
) {
    val incidents = dao.observeAll()
    val totalMeters = dao.totalMeters()
    val firCount = dao.firCount()
    val hotspots = dao.hotspots()

    suspend fun add(incident: Incident): Long = dao.insert(incident)
    suspend fun remove(incident: Incident) = dao.delete(incident)

    /** Demo seed so the dashboard is never empty on first install; delete any/all freely. */
    fun seedDemoData() {
        appScope.launch(Dispatchers.IO) {
            if (dao.count() > 0) return@launch
            val day = 24L * 60 * 60 * 1000
            val now = System.currentTimeMillis()
            listOf(
                Incident(kmSegment = 6.5, metersLost = 18, beat = Constants.beats[0],
                    direction = "NB", policeStation = Constants.stations[0],
                    date = now - 26 * day, firRegistered = true,
                    notes = "Anti-galvanized mesh cut at post line; 2 poles displaced."),
                Incident(kmSegment = 9.2, metersLost = 26, beat = Constants.beats[1],
                    direction = "SB", policeStation = Constants.stations[1],
                    date = now - 19 * day, firRegistered = true,
                    notes = "Full panel run removed; vehicle skid marks on shoulder."),
                Incident(kmSegment = 9.8, metersLost = 12, beat = Constants.beats[1],
                    direction = "NB", policeStation = Constants.stations[1],
                    date = now - 14 * day, firRegistered = false,
                    notes = "Partial cut near culvert; likely repeat offender zone."),
                Incident(kmSegment = 13.4, metersLost = 32, beat = Constants.beats[2],
                    direction = "SB", policeStation = Constants.stations[2],
                    date = now - 8 * day, firRegistered = true,
                    notes = "Night theft; no CCTV coverage — verified blind spot."),
                Incident(kmSegment = 6.9, metersLost = 9, beat = Constants.beats[0],
                    direction = "NB", policeStation = Constants.stations[0],
                    date = now - 2 * day, firRegistered = false,
                    notes = "Tampered fasteners; fence re-secured, monitoring.")
            ).forEach { dao.insert(it) }
        }
    }
}
