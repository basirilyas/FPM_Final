package com.nhmp.fpm.ui.report

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nhmp.fpm.ai.FallbackIntelligence
import com.nhmp.fpm.ai.GeminiService
import com.nhmp.fpm.data.AuthStore
import com.nhmp.fpm.data.IncidentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class ReportUiState(
    val generating: Boolean = false,
    val report: String? = null,
    val usedAi: Boolean = false,
    val aiEnabled: Boolean = false
)

class ReportViewModel(
    private val repo: IncidentRepository,
    private val auth: AuthStore,
    private val gemini: GeminiService
) : ViewModel() {

    private val _state = MutableStateFlow(ReportUiState(aiEnabled = gemini.enabled))
    val uiState: StateFlow<ReportUiState> = _state

    /** Digital Reporting (FPM.md §2B): print-ready Sector Report. */
    fun generate() {
        _state.value = _state.value.copy(generating = true)
        viewModelScope.launch {
            val officerId = auth.currentOfficerId() ?: "SEW-FPO"
            val incidents = repo.incidents.first()
            val hotspots = repo.hotspots.first()
            var report = FallbackIntelligence.sectorReport(officerId, incidents, hotspots)
            var usedAi = false
            if (gemini.enabled) {
                try {
                    val narrative = gemini.generate("""Rewrite into a crisp 4-6 line SITREP paragraph (formal NHMP tone): 
                        |${report.substringBefore("1) INCIDENT LEDGER")}
                        |""".trimMargin())
                    if (narrative.isNotBlank()) {
                        report = report.replace(
                            report.substringAfter("=".repeat(64)).substringBefore("1) INCIDENT LEDGER"),
                            "\n\n" + narrative + "\n\n"
                        )
                        usedAi = true
                    }
                } catch (_: Exception) { /* keep offline text */ }
            }
            _state.value = _state.value.copy(generating = false, report = report, usedAi = usedAi)
        }
    }
}
