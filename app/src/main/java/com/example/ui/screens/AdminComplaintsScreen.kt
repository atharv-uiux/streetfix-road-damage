package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterList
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
import com.example.data.model.RoadReport
import com.example.ui.components.EmptyReportsState
import com.example.ui.components.ReportCardItem
import com.example.ui.components.StreetFixBottomNav
import com.example.ui.components.StreetFixTopBar
import com.example.ui.navigation.AppScreen
import com.example.ui.theme.*
import com.example.ui.viewmodel.StreetFixViewModel

@Composable
fun AdminComplaintsScreen(viewModel: StreetFixViewModel) {
    val allReports by viewModel.allReports.collectAsState()
    val unreadNotifs by viewModel.unreadNotificationsCount.collectAsState()

    var statusFilter by remember { mutableStateOf("All") }
    var severityFilter by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }

    val filteredList = remember(allReports, statusFilter, severityFilter, searchQuery) {
        allReports.filter { report ->
            val matchesStatus = if (statusFilter == "All") true
            else report.status.equals(statusFilter, ignoreCase = true)

            val matchesSeverity = if (severityFilter == "All") true
            else report.severity.equals(severityFilter, ignoreCase = true)

            val matchesSearch = if (searchQuery.isBlank()) true
            else report.reportId.contains(searchQuery, ignoreCase = true) ||
                 report.category.contains(searchQuery, ignoreCase = true) ||
                 report.address.contains(searchQuery, ignoreCase = true) ||
                 report.userName.contains(searchQuery, ignoreCase = true)

            matchesStatus && matchesSeverity && matchesSearch
        }
    }

    Scaffold(
        topBar = {
            StreetFixTopBar(
                title = "Complaint Management",
                subtitle = "${allReports.size} municipal records",
                showBackButton = true,
                onBackClick = { viewModel.navigateTo(AppScreen.AdminDashboard) },
                currentRole = "admin",
                unreadNotifs = unreadNotifs,
                onNotificationClick = { viewModel.navigateTo(AppScreen.Notifications) },
                onRoleToggle = { viewModel.toggleRoleForTesting() }
            )
        },
        bottomBar = {
            StreetFixBottomNav(
                currentScreen = AppScreen.AdminComplaints,
                isAdmin = true,
                onNavigate = { viewModel.navigateTo(it) }
            )
        },
        containerColor = StreetBackground
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Search & Filter Header
            Surface(
                color = Color.White,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search complaints by ID, street, or reporter...", fontSize = 13.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = StreetTextSecondary) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_search_complaints")
                    )

                    Spacer(Modifier.height(10.dp))

                    // Status Filter
                    val statuses = listOf("All", "Reported", "In Progress", "Resolved")
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(statuses) { status ->
                            val isSelected = statusFilter == status
                            FilterChip(
                                selected = isSelected,
                                onClick = { statusFilter = status },
                                label = { Text(status, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = StreetGreenPrimary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    Spacer(Modifier.height(4.dp))

                    // Severity Filter
                    val severities = listOf("All", "High", "Medium", "Low")
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(severities) { sev ->
                            val isSelected = severityFilter == sev
                            val chipColor = when (sev) {
                                "High" -> StreetHighSeverity
                                "Medium" -> StreetMediumSeverity
                                "Low" -> StreetLowSeverity
                                else -> StreetGreenPrimary
                            }
                            FilterChip(
                                selected = isSelected,
                                onClick = { severityFilter = sev },
                                label = { Text(if (sev == "All") "All Severities" else "$sev Severity", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = chipColor,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }

            // Complaints List
            if (filteredList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No complaints matching filters.",
                        color = StreetTextSecondary,
                        fontSize = 14.sp
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredList, key = { it.reportId }) { report ->
                        AdminComplaintItemCard(
                            report = report,
                            onClick = { viewModel.navigateTo(AppScreen.AdminComplaintDetails(report.reportId)) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdminComplaintItemCard(
    report: RoadReport,
    onClick: () -> Unit
) {
    ReportCardItem(
        report = report,
        onClick = onClick
    )
}
