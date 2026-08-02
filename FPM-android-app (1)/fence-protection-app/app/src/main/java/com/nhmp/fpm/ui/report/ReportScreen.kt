package com.nhmp.fpm.ui.report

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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.nhmp.fpm.ServiceLocator
import com.nhmp.fpm.pdf.PdfExporter
import com.nhmp.fpm.ui.fpmViewModel
import com.nhmp.fpm.ui.shareText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Digital Reporting (FPM.md §2B): official, print-ready Sector Reports. */
@Composable
fun ReportScreen() {
    val vm: ReportViewModel = fpmViewModel {
        ReportViewModel(ServiceLocator.repository, ServiceLocator.authStore, ServiceLocator.gemini)
    }
    val s by vm.uiState.collectAsState()
    val ctx = LocalContext.current
    val clipboard = LocalClipboardManager.current

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text("Sector Report", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Print-ready document for the Sector Commander",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Button(
            onClick = vm::generate,
            enabled = !s.generating,
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) { Text("Generate Sector Report") }

        if (s.generating) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                LinearProgressIndicator(Modifier.fillMaxWidth())
                Text("Compiling registry into official report…", style = MaterialTheme.typography.bodySmall)
            }
        }

        s.report?.let { report ->
            OutlinedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Official Document", style = MaterialTheme.typography.titleLarge)
                        AssistChip(onClick = {}, label = { Text(if (s.usedAi) "AI-polished" else "Standard") })
                    }
                    SelectionContainer {
                        Text(report, style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = {
                            CoroutineScope(Dispatchers.IO).launch {
                                val file = PdfExporter.toPdf(ctx, "NHMP · SEW Sector Report", report)
                                withContext(Dispatchers.Main) { PdfExporter.sharePdf(ctx, file) }
                            }
                        }) { Text("📄 Export PDF") }
                        OutlinedButton(onClick = { ctx.shareText("SEW Sector Report", report) }) { Text("Share") }
                        OutlinedButton(onClick = { clipboard.setText(AnnotatedString(report)) }) { Text("Copy") }
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}
