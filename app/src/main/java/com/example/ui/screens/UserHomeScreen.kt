package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.RoadReport
import com.example.ui.components.*
import com.example.ui.navigation.AppScreen
import com.example.ui.theme.*
import com.example.ui.viewmodel.StreetFixViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun UserHomeScreen(
    viewModel: StreetFixViewModel
) {
    val currentUser by viewModel.currentUserAccount.collectAsState()
    val myReports by viewModel.myReports.collectAsState()
    val unreadNotifs by viewModel.unreadNotificationsCount.collectAsState()

    val totalCount = myReports.size
    val activeCount = myReports.count { it.status != "Resolved" }
    val resolvedCount = myReports.count { it.status == "Resolved" }

    Scaffold(
        topBar = {
            StreetFixTopBar(
                title = "StreetFix",
                subtitle = "Report, Track, Fixed",
                showBackButton = false,
                currentRole = currentUser?.role ?: "user",
                unreadNotifs = unreadNotifs,
                onNotificationClick = { viewModel.navigateTo(AppScreen.Notifications) },
                onRoleToggle = { viewModel.toggleRoleForTesting() }
            )
        },
        bottomBar = {
            StreetFixBottomNav(
                currentScreen = AppScreen.UserHome,
                isAdmin = false,
                onNavigate = { viewModel.navigateTo(it) }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { viewModel.startNewReport() },
                containerColor = StreetGreenPrimary,
                contentColor = Color.White,
                icon = { Icon(Icons.Default.AddLocationAlt, contentDescription = null) },
                text = { Text("Report Damage", fontWeight = FontWeight.Bold) },
                modifier = Modifier.testTag("fab_report_damage")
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
            // Welcome Greeting Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(StreetGreenContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "User",
                            tint = StreetGreenPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Spacer(Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Hello, ${currentUser?.fullName ?: "Citizen"} 👋",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = StreetTextPrimary
                            )
                        )
                        Text(
                            text = "Keep your streets safe and clean",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = StreetTextSecondary
                            )
                        )
                    }
                }
            }

            // Hero Road Damage Banner Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.startNewReport() }
                        .testTag("hero_report_banner")
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.road_repair_hero_1793729669333),
                                contentDescription = "Road repair banner",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.5f))
                                        )
                                    )
                            )
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = StreetGreenPrimary,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "LIVE REPORTING",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Spotted Road Damage?",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = StreetTextPrimary
                                )
                                Text(
                                    text = "Capture a photo, pick GPS location & report to municipal repair.",
                                    fontSize = 12.sp,
                                    color = StreetTextSecondary
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Button(
                                onClick = { viewModel.startNewReport() },
                                colors = ButtonDefaults.buttonColors(containerColor = StreetGreenPrimary),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text("Report", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }

            // Quick Stats Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(
                        title = "My Reports",
                        count = totalCount,
                        color = StreetGreenPrimary,
                        icon = Icons.Default.Assignment,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.navigateTo(AppScreen.MyReports) }
                    )
                    StatCard(
                        title = "In Progress",
                        count = activeCount,
                        color = StreetWarning,
                        icon = Icons.Default.Engineering,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.navigateTo(AppScreen.MyReports) }
                    )
                    StatCard(
                        title = "Fixed",
                        count = resolvedCount,
                        color = StreetSecondary,
                        icon = Icons.Default.CheckCircle,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.navigateTo(AppScreen.MyReports) }
                    )
                }
            }

            // Recent Complaints Section Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Road Reports",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = StreetTextPrimary
                        )
                    )

                    TextButton(
                        onClick = { viewModel.navigateTo(AppScreen.MyReports) },
                        modifier = Modifier.testTag("see_all_reports_button")
                    ) {
                        Text(
                            text = "See All",
                            color = StreetGreenPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = StreetGreenPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Recent Reports List
            if (myReports.isEmpty()) {
                item {
                    EmptyReportsState(onStartReport = { viewModel.startNewReport() })
                }
            } else {
                items(myReports.take(4)) { report ->
                    ReportCardItem(
                        report = report,
                        onClick = { viewModel.navigateTo(AppScreen.ReportDetails(report.reportId)) }
                    )
                }
            }
        }
    }
}

@Composable
fun StatCard(
    title: String,
    count: Int,
    color: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier.clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = "$count",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = StreetTextPrimary
                )
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = StreetTextSecondary,
                    fontSize = 11.sp
                )
            )
        }
    }
}
