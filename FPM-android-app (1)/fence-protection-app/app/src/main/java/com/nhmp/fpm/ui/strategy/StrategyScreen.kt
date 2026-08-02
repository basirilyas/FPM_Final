package com.nhmp.fpm.ui.strategy

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.nhmp.fpm.ServiceLocator
import com.nhmp.fpm.ui.fpmViewModel
import com.nhmp.fpm.ui.shareText

/** Gemini AI Strategy Engine screen (FPM.md §2A). */
@Composable
fun StrategyScreen() {
    val vm: StrategyViewModel = fpmViewModel { StrategyViewModel(ServiceLocator.repository, ServiceLocator.gemini) }
    val s by vm.uiState.collectAsState()
    val ctx = LocalContext.current
    val clipboard = LocalClipboardManager.current

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text("Strategy Engine", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Deployment optimization before the next shift (FPM.md §3)",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(MaterialTheme.colorScheme.secondaryContainer)) {
            Row(
                Modifier.fillMaxWidth().padding(20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("${s.totalMeters} m lost · ${s.firCount} FIRs", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Top zone: ${s.hotspots.firstOrNull()?.let { "KM ${it.km}" } ?: "—"}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(if (s.aiEnabled) "✨ Gemini" else "🧠 Offline", style = MaterialTheme.typography.titleMedium)
            }
        }

        Button(
            onClick = vm::generateDeploymentPlan,
            enabled = !s.generating,
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) { Text("Run Strategic Deployment Analysis") }

        if (s.generating) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                LinearProgressIndicator(Modifier.fillMaxWidth())
                Text(
                    if (s.aiEnabled) "Gemini is reviewing the registry…" else "Ranking blind spots from registry…",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        s.plan?.let { plan ->
            OutlinedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Deployment Plan", style = MaterialTheme.typography.titleLarge)
                        AssistChip(onClick = {}, label = { Text(if (s.usedAi) "Gemini AI" else "Heuristic") })
                    }
                    SelectionContainer { Text(plan, style = MaterialTheme.typography.bodyMedium) }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = { clipboard.setText(AnnotatedString(plan)) }) { Text("Copy") }
                        OutlinedButton(onClick = { ctx.shareText("SEW Strategic Deployment Plan", plan) }) { Text("Share") }
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}
