package com.example.ui.viewmodel

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.location.Geocoder
import android.location.Location
import android.net.Uri
import android.util.Base64
import android.util.Log
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.FirebaseManager
import com.example.data.model.AppNotification
import com.example.data.model.RepairTeam
import com.example.data.model.RoadReport
import com.example.data.model.UserAccount
import com.example.data.repository.AuthRepository
import com.example.data.repository.NotificationRepository
import com.example.data.repository.RepairTeamRepository
import com.example.data.repository.ReportRepository
import com.example.ui.navigation.AppScreen
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

class StreetFixViewModel(
    private val context: Context,
    val authRepository: AuthRepository,
    val reportRepository: ReportRepository,
    val repairTeamRepository: RepairTeamRepository,
    val notificationRepository: NotificationRepository
) : ViewModel() {

    private val TAG = "StreetFixViewModel"

    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    private val _currentScreen = MutableStateFlow<AppScreen>(AppScreen.Splash)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val navigationBackstack = mutableListOf<AppScreen>()

    val currentUserAccount: StateFlow<UserAccount?> =
        authRepository.currentUserAccount

    val allReports: StateFlow<List<RoadReport>> =
        reportRepository.allReportsFlow

    val myReports: StateFlow<List<RoadReport>> = combine(
        allReports,
        currentUserAccount
    ) { reports, user ->
        val uid = user?.uid ?: ""
        if (uid.isEmpty()) reports
        else reports.filter {
            it.userId == uid || uid == "sample_user_1"
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val repairTeams: StateFlow<List<RepairTeam>> =
        repairTeamRepository.teamsFlow

    val notifications: StateFlow<List<AppNotification>> =
        notificationRepository.notifications

    val unreadNotificationsCount: StateFlow<Int> =
        notifications.combine(MutableStateFlow(Unit)) { notifs, _ ->
            notifs.count { !it.isRead }
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            0
        )

    // Report Draft State
    val reportStep = MutableStateFlow(1)
    val draftPhotoUri = MutableStateFlow<Uri?>(null)
    val draftPhotoPath = MutableStateFlow<String?>(null)

    val draftLatitude = MutableStateFlow(0.0)
    val draftLongitude = MutableStateFlow(0.0)
    val draftAddress = MutableStateFlow("Location not captured")
    val isLocationCaptured = MutableStateFlow(false)

    val draftCategory = MutableStateFlow("Pothole")
    val draftSeverity = MutableStateFlow("Medium")
    val draftDescription = MutableStateFlow("")

    val isLocating = MutableStateFlow(false)
    val isSubmitting = MutableStateFlow(false)
    val submittedReportId = MutableStateFlow("")

    // Admin Filters
    val adminStatusFilter = MutableStateFlow("All")
    val adminSeverityFilter = MutableStateFlow("All")
    val adminSearchQuery = MutableStateFlow("")

    // Auth Form State
    val authIsRegistering = MutableStateFlow(false)
    val authName = MutableStateFlow("")
    val authEmail = MutableStateFlow("")
    val authPhone = MutableStateFlow("")
    val authPassword = MutableStateFlow("")
    val authConfirmPassword = MutableStateFlow("")
    val authIsAdminRole = MutableStateFlow(false)
    val authError = MutableStateFlow<String?>(null)
    val authIsLoading = MutableStateFlow(false)
    val otpCode = MutableStateFlow("")
    val isOtpScreen = MutableStateFlow(false)

    // Navigation
    fun navigateTo(
        screen: AppScreen,
        clearBackstack: Boolean = false
    ) {
        if (clearBackstack) {
            navigationBackstack.clear()
        } else {
            navigationBackstack.add(_currentScreen.value)
        }

        _currentScreen.value = screen
    }

    fun navigateBack(): Boolean {
        return if (navigationBackstack.isNotEmpty()) {
            _currentScreen.value =
                navigationBackstack.removeAt(navigationBackstack.lastIndex)
            true
        } else {
            false
        }
    }

    fun completeSplash() {
        val user = currentUserAccount.value

        if (user != null) {
            navigateTo(
                if (user.isAdmin) AppScreen.AdminDashboard
                else AppScreen.UserHome,
                clearBackstack = true
            )
        } else {
            navigateTo(AppScreen.Auth, clearBackstack = true)
        }
    }

    // Existing demo role action
    fun toggleRoleForTesting() {
        val current = currentUserAccount.value
        val newRole = if (current?.isAdmin == true) "user" else "admin"

        authRepository.switchRoleForDemo(newRole)

        navigateTo(
            if (newRole == "admin") AppScreen.AdminDashboard
            else AppScreen.UserHome,
            clearBackstack = true
        )
    }

    // Google Sign-In
    fun handleGoogleSignIn() {
        authIsLoading.value = true
        authError.value = null

        viewModelScope.launch {
            val result = authRepository.signInWithGoogle()

            authIsLoading.value = false

            result.onSuccess { account ->
                navigateTo(
                    if (account.isAdmin) AppScreen.AdminDashboard
                    else AppScreen.UserHome,
                    clearBackstack = true
                )
            }.onFailure { error ->
                authError.value =
                    error.message ?: "Google Sign-In failed"
            }
        }
    }

    // UPDATED ADMIN LOGIN
    // Uses the existing loginWithEmail() function.
    fun handleAdminLogin(email: String, password: String) {
        authIsLoading.value = true
        authError.value = null

        if (email.isBlank() || password.isBlank()) {
            authIsLoading.value = false
            authError.value = "Please enter email and password"
            return
        }

        viewModelScope.launch {
            try {
                val result = authRepository.loginWithEmail(
                    email = email.trim(),
                    pass = password
                )

                authIsLoading.value = false

                result.onSuccess { account ->

                    if (account.isAdmin) {
                        navigateTo(
                            AppScreen.AdminDashboard,
                            clearBackstack = true
                        )
                    } else {
                        authRepository.signOut()

                        authError.value =
                            "Access Denied: This account is not an authorized administrator."
                    }

                }.onFailure { error ->

                    authError.value =
                        error.message ?: "Admin Login Failed"
                }

            } catch (error: Exception) {
                authIsLoading.value = false
                authError.value =
                    error.localizedMessage ?: "Admin Login Failed"

                Log.e(TAG, "Admin login failed", error)
            }
        }
    }

    // Email Authentication
    fun handleEmailAuth() {
        authError.value = null

        if (authIsRegistering.value) {

            if (
                authName.value.isBlank() ||
                authEmail.value.isBlank() ||
                authPassword.value.isBlank()
            ) {
                authError.value = "Please fill in all required fields"
                return
            }

            if (
                authPassword.value !=
                authConfirmPassword.value
            ) {
                authError.value = "Passwords do not match"
                return
            }

            authIsLoading.value = true

            viewModelScope.launch {
                val result = authRepository.registerWithEmail(
                    name = authName.value.trim(),
                    email = authEmail.value.trim(),
                    phone = authPhone.value.trim(),
                    pass = authPassword.value
                )

                authIsLoading.value = false

                result.onSuccess { account ->
                    navigateTo(
                        if (account.isAdmin) AppScreen.AdminDashboard
                        else AppScreen.UserHome,
                        clearBackstack = true
                    )
                }.onFailure { error ->
                    authError.value =
                        error.message ?: "Registration failed"
                }
            }

        } else {

            if (
                authEmail.value.isBlank() ||
                authPassword.value.isBlank()
            ) {
                authError.value = "Please enter email and password"
                return
            }

            authIsLoading.value = true

            viewModelScope.launch {
                val result = authRepository.loginWithEmail(
                    email = authEmail.value.trim(),
                    pass = authPassword.value
                )

                authIsLoading.value = false

                result.onSuccess { account ->
                    navigateTo(
                        if (account.isAdmin) AppScreen.AdminDashboard
                        else AppScreen.UserHome,
                        clearBackstack = true
                    )
                }.onFailure { error ->
                    authError.value =
                        error.message ?: "Login failed"
                }
            }
        }
    }

    fun logout() {
        authRepository.signOut()
        navigateTo(AppScreen.Auth, clearBackstack = true)
    }

    // Report creation workflow
    fun startNewReport() {
        reportStep.value = 1
        draftPhotoUri.value = null
        draftPhotoPath.value = null

        draftLatitude.value = 0.0
        draftLongitude.value = 0.0
        draftAddress.value = "Location not captured"
        isLocationCaptured.value = false
        isLocating.value = false

        draftDescription.value = ""
        draftCategory.value = "Pothole"
        draftSeverity.value = "Medium"
        submittedReportId.value = ""

        navigateTo(AppScreen.CreateReport)
    }

    fun setDraftPhoto(uri: Uri?) {
        draftPhotoUri.value = uri
        draftPhotoPath.value = uri?.toString()
    }

    fun saveCapturedBitmap(bitmap: Bitmap) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val file = File(
                    context.cacheDir,
                    "report_photo_${System.currentTimeMillis()}.jpg"
                )

                FileOutputStream(file).use { output ->
                    bitmap.compress(
                        Bitmap.CompressFormat.JPEG,
                        85,
                        output
                    )
                }

                withContext(Dispatchers.Main) {
                    draftPhotoPath.value = file.absolutePath
                    draftPhotoUri.value = Uri.fromFile(file)
                }

            } catch (error: Exception) {
                Log.e(TAG, "Error saving captured photo", error)
            }
        }
    }

    // Compress photo and convert to Base64.
    private suspend fun compressPhotoToBase64(uri: Uri): String =
        withContext(Dispatchers.IO) {

            val inputStream =
                context.contentResolver.openInputStream(uri)
                    ?: throw Exception("Unable to open selected photo")

            val originalBitmap = inputStream.use {
                BitmapFactory.decodeStream(it)
            } ?: throw Exception("Unable to decode selected photo")

            var bitmap = originalBitmap

            try {
                val maxDimension = 640

                val scale = minOf(
                    1f,
                    maxDimension.toFloat() /
                            maxOf(bitmap.width, bitmap.height)
                )

                if (scale < 1f) {
                    val resized = Bitmap.createScaledBitmap(
                        bitmap,
                        (bitmap.width * scale).toInt().coerceAtLeast(1),
                        (bitmap.height * scale).toInt().coerceAtLeast(1),
                        true
                    )

                    if (resized !== bitmap) {
                        bitmap.recycle()
                    }

                    bitmap = resized
                }

                var quality = 65
                var imageBytes: ByteArray

                while (true) {
                    val output = ByteArrayOutputStream()

                    bitmap.compress(
                        Bitmap.CompressFormat.JPEG,
                        quality,
                        output
                    )

                    imageBytes = output.toByteArray()

                    if (imageBytes.size <= 200 * 1024) {
                        break
                    }

                    if (quality > 25) {
                        quality -= 10
                    } else {
                        throw Exception(
                            "Photo is too large. Please choose another photo."
                        )
                    }
                }

                Base64.encodeToString(
                    imageBytes,
                    Base64.NO_WRAP
                )

            } finally {
                bitmap.recycle()
            }
        }

    // GPS
    @SuppressLint("MissingPermission")
    fun fetchCurrentLocation() {

        val finePermission = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_FINE_LOCATION
        )

        val coarsePermission = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_COARSE_LOCATION
        )

        if (
            finePermission != PackageManager.PERMISSION_GRANTED &&
            coarsePermission != PackageManager.PERMISSION_GRANTED
        ) {
            isLocationCaptured.value = false
            isLocating.value = false

            Toast.makeText(
                context,
                "Please allow location permission to capture GPS.",
                Toast.LENGTH_LONG
            ).show()

            return
        }

        isLocating.value = true
        isLocationCaptured.value = false
        draftLatitude.value = 0.0
        draftLongitude.value = 0.0
        draftAddress.value = "Getting current GPS location..."

        try {
            val token = CancellationTokenSource()

            fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                token.token
            ).addOnSuccessListener { location: Location? ->

                isLocating.value = false

                if (location != null) {
                    draftLatitude.value = location.latitude
                    draftLongitude.value = location.longitude
                    isLocationCaptured.value = true

                    resolveAddress(
                        location.latitude,
                        location.longitude
                    )

                } else {
                    isLocationCaptured.value = false
                    draftAddress.value = "GPS location unavailable"

                    Toast.makeText(
                        context,
                        "GPS not found. Turn on device location and retry.",
                        Toast.LENGTH_LONG
                    ).show()
                }

            }.addOnFailureListener { error ->

                isLocating.value = false
                isLocationCaptured.value = false
                draftAddress.value = "GPS location unavailable"

                Log.e(TAG, "Unable to get GPS location", error)

                Toast.makeText(
                    context,
                    "Unable to get GPS location.",
                    Toast.LENGTH_LONG
                ).show()
            }

        } catch (error: Exception) {
            isLocating.value = false
            isLocationCaptured.value = false
            Log.e(TAG, "GPS error", error)
        }
    }

    fun updateManualCoordinates(lat: Double, lng: Double) {
        draftLatitude.value = lat
        draftLongitude.value = lng
        resolveAddress(lat, lng)
    }

    private fun resolveAddress(lat: Double, lng: Double) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val geocoder = Geocoder(
                    context,
                    Locale.getDefault()
                )

                val addresses =
                    geocoder.getFromLocation(lat, lng, 1)

                val addressText =
                    if (!addresses.isNullOrEmpty()) {
                        addresses[0].getAddressLine(0)
                            ?: "%.4f, %.4f".format(lat, lng)
                    } else {
                        "%.4f, %.4f".format(lat, lng)
                    }

                withContext(Dispatchers.Main) {
                    draftAddress.value = addressText
                }

            } catch (error: Exception) {
                withContext(Dispatchers.Main) {
                    draftAddress.value =
                        "Latitude: %.4f, Longitude: %.4f".format(
                            lat,
                            lng
                        )
                }
            }
        }
    }

    // Submit report directly to Firestore. No Firebase Storage.
    fun submitReport() {

        if (isSubmitting.value) return

        val firebaseUser = FirebaseManager.auth.currentUser

        if (firebaseUser == null) {
            Toast.makeText(
                context,
                "Please login before submitting report",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        if (!isLocationCaptured.value) {
            Toast.makeText(
                context,
                "Please capture your current GPS location.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val photoUri = draftPhotoUri.value

        if (photoUri == null) {
            Toast.makeText(
                context,
                "Please take or select a road damage photo.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        isSubmitting.value = true

        val uniqueId = "SFX-${(1000..9999).random()}"
        val currentUser = currentUserAccount.value
        val currentTime = System.currentTimeMillis()

        viewModelScope.launch {
            try {
                val encodedPhoto = withTimeout(30000L) {
                    compressPhotoToBase64(photoUri)
                }

                Log.d(
                    TAG,
                    "PHOTO_COMPRESSED base64Length=${encodedPhoto.length}"
                )

                val report = RoadReport(
                    reportId = uniqueId,
                    userId = firebaseUser.uid,
                    userName = currentUser?.fullName
                        ?: firebaseUser.displayName
                        ?: "Citizen Reporter",
                    userEmail = firebaseUser.email ?: "",
                    photoUrl = "base64:$encodedPhoto",
                    description = draftDescription.value.ifBlank {
                        "Road issue reported by citizen."
                    },
                    category = draftCategory.value,
                    severity = draftSeverity.value,
                    latitude = draftLatitude.value,
                    longitude = draftLongitude.value,
                    address = draftAddress.value,
                    status = "Reported",
                    createdAt = currentTime,
                    updatedAt = currentTime
                )

                val result = withTimeout(30000L) {
                    reportRepository.createReport(report)
                }

                result.onSuccess {
                    Log.d(
                        TAG,
                        "FIRESTORE_SAVE_SUCCESS reportId=$uniqueId"
                    )

                    submittedReportId.value = uniqueId
                    reportStep.value = 5

                    Toast.makeText(
                        context,
                        "Report Submitted Successfully! ID: $uniqueId",
                        Toast.LENGTH_LONG
                    ).show()

                    try {
                        notificationRepository.sendNotification(
                            userId = report.userId,
                            reportId = report.reportId,
                            title = "Report Logged: $uniqueId",
                            message = "Your ${report.category} report has been successfully submitted."
                        )
                    } catch (notificationError: Exception) {
                        Log.e(
                            TAG,
                            "Notification sending failed",
                            notificationError
                        )
                    }
                }

                result.onFailure { error ->
                    Log.e(TAG, "FIRESTORE_SAVE_FAILED", error)

                    Toast.makeText(
                        context,
                        "Report save failed: ${error.localizedMessage}",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (error: Exception) {
                Log.e(TAG, "SUBMIT_FAILED", error)

                Toast.makeText(
                    context,
                    "Submit failed: ${error.localizedMessage ?: "Unknown error"}",
                    Toast.LENGTH_LONG
                ).show()

            } finally {
                isSubmitting.value = false
            }
        }
    }

    // Admin actions
    fun updateComplaintStatus(
        reportId: String,
        newStatus: String,
        team: RepairTeam? = null,
        notes: String = ""
    ) {
        viewModelScope.launch {
            reportRepository.updateReportStatus(
                reportId,
                newStatus,
                team,
                notes
            )

            val target = allReports.value.find {
                it.reportId == reportId
            }

            if (target != null) {
                notificationRepository.sendNotification(
                    userId = target.userId,
                    reportId = reportId,
                    title = "Complaint Status: $newStatus",
                    message = when (newStatus) {
                        "In Progress" ->
                            "Repair team ${team?.teamName ?: "Civic Unit"} is working on $reportId."

                        "Resolved" ->
                            "Your road damage report $reportId has been resolved."

                        else ->
                            "Report $reportId updated by municipal administration."
                    }
                )
            }
        }
    }

    fun addNewRepairTeam(name: String, contact: String) {
        viewModelScope.launch {
            repairTeamRepository.addTeam(name, contact)
        }
    }

    fun markNotificationsAsRead() {
        viewModelScope.launch {
            notificationRepository.markAllAsRead()
        }
    }

    fun clearAllNotifications() {
        viewModelScope.launch {
            notificationRepository.clearAll()
        }
    }
}

class StreetFixViewModelFactory(
    private val context: Context,
    private val authRepo: AuthRepository,
    private val reportRepo: ReportRepository,
    private val teamRepo: RepairTeamRepository,
    private val notifRepo: NotificationRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        if (modelClass.isAssignableFrom(StreetFixViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return StreetFixViewModel(
                context,
                authRepo,
                reportRepo,
                teamRepo,
                notifRepo
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}