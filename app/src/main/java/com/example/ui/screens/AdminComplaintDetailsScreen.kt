package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.RepairTeam
import com.example.ui.components.SeverityBadge
import com.example.ui.components.StatusBadge
import com.example.ui.components.StreetFixTopBar
import com.example.ui.theme.*
import com.example.ui.viewmodel.StreetFixViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AdminComplaintDetailsScreen(
    reportId: String,
    viewModel: StreetFixViewModel
) {
    val allReports by viewModel.allReports.collectAsState()
    val teams by viewModel.repairTeams.collectAsState()
    val report = allReports.find { it.reportId == reportId }

    var adminNotes by remember(report?.adminNotes) { mutableStateOf(report?.adminNotes ?: "") }
    var showAssignDialog by remember { mutableStateOf(false) }
    var snackbarMessage by remember { mutableStateOf<String?>(null) }

    val dateFormat = SimpleDateFormat("MMM dd, yyyy 'at' hh:mm a", Locale.getDefault())

    Scaffold(
        topBar = {
            StreetFixTopBar(
                title = "Review Complaint",
                subtitle = "ID: #$reportId",
                showBackButton = true,
                onBackClick = { viewModel.navigateBack() },
                showRoleSwitch = false
            )
        },
        containerColor = StreetBackground
    ) { paddingValues ->
        if (report == null) {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                Text("Complaint record not found.")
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
                // Snackbar feedback
                if (snackbarMessage != null) {
                    Snackbar(
                        containerColor = StreetGreenPrimary,
                        contentColor = Color.White,
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        Text(snackbarMessage ?: "")
                    }
                }

                // Photo preview
                if (report.photoUrl.isNotBlank()) {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                    ) {
                        AsyncImage(
                            model = report.photoUrl,
                            contentDescription = "Complaint Photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                // Status & Severity Header Card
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
                            StatusBadge(status = report.status)
                        }

                        Spacer(Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SeverityBadge(severity = report.severity)
                            Text(
                                text = dateFormat.format(Date(report.createdAt)),
                                fontSize = 11.sp,
                                color = StreetTextSecondary
                            )
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = StreetSurfaceVariant)

                        Text(
                            text = report.description,
                            fontSize = 14.sp,
                            color = StreetTextPrimary,
                            lineHeight = 20.sp
                        )

                        Spacer(Modifier.height(10.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Place, contentDescription = null, tint = StreetSecondary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(text = report.address, fontSize = 13.sp, color = StreetTextPrimary)
                        }

                        Text(
                            text = "GPS Coordinates: %.5f, %.5f".format(report.latitude, report.longitude),
                            fontSize = 11.sp,
                            color = StreetTextSecondary,
                            modifier = Modifier.padding(start = 24.dp, top = 2.dp)
                        )
                    }
                }

                // Reporter Information Card
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = StreetGreenPrimary)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Citizen Reporter",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = StreetTextPrimary
                            )
                        }

                        Spacer(Modifier.height(8.dp))

                        Text("Name: ${report.userName}", fontSize = 13.sp, color = StreetTextPrimary)
                        Text("Email: ${report.userEmail}", fontSize = 13.sp, color = StreetTextSecondary)
                        Text("User ID: ${report.userId}", fontSize = 11.sp, color = StreetTextSecondary.copy(alpha = 0.8f))
                    }
                }

                // Assigned Repair Team Card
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
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Handyman, contentDescription = null, tint = StreetGreenPrimary)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Repair Crew Assignment",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = StreetTextPrimary
                                )
                            }

                            Button(
                                onClick = { showAssignDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = StreetGreenContainer),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text("Assign Team", color = StreetGreenPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        if (report.assignedTeamName.isNotBlank()) {
                            Text(
                                text = "Active Unit: ${report.assignedTeamName}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = StreetGreenPrimary
                            )
                        } else {
                            Text(
                                text = "No team currently assigned. Dispatch team below.",
                                fontSize = 12.sp,
                                color = StreetTextSecondary
                            )
                        }

                        Spacer(Modifier.height(10.dp))

                        OutlinedTextField(
                            value = adminNotes,
                            onValueChange = { adminNotes = it },
                            label = { Text("Supervisor Dispatch Notes") },
                            placeholder = { Text("e.g. Dispatched asphalt roller and traffic crew...") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Administrative Status Actions
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Update Complaint Status",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = StreetTextPrimary
                        )
                        Spacer(Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    viewModel.updateComplaintStatus(reportId, "Reported", notes = adminNotes)
                                    snackbarMessage = "Status reset to Reported."
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1967D2)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Reported", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = {
                                    viewModel.updateComplaintStatus(reportId, "In Progress", notes = adminNotes)
                                    snackbarMessage = "Status updated to In Progress."
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = StreetWarning),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("In Progress", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = {
                                    viewModel.updateComplaintStatus(reportId, "Resolved", notes = adminNotes)
                                    snackbarMessage = "Complaint marked as Resolved!"
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = StreetLowSeverity),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Resolved", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Team Assignment Dialog
        if (showAssignDialog) {
            AlertDialog(
                onDismissRequest = { showAssignDialog = false },
                title = { Text("Assign Repair Unit", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        teams.forEach { team ->
                            Card(
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(containerColor = StreetBackground),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.updateComplaintStatus(
                                            reportId = reportId,
                                            newStatus = "In Progress",
                                            team = team,
                                            notes = adminNotes
                                        )
                                        showAssignDialog = false
                                        snackbarMessage = "Assigned to ${team.teamName}!"
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Engineering, contentDescription = null, tint = StreetGreenPrimary)
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(team.teamName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text("${team.status} • ${team.contactNumber}", fontSize = 11.sp, color = StreetTextSecondary)
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showAssignDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}
