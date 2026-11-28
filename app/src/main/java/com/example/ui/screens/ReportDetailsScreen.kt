package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.components.SeverityBadge
import com.example.ui.components.StatusBadge
import com.example.ui.components.StreetFixTopBar
import com.example.ui.theme.*
import com.example.ui.viewmodel.StreetFixViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ReportDetailsScreen(
    reportId: String,
    viewModel: StreetFixViewModel
) {
    val allReports by viewModel.allReports.collectAsState()
    val report = allReports.find { it.reportId == reportId }

    val dateFormat = SimpleDateFormat("MMM dd, yyyy 'at' hh:mm a", Locale.getDefault())

    Scaffold(
        topBar = {
            StreetFixTopBar(
                title = "Report #$reportId",
                subtitle = report?.category ?: "Road Complaint",
                showBackButton = true,
                onBackClick = { viewModel.navigateBack() },
                showRoleSwitch = false
            )
        },
        containerColor = StreetBackground
    ) { paddingValues ->
        if (report == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text("Report details not found or loading...")
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Photo Preview Card
                if (report.photoUrl.isNotBlank()) {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                    ) {
                        AsyncImage(
                            model = report.photoUrl,
                            contentDescription = "Report Photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                // Status Timeline Card
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Repair Status Timeline",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = StreetTextPrimary
                            )
                            StatusBadge(status = report.status)
                        }

                        Spacer(Modifier.height(18.dp))

                        // Timeline Steps: Reported -> In Progress -> Resolved
                        TimelineStep(
                            title = "Report Submitted",
                            subtitle = "Logged by Citizen (${dateFormat.format(Date(report.createdAt))})",
                            isCompleted = true,
                            isCurrent = report.status == "Reported",
                            isLast = false
                        )

                        TimelineStep(
                            title = "Dispatch & In Progress",
                            subtitle = if (report.assignedTeamName.isNotBlank())
                                "Assigned to ${report.assignedTeamName}"
                            else "Awaiting road inspection team assignment",
                            isCompleted = report.status == "In Progress" || report.status == "Resolved",
                            isCurrent = report.status == "In Progress",
                            isLast = false
                        )

                        TimelineStep(
                            title = "Damage Resolved",
                            subtitle = if (report.status == "Resolved")
                                "Repairs completed and certified by municipal inspector."
                            else "Pending final patch inspection.",
                            isCompleted = report.status == "Resolved",
                            isCurrent = report.status == "Resolved",
                            isLast = true
                        )
                    }
                }

                // Damage Details Card
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = report.category,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = StreetTextPrimary
                            )
                            SeverityBadge(severity = report.severity)
                        }

                        Spacer(Modifier.height(12.dp))

                        Text(
                            text = report.description,
                            fontSize = 14.sp,
                            color = StreetTextPrimary,
                            lineHeight = 20.sp
                        )

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = StreetSurfaceVariant)

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Place, contentDescription = null, tint = StreetSecondary, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = report.address,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = StreetTextPrimary
                                )
                                Text(
                                    text = "GPS: %.4f, %.4f".format(report.latitude, report.longitude),
                                    fontSize = 11.sp,
                                    color = StreetTextSecondary
                                )
                            }
                        }
                    }
                }

                // Dispatch & Repair Team Card
                if (report.assignedTeamName.isNotBlank() || report.adminNotes.isNotBlank()) {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = StreetGreenContainer.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Engineering, contentDescription = null, tint = StreetGreenPrimary)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Municipal Repair Dispatch",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = StreetTextPrimary
                                )
                            }

                            if (report.assignedTeamName.isNotBlank()) {
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "Assigned Team: ${report.assignedTeamName}",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = StreetGreenPrimary
                                )
                            }

                            if (report.adminNotes.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Admin Note: \"${report.adminNotes}\"",
                                    fontSize = 12.sp,
                                    color = StreetTextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TimelineStep(
    title: String,
    subtitle: String,
    isCompleted: Boolean,
    isCurrent: Boolean,
    isLast: Boolean
) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(
                        if (isCompleted) StreetGreenPrimary
                        else if (isCurrent) StreetWarning
                        else Color(0xFFE0E0E0)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isCompleted) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                } else if (isCurrent) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                    )
                }
            }

            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(36.dp)
                        .background(if (isCompleted) StreetGreenPrimary else Color(0xFFE0E0E0))
                )
            }
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.padding(bottom = if (isLast) 0.dp else 16.dp)) {
            Text(
                text = title,
                fontWeight = if (isCurrent || isCompleted) FontWeight.Bold else FontWeight.Normal,
                fontSize = 14.sp,
                color = if (isCompleted || isCurrent) StreetTextPrimary else StreetTextSecondary
            )
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = StreetTextSecondary
            )
        }
    }
}
