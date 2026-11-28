package com.example.ui.navigation

sealed class AppScreen {
    object Splash : AppScreen()
    object Auth : AppScreen()
    object UserHome : AppScreen()
    object CreateReport : AppScreen()
    object MyReports : AppScreen()
    data class ReportDetails(val reportId: String) : AppScreen()
    object Notifications : AppScreen()
    object UserProfile : AppScreen()

    // Admin Screens
    object AdminDashboard : AppScreen()
    object AdminComplaints : AppScreen()
    data class AdminComplaintDetails(val reportId: String) : AppScreen()
    object AdminMapView : AppScreen()
    object AdminRepairTeams : AppScreen()
    object AdminUsers : AppScreen()
    object AdminSettings : AppScreen()
}
