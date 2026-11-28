package com.example.ui.screens

import android.Manifest
import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay
import coil.compose.AsyncImage
import com.example.ui.components.SeverityBadge
import com.example.ui.components.StreetFixTopBar
import com.example.ui.navigation.AppScreen
import com.example.ui.theme.*
import com.example.ui.viewmodel.StreetFixViewModel

@Composable
fun CreateReportScreen(viewModel: StreetFixViewModel) {

    val step by viewModel.reportStep.collectAsState()
    val draftPhotoUri by viewModel.draftPhotoUri.collectAsState()
    val draftPhotoPath by viewModel.draftPhotoPath.collectAsState()

    val latitude by viewModel.draftLatitude.collectAsState()
    val longitude by viewModel.draftLongitude.collectAsState()
    val address by viewModel.draftAddress.collectAsState()

    val category by viewModel.draftCategory.collectAsState()
    val severity by viewModel.draftSeverity.collectAsState()
    val description by viewModel.draftDescription.collectAsState()

    val isLocating by viewModel.isLocating.collectAsState()
    val isLocationCaptured by viewModel.isLocationCaptured.collectAsState()

    val isSubmitting by viewModel.isSubmitting.collectAsState()
    val submittedId by viewModel.submittedReportId.collectAsState()

    Scaffold(
        topBar = {
            StreetFixTopBar(
                title = if (step == 5) "Report Submitted" else "Report Road Damage",
                subtitle = if (step < 5) "Step $step of 4" else null,
                showBackButton = true,
                onBackClick = {
                    if (step > 1 && step < 5) {
                        viewModel.reportStep.value = step - 1
                    } else {
                        viewModel.navigateTo(AppScreen.UserHome)
                    }
                },
                showRoleSwitch = false
            )
        },
        containerColor = StreetBackground
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {

            if (step < 5) {
                StepProgressBar(currentStep = step)
            }

            AnimatedContent(
                targetState = step,
                label = "report_step_transition",
                modifier = Modifier.weight(1f)
            ) { targetStep ->

                when (targetStep) {

                    1 -> Step1PhotoUpload(
                        photoUri = draftPhotoUri,
                        photoPath = draftPhotoPath,
                        isLocating = isLocating,
                        isLocationCaptured = isLocationCaptured,
                        onPhotoSelected = {
                            viewModel.setDraftPhoto(it)
                        },
                        onBitmapCaptured = {
                            viewModel.saveCapturedBitmap(it)
                        },
                        onCaptureLocation = {
                            viewModel.fetchCurrentLocation()
                        },
                        onNext = {
                            viewModel.reportStep.value = 2
                        }
                    )

                    2 -> Step2Location(
                        latitude = latitude,
                        longitude = longitude,
                        address = address,
                        isLocating = isLocating,
                        isLocationCaptured = isLocationCaptured,
                        onRefreshLocation = {
                            viewModel.fetchCurrentLocation()
                        },
                        onAdjustCoordinates = { lat, lng ->
                            viewModel.updateManualCoordinates(lat, lng)
                        },
                        onNext = {
                            viewModel.reportStep.value = 3
                        },
                        onBack = {
                            viewModel.reportStep.value = 1
                        }
                    )

                    3 -> Step3Details(
                        selectedCategory = category,
                        onCategorySelected = {
                            viewModel.draftCategory.value = it
                        },
                        selectedSeverity = severity,
                        onSeveritySelected = {
                            viewModel.draftSeverity.value = it
                        },
                        description = description,
                        onDescriptionChange = {
                            viewModel.draftDescription.value = it
                        },
                        onNext = {
                            viewModel.reportStep.value = 4
                        },
                        onBack = {
                            viewModel.reportStep.value = 2
                        }
                    )

                    4 -> Step4Preview(
                        photoUri = draftPhotoUri,
                        photoPath = draftPhotoPath,
                        category = category,
                        severity = severity,
                        address = address,
                        latitude = latitude,
                        longitude = longitude,
                        description = description,
                        isSubmitting = isSubmitting,
                        onSubmit = {
                            viewModel.submitReport()
                        },
                        onBack = {
                            viewModel.reportStep.value = 3
                        }
                    )

                    5 -> Step5Success(
                        reportId = submittedId,
                        onViewMyReports = {
                            viewModel.navigateTo(AppScreen.MyReports)
                        },
                        onGoHome = {
                            viewModel.navigateTo(AppScreen.UserHome)
                        }
                    )
                }
            }
        }
    }
}

