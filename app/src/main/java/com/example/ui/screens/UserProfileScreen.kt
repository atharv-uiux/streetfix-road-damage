package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.StreetFixBottomNav
import com.example.ui.components.StreetFixTopBar
import com.example.ui.navigation.AppScreen
import com.example.ui.theme.*
import com.example.ui.viewmodel.StreetFixViewModel

@Composable
fun UserProfileScreen(viewModel: StreetFixViewModel) {
    val user by viewModel.currentUserAccount.collectAsState()
    val myReports by viewModel.myReports.collectAsState()
    val unreadNotifs by viewModel.unreadNotificationsCount.collectAsState()

    var showAboutDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            StreetFixTopBar(
                title = "User Profile",
                showBackButton = false,
                currentRole = user?.role ?: "user",
                unreadNotifs = unreadNotifs,
                onNotificationClick = { viewModel.navigateTo(AppScreen.Notifications) },
                onRoleToggle = {
                    viewModel.navigateTo(AppScreen.Auth)
                }
            )
        },
        bottomBar = {
            StreetFixBottomNav(
                currentScreen = AppScreen.UserProfile,
                isAdmin = false,
                onNavigate = { viewModel.navigateTo(it) }
            )
        },
        containerColor = StreetBackground
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Profile Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(StreetGreenContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Profile Photo",
                            tint = StreetGreenPrimary,
                            modifier = Modifier.size(48.dp)
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    Text(
                        text = user?.fullName ?: "Citizen User",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = StreetTextPrimary
                        )
                    )

                    Text(
                        text = user?.email ?: "citizen@streetfix.org",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = StreetTextSecondary
                        )
                    )

                    Spacer(Modifier.height(6.dp))

                    Surface(
                        color = StreetGreenContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (user?.isAdmin == true) "System Administrator" else "Verified Citizen Reporter",
                            color = StreetGreenPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    HorizontalDivider(color = StreetSurfaceVariant)

                    Spacer(Modifier.height(12.dp))

                    // Counter stats
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${myReports.size}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = StreetTextPrimary
                            )
                            Text("Reports", fontSize = 11.sp, color = StreetTextSecondary)
                        }

                        VerticalDivider(modifier = Modifier.height(30.dp), color = StreetSurfaceVariant)

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${myReports.count { it.status == "Resolved" }}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = StreetGreenPrimary
                            )
                            Text("Fixed", fontSize = 11.sp, color = StreetTextSecondary)
                        }

                        VerticalDivider(modifier = Modifier.height(30.dp), color = StreetSurfaceVariant)

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${myReports.count { it.status == "In Progress" }}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = StreetWarning
                            )
                            Text("In Progress", fontSize = 11.sp, color = StreetTextSecondary)
                        }
                    }
                }
            }

            // Quick Role Switch Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = StreetGreenContainer.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AdminPanelSettings,
                        contentDescription = null,
                        tint = StreetGreenPrimary,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Admin Panel Switcher",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = StreetTextPrimary
                        )
                        Text(
                            text = "Toggle to municipal supervisor dashboard to view and manage all reports.",
                            fontSize = 11.sp,
                            color = StreetTextSecondary
                        )
                    }
                    Button(
                        onClick = {
                            viewModel.navigateTo(AppScreen.Auth)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StreetGreenPrimary
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(
                            horizontal = 10.dp,
                            vertical = 6.dp
                        )
                    ) {
                        Text(
                            "Open Admin",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Options List
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    ProfileOptionItem(
                        icon = Icons.Outlined.Assignment,
                        title = "My Reports Archive",
                        onClick = { viewModel.navigateTo(AppScreen.MyReports) }
                    )
                    HorizontalDivider(color = StreetSurfaceVariant)
                    ProfileOptionItem(
                        icon = Icons.Outlined.HelpOutline,
                        title = "Help & Support",
                        onClick = { showHelpDialog = true }
                    )
                    HorizontalDivider(color = StreetSurfaceVariant)
                    ProfileOptionItem(
                        icon = Icons.Outlined.Info,
                        title = "About StreetFix",
                        onClick = { showAboutDialog = true }
                    )
                    HorizontalDivider(color = StreetSurfaceVariant)
                    ProfileOptionItem(
                        icon = Icons.Outlined.ExitToApp,
                        title = "Logout",
                        textColor = MaterialTheme.colorScheme.error,
                        onClick = { viewModel.logout() }
                    )
                }
            }
        }

        // Help Dialog
        if (showHelpDialog) {
            AlertDialog(
                onDismissRequest = { showHelpDialog = false },
                title = { Text("Help & Support", fontWeight = FontWeight.Bold) },
                text = {
                    Text(
                        "How to report road damage:\n" +
                        "1. Tap 'Report Road Damage' from the Home screen.\n" +
                        "2. Take a photo or upload from gallery.\n" +
                        "3. Verify detected GPS coordinates and address.\n" +
                        "4. Select damage category (Pothole, Crack, Drainage, etc.) and severity.\n" +
                        "5. Submit report. Live status updates will be delivered in real-time.\n\n" +
                        "Emergency civic dispatch: dial 311 or contact municipal road services."
                    )
                },
                confirmButton = {
                    TextButton(onClick = { showHelpDialog = false }) {
                        Text("Got it", fontWeight = FontWeight.Bold, color = StreetGreenPrimary)
                    }
                }
            )
        }

        // About Dialog
        if (showAboutDialog) {
            AlertDialog(
                onDismissRequest = { showAboutDialog = false },
                title = { Text("About StreetFix", fontWeight = FontWeight.Bold) },
                text = {
                    Text(
                        "StreetFix – Report, Track, Fixed\n" +
                        "Version 1.0\n\n" +
                        "StreetFix is a next-generation civic infrastructure reporting and road management system designed to empower citizens and municipal road maintenance crews to quickly detect, document, and resolve road hazards."
                    )
                },
                confirmButton = {
                    TextButton(onClick = { showAboutDialog = false }) {
                        Text("Close", fontWeight = FontWeight.Bold, color = StreetGreenPrimary)
                    }
                }
            )
        }
    }
}

@Composable
fun ProfileOptionItem(
    icon: ImageVector,
    title: String,
    textColor: Color = StreetTextPrimary,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (textColor != StreetTextPrimary) textColor else StreetSecondary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(14.dp))
        Text(
            text = title,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = textColor,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = StreetTextSecondary,
            modifier = Modifier.size(20.dp)
        )
    }
}
