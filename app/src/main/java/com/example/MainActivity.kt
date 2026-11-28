package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.data.repository.AuthRepository
import com.example.data.repository.NotificationRepository
import com.example.data.repository.RepairTeamRepository
import com.example.data.repository.ReportRepository
import com.example.ui.navigation.AppScreen
import com.example.ui.screens.*
import com.example.ui.theme.StreetBackground
import com.example.ui.theme.StreetFixTheme
import com.example.ui.viewmodel.StreetFixViewModel
import com.example.ui.viewmodel.StreetFixViewModelFactory

class MainActivity : ComponentActivity() {

    private val viewModel: StreetFixViewModel by viewModels {
        val authRepo = AuthRepository(applicationContext)
        val reportRepo = ReportRepository(applicationContext)
        val teamRepo = RepairTeamRepository(applicationContext)
        val notifRepo = NotificationRepository(applicationContext)
        StreetFixViewModelFactory(applicationContext, authRepo, reportRepo, teamRepo, notifRepo)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            StreetFixTheme {
                val currentScreen by viewModel.currentScreen.collectAsState()

                // Hardware / gesture back button handler
                BackHandler(enabled = currentScreen !is AppScreen.Splash && currentScreen !is AppScreen.UserHome && currentScreen !is AppScreen.AdminDashboard) {
                    val handled = viewModel.navigateBack()
                    if (!handled) {
                        finish()
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = StreetBackground
                ) {
                    Crossfade(
                        targetState = currentScreen,
                        label = "screen_crossfade"
                    ) { screen ->
                        when (screen) {
                            is AppScreen.Splash -> {
                                SplashScreen(
                                    onSplashFinished = { viewModel.completeSplash() }
                                )
                            }
                            is AppScreen.Auth -> {
                                AuthScreen(viewModel = viewModel)
                            }
                            is AppScreen.UserHome -> {
                                UserHomeScreen(viewModel = viewModel)
                            }
                            is AppScreen.CreateReport -> {
                                CreateReportScreen(viewModel = viewModel)
                            }
                            is AppScreen.MyReports -> {
                                MyReportsScreen(viewModel = viewModel)
                            }
                            is AppScreen.ReportDetails -> {
                                ReportDetailsScreen(
                                    reportId = screen.reportId,
                                    viewModel = viewModel
                                )
                            }
                            is AppScreen.Notifications -> {
                                NotificationsScreen(viewModel = viewModel)
                            }
                            is AppScreen.UserProfile -> {
                                UserProfileScreen(viewModel = viewModel)
                            }
                            is AppScreen.AdminDashboard -> {
                                AdminDashboardScreen(viewModel = viewModel)
                            }
                            is AppScreen.AdminComplaints -> {
                                AdminComplaintsScreen(viewModel = viewModel)
                            }
                            is AppScreen.AdminComplaintDetails -> {
                                AdminComplaintDetailsScreen(
                                    reportId = screen.reportId,
                                    viewModel = viewModel
                                )
                            }
                            is AppScreen.AdminMapView -> {
                                AdminMapViewScreen(viewModel = viewModel)
                            }
                            is AppScreen.AdminRepairTeams -> {
                                AdminRepairTeamsScreen(viewModel = viewModel)
                            }
                            is AppScreen.AdminUsers -> {
                                AdminUsersScreen(viewModel = viewModel)
                            }
                            is AppScreen.AdminSettings -> {
                                AdminDashboardScreen(viewModel = viewModel)
                            }
                        }
                    }
                }
            }
        }
    }
}