// -----------------------------------------------------
// STEP PROGRESS BAR
// -----------------------------------------------------

@Composable
fun StepProgressBar(currentStep: Int) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {

        val steps = listOf("Photo", "Location", "Details", "Preview")

        steps.forEachIndexed { index, name ->

            val stepNum = index + 1
            val isActive = currentStep >= stepNum
            val isCurrent = currentStep == stepNum

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(
                            if (isActive) StreetGreenPrimary
                            else Color(0xFFE0E0E0)
                        ),
                    contentAlignment = Alignment.Center
                ) {

                    if (currentStep > stepNum) {

                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )

                    } else {

                        Text(
                            text = "$stepNum",
                            color = if (isActive) Color.White
                            else StreetTextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))

                Text(
                    text = name,
                    fontSize = 10.sp,
                    fontWeight = if (isCurrent) FontWeight.Bold
                    else FontWeight.Normal,
                    color = if (isActive) StreetGreenPrimary
                    else StreetTextSecondary
                )
            }

            if (index < steps.size - 1) {

                HorizontalDivider(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 6.dp)
                        .offset(y = (-8).dp),
                    color = if (currentStep > stepNum)
                        StreetGreenPrimary
                    else
                        Color(0xFFE0E0E0),
                    thickness = 2.dp
                )
            }
        }
    }
}

// -----------------------------------------------------
// STEP 1: PHOTO + AUTOMATIC GPS
// -----------------------------------------------------

