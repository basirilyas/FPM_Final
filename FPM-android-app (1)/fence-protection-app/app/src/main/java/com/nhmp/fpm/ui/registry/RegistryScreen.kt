package com.nhmp.fpm.ui.registry

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.nhmp.fpm.ServiceLocator
import com.nhmp.fpm.data.Constants
import com.nhmp.fpm.data.db.Incident
import com.nhmp.fpm.ui.fpmViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val rowFmt = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

/** Legal & Operational Registry (FPM.md §2B: Master Database). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistryScreen() {
    val vm: RegistryViewModel = fpmViewModel { RegistryViewModel(ServiceLocator.repository) }
    val incidents by vm.incidents.collectAsState()
    var showSheet by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showSheet = true },
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Log Incident") }
            )
        }
    ) { pad ->
        Column(Modifier.fillMaxSize().padding(pad).padding(horizontal = 20.dp)) {
            Text("Incident Registry", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(top = 12.dp))
            Text(
                "Master database · ${incidents.size} record(s)",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            if (incidents.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No incidents yet. Tap “Log Incident” to register the first loss.")
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 96.dp)
                ) {
                    items(incidents, key = { it.id }) { i ->
                        IncidentRow(i, onDelete = { vm.remove(i) })
                    }
                }
            }
        }
    }

    if (showSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            IncidentForm(onSave = { vm.add(it); showSheet = false })
        }
    }
}

@Composable
private fun IncidentRow(i: Incident, onDelete: () -> Unit) {
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(MaterialTheme.colorScheme.surface)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("KM ${i.kmSegment} (${i.direction}) · ${i.metersLost} m", style = MaterialTheme.typography.titleMedium)
                Text(
                    "${i.beat.substringBefore(" (")} · ${i.policeStation}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "${rowFmt.format(Date(i.date))} · FIR: ${if (i.firRegistered) "Registered" else "Pending"} · PPC ${Constants.ppcSections.joinToString("/")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (i.firRegistered) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                )
                if (i.notes.isNotBlank()) Text(i.notes, style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun IncidentForm(onSave: (Incident) -> Unit) {
    var km by remember { mutableStateOf("") }
    var meters by remember { mutableStateOf("") }
    var beat by remember { mutableStateOf(Constants.beats.first()) }
    var direction by remember { mutableStateOf("NB") }
    var station by remember { mutableStateOf(Constants.stations.first()) }
    var fir by remember { mutableStateOf(false) }
    var notes by remember { mutableStateOf("") }

    val valid = km.toDoubleOrNull()?.let { it in 0.0..50.0 } == true &&
        (meters.toIntOrNull() ?: 0) > 0

    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Log New Incident", style = MaterialTheme.typography.headlineSmall)

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = km, onValueChange = { km = it },
                modifier = Modifier.weight(1f),
                label = { Text("KM marker") }, placeholder = { Text("6.5") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )
            OutlinedTextField(
                value = meters, onValueChange = { meters = it },
                modifier = Modifier.weight(1f),
                label = { Text("Meters lost") }, placeholder = { Text("18") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
        }

        Text("Beat", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Constants.beats.take(3).forEach { b ->
                FilterChip(selected = beat == b, onClick = { beat = b }, label = { Text(b.substringBefore(" ")) })
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = beat == Constants.beats[3], onClick = { beat = Constants.beats[3] },
                label = { Text("Sector HQ (roving)") }
            )
        }

        Text("Direction", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Constants.directions.forEach { d ->
                FilterChip(
                    selected = direction == d, onClick = { direction = d },
                    label = { Text(if (d == "NB") "NB (Northbound)" else "SB (Southbound)") }
                )
            }
        }

        Text("Police Station jurisdiction", style = MaterialTheme.typography.labelLarge)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Constants.stations.chunked(3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { ps ->
                        FilterChip(selected = station == ps, onClick = { station = ps }, label = { Text(ps) })
                    }
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = fir, onCheckedChange = { fir = it })
            Text("FIR registered at $station (PPC ${Constants.ppcSections.joinToString("/")})")
        }

        OutlinedTextField(
            value = notes, onValueChange = { notes = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Case notes (optional)") },
            minLines = 2
        )

        Button(
            onClick = {
                onSave(
                    Incident(
                        kmSegment = km.toDoubleOrNull() ?: 0.0,
                        metersLost = meters.toIntOrNull() ?: 0,
                        beat = beat,
                        direction = direction,
                        policeStation = station,
                        date = System.currentTimeMillis(),
                        firRegistered = fir,
                        notes = notes.trim()
                    )
                )
            },
            enabled = valid,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Save to Registry") }
    }
}
