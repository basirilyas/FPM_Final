package com.nhmp.fpm.ui.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nhmp.fpm.R
import com.nhmp.fpm.ServiceLocator
import com.nhmp.fpm.ui.fpmViewModel

/** Officer authentication — local, per-device (FPM.md §3). */
@Composable
fun AuthScreen() {
    val vm: AuthViewModel = fpmViewModel { AuthViewModel(ServiceLocator.authStore) }
    val s by vm.state.collectAsState()

    Box(
        Modifier.fillMaxSize().statusBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Card(
            Modifier.fillMaxWidth().padding(28.dp),
            colors = CardDefaults.cardColors(MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(
                Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Official NHMP crest
                Image(
                    painter = painterResource(R.drawable.nhmp_crest),
                    contentDescription = "National Highways & Motorway Police",
                    modifier = Modifier.size(96.dp)
                )
                Text("Fence Protection Model", style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
                Text(
                    "NHMP · Swat Expressway (SEW)\nIntelligence-Led Protection Registry",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = s.officerId,
                    onValueChange = vm::onIdChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Officer ID") },
                    placeholder = { Text("SEW-0123") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = s.passcode,
                    onValueChange = vm::onPassChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Passcode") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
                )

                s.error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                Button(
                    onClick = { vm.submit(isRegister = !s.hasAccount) },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    enabled = !s.busy
                ) {
                    if (s.busy) {
                        CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                    } else {
                        Text(if (s.hasAccount) "Sign In" else "Create Officer Account")
                    }
                }
                Row {
                    Text(
                        if (s.hasAccount) "Credentials are stored only on this device"
                        else "First launch: set your Officer ID & Passcode",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(2.dp))
            }
        }
    }
}
