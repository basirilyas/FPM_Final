package com.nhmp.fpm.ui.murasla

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.nhmp.fpm.ServiceLocator
import com.nhmp.fpm.data.Constants
import com.nhmp.fpm.ui.fpmViewModel
import com.nhmp.fpm.ui.shareText
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val pickFmt = SimpleDateFormat("dd MMM", Locale.getDefault())

/** ✨ AI Murasla Drafter (FPM.md §2B). */
@Composable
fun MuraslaScreen() {
    val vm: MuraslaViewModel = fpmViewModel {
        MuraslaViewModel(ServiceLocator.repository, ServiceLocator.authStore, ServiceLocator.gemini)
    }
    val incidents by vm.incidents.collectAsState()
    val s by vm.state.collectAsState()
    val ctx = LocalContext.current
    val clipboard = LocalClipboardManager.current

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text("AI Murasla Drafter", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Formal FIR applications for local SHOs · PPC ${Constants.ppcSections.joinToString("/")}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Incident picker
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Select incident", style = MaterialTheme.typography.titleMedium)
                if (incidents.isEmpty()) {
                    Text("Registry is empty — log an incident first.", color = MaterialTheme.colorScheme.error)
                } else {
                    var expanded by remember { mutableStateOf(false) }
                    val current = s.selected ?: incidents.first()
                    Box {
                        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                "KM ${current.kmSegment} ${current.direction} · ${current.metersLost} m · ${current.policeStation}",
                                modifier = Modifier.weight(1f)
                            )
                            Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                        }
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            incidents.forEach { i ->
                                DropdownMenuItem(
                                    text = { Text("KM ${i.kmSegment} ${i.direction} · ${i.metersLost} m · ${i.policeStation} · ${pickFmt.format(Date(i.date))}") },
                                    onClick = { vm.select(i); expanded = false }
                                )
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Constants.ppcSections.forEach { AssistChip(onClick = {}, label = { Text("PPC $it") }) }
                    }
                }
            }
        }

        Button(
            onClick = vm::generate,
            enabled = incidents.isNotEmpty() && !s.generating,
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) { Text(if (s.aiEnabled) "✨ Draft Murasla (Gemini 2.5 Flash)" else "Draft Murasla (offline template)") }

        if (!s.aiEnabled) {
            Text(
                "No Gemini API key configured — using the built-in legal template. Add GEMINI_API_KEY in gradle.properties to enable AI drafting.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (s.generating) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                LinearProgressIndicator(Modifier.fillMaxWidth())
                Text("Drafting legal application…", style = MaterialTheme.typography.bodySmall)
            }
        }

        s.result?.let { r ->
            OutlinedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Murasla", style = MaterialTheme.typography.titleLarge)
                        AssistChip(onClick = {}, label = { Text(if (r.usedAi) "Gemini AI" else "Offline template") })
                    }
                    SelectionContainer { Text(r.text, style = MaterialTheme.typography.bodyMedium) }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = { clipboard.setText(AnnotatedString(r.text)) }) { Text("Copy") }
                        OutlinedButton(onClick = { ctx.shareText("Murasla · ${s.selected?.policeStation ?: ""}", r.text) }) { Text("Share") }
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}
