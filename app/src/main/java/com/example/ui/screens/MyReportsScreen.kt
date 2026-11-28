package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.EmptyReportsState
import com.example.ui.components.ReportCardItem
import com.example.ui.components.StreetFixBottomNav
import com.example.ui.components.StreetFixTopBar
import com.example.ui.navigation.AppScreen
import com.example.ui.theme.*
import com.example.ui.viewmodel.StreetFixViewModel

@Composable
fun MyReportsScreen(viewModel: StreetFixViewModel) {
    val myReports by viewModel.myReports.collectAsState()
    val unreadNotifs by viewModel.unreadNotificationsCount.collectAsState()
    val currentUser by viewModel.currentUserAccount.collectAsState()

    var selectedStatusFilter by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }

    val filteredReports = remember(myReports, selectedStatusFilter, searchQuery) {
        myReports.filter { report ->
            val matchesStatus = if (selectedStatusFilter == "All") true
            else report.status.equals(selectedStatusFilter, ignoreCase = true)

            val matchesSearch = if (searchQuery.isBlank()) true
            else report.reportId.contains(searchQuery, ignoreCase = true) ||
                 report.category.contains(searchQuery, ignoreCase = true) ||
                 report.address.contains(searchQuery, ignoreCase = true)

            matchesStatus && matchesSearch
        }
    }

    Scaffold(
        topBar = {
            StreetFixTopBar(
                title = "My Reports",
                subtitle = "${myReports.size} total submissions",
                showBackButton = false,
                currentRole = currentUser?.role ?: "user",
                unreadNotifs = unreadNotifs,
                onNotificationClick = { viewModel.navigateTo(AppScreen.Notifications) },
                onRoleToggle = { viewModel.toggleRoleForTesting() }
            )
        },
        bottomBar = {
            StreetFixBottomNav(
                currentScreen = AppScreen.MyReports,
                isAdmin = false,
                onNavigate = { viewModel.navigateTo(it) }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.startNewReport() },
                containerColor = StreetGreenPrimary,
                contentColor = Color.White,
                modifier = Modifier.testTag("fab_new_report_from_list")
            ) {
                Icon(Icons.Default.Add, contentDescription = "New Report")
            }
        },
        containerColor = StreetBackground
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Search Bar
            Surface(
                color = Color.White,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search by ID, category, or street...", fontSize = 13.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = StreetTextSecondary) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_reports_input")
                    )

                    Spacer(Modifier.height(12.dp))

                    // Status Filter Tabs
                    val filters = listOf("All", "Reported", "In Progress", "Resolved")
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(filters) { filter ->
                            val isSelected = selectedStatusFilter == filter
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedStatusFilter = filter },
                                label = { Text(filter, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = StreetGreenPrimary,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier.testTag("filter_chip_$filter")
                            )
                        }
                    }
                }
            }

            // Reports List
            if (filteredReports.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyReportsState(onStartReport = { viewModel.startNewReport() })
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredReports, key = { it.reportId }) { report ->
                        ReportCardItem(
                            report = report,
                            onClick = { viewModel.navigateTo(AppScreen.ReportDetails(report.reportId)) }
                        )
                    }
                }
            }
        }
    }
}
