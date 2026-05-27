package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.SkyAccentNeon
import com.example.ui.theme.SkyMidnightNavy

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: SkylineViewModel by viewModels {
                    SkylineViewModel.Factory(application)
                }

                var currentTab by remember { mutableStateOf("dashboard") }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = SkyMidnightNavy,
                    bottomBar = {
                        NavigationBar(
                            modifier = Modifier.testTag("cockpit_bottom_nav"),
                            containerColor = SkyMidnightNavy,
                            tonalElevation = 8.dp
                        ) {
                            // 1. Dashboard Tab
                            NavigationBarItem(
                                selected = currentTab == "dashboard",
                                onClick = { currentTab = "dashboard" },
                                label = { Text("Dashboard", style = MaterialTheme.typography.labelSmall) },
                                icon = {
                                    Icon(
                                        imageVector = if (currentTab == "dashboard") Icons.Default.Dashboard else Icons.Outlined.Dashboard,
                                        contentDescription = "Dashboard",
                                        modifier = Modifier.size(24.dp)
                                    )
                                },
                                modifier = Modifier.testTag("nav_dashboard"),
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = SkyAccentNeon,
                                    selectedTextColor = SkyAccentNeon,
                                    unselectedIconColor = Color(0xFF64748B),
                                    unselectedTextColor = Color(0xFF64748B),
                                    indicatorColor = Color(0xFF1E3A8A)
                                )
                            )

                            // 2. Boarding Wallet Tab
                            NavigationBarItem(
                                selected = currentTab == "wallet",
                                onClick = { currentTab = "wallet" },
                                label = { Text("Wallet", style = MaterialTheme.typography.labelSmall) },
                                icon = {
                                    Icon(
                                        imageVector = if (currentTab == "wallet") Icons.Default.QrCodeScanner else Icons.Outlined.QrCodeScanner,
                                        contentDescription = "Wallet",
                                        modifier = Modifier.size(24.dp)
                                    )
                                },
                                modifier = Modifier.testTag("nav_wallet"),
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = SkyAccentNeon,
                                    selectedTextColor = SkyAccentNeon,
                                    unselectedIconColor = Color(0xFF64748B),
                                    unselectedTextColor = Color(0xFF64748B),
                                    indicatorColor = Color(0xFF1E3A8A)
                                )
                            )

                            // 3. Baggage Tracker Tab
                            NavigationBarItem(
                                selected = currentTab == "baggage",
                                onClick = { currentTab = "baggage" },
                                label = { Text("Baggage", style = MaterialTheme.typography.labelSmall) },
                                icon = {
                                    Icon(
                                        imageVector = if (currentTab == "baggage") Icons.Default.CardTravel else Icons.Outlined.CardTravel,
                                        contentDescription = "Baggage",
                                        modifier = Modifier.size(24.dp)
                                    )
                                },
                                modifier = Modifier.testTag("nav_baggage"),
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = SkyAccentNeon,
                                    selectedTextColor = SkyAccentNeon,
                                    unselectedIconColor = Color(0xFF64748B),
                                    unselectedTextColor = Color(0xFF64748B),
                                    indicatorColor = Color(0xFF1E3A8A)
                                )
                            )

                            // 4. Interactive Map Tab
                            NavigationBarItem(
                                selected = currentTab == "map",
                                onClick = { currentTab = "map" },
                                label = { Text("Terminal", style = MaterialTheme.typography.labelSmall) },
                                icon = {
                                    Icon(
                                        imageVector = if (currentTab == "map") Icons.Default.Map else Icons.Outlined.Map,
                                        contentDescription = "Terminal Map",
                                        modifier = Modifier.size(24.dp)
                                    )
                                },
                                modifier = Modifier.testTag("nav_map"),
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = SkyAccentNeon,
                                    selectedTextColor = SkyAccentNeon,
                                    unselectedIconColor = Color(0xFF64748B),
                                    unselectedTextColor = Color(0xFF64748B),
                                    indicatorColor = Color(0xFF1E3A8A)
                                )
                            )

                            // 5. Disruption Recovery Tab
                            NavigationBarItem(
                                selected = currentTab == "disruptions",
                                onClick = { currentTab = "disruptions" },
                                label = { Text("Recovery", style = MaterialTheme.typography.labelSmall) },
                                icon = {
                                    Icon(
                                        imageVector = if (currentTab == "disruptions") Icons.Default.ErrorOutline else Icons.Outlined.ErrorOutline,
                                        contentDescription = "Recovery Hub",
                                        modifier = Modifier.size(24.dp)
                                    )
                                },
                                modifier = Modifier.testTag("nav_recovery"),
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = SkyAccentNeon,
                                    selectedTextColor = SkyAccentNeon,
                                    unselectedIconColor = Color(0xFF64748B),
                                    unselectedTextColor = Color(0xFF64748B),
                                    indicatorColor = Color(0xFF1E3A8A)
                                )
                            )
                        }
                    }
                ) { innerPadding ->
                    when (currentTab) {
                        "dashboard" -> DashboardScreen(
                            viewModel = viewModel,
                            onNavigateToWallet = { currentTab = "wallet" },
                            modifier = Modifier.padding(innerPadding)
                        )
                        "wallet" -> WalletScreen(
                            viewModel = viewModel,
                            modifier = Modifier.padding(innerPadding)
                        )
                        "baggage" -> BaggageScreen(
                            viewModel = viewModel,
                            modifier = Modifier.padding(innerPadding)
                        )
                        "map" -> MapScreen(
                            viewModel = viewModel,
                            modifier = Modifier.padding(innerPadding)
                        )
                        "disruptions" -> DisruptionScreen(
                            viewModel = viewModel,
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }
        }
    }
}
