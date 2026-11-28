package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.data.firebase.FirebaseManager
import com.example.data.model.AppNotification
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

class NotificationRepository(private val context: Context) {
    private val TAG = "NotificationRepo"

    private val _notifications = MutableStateFlow<List<AppNotification>>(getInitialNotifications())
    val notifications: StateFlow<List<AppNotification>> = _notifications.asStateFlow()

    init {
        listenToNotifications()
    }

    private fun listenToNotifications() {
        try {
            val db = FirebaseManager.getFirestore(context)
            db.collection("notifications").addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "Notification listener error: ${error.message}")
                    return@addSnapshotListener
                }
                if (snapshot != null && !snapshot.isEmpty) {
                    val list = snapshot.documents.mapNotNull { doc ->
                        try {
                            AppNotification(
                                notificationId = doc.getString("notificationId") ?: doc.id,
                                userId = doc.getString("userId") ?: "",
                                reportId = doc.getString("reportId") ?: "",
                                title = doc.getString("title") ?: "Update",
                                message = doc.getString("message") ?: "",
                                isRead = doc.getBoolean("isRead") ?: false,
                                createdAt = doc.getTimestamp("createdAt")?.toDate()?.time ?: System.currentTimeMillis()
                            )
                        } catch (e: Exception) {
                            null
                        }
                    }
                    _notifications.value = list
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed initializing notification listener: ${e.message}")
        }
    }

    suspend fun sendNotification(
        userId: String,
        reportId: String,
        title: String,
        message: String
    ): Result<AppNotification> {
        val notifId = "NOTIF-${System.currentTimeMillis().toString().takeLast(6)}"
        val notif = AppNotification(
            notificationId = notifId,
            userId = userId,
            reportId = reportId,
            title = title,
            message = message,
            isRead = false,
            createdAt = System.currentTimeMillis()
        )
        return try {
            val db = FirebaseManager.getFirestore(context)
            val data = hashMapOf<String, Any>(
                "notificationId" to notif.notificationId,
                "userId" to notif.userId,
                "reportId" to notif.reportId,
                "title" to notif.title,
                "message" to notif.message,
                "isRead" to notif.isRead,
                "createdAt" to Timestamp.now()
            )
            db.collection("notifications").document(notifId).set(data).await()
            val list = _notifications.value.toMutableList()
            list.add(0, notif)
            _notifications.value = list
            Result.success(notif)
        } catch (e: Exception) {
            val list = _notifications.value.toMutableList()
            list.add(0, notif)
            _notifications.value = list
            Result.success(notif)
        }
    }

    suspend fun markAllAsRead() {
        _notifications.value = _notifications.value.map { it.copy(isRead = true) }
    }

    suspend fun clearAll() {
        _notifications.value = emptyList()
    }

    private fun getInitialNotifications(): List<AppNotification> {
        val now = System.currentTimeMillis()
        return listOf(
            AppNotification(
                notificationId = "NOTIF-101",
                userId = "sample_user_1",
                reportId = "SFX-8921",
                title = "Status Update: In Progress",
                message = "Repair team Alpha Rapid Repair Unit has been assigned to your pothole complaint on Evergreen Terrace.",
                isRead = false,
                createdAt = now - 3600000 * 2
            ),
            AppNotification(
                notificationId = "NOTIF-102",
                userId = "sample_user_1",
                reportId = "SFX-8924",
                title = "Complaint Resolved!",
                message = "The damaged speed bump on Mission Blvd has been fixed with durable new rubber curbing.",
                isRead = true,
                createdAt = now - 3600000 * 10
            ),
            AppNotification(
                notificationId = "NOTIF-103",
                userId = "sample_user_1",
                reportId = "SFX-8921",
                title = "Report Submitted Successfully",
                message = "Your road damage report #SFX-8921 has been logged and forwarded to municipal dispatch.",
                isRead = true,
                createdAt = now - 3600000 * 5
            )
        )
    }
}
