package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.data.firebase.FirebaseManager
import com.example.data.model.RepairTeam
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

class RepairTeamRepository(private val context: Context) {
    private val TAG = "RepairTeamRepo"

    private val _teamsFlow = MutableStateFlow<List<RepairTeam>>(getInitialTeams())
    val teamsFlow: StateFlow<List<RepairTeam>> = _teamsFlow.asStateFlow()

    init {
        listenToTeams()
    }

    private fun listenToTeams() {
        try {
            val db = FirebaseManager.getFirestore(context)
            db.collection("repairTeams").addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "Error listening to repair teams: ${error.message}")
                    return@addSnapshotListener
                }
                if (snapshot != null && !snapshot.isEmpty) {
                    val teams = snapshot.documents.mapNotNull { doc ->
                        try {
                            RepairTeam(
                                teamId = doc.getString("teamId") ?: doc.id,
                                teamName = doc.getString("teamName") ?: "Repair Team",
                                contactNumber = doc.getString("contactNumber") ?: "",
                                assignedReports = doc.getLong("assignedReports")?.toInt() ?: 0,
                                status = doc.getString("status") ?: "Available",
                                createdAt = doc.getTimestamp("createdAt")?.toDate()?.time ?: System.currentTimeMillis()
                            )
                        } catch (e: Exception) {
                            null
                        }
                    }
                    _teamsFlow.value = teams
                } else if (snapshot != null && snapshot.isEmpty) {
                    // Seed initial teams into Firestore
                    seedTeams()
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Exception initializing teams listener: ${e.message}")
        }
    }

    private fun seedTeams() {
        try {
            val db = FirebaseManager.getFirestore(context)
            val initial = getInitialTeams()
            initial.forEach { team ->
                val data = hashMapOf<String, Any>(
                    "teamId" to team.teamId,
                    "teamName" to team.teamName,
                    "contactNumber" to team.contactNumber,
                    "assignedReports" to team.assignedReports,
                    "status" to team.status,
                    "createdAt" to Timestamp.now()
                )
                db.collection("repairTeams").document(team.teamId).set(data)
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed seeding teams: ${e.message}")
        }
    }

    suspend fun addTeam(name: String, contact: String): Result<RepairTeam> {
        val teamId = "TEAM-${System.currentTimeMillis().toString().takeLast(4)}"
        val newTeam = RepairTeam(
            teamId = teamId,
            teamName = name,
            contactNumber = contact,
            assignedReports = 0,
            status = "Available",
            createdAt = System.currentTimeMillis()
        )
        return try {
            val db = FirebaseManager.getFirestore(context)
            val data = hashMapOf<String, Any>(
                "teamId" to newTeam.teamId,
                "teamName" to newTeam.teamName,
                "contactNumber" to newTeam.contactNumber,
                "assignedReports" to 0,
                "status" to "Available",
                "createdAt" to Timestamp.now()
            )
            db.collection("repairTeams").document(teamId).set(data).await()
            val list = _teamsFlow.value.toMutableList()
            list.add(newTeam)
            _teamsFlow.value = list
            Result.success(newTeam)
        } catch (e: Exception) {
            val list = _teamsFlow.value.toMutableList()
            list.add(newTeam)
            _teamsFlow.value = list
            Result.success(newTeam)
        }
    }

    suspend fun updateTeamStatus(teamId: String, status: String): Result<Unit> {
        return try {
            val db = FirebaseManager.getFirestore(context)
            db.collection("repairTeams").document(teamId).update("status", status).await()
            _teamsFlow.value = _teamsFlow.value.map {
                if (it.teamId == teamId) it.copy(status = status) else it
            }
            Result.success(Unit)
        } catch (e: Exception) {
            _teamsFlow.value = _teamsFlow.value.map {
                if (it.teamId == teamId) it.copy(status = status) else it
            }
            Result.success(Unit)
        }
    }

    private fun getInitialTeams(): List<RepairTeam> {
        return listOf(
            RepairTeam("TEAM-01", "Alpha Rapid Repair Unit", "+1 (555) 019-2831", 2, "On Site"),
            RepairTeam("TEAM-02", "Drainage & Curb Specialists", "+1 (555) 018-9942", 1, "Busy"),
            RepairTeam("TEAM-03", "Civic Maintenance Crew", "+1 (555) 017-4839", 0, "Available"),
            RepairTeam("TEAM-04", "Express Asphalt Paving", "+1 (555) 016-7281", 0, "Available")
        )
    }
}
