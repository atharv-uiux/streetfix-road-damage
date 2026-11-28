package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserAccount
import com.example.ui.components.StreetFixBottomNav
import com.example.ui.components.StreetFixTopBar
import com.example.ui.navigation.AppScreen
import com.example.ui.theme.*
import com.example.ui.viewmodel.StreetFixViewModel

@Composable
fun AdminUsersScreen(viewModel: StreetFixViewModel) {
    val unreadNotifs by viewModel.unreadNotificationsCount.collectAsState()

    // Sample registered users list
    val usersList = listOf(
        UserAccount("uid_1", "Alex Morgan", "alex.morgan@citymail.com", "+1 (555) 234-1122", "user"),
        UserAccount("uid_2", "Sarah Connor", "s.connor@sky.net", "+1 (555) 987-6543", "user"),
        UserAccount("uid_3", "David Kim", "dkim@techcorp.io", "+1 (555) 456-7890", "user"),
        UserAccount("uid_4", "Elena Rostova", "elena.r@community.org", "+1 (555) 321-7654", "user"),
        UserAccount("uid_admin", "Admin Supervisor", "admin@streetfix.gov", "+1 (555) 100-2000", "admin")
    )

    Scaffold(
        topBar = {
            StreetFixTopBar(
                title = "User Management",
                subtitle = "${usersList.size} registered accounts",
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
                currentScreen = AppScreen.AdminUsers,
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
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(usersList) { user ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(if (user.isAdmin) StreetGreenContainer else Color(0xFFE8F0FE)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (user.isAdmin) Icons.Default.AdminPanelSettings else Icons.Default.Person,
                                contentDescription = null,
                                tint = if (user.isAdmin) StreetGreenPrimary else Color(0xFF1967D2),
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Spacer(Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = user.fullName,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = StreetTextPrimary
                            )
                            Text(
                                text = user.email,
                                fontSize = 12.sp,
                                color = StreetTextSecondary
                            )
                            Text(
                                text = "Phone: ${user.phone}",
                                fontSize = 11.sp,
                                color = StreetTextSecondary
                            )
                        }

                        Surface(
                            color = if (user.isAdmin) StreetGreenContainer else Color(0xFFF1F3F4),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = if (user.isAdmin) "ADMIN" else "CITIZEN",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (user.isAdmin) StreetGreenPrimary else StreetTextSecondary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