@Composable
fun Step1PhotoUpload(
    photoUri: Uri?,
    photoPath: String?,
    isLocating: Boolean,
    isLocationCaptured: Boolean,
    onPhotoSelected: (Uri?) -> Unit,
    onBitmapCaptured: (Bitmap) -> Unit,
    onCaptureLocation: () -> Unit,
    onNext: () -> Unit
) {

    val context = LocalContext.current

    var waitingForGps by remember {
        mutableStateOf(false)
    }

    // Gallery Picker
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->

        if (uri != null) {
            onPhotoSelected(uri)
        }
    }

    // Camera Launcher
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->

        if (bitmap != null) {
            onBitmapCaptured(bitmap)
        }
    }

    // Camera Permission
    val cameraPermissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { granted ->

            if (granted) {

                cameraLauncher.launch(null)

            } else {

                Toast.makeText(
                    context,
                    "Camera permission is required.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

    // GPS Permission
    val locationPermissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->

            val granted =
                permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                        permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

            if (granted) {

                waitingForGps = true
                onCaptureLocation()

            } else {

                waitingForGps = false

                Toast.makeText(
                    context,
                    "Location permission is required to take a report photo.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

    // Wait until GPS request finishes
    LaunchedEffect(
        waitingForGps,
        isLocating,
        isLocationCaptured
    ) {

        if (waitingForGps && !isLocating) {

            // Small delay to allow ViewModel state to update
            delay(700)

            if (waitingForGps && !isLocating) {

                if (isLocationCaptured) {

                    waitingForGps = false

                    cameraPermissionLauncher.launch(
                        Manifest.permission.CAMERA
                    )

                } else {

                    waitingForGps = false

                    Toast.makeText(
                        context,
                        "GPS not found. Please try again.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "Capture Damage Photo",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                color = StreetTextPrimary
            )
        )

        Text(
            text = "Capture the actual road damage. GPS location will be recorded with your report.",
            style = MaterialTheme.typography.bodyMedium.copy(
                color = StreetTextSecondary,
                textAlign = TextAlign.Center
            ),
            modifier = Modifier.padding(
                top = 4.dp,
                bottom = 20.dp
            )
        )

        // Photo Preview Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .border(
                    2.dp,
                    if (photoUri != null || photoPath != null)
                        StreetGreenPrimary
                    else
                        StreetOutline.copy(alpha = 0.5f),
                    RoundedCornerShape(20.dp)
                )
                .testTag("photo_preview_container")
        ) {

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {

                if (photoUri != null || photoPath != null) {

                    AsyncImage(
                        model = photoUri ?: photoPath,
                        contentDescription = "Damage Photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    Surface(
                        color = Color.Black.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp)
                    ) {

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(
                                horizontal = 8.dp,
                                vertical = 4.dp
                            )
                        ) {

                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = Color.Green,
                                modifier = Modifier.size(14.dp)
                            )

                            Spacer(Modifier.width(4.dp))

                            Text(
                                "Photo Attached",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                } else {

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {

                        Surface(
                            color = StreetGreenContainer,
                            shape = CircleShape,
                            modifier = Modifier.size(72.dp)
                        ) {

                            Box(
                                contentAlignment = Alignment.Center
                            ) {

                                Icon(
                                    imageVector = Icons.Default.CameraAlt,
                                    contentDescription = "Camera",
                                    tint = StreetGreenPrimary,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        Text(
                            text = "No Photo Selected",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = StreetTextPrimary
                        )

                        Text(
                            text = "Take a photo or upload from gallery",
                            fontSize = 12.sp,
                            color = StreetTextSecondary
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        // Live Photo and Gallery Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Button(
                onClick = {

                    if (!isLocating && !waitingForGps) {

                        waitingForGps = true

                        locationPermissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }
                },
                enabled = !isLocating && !waitingForGps,
                colors = ButtonDefaults.buttonColors(
                    containerColor = StreetGreenPrimary
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("btn_take_photo")
            ) {

                if (isLocating || waitingForGps) {

                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )

                    Spacer(Modifier.width(8.dp))

                    Text("Getting GPS...")

                } else {

                    Icon(
                        Icons.Default.CameraAlt,
                        contentDescription = null
                    )

                    Spacer(Modifier.width(8.dp))

                    Text(
                        "Live Photo",
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            OutlinedButton(
                onClick = {

                    galleryLauncher.launch(
                        androidx.activity.result.PickVisualMediaRequest(
                            ActivityResultContracts.PickVisualMedia.ImageOnly
                        )
                    )
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("btn_gallery")
            ) {

                Icon(
                    Icons.Default.PhotoLibrary,
                    contentDescription = null,
                    tint = StreetGreenPrimary
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    "Gallery",
                    color = StreetGreenPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = if (isLocationCaptured) {
                "GPS location captured successfully"
            } else {
                "GPS location not captured"
            },
            color = if (isLocationCaptured)
                StreetGreenPrimary
            else
                StreetTextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = onNext,
            enabled = (photoUri != null || photoPath != null) &&
                    isLocationCaptured &&
                    !isLocating,
            colors = ButtonDefaults.buttonColors(
                containerColor = StreetGreenPrimary
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("step1_next_button")
        ) {

            Text(
                "Continue to Location →",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// -----------------------------------------------------
// STEP 2: LOCATION
// -----------------------------------------------------

@Composable
fun Step2Location(
    latitude: Double,
    longitude: Double,
    address: String,
    isLocating: Boolean,
    isLocationCaptured: Boolean,
    onRefreshLocation: () -> Unit,
    onAdjustCoordinates: (Double, Double) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit
) {

    val context = LocalContext.current

    val locationPermissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->

            if (
                permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
            ) {

                onRefreshLocation()

            } else {

                Toast.makeText(
                    context,
                    "Location permission is required.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "Road Location",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                color = StreetTextPrimary
            )
        )

        Text(
            text = "Accurate GPS coordinates route repair vehicles directly to the site.",
            style = MaterialTheme.typography.bodyMedium.copy(
                color = StreetTextSecondary,
                textAlign = TextAlign.Center
            ),
            modifier = Modifier.padding(
                top = 4.dp,
                bottom = 16.dp
            )
        )

        // Map Visualization
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFE8F5E9)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .border(
                    1.dp,
                    StreetGreenLight.copy(alpha = 0.3f),
                    RoundedCornerShape(20.dp)
                )
        ) {

            Box(
                modifier = Modifier.fillMaxSize()
            ) {

                Canvas(
                    modifier = Modifier.fillMaxSize()
                ) {

                    val w = size.width
                    val h = size.height

                    drawLine(
                        Color(0xFFC8E6C9),
                        Offset(0f, h * 0.45f),
                        Offset(w, h * 0.45f),
                        strokeWidth = 14f
                    )

                    drawLine(
                        Color.White,
                        Offset(0f, h * 0.45f),
                        Offset(w, h * 0.45f),
                        strokeWidth = 2f
                    )

                    drawLine(
                        Color(0xFFC8E6C9),
                        Offset(w * 0.5f, 0f),
                        Offset(w * 0.5f, h),
                        strokeWidth = 14f
                    )

                    drawLine(
                        Color.White,
                        Offset(w * 0.5f, 0f),
                        Offset(w * 0.5f, h),
                        strokeWidth = 2f
                    )

                    drawLine(
                        Color(0xFFC8E6C9),
                        Offset(0f, h * 0.8f),
                        Offset(w, h * 0.2f),
                        strokeWidth = 8f
                    )

                    drawCircle(
                        StreetGreenPrimary.copy(alpha = 0.25f),
                        radius = 28f,
                        center = Offset(w * 0.5f, h * 0.45f)
                    )

                    drawCircle(
                        StreetGreenPrimary,
                        radius = 10f,
                        center = Offset(w * 0.5f, h * 0.45f)
                    )

                    drawCircle(
                        Color.White,
                        radius = 4f,
                        center = Offset(w * 0.5f, h * 0.45f)
                    )
                }

                // GPS Status Badge
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(10.dp),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                ) {

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(
                            horizontal = 10.dp,
                            vertical = 6.dp
                        )
                    ) {

                        Icon(
                            imageVector = Icons.Default.GpsFixed,
                            contentDescription = null,
                            tint = if (isLocationCaptured)
                                StreetGreenPrimary
                            else
                                StreetTextSecondary,
                            modifier = Modifier.size(16.dp)
                        )

                        Spacer(Modifier.width(4.dp))

                        Text(
                            text = when {
                                isLocating -> "Getting GPS..."
                                isLocationCaptured -> "GPS Active"
                                else -> "GPS Not Captured"
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isLocationCaptured)
                                StreetGreenPrimary
                            else
                                StreetTextSecondary
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Address and Coordinates Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            modifier = Modifier.fillMaxWidth()
        ) {

            Column(
                modifier = Modifier.padding(16.dp)
            ) {

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Icon(
                        Icons.Default.Place,
                        contentDescription = null,
                        tint = StreetGreenPrimary
                    )

                    Spacer(Modifier.width(8.dp))

                    Text(
                        text = "Detected Street Address",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = StreetTextPrimary
                    )
                }

                Spacer(Modifier.height(6.dp))

                Text(
                    text = address,
                    fontSize = 14.sp,
                    color = StreetTextPrimary,
                    fontWeight = FontWeight.Medium
                )

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 12.dp),
                    color = StreetSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {

                    Column {

                        Text(
                            "Latitude",
                            fontSize = 11.sp,
                            color = StreetTextSecondary
                        )

                        Text(
                            if (isLocationCaptured)
                                "%.5f".format(latitude)
                            else
                                "Not available",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }

                    Column {

                        Text(
                            "Longitude",
                            fontSize = 11.sp,
                            color = StreetTextSecondary
                        )

                        Text(
                            if (isLocationCaptured)
                                "%.5f".format(longitude)
                            else
                                "Not available",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }

                    Button(
                        onClick = {

                            locationPermissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        },
                        enabled = !isLocating,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StreetGreenContainer
                        ),
                        contentPadding = PaddingValues(
                            horizontal = 10.dp,
                            vertical = 6.dp
                        ),
                        modifier = Modifier.testTag(
                            "btn_refresh_location"
                        )
                    ) {

                        if (isLocating) {

                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp
                            )

                        } else {

                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                Icon(
                                    Icons.Default.MyLocation,
                                    contentDescription = null,
                                    tint = StreetGreenPrimary,
                                    modifier = Modifier.size(16.dp)
                                )

                                Spacer(Modifier.width(4.dp))

                                Text(
                                    "Re-detect",
                                    color = StreetGreenPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            OutlinedButton(
                onClick = onBack,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
            ) {

                Text(
                    "Back",
                    color = StreetTextSecondary
                )
            }

            Button(
                onClick = onNext,
                enabled = isLocationCaptured && !isLocating,
                colors = ButtonDefaults.buttonColors(
                    containerColor = StreetGreenPrimary
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(2f)
                    .height(52.dp)
                    .testTag("step2_next_button")
            ) {

                Text(
                    "Next: Report Details →",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// -----------------------------------------------------
// STEP 3: DETAILS
// -----------------------------------------------------

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Step3Details(
    selectedCategory: String,
    onCategorySelected: (String) -> Unit,
    selectedSeverity: String,
    onSeveritySelected: (String) -> Unit,
    description: String,
    onDescriptionChange: (String) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit
) {

    val categories = listOf(
        "Pothole",
        "Road Crack",
        "Drainage / Flooding",
        "Broken Sign",
        "Street Light",
        "Damaged Curb",
        "Debris / Hazard"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        Text(
            text = "Damage Information",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                color = StreetTextPrimary
            )
        )

        Text(
            text = "Select road damage category and urgency severity level.",
            style = MaterialTheme.typography.bodyMedium.copy(
                color = StreetTextSecondary
            ),
            modifier = Modifier.padding(
                top = 4.dp,
                bottom = 16.dp
            )
        )

        Text(
            text = "Damage Category",
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = StreetTextPrimary
        )

        Spacer(Modifier.height(8.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {

            categories.forEach { cat ->

                val isSelected = selectedCategory == cat

                FilterChip(
                    selected = isSelected,
                    onClick = {
                        onCategorySelected(cat)
                    },
                    label = {
                        Text(
                            cat,
                            fontSize = 12.sp
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = StreetGreenPrimary,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.testTag(
                        "chip_category_$cat"
                    )
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        Text(
            text = "Severity Level",
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = StreetTextPrimary
        )

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            val severities = listOf(
                "Low",
                "Medium",
                "High"
            )

            severities.forEach { sev ->

                val isSelected = selectedSeverity == sev

                val (color, desc) = when (sev) {

                    "High" -> Pair(
                        StreetHighSeverity,
                        "Hazardous / Urgent"
                    )

                    "Medium" -> Pair(
                        StreetMediumSeverity,
                        "Impacting Traffic"
                    )

                    else -> Pair(
                        StreetLowSeverity,
                        "Minor Wear"
                    )
                }

                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected)
                            color.copy(alpha = 0.15f)
                        else
                            Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected)
                                color
                            else
                                StreetOutline.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable {
                            onSeveritySelected(sev)
                        }
                        .testTag("severity_option_$sev")
                ) {

                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Text(
                            text = sev,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected)
                                color
                            else
                                StreetTextPrimary,
                            fontSize = 14.sp
                        )

                        Spacer(Modifier.height(2.dp))

                        Text(
                            text = desc,
                            fontSize = 9.sp,
                            color = StreetTextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        Text(
            text = "Damage Description",
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = StreetTextPrimary
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = description,
            onValueChange = onDescriptionChange,
            placeholder = {
                Text(
                    "Describe road conditions, dimensions or any hazards..."
                )
            },
            minLines = 4,
            maxLines = 6,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_report_description")
        )

        Spacer(Modifier.height(28.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            OutlinedButton(
                onClick = onBack,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
            ) {

                Text(
                    "Back",
                    color = StreetTextSecondary
                )
            }

            Button(
                onClick = onNext,
                colors = ButtonDefaults.buttonColors(
                    containerColor = StreetGreenPrimary
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(2f)
                    .height(52.dp)
                    .testTag("step3_next_button")
            ) {

                Text(
                    "Preview Report →",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// -----------------------------------------------------
// STEP 4: PREVIEW AND SUBMIT
// -----------------------------------------------------

@Composable
fun Step4Preview(
    photoUri: Uri?,
    photoPath: String?,
    category: String,
    severity: String,
    address: String,
    latitude: Double,
    longitude: Double,
    description: String,
    isSubmitting: Boolean,
    onSubmit: () -> Unit,
    onBack: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        Text(
            text = "Review & Submit",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                color = StreetTextPrimary
            )
        )

        Text(
            text = "Please verify your report details before forwarding to municipal dispatch.",
            style = MaterialTheme.typography.bodyMedium.copy(
                color = StreetTextSecondary
            ),
            modifier = Modifier.padding(
                top = 4.dp,
                bottom = 16.dp
            )
        )

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 2.dp
            ),
            modifier = Modifier.fillMaxWidth()
        ) {

            Column(
                modifier = Modifier.padding(16.dp)
            ) {

                if (photoUri != null || photoPath != null) {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(12.dp))
                    ) {

                        AsyncImage(
                            model = photoUri ?: photoPath,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(Modifier.height(14.dp))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = category,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = StreetTextPrimary
                    )

                    SeverityBadge(severity = severity)
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Icon(
                        Icons.Default.Place,
                        contentDescription = null,
                        tint = StreetSecondary,
                        modifier = Modifier.size(18.dp)
                    )

                    Spacer(Modifier.width(6.dp))

                    Text(
                        text = address,
                        fontSize = 13.sp,
                        color = StreetTextSecondary
                    )
                }

                Spacer(Modifier.height(4.dp))

                Text(
                    text = "GPS: %.4f, %.4f".format(
                        latitude,
                        longitude
                    ),
                    fontSize = 11.sp,
                    color = StreetTextSecondary.copy(alpha = 0.8f),
                    modifier = Modifier.padding(start = 24.dp)
                )

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 12.dp),
                    color = StreetSurfaceVariant
                )

                Text(
                    text = "Citizen Description",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = StreetTextSecondary
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = description.ifBlank {
                        "Damage reported along roadway."
                    },
                    fontSize = 13.sp,
                    color = StreetTextPrimary
                )
            }
        }

        Spacer(Modifier.height(28.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            OutlinedButton(
                onClick = onBack,
                enabled = !isSubmitting,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
            ) {

                Text(
                    "Edit",
                    color = StreetTextSecondary
                )
            }

            Button(
                onClick = onSubmit,
                enabled = !isSubmitting,
                colors = ButtonDefaults.buttonColors(
                    containerColor = StreetGreenPrimary
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(2f)
                    .height(54.dp)
                    .testTag("submit_report_button")
            ) {

                if (isSubmitting) {

                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(24.dp)
                    )

                } else {

                    Icon(
                        Icons.Default.Send,
                        contentDescription = null
                    )

                    Spacer(Modifier.width(8.dp))

                    Text(
                        "Submit Report",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}

// -----------------------------------------------------
// STEP 5: SUCCESS
// -----------------------------------------------------

@Composable
fun Step5Success(
    reportId: String,
    onViewMyReports: () -> Unit,
    onGoHome: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Surface(
            color = StreetGreenContainer,
            shape = CircleShape,
            modifier = Modifier.size(96.dp)
        ) {

            Box(
                contentAlignment = Alignment.Center
            ) {

                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Success",
                    tint = StreetGreenPrimary,
                    modifier = Modifier.size(56.dp)
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        Text(
            text = "Report Logged Successfully!",
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            color = StreetTextPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(8.dp))

        Surface(
            color = Color.White,
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.border(
                1.dp,
                StreetGreenPrimary.copy(alpha = 0.5f),
                RoundedCornerShape(8.dp)
            )
        ) {

            Text(
                text = "Tracking ID: #$reportId",
                color = StreetGreenPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                modifier = Modifier.padding(
                    horizontal = 16.dp,
                    vertical = 8.dp
                )
            )
        }

        Spacer(Modifier.height(14.dp))

        Text(
            text = "Your damage complaint has been synchronized with the Municipal Road Management System. You can track real-time repair progress anytime.",
            fontSize = 13.sp,
            color = StreetTextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(Modifier.height(36.dp))

        Button(
            onClick = onViewMyReports,
            colors = ButtonDefaults.buttonColors(
                containerColor = StreetGreenPrimary
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("btn_view_my_reports")
        ) {

            Text(
                "View My Reports",
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(12.dp))

        OutlinedButton(
            onClick = onGoHome,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("btn_go_home")
        ) {

            Text(
                "Back to Home",
                color = StreetGreenPrimary,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}