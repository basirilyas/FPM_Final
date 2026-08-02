package com.nhmp.fpm.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nhmp.fpm.data.IncidentRepository
import com.nhmp.fpm.data.db.Incident
import com.nhmp.fpm.data.db.KmHotspot
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class DashboardUiState(
    val loading: Boolean = true,
    val incidents: List<Incident> = emptyList(),
    val totalMeters: Int = 0,
    val firCount: Int = 0,
    val hotspots: List<KmHotspot> = emptyList()
) {
    val topHotspot: KmHotspot? get() = hotspots.firstOrNull()
    val recent: List<Incident> get() = incidents.take(5)
}

class DashboardViewModel(repo: IncidentRepository) : ViewModel() {

    val state = combine(
        repo.incidents, repo.totalMeters, repo.firCount, repo.hotspots
    ) { incidents, meters, firs, hotspots ->
        DashboardUiState(false, incidents, meters, firs, hotspots)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState())
}
