package com.nhmp.fpm.ui.murasla

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nhmp.fpm.ai.FallbackIntelligence
import com.nhmp.fpm.ai.GeminiService
import com.nhmp.fpm.ai.Prompts
import com.nhmp.fpm.data.AuthStore
import com.nhmp.fpm.data.IncidentRepository
import com.nhmp.fpm.data.db.Incident
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MuraslaResult(val text: String, val usedAi: Boolean)
data class MuraslaUiState(
    val selected: Incident? = null,
    val generating: Boolean = false,
    val result: MuraslaResult? = null,
    val aiEnabled: Boolean = false
)

class MuraslaViewModel(
    repo: IncidentRepository,
    private val auth: AuthStore,
    private val gemini: GeminiService
) : ViewModel() {

    val incidents = repo.incidents.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _state = MutableStateFlow(MuraslaUiState(aiEnabled = gemini.enabled))
    val state: StateFlow<MuraslaUiState> = _state

    fun select(i: Incident) { _state.value = _state.value.copy(selected = i, result = null) }

    /** AI Murasla Drafter (FPM.md §2B) with offline-template fallback. */
    fun generate() {
        val incident = _state.value.selected ?: incidents.value.firstOrNull() ?: return
        _state.value = _state.value.copy(selected = incident, generating = true)
        viewModelScope.launch {
            val officerId = auth.currentOfficerId() ?: "SEW-FPO"
            val result = if (gemini.enabled) {
                try {
                    val text = gemini.generate(Prompts.murasla(incident, officerId))
                    if (text.isBlank()) MuraslaResult(FallbackIntelligence.murasla(incident, officerId), false)
                    else MuraslaResult(text, true)
                } catch (e: Exception) {
                    MuraslaResult(FallbackIntelligence.murasla(incident, officerId), false)
                }
            } else {
                MuraslaResult(FallbackIntelligence.murasla(incident, officerId), false)
            }
            _state.value = _state.value.copy(generating = false, result = result)
        }
    }
}
