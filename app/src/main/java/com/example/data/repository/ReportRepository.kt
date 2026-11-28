package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.data.firebase.FirebaseManager
import com.example.data.model.RepairTeam
import com.example.data.model.RoadReport
import com.google.firebase.Timestamp
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

class ReportRepository(private val context: Context) {

    private val TAG = "ReportRepository"

    private val _allReportsFlow =
        MutableStateFlow<List<RoadReport>>(emptyList())

    val allReportsFlow: StateFlow<List<RoadReport>> =
        _allReportsFlow.asStateFlow()

    private var snapshotRegistration: ListenerRegistration? = null

    init {
        startListeningToReports()
    }

    private fun startListeningToReports() {
        try {
            val db = FirebaseManager.getFirestore(context)

            snapshotRegistration = db.collection("reports")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener { snapshot, error ->

                    if (error != null) {
                        Log.e(
                            TAG,
                            "Firestore snapshot error",
                            error
                        )
                        return@addSnapshotListener
                    }

                    if (snapshot != null) {
                        val reports = snapshot.documents.mapNotNull { doc ->
                            try {
                                RoadReport(
                                    reportId = doc.getString("reportId") ?: doc.id,
                                    userId = doc.getString("userId") ?: "",
                                    userName = doc.getString("userName") ?: "Citizen",
                                    userEmail = doc.getString("userEmail") ?: "",
                                    photoUrl = doc.getString("photoUrl") ?: "",
                                    description = doc.getString("description") ?: "",
                                    category = doc.getString("category") ?: "Pothole",
                                    severity = doc.getString("severity") ?: "Medium",
                                    latitude = doc.getDouble("latitude") ?: 0.0,
                                    longitude = doc.getDouble("longitude") ?: 0.0,
                                    address = doc.getString("address") ?: "",
                                    status = doc.getString("status") ?: "Reported",
                                    assignedTeamId = doc.getString("assignedTeamId") ?: "",
                                    assignedTeamName = doc.getString("assignedTeamName") ?: "",
                                    adminNotes = doc.getString("adminNotes") ?: "",
                                    createdAt = doc.getTimestamp("createdAt")
                                        ?.toDate()?.time
                                        ?: System.currentTimeMillis(),
                                    updatedAt = doc.getTimestamp("updatedAt")
                                        ?.toDate()?.time
                                        ?: System.currentTimeMillis()
                                )
                            } catch (e: Exception) {
                                Log.e(
                                    TAG,
                                    "Unable to parse report ${doc.id}",
                                    e
                                )
                                null
                            }
                        }

                        _allReportsFlow.value = reports
                    }
                }

        } catch (e: Exception) {
            Log.e(TAG, "Failed to start Firestore listener", e)
        }
    }

    // Save report and compressed Base64 photo in one Firestore document.
    suspend fun createReport(report: RoadReport): Result<RoadReport> {
        return try {

            val db = FirebaseManager.getFirestore(context)

            // Reject non-Base64 photo data in this no-Storage implementation.
            if (!report.photoUrl.startsWith("base64:")) {
                throw IllegalArgumentException(
                    "Invalid photo data. Please capture or select the photo again."
                )
            }

            val encodedPhoto = report.photoUrl.removePrefix("base64:")

            if (encodedPhoto.isBlank()) {
                throw IllegalArgumentException("Photo data is empty.")
            }

            // Base64 photo should remain small for Firestore document limits.
            if (encodedPhoto.length > 280_000) {
                throw IllegalArgumentException(
                    "Compressed photo is too large. Please select a smaller photo."
                )
            }

            val data = hashMapOf<String, Any>(
                "reportId" to report.reportId,
                "userId" to report.userId,
                "userName" to report.userName,
                "userEmail" to report.userEmail,
                "photoUrl" to report.photoUrl,
                "description" to report.description,
                "category" to report.category,
                "severity" to report.severity,
                "latitude" to report.latitude,
                "longitude" to report.longitude,
                "address" to report.address,
                "status" to report.status,
                "assignedTeamId" to report.assignedTeamId,
                "assignedTeamName" to report.assignedTeamName,
                "adminNotes" to report.adminNotes,
                "createdAt" to Timestamp.now(),
                "updatedAt" to Timestamp.now()
            )

            val document = db.collection("reports")
                .document(report.reportId)

            // Wait until Firestore confirms the write.
            document.set(data).await()

            // Update local list only after successful Firestore write.
            val current = _allReportsFlow.value
                .filterNot { it.reportId == report.reportId }
                .toMutableList()

            current.add(0, report)
            _allReportsFlow.value = current

            Log.d(
                TAG,
                "FIRESTORE_SAVE_SUCCESS reportId=${report.reportId}"
            )

            Result.success(report)

        } catch (e: Exception) {

            Log.e(TAG, "FIRESTORE_SAVE_FAILED", e)

            Result.failure(e)
        }
    }

    suspend fun updateReportStatus(
        reportId: String,
        newStatus: String,
        team: RepairTeam? = null,
        adminNotes: String = ""
    ): Result<Unit> {

        return try {

            val db = FirebaseManager.getFirestore(context)

            val updates = mutableMapOf<String, Any>(
                "status" to newStatus,
                "updatedAt" to Timestamp.now()
            )

            if (team != null) {
                updates["assignedTeamId"] = team.teamId
                updates["assignedTeamName"] = team.teamName
            }

            if (adminNotes.isNotEmpty()) {
                updates["adminNotes"] = adminNotes
            }

            db.collection("reports")
                .document(reportId)
                .update(updates)
                .await()

            val updatedReports = _allReportsFlow.value.map { report ->

                if (report.reportId == reportId) {
                    report.copy(
                        status = newStatus,
                        assignedTeamId =
                            team?.teamId ?: report.assignedTeamId,
                        assignedTeamName =
                            team?.teamName ?: report.assignedTeamName,
                        adminNotes =
                            if (adminNotes.isNotEmpty()) adminNotes
                            else report.adminNotes,
                        updatedAt = System.currentTimeMillis()
                    )
                } else {
                    report
                }
            }

            _allReportsFlow.value = updatedReports

            Result.success(Unit)

        } catch (e: Exception) {

            Log.e(TAG, "Failed to update report status", e)

            Result.failure(e)
        }
    }

    fun cleanUp() {
        snapshotRegistration?.remove()
        snapshotRegistration = null
    }
}