package com.example.data.model

import com.google.firebase.Timestamp

data class UserAccount(
    val uid: String = "",
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val role: String = "user", // "user" or "admin"
    val profileImage: String = "",
    val createdAt: Long = System.currentTimeMillis()
) {
    val isAdmin: Boolean get() = role.equals("admin", ignoreCase = true)
}

data class RoadReport(
    val reportId: String = "",
    val userId: String = "",
    val userName: String = "",
    val userEmail: String = "",
    val photoUrl: String = "",
    val description: String = "",
    val category: String = "Pothole",
    val severity: String = "Medium", // "Low", "Medium", "High"
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val address: String = "",
    val status: String = "Reported", // "Reported", "In Progress", "Resolved"
    val assignedTeamId: String = "",
    val assignedTeamName: String = "",
    val adminNotes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class AppNotification(
    val notificationId: String = "",
    val userId: String = "",
    val reportId: String = "",
    val title: String = "",
    val message: String = "",
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class RepairTeam(
    val teamId: String = "",
    val teamName: String = "",
    val contactNumber: String = "",
    val assignedReports: Int = 0,
    val status: String = "Available", // "Available", "On Site", "Busy"
    val createdAt: Long = System.currentTimeMillis()
)

enum class ReportSeverity(val label: String) {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High")
}

enum class ReportStatus(val label: String) {
    REPORTED("Reported"),
    IN_PROGRESS("In Progress"),
    RESOLVED("Resolved")
}
