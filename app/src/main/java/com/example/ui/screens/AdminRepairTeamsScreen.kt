package com.example.ui.screens

import androidx.compose.foundation.background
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
import com.example.data.model.RepairTeam
import com.example.ui.components.StreetFixBottomNav
import com.example.ui.components.StreetFixTopBar
import com.example.ui.navigation.AppScreen
import com.example.ui.theme.*
import com.example.ui.viewmodel.StreetFixViewModel

@Composable
fun AdminRepairTeamsScreen(viewModel: StreetFixViewModel) {
    val teams by viewModel.repairTeams.collectAsState()
    val unreadNotifs by viewModel.unreadNotificationsCount.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var newTeamName by remember { mutableStateOf("") }
    var newTeamPhone by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            StreetFixTopBar(
                title = "Repair Teams",
                subtitle = "${teams.size} municipal units registered",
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
                currentScreen = AppScreen.AdminRepairTeams,
                isAdmin = true,
                onNavigate = { viewModel.navigateTo(it) }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = StreetGreenPrimary,
                contentColor = Color.White,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Add Repair Unit", fontWeight = FontWeight.Bold) },
                modifier = Modifier.testTag("fab_add_team")
            )
        },
        containerColor = StreetBackground
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(teams, key = { it.teamId }) { team ->
                RepairTeamCard(team = team)
            }
        }

        // Add Team Dialog
        if (showAddDialog) {
            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                title = { Text("Register Repair Unit", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = newTeamName,
                            onValueChange = { newTeamName = it },
                            label = { Text("Unit / Team Name") },
                            placeholder = { Text("e.g. Metro Asphalt Crew #4") },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp)
                        )
                        OutlinedTextField(
                            value = newTeamPhone,
                            onValueChange = { newTeamPhone = it },
                            label = { Text("Contact Dispatch Number") },
                            placeholder = { Text("e.g. +1 (555) 012-3456") },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (newTeamName.isNotBlank()) {
                                viewModel.addNewRepairTeam(newTeamName, newTeamPhone)
                                newTeamName = ""
                                newTeamPhone = ""
                                showAddDialog = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = StreetGreenPrimary)
                    ) {
                        Text("Add Team", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
fun RepairTeamCard(team: RepairTeam) {
    val statusColor = when (team.status.lowercase()) {
        "available" -> StreetLowSeverity
        "on site" -> StreetWarning
        else -> StreetHighSeverity
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(StreetGreenContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Engineering,
                    contentDescription = null,
                    tint = StreetGreenPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = team.teamName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = StreetTextPrimary
                )
                Text(
                    text = "ID: ${team.teamId} • Contact: ${team.contactNumber}",
                    fontSize = 12.sp,
                    color = StreetTextSecondary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${team.assignedReports} active assigned complaints",
                    fontSize = 11.sp,
                    color = StreetSecondary,
                    fontWeight = FontWeight.Medium
                )
            }

            Surface(
                color = statusColor.copy(alpha = 0.15f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = team.status,
                    color = statusColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}
