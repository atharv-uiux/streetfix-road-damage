package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.RoadReport
import com.example.ui.navigation.AppScreen
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StatusBadge(status: String, modifier: Modifier = Modifier) {
    val (bgColor, textColor, icon) = when (status.lowercase()) {
        "resolved" -> Triple(Color(0xFFD8F3DC), Color(0xFF1B5E20), Icons.Default.CheckCircle)
        "in progress" -> Triple(Color(0xFFFFE8D6), Color(0xFFC85A17), Icons.Default.Engineering)
        else -> Triple(Color(0xFFE8F0FE), Color(0xFF1967D2), Icons.Default.Schedule)
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = status,
                tint = textColor,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = status,
                color = textColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun SeverityBadge(severity: String, modifier: Modifier = Modifier) {
    val (bgColor, textColor) = when (severity.lowercase()) {
        "high" -> Pair(Color(0xFFFFEBEE), StreetHighSeverity)
        "medium" -> Pair(Color(0xFFFFF3E0), StreetMediumSeverity)
        else -> Pair(Color(0xFFE8F5E9), StreetLowSeverity)
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
    ) {
        Text(
            text = "$severity Severity",
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StreetFixTopBar(
    title: String,
    subtitle: String? = null,
    showBackButton: Boolean = false,
    onBackClick: () -> Unit = {},
    showRoleSwitch: Boolean = true,
    currentRole: String = "user",
    unreadNotifs: Int = 0,
    onNotificationClick: () -> Unit = {},
    onRoleToggle: () -> Unit = {}
) {
    TopAppBar(
        title = {
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    )
                }
            }
        },
        navigationIcon = {
            if (showBackButton) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.testTag("top_bar_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .padding(start = 12.dp, end = 4.dp)
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Construction,
                        contentDescription = "StreetFix",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        },
        actions = {
            if (showRoleSwitch) {
                // Interactive role badge allowing instant testing between User and Admin
                OutlinedButton(
                    onClick = onRoleToggle,
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.White.copy(alpha = 0.2f),
                        contentColor = Color.White
                    ),
                    border = ButtonDefaults.outlinedButtonBorder.copy(
                        brush = Brush.horizontalGradient(listOf(Color.White, Color.White))
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .height(32.dp)
                        .testTag("role_switch_button")
                ) {
                    Icon(
                        imageVector = if (currentRole == "admin") Icons.Default.AdminPanelSettings else Icons.Default.Person,
                        contentDescription = "Switch Role",
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (currentRole == "admin") "Admin View" else "Citizen View",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Notification button
            IconButton(
                onClick = onNotificationClick,
                modifier = Modifier.testTag("top_bar_notifications")
            ) {
                BadgedBox(
                    badge = {
                        if (unreadNotifs > 0) {
                            Badge(
                                containerColor = StreetWarning,
                                contentColor = Color.White
                            ) {
                                Text("$unreadNotifs")
                            }
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "Notifications",
                        tint = Color.White
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = StreetGreenPrimary,
            titleContentColor = Color.White,
            actionIconContentColor = Color.White
        )
    )
}

@Composable
fun StreetFixBottomNav(
    currentScreen: AppScreen,
    isAdmin: Boolean,
    onNavigate: (AppScreen) -> Unit
) {
    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 8.dp,
        modifier = Modifier.testTag("bottom_nav_bar")
    ) {
        if (!isAdmin) {
            NavigationBarItem(
                selected = currentScreen is AppScreen.UserHome,
                onClick = { onNavigate(AppScreen.UserHome) },
                icon = {
                    Icon(
                        imageVector = if (currentScreen is AppScreen.UserHome) Icons.Filled.Home else Icons.Outlined.Home,
                        contentDescription = "Home"
                    )
                },
                label = { Text("Home", fontSize = 11.sp) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = StreetGreenPrimary,
                    selectedTextColor = StreetGreenPrimary,
                    indicatorColor = StreetGreenContainer
                )
            )
            NavigationBarItem(
                selected = currentScreen is AppScreen.CreateReport,
                onClick = { onNavigate(AppScreen.CreateReport) },
                icon = {
                    Icon(
                        imageVector = Icons.Filled.AddCircle,
                        contentDescription = "Report",
                        tint = StreetGreenPrimary,
                        modifier = Modifier.size(28.dp)
                    )
                },
                label = { Text("Report", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = StreetGreenPrimary,
                    selectedTextColor = StreetGreenPrimary,
                    indicatorColor = StreetGreenContainer
                )
            )
            NavigationBarItem(
                selected = currentScreen is AppScreen.MyReports,
                onClick = { onNavigate(AppScreen.MyReports) },
                icon = {
                    Icon(
                        imageVector = if (currentScreen is AppScreen.MyReports) Icons.Filled.Assignment else Icons.Outlined.Assignment,
                        contentDescription = "My Reports"
                    )
                },
                label = { Text("My Reports", fontSize = 11.sp) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = StreetGreenPrimary,
                    selectedTextColor = StreetGreenPrimary,
                    indicatorColor = StreetGreenContainer
                )
            )
            NavigationBarItem(
                selected = currentScreen is AppScreen.UserProfile,
                onClick = { onNavigate(AppScreen.UserProfile) },
                icon = {
                    Icon(
                        imageVector = if (currentScreen is AppScreen.UserProfile) Icons.Filled.Person else Icons.Outlined.Person,
                        contentDescription = "Profile"
                    )
                },
                label = { Text("Profile", fontSize = 11.sp) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = StreetGreenPrimary,
                    selectedTextColor = StreetGreenPrimary,
                    indicatorColor = StreetGreenContainer
                )
            )
        } else {
            // Admin Navigation
            NavigationBarItem(
                selected = currentScreen is AppScreen.AdminDashboard,
                onClick = { onNavigate(AppScreen.AdminDashboard) },
                icon = {
                    Icon(
                        imageVector = if (currentScreen is AppScreen.AdminDashboard) Icons.Filled.Dashboard else Icons.Outlined.Dashboard,
                        contentDescription = "Dashboard"
                    )
                },
                label = { Text("Dashboard", fontSize = 11.sp) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = StreetGreenPrimary,
                    selectedTextColor = StreetGreenPrimary,
                    indicatorColor = StreetGreenContainer
                )
            )
            NavigationBarItem(
                selected = currentScreen is AppScreen.AdminComplaints,
                onClick = { onNavigate(AppScreen.AdminComplaints) },
                icon = {
                    Icon(
                        imageVector = if (currentScreen is AppScreen.AdminComplaints) Icons.Filled.ListAlt else Icons.Outlined.ListAlt,
                        contentDescription = "Complaints"
                    )
                },
                label = { Text("Complaints", fontSize = 11.sp) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = StreetGreenPrimary,
                    selectedTextColor = StreetGreenPrimary,
                    indicatorColor = StreetGreenContainer
                )
            )
            NavigationBarItem(
                selected = currentScreen is AppScreen.AdminMapView,
                onClick = { onNavigate(AppScreen.AdminMapView) },
                icon = {
                    Icon(
                        imageVector = if (currentScreen is AppScreen.AdminMapView) Icons.Filled.Map else Icons.Outlined.Map,
                        contentDescription = "Map View"
                    )
                },
                label = { Text("Map View", fontSize = 11.sp) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = StreetGreenPrimary,
                    selectedTextColor = StreetGreenPrimary,
                    indicatorColor = StreetGreenContainer
                )
            )
            NavigationBarItem(
                selected = currentScreen is AppScreen.AdminRepairTeams,
                onClick = { onNavigate(AppScreen.AdminRepairTeams) },
                icon = {
                    Icon(
                        imageVector = if (currentScreen is AppScreen.AdminRepairTeams) Icons.Filled.Handyman else Icons.Outlined.Handyman,
                        contentDescription = "Teams"
                    )
                },
                label = { Text("Teams", fontSize = 11.sp) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = StreetGreenPrimary,
                    selectedTextColor = StreetGreenPrimary,
                    indicatorColor = StreetGreenContainer
                )
            )
            NavigationBarItem(
                selected = currentScreen is AppScreen.AdminUsers,
                onClick = { onNavigate(AppScreen.AdminUsers) },
                icon = {
                    Icon(
                        imageVector = if (currentScreen is AppScreen.AdminUsers) Icons.Filled.People else Icons.Outlined.People,
                        contentDescription = "Users"
                    )
                },
                label = { Text("Users", fontSize = 11.sp) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = StreetGreenPrimary,
                    selectedTextColor = StreetGreenPrimary,
                    indicatorColor = StreetGreenContainer
                )
            )
        }
    }
}

// Custom High-Performance Vector Doughnut Chart for Severity Breakdown
@Composable
fun SeverityDoughnutChart(
    highCount: Int,
    mediumCount: Int,
    lowCount: Int,
    modifier: Modifier = Modifier
) {
    val total = (highCount + mediumCount + lowCount).coerceAtLeast(1).toFloat()
    val highAngle = (highCount / total) * 360f
    val medAngle = (mediumCount / total) * 360f
    val lowAngle = (lowCount / total) * 360f

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(160.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(140.dp)) {
                val strokeWidth = 32f
                val diameter = size.minDimension - strokeWidth
                val topLeft = Offset(strokeWidth / 2, strokeWidth / 2)
                val arcSize = Size(diameter, diameter)

                var currentStart = -90f

                // High Arc
                if (highCount > 0) {
                    drawArc(
                        color = StreetHighSeverity,
                        startAngle = currentStart,
                        sweepAngle = highAngle - 2f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    currentStart += highAngle
                }

                // Medium Arc
                if (mediumCount > 0) {
                    drawArc(
                        color = StreetMediumSeverity,
                        startAngle = currentStart,
                        sweepAngle = medAngle - 2f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    currentStart += medAngle
                }

                // Low Arc
                if (lowCount > 0) {
                    drawArc(
                        color = StreetLowSeverity,
                        startAngle = currentStart,
                        sweepAngle = lowAngle - 2f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${highCount + mediumCount + lowCount}",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = StreetTextPrimary
                    )
                )
                Text(
                    text = "Total Reports",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = StreetTextSecondary,
                        fontSize = 11.sp
                    )
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // Legend
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            LegendItem(color = StreetHighSeverity, label = "High", count = highCount)
            LegendItem(color = StreetMediumSeverity, label = "Medium", count = mediumCount)
            LegendItem(color = StreetLowSeverity, label = "Low", count = lowCount)
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String, count: Int) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = "$label: $count",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = StreetTextPrimary
        )
    }
}

// Custom Smooth Curved Line Chart for Weekly Report Trends
@Composable
fun ReportsLineChart(
    weeklyPoints: List<Float> = listOf(4f, 7f, 3f, 9f, 6f, 12f, 8f),
    days: List<String> = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"),
    modifier: Modifier = Modifier
) {
    val maxVal = (weeklyPoints.maxOrNull() ?: 10f).coerceAtLeast(1f)

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
                .padding(horizontal = 8.dp)
        ) {
            val width = size.width
            val height = size.height - 20f
            val spacing = width / (weeklyPoints.size - 1)

            // Draw horizontal subtle grid lines
            for (i in 0..3) {
                val y = height * (i / 3f)
                drawLine(
                    color = Color(0xFFE0E0E0),
                    start = Offset(0f, y),
                    end = Offset(width, y),
                    strokeWidth = 1f
                )
            }

            val path = Path()
            val fillPath = Path()

            val points = weeklyPoints.mapIndexed { index, value ->
                val x = index * spacing
                val y = height - (value / maxVal) * height
                Offset(x, y)
            }

            points.forEachIndexed { i, point ->
                if (i == 0) {
                    path.moveTo(point.x, point.y)
                    fillPath.moveTo(point.x, height)
                    fillPath.lineTo(point.x, point.y)
                } else {
                    val prev = points[i - 1]
                    val controlX1 = (prev.x + point.x) / 2
                    path.cubicTo(controlX1, prev.y, controlX1, point.y, point.x, point.y)
                    fillPath.cubicTo(controlX1, prev.y, controlX1, point.y, point.x, point.y)
                }
            }

            fillPath.lineTo(points.last().x, height)
            fillPath.close()

            // Fill gradient under curve
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        StreetGreenPrimary.copy(alpha = 0.35f),
                        StreetGreenPrimary.copy(alpha = 0.02f)
                    ),
                    startY = 0f,
                    endY = height
                )
            )

            // Draw main stroke curve
            drawPath(
                path = path,
                color = StreetGreenPrimary,
                style = Stroke(width = 6f, cap = StrokeCap.Round)
            )

            // Draw data point circles
            points.forEach { pt ->
                drawCircle(
                    color = Color.White,
                    radius = 7f,
                    center = pt
                )
                drawCircle(
                    color = StreetGreenPrimary,
                    radius = 4f,
                    center = pt
                )
            }
        }

        Spacer(Modifier.height(4.dp))

        // Days of week row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            days.forEach { day ->
                Text(
                    text = day,
                    fontSize = 11.sp,
                    color = StreetTextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun ReportCardItem(
    report: RoadReport,
    onClick: () -> Unit
) {
    val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    val dateString = dateFormat.format(Date(report.createdAt))

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("report_card_${report.reportId}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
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
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = StreetGreenPrimary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = report.category,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = StreetTextPrimary
                    )
                }

                StatusBadge(status = report.status)
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = report.description,
                fontSize = 13.sp,
                color = StreetTextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Place,
                    contentDescription = null,
                    tint = StreetSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = report.address,
                    fontSize = 12.sp,
                    color = StreetTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SeverityBadge(severity = report.severity)

                Text(
                    text = dateString,
                    fontSize = 11.sp,
                    color = StreetTextSecondary
                )
            }
        }
    }
}

@Composable
fun EmptyReportsState(onStartReport: () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.AddLocationAlt,
                contentDescription = null,
                tint = StreetSecondary,
                modifier = Modifier.size(48.dp)
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = "No Reports Filed Yet",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = StreetTextPrimary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Be the first to report road potholes, cracks, or broken street signs in your area.",
                fontSize = 12.sp,
                color = StreetTextSecondary,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onStartReport,
                colors = ButtonDefaults.buttonColors(containerColor = StreetGreenPrimary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Report Damage Now", fontWeight = FontWeight.Bold)
            }
        }
    }
}
