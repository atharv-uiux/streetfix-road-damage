package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.RoadReport
import com.example.ui.components.SeverityBadge
import com.example.ui.components.StatusBadge
import com.example.ui.components.StreetFixBottomNav
import com.example.ui.components.StreetFixTopBar
import com.example.ui.navigation.AppScreen
import com.example.ui.theme.*
import com.example.ui.viewmodel.StreetFixViewModel

@Composable
fun AdminMapViewScreen(viewModel: StreetFixViewModel) {
    val allReports by viewModel.allReports.collectAsState()
    val unreadNotifs by viewModel.unreadNotificationsCount.collectAsState()

    var selectedCategoryFilter by remember { mutableStateOf("All") }
    var selectedReport by remember { mutableStateOf<RoadReport?>(null) }

    val filteredReports = remember(allReports, selectedCategoryFilter) {
        if (selectedCategoryFilter == "All") allReports
        else allReports.filter { it.category.equals(selectedCategoryFilter, ignoreCase = true) }
    }

    // Default select first report if available
    LaunchedEffect(filteredReports) {
        if (selectedReport == null && filteredReports.isNotEmpty()) {
            selectedReport = filteredReports.first()
        }
    }

    Scaffold(
        topBar = {
            StreetFixTopBar(
                title = "GIS Damage Map",
                subtitle = "${filteredReports.size} pinned locations",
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
                currentScreen = AppScreen.AdminMapView,
                isAdmin = true,
                onNavigate = { viewModel.navigateTo(it) }
            )
        },
        containerColor = StreetBackground
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Interactive Map Canvas Area
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFE5ECE5))
            ) {
                // Vector Map Grid
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Grid street networks
                    for (i in 1..8) {
                        val y = h * (i / 9f)
                        drawLine(Color(0xFFD0DDD0), Offset(0f, y), Offset(w, y), strokeWidth = 10f)
                        drawLine(Color.White, Offset(0f, y), Offset(w, y), strokeWidth = 2f)
                    }
                    for (i in 1..6) {
                        val x = w * (i / 7f)
                        drawLine(Color(0xFFD0DDD0), Offset(x, 0f), Offset(x, h), strokeWidth = 10f)
                        drawLine(Color.White, Offset(x, 0f), Offset(x, h), strokeWidth = 2f)
                    }

                    // Diagonal major arterial boulevard
                    drawLine(Color(0xFFC4D6C4), Offset(0f, h * 0.75f), Offset(w, h * 0.15f), strokeWidth = 16f)
                    drawLine(Color.White, Offset(0f, h * 0.75f), Offset(w, h * 0.15f), strokeWidth = 3f)
                }

                // Map Markers Placed by GPS Coordinates
                // Compute visual bounding box offsets
                filteredReports.forEachIndexed { index, report ->
                    // Map lat/long to normalized canvas x,y
                    val normX = ((report.longitude + 122.45) / 0.08).coerceIn(0.1, 0.9).toFloat()
                    val normY = (1.0 - ((report.latitude - 37.74) / 0.08)).coerceIn(0.15, 0.75).toFloat()

                    val markerColor = when (report.severity.lowercase()) {
                        "high" -> StreetHighSeverity
                        "medium" -> StreetMediumSeverity
                        else -> StreetLowSeverity
                    }

                    val isSelected = selectedReport?.reportId == report.reportId

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(
                                start = (normX * 320).dp,
                                top = (normY * 460).dp
                            )
                    ) {
                        Surface(
                            color = markerColor,
                            shape = CircleShape,
                            shadowElevation = if (isSelected) 8.dp else 4.dp,
                            modifier = Modifier
                                .size(if (isSelected) 40.dp else 32.dp)
                                .border(
                                    width = if (isSelected) 3.dp else 2.dp,
                                    color = Color.White,
                                    shape = CircleShape
                                )
                                .clickable { selectedReport = report }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = when (report.category.lowercase()) {
                                        "pothole" -> Icons.Default.Warning
                                        "road crack" -> Icons.Default.LinearScale
                                        "drainage / flooding" -> Icons.Default.WaterDrop
                                        "broken sign" -> Icons.Default.Signpost
                                        else -> Icons.Default.Place
                                    },
                                    contentDescription = report.category,
                                    tint = Color.White,
                                    modifier = Modifier.size(if (isSelected) 22.dp else 16.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Top Filter Bar (Overlaid on Map)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White.copy(alpha = 0.95f),
                    shadowElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Severity Map Legend",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = StreetTextPrimary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                LegendDot(color = StreetHighSeverity, text = "High")
                                LegendDot(color = StreetMediumSeverity, text = "Medium")
                                LegendDot(color = StreetLowSeverity, text = "Low")
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        val categories = listOf("All", "Pothole", "Road Crack", "Drainage / Flooding", "Broken Sign")
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(categories) { cat ->
                                val isSelected = selectedCategoryFilter == cat
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { selectedCategoryFilter = cat },
                                    label = { Text(cat, fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = StreetGreenPrimary,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Selected Report Details Card (Bottom Sheet Card Overlaid on Map)
            selectedReport?.let { report ->
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp)
                        .fillMaxWidth()
                        .clickable { viewModel.navigateTo(AppScreen.AdminComplaintDetails(report.reportId)) }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    color = StreetGreenContainer,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "#${report.reportId}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = StreetGreenPrimary,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = report.category,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = StreetTextPrimary
                                )
                            }

                            StatusBadge(status = report.status)
                        }

                        Spacer(Modifier.height(6.dp))

                        Text(
                            text = report.description,
                            fontSize = 12.sp,
                            color = StreetTextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(Modifier.height(8.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Place, contentDescription = null, tint = StreetSecondary, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "${report.address} (%.4f, %.4f)".format(report.latitude, report.longitude),
                                fontSize = 11.sp,
                                color = StreetTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SeverityBadge(severity = report.severity)

                            Button(
                                onClick = { viewModel.navigateTo(AppScreen.AdminComplaintDetails(report.reportId)) },
                                colors = ButtonDefaults.buttonColors(containerColor = StreetGreenPrimary),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Open Complaint Details", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(3.dp))
        Text(text = text, fontSize = 10.sp, color = StreetTextSecondary)
    }
}
