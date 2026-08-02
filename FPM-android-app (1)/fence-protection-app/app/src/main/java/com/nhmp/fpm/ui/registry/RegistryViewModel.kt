package com.nhmp.fpm.ui.registry

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nhmp.fpm.data.IncidentRepository
import com.nhmp.fpm.data.db.Incident
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RegistryViewModel(private val repo: IncidentRepository) : ViewModel() {

    val incidents = repo.incidents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun add(incident: Incident) = viewModelScope.launch { repo.add(incident) }
    fun remove(incident: Incident) = viewModelScope.launch { repo.remove(incident) }
}
