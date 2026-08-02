package com.nhmp.fpm.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nhmp.fpm.ServiceLocator
import com.nhmp.fpm.data.db.KmHotspot
import com.nhmp.fpm.ui.fpmViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val dateFmt = SimpleDateFormat("dd MMM", Locale.getDefault())

/** Strategic Intelligence Dashboard (FPM.md §2A). */
@Composable
fun DashboardScreen(onOpenStrategy: () -> Unit) {
    val vm: DashboardViewModel = fpmViewModel { DashboardViewModel(ServiceLocator.repository) }
    val s by vm.state.collectAsState()

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text("Intelligence Dashboard", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Swat Expressway (SEW) · Fence Protection",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // KPI grid (2 × 2)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            KpiCard("🧶", "${s.totalMeters} m", "Fence stolen (cum.)", Modifier.weight(1f), MaterialTheme.colorScheme.primaryContainer)
            KpiCard("🚔", "${s.firCount}", "Active FIRs", Modifier.weight(1f), MaterialTheme.colorScheme.errorContainer)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            KpiCard("📋", "${s.incidents.size}", "Incidents logged", Modifier.weight(1f), MaterialTheme.colorScheme.secondaryContainer)
            KpiCard("🎯", s.topHotspot?.let { "KM ${it.km}" } ?: "—", "Critical hotspot", Modifier.weight(1f), MaterialTheme.colorScheme.tertiaryContainer)
        }

        HotspotCard(s.hotspots)

        // AI Strategy Engine quick action
        Card(
            Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(MaterialTheme.colorScheme.primary)
        ) {
            Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("✨ Gemini AI Strategy Engine", style = MaterialTheme.typography.titleLarge, color = Color.White)
                Text(
                    "One-click analysis of the registry to recommend tactical patrol shifts for high-risk blind spots.",
                    style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.85f)
                )
                Button(
                    onClick = onOpenStrategy,
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = Color.White, contentColor = MaterialTheme.colorScheme.primary
                    )
                ) { Text("Run Strategic Deployment", fontWeight = FontWeight.Bold) }
            }
        }

        RecentIncidentsCard(s)
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun KpiCard(icon: String, value: String, label: String, modifier: Modifier, container: Color) {
    Card(modifier, colors = CardDefaults.cardColors(container)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(icon, fontSize = 22.sp)
            Text(value, style = MaterialTheme.typography.displaySmall)
            Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun HotspotCard(hotspots: List<KmHotspot>) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Risk Hotspots by KM", style = MaterialTheme.typography.titleLarge)
            if (hotspots.isEmpty()) {
                Text("No incidents logged yet — registry is clean.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                val maxMeters = hotspots.maxOf { it.totalMeters }.coerceAtLeast(1)
                hotspots.take(5).forEach { h ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("KM ${h.km}", Modifier.width(52.dp), style = MaterialTheme.typography.labelLarge)
                        Box(
                            Modifier.weight(1f).height(16.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Box(
                                Modifier.fillMaxWidth(fraction = (h.totalMeters / maxMeters.toFloat()).coerceIn(0.05f, 1f))
                                    .height(16.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(MaterialTheme.colorScheme.primary, Color(0xFF26C281))
                                        )
                                    )
                            )
                        }
                        Text("${h.totalMeters} m · ${h.cnt}", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun RecentIncidentsCard(s: DashboardUiState) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Recent Incidents", style = MaterialTheme.typography.titleLarge)
            if (s.recent.isEmpty()) {
                Text("Nothing logged yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            s.recent.forEach { i ->
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("KM ${i.kmSegment} ${i.direction} · ${i.metersLost} m stolen", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${i.beat.substringBefore(" (")} · ${i.policeStation} · ${dateFmt.format(Date(i.date))}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    AssistChip(
                        onClick = {},
                        label = { Text(if (i.firRegistered) "FIR" else "Pending") }
                    )
                }
            }
        }
    }
}
