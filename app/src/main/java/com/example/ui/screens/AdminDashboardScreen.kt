package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.RoadReport
import com.example.ui.components.*
import com.example.ui.navigation.AppScreen
import com.example.ui.theme.*
import com.example.ui.viewmodel.StreetFixViewModel

@Composable
fun AdminDashboardScreen(viewModel: StreetFixViewModel) {
    val allReports by viewModel.allReports.collectAsState()
    val teams by viewModel.repairTeams.collectAsState()
    val unreadNotifs by viewModel.unreadNotificationsCount.collectAsState()
    val currentUser by viewModel.currentUserAccount.collectAsState()

    val totalCount = allReports.size
    val reportedCount = allReports.count { it.status == "Reported" }
    val inProgressCount = allReports.count { it.status == "In Progress" }
    val resolvedCount = allReports.count { it.status == "Resolved" }

    val highCount = allReports.count { it.severity.equals("High", ignoreCase = true) }
    val mediumCount = allReports.count { it.severity.equals("Medium", ignoreCase = true) }
    val lowCount = allReports.count { it.severity.equals("Low", ignoreCase = true) }

    Scaffold(
        topBar = {
            StreetFixTopBar(
                title = "Admin Command Center",
                subtitle = "Municipal Road Management",
                showBackButton = false,
                currentRole = "admin",
                unreadNotifs = unreadNotifs,
                onNotificationClick = { viewModel.navigateTo(AppScreen.Notifications) },
                onRoleToggle = { viewModel.toggleRoleForTesting() }
            )
        },
        bottomBar = {
            StreetFixBottomNav(
                currentScreen = AppScreen.AdminDashboard,
                isAdmin = true,
                onNavigate = { viewModel.navigateTo(it) }
            )
        },
        containerColor = StreetBackground
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Admin Supervisor Banner
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = StreetGreenPrimary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        Spacer(Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Admin: ${currentUser?.fullName ?: "Supervisor"}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                            Text(
                                text = "Live municipal road damage analytics",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            )
                        }

                        Surface(
                            color = Color(0xFFA6F5B4),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "LIVE SYNC",
                                color = StreetGreenPrimary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            // Real-time Status KPI Grid
            item {
                Text(
                    text = "Reports Status Overview",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = StreetTextPrimary
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AdminKpiCard(
                        title = "Total",
                        count = totalCount,
                        color = StreetGreenPrimary,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.navigateTo(AppScreen.AdminComplaints) }
                    )
                    AdminKpiCard(
                        title = "Reported",
                        count = reportedCount,
                        color = Color(0xFF1967D2),
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.navigateTo(AppScreen.AdminComplaints) }
                    )
                    AdminKpiCard(
                        title = "In Progress",
                        count = inProgressCount,
                        color = StreetWarning,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.navigateTo(AppScreen.AdminComplaints) }
                    )
                    AdminKpiCard(
                        title = "Resolved",
                        count = resolvedCount,
                        color = StreetLowSeverity,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.navigateTo(AppScreen.AdminComplaints) }
                    )
                }
            }

            // Quick Actions Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionCard(
                        title = "Map View",
                        subtitle = "GIS Coordinates",
                        icon = Icons.Default.Map,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.navigateTo(AppScreen.AdminMapView) }
                    )
                    QuickActionCard(
                        title = "Repair Teams",
                        subtitle = "${teams.size} Units Active",
                        icon = Icons.Default.Handyman,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.navigateTo(AppScreen.AdminRepairTeams) }
                    )
                }
            }

            // Severity Doughnut Chart Card
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Reports by Severity",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = StreetTextPrimary
                            )
                            Surface(
                                color = StreetSurfaceVariant,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "Real-time",
                                    fontSize = 11.sp,
                                    color = StreetTextSecondary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        SeverityDoughnutChart(
                            highCount = highCount,
                            mediumCount = mediumCount,
                            lowCount = lowCount
                        )
                    }
                }
            }

            // Weekly Trend Line Chart Card
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Weekly Damage Inflow Trend",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = StreetTextPrimary
                        )
                        Text(
                            text = "Daily reports filed across city municipal sectors",
                            fontSize = 12.sp,
                            color = StreetTextSecondary
                        )

                        Spacer(Modifier.height(14.dp))

                        ReportsLineChart(
                            weeklyPoints = listOf(3f, 6f, 4f, 8f, 5f, 11f, 7f)
                        )
                    }
                }
            }

            // Recent Complaints List Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Incoming Complaints",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = StreetTextPrimary
                    )

                    TextButton(onClick = { viewModel.navigateTo(AppScreen.AdminComplaints) }) {
                        Text("View All", color = StreetGreenPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }

            items(allReports.take(4), key = { it.reportId }) { report ->
                ReportCardItem(
                    report = report,
                    onClick = { viewModel.navigateTo(AppScreen.AdminComplaintDetails(report.reportId)) }
                )
            }
        }
    }
}

@Composable
fun AdminKpiCard(
    title: String,
    count: Int,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier.clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "$count",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = color
                )
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = StreetTextSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                )
            )
        }
    }
}

@Composable
fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier.clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(StreetGreenContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = StreetGreenPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = StreetTextPrimary
                )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = StreetTextSecondary
                )
            }
        }
    }
}
