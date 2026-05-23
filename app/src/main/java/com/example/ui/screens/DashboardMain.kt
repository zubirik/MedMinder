package com.example.ui.screens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.example.viewmodel.MedicalViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardMain(
    viewModel: MedicalViewModel,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    val tabTitles = listOf("Meds Schedule", "Blood Sugar", "Vitals & Effects", "Calendar Sync")

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = tabTitles[selectedTab],
                        style = MaterialTheme.typography.titleLarge,
                        fontFamily = MaterialTheme.typography.titleLarge.fontFamily
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                modifier = Modifier.testTag("app_top_bar")
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier.testTag("bottom_nav_bar")
            ) {
                // 1. Medications Tab
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    label = { Text("Meds") },
                    icon = {
                        Icon(
                            imageVector = if (selectedTab == 0) Icons.Default.MedicalServices else Icons.Outlined.MedicalServices,
                            contentDescription = "Medications Schedule"
                        )
                    },
                    modifier = Modifier.testTag("nav_meds_tab")
                )

                // 2. Blood Sugar Tab
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    label = { Text("Glucose") },
                    icon = {
                        Icon(
                            imageVector = if (selectedTab == 1) Icons.Default.WaterDrop else Icons.Outlined.WaterDrop,
                            contentDescription = "Blood Sugar Tracker"
                        )
                    },
                    modifier = Modifier.testTag("nav_glucose_tab")
                )

                // 3. Vitals & Side Effects
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    label = { Text("Health Logs") },
                    icon = {
                        Icon(
                            imageVector = if (selectedTab == 2) Icons.Default.Favorite else Icons.Outlined.Favorite,
                            contentDescription = "Health Vitals and Side Effects"
                        )
                    },
                    modifier = Modifier.testTag("nav_vitals_tab")
                )

                // 4. Digital Calendar Integration Dashboard
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    label = { Text("Calendar") },
                    icon = {
                        Icon(
                            imageVector = if (selectedTab == 3) Icons.Default.CalendarMonth else Icons.Outlined.CalendarMonth,
                            contentDescription = "Google Calendar Sync status"
                        )
                    },
                    modifier = Modifier.testTag("nav_calendar_tab")
                )
            }
        }
    ) { innerPadding ->
        val tabModifier = Modifier.padding(innerPadding)
        when (selectedTab) {
            0 -> MedicationTab(viewModel = viewModel, modifier = tabModifier)
            1 -> BloodSugarTab(viewModel = viewModel, modifier = tabModifier)
            2 -> VitalsTab(viewModel = viewModel, modifier = tabModifier)
            3 -> CalendarTab(viewModel = viewModel, modifier = tabModifier)
        }
    }
}
