package com.nhmp.fpm.ui.nav

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Summarize
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.nhmp.fpm.R
import com.nhmp.fpm.ServiceLocator
import com.nhmp.fpm.ui.auth.AuthScreen
import com.nhmp.fpm.ui.dashboard.DashboardScreen
import com.nhmp.fpm.ui.murasla.MuraslaScreen
import com.nhmp.fpm.ui.registry.RegistryScreen
import com.nhmp.fpm.ui.report.ReportScreen
import com.nhmp.fpm.ui.strategy.StrategyScreen
import kotlinx.coroutines.launch

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab("dashboard", "Dashboard", Icons.Filled.Dashboard),
    Tab("registry", "Registry", Icons.Filled.Assessment),
    Tab("murasla", "Murasla", Icons.Filled.Description),
    Tab("strategy", "Strategy", Icons.Filled.AutoAwesome),
    Tab("report", "Report", Icons.Filled.Summarize)
)

/** Root composable: gates the app on local officer authentication (FPM.md §3). */
@Composable
fun FpmRoot() {
    val session by ServiceLocator.authStore.session.collectAsState(initial = null)

    when (val s = session) {
        null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        else -> if (s.onboarded && s.loggedIn) {
            MainScaffold(officerId = s.officerId ?: "FPO")
        } else {
            AuthScreen()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainScaffold(officerId: String) {
    val nav = rememberNavController()
    val backStackEntry by nav.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("FPM · NHMP SEW", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    Image(
                        painter = painterResource(R.drawable.nhmp_crest),
                        contentDescription = "NHMP",
                        modifier = Modifier.padding(start = 12.dp).size(30.dp)
                    )
                },
                actions = {
                    SuggestionChip(
                        onClick = {},
                        label = { Text(officerId) },
                        border = AssistChipDefaults.assistChipBorder(true)
                    )
                    IconButton(onClick = { scope.launch { ServiceLocator.authStore.logout() } }) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Sign out")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        bottomBar = {
            NavigationBar {
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = currentRoute == tab.route,
                        onClick = {
                            nav.navigate(tab.route) {
                                popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = nav,
            startDestination = "dashboard",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("dashboard") { DashboardScreen(onOpenStrategy = { nav.navigate("strategy") }) }
            composable("registry") { RegistryScreen() }
            composable("murasla") { MuraslaScreen() }
            composable("strategy") { StrategyScreen() }
            composable("report") { ReportScreen() }
        }
    }
}
