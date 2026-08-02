package com.nhmp.fpm.ui.strategy

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nhmp.fpm.ai.FallbackIntelligence
import com.nhmp.fpm.ai.GeminiService
import com.nhmp.fpm.ai.Prompts
import com.nhmp.fpm.data.IncidentRepository
import com.nhmp.fpm.data.db.Incident
import com.nhmp.fpm.data.db.KmHotspot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class StrategyUiState(
    val generating: Boolean = false,
    val plan: String? = null,
    val usedAi: Boolean = false,
    val aiEnabled: Boolean = false,
    val totalMeters: Int = 0,
    val firCount: Int = 0,
    val hotspots: List<KmHotspot> = emptyList()
)

class StrategyViewModel(
    private val repo: IncidentRepository,
    private val gemini: GeminiService
) : ViewModel() {

    private val _state = MutableStateFlow(StrategyUiState(aiEnabled = gemini.enabled))
    val uiState: StateFlow<StrategyUiState> = _state

    init {
        viewModelScope.launch {
            combine(repo.totalMeters, repo.firCount, repo.hotspots) { m, f, h -> Triple(m, f, h) }
                .collect { (m, f, h) ->
                    _state.value = _state.value.copy(totalMeters = m, firCount = f, hotspots = h)
                }
        }
    }

    /** Gemini AI Strategy Engine (FPM.md §2A) with deterministic heuristic fallback. */
    fun generateDeploymentPlan() {
        _state.value = _state.value.copy(generating = true)
        viewModelScope.launch {
            val recent: List<Incident> = repo.incidents.first()
            val s = _state.value
            if (gemini.enabled) {
                try {
                    val text = gemini.generate(Prompts.strategy(s.totalMeters, s.firCount, s.hotspots, recent))
                    if (text.isNotBlank()) {
                        _state.value = _state.value.copy(generating = false, plan = text, usedAi = true)
                        return@launch
                    }
                } catch (_: Exception) { /* offline fallback below */ }
            }
            _state.value = _state.value.copy(
                generating = false,
                plan = FallbackIntelligence.deploymentPlan(s.totalMeters, s.firCount, s.hotspots),
                usedAi = false
            )
        }
    }
}
