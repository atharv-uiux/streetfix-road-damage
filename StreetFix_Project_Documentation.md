# StreetFix – Complete Road Damage Reporting and Management System
## Project Documentation & Architecture Specification

---

### 1. Project Introduction
**StreetFix – Report, Track, Fixed** is a professional, full-featured Android application designed to bridge the communication gap between citizens and municipal road maintenance authorities. Road damage—such as potholes, alligator cracks, storm drain flooding, collapsed curbs, and damaged signs—presents severe safety hazards and infrastructure wear. StreetFix streamlines civic reporting by offering an intuitive multi-step reporting wizard with GPS location capture, camera photo uploads, real-time status tracking, and a comprehensive administrative dashboard for municipal oversight and repair crew dispatching.

---

### 2. Project Objectives
- Empower citizens to report hazardous road conditions with real-time GPS coordinates and photo evidence in under 60 seconds.
- Provide municipal supervisors with an executive Admin Command Center featuring live KPIs, severity doughnut charts, weekly inflow trends, and GIS mapping.
- Ensure automated two-way synchronization: when a citizen reports damage, it immediately arrives in the Admin Complaints Queue; when an admin dispatches a crew or resolves an issue, the citizen receives instant status timeline updates and notifications.
- Enforce secure role-based access control (Citizens vs. Municipal Administrators).
- Provide offline and low-connectivity resiliency so user records and drafts are never lost.

---

### 3. Technologies Used
- **Language**: Kotlin 2.2.10 (with Java interop support).
- **UI Framework**: Jetpack Compose with Material Design 3 (M3).
- **Architecture**: Model-View-ViewModel (MVVM) with StateFlow and Kotlin Coroutines.
- **Backend & Database**: Firebase Cloud Firestore (real-time snapshot synchronization).
- **Authentication**: Firebase Authentication with Jetpack Credential Manager Google Sign-In and Email/Password options.
- **Location & Telemetry**: Google Play Services Location (`FusedLocationProviderClient`) and Android Geocoder.
- **Image Capture & Rendering**: Android ActivityResultContracts Photo Picker, Camera Intent with FileProvider, and Coil Image Loader.
- **Data Visualization**: Custom Canvas-rendered vector charts (Doughnut Severity Breakdown & Curved Trend Line Chart).

---

### 4. Complete Application Architecture
StreetFix follows the Clean MVVM architecture pattern:
```
┌────────────────────────────────────────────────────────┐
│                   Jetpack Compose UI                   │
│   (Splash, Auth, UserHome, CreateReport, AdminPanel)   │
└───────────────────────────▲────────────────────────────┘
                            │ (StateFlow / UI Events)
┌───────────────────────────┴────────────────────────────┐
│                  StreetFixViewModel                    │
│   (Report draft state, Location, Filters, Navigation)   │
└───────────────────────────▲────────────────────────────┘
                            │ (Coroutines / Flows)
┌───────────────────────────┴────────────────────────────┐
│                    Repository Layer                    │
│  ├── AuthRepository (Google Sign-In, Role Auth)        │
│  ├── ReportRepository (Firestore Snapshots & Writes)   │
│  ├── RepairTeamRepository (Units Management)           │
│  └── NotificationRepository (FCM / Status Alerts)      │
└───────────────────────────▲────────────────────────────┘
                            │
┌───────────────────────────┴────────────────────────────┐
│               Data Sources & Hardware APIs             │
│  ├── Firebase Cloud Firestore & Auth                   │
│  ├── FusedLocationProviderClient (GPS)                 │
│  └── CameraX / Media Store / Android FileProvider      │
└────────────────────────────────────────────────────────┘
```

---

### 5. User Application Workflow
1. **Splash Screen**: Animated logo, brand tagline, and automatic authentication check.
2. **Registration / Login**: Interactive Google Sign-In via Credential Manager, email/password fallback, or direct demo bypass.
3. **User Home Dashboard**:
   - Personalized welcome greeting and user avatar.
   - Hero banner with quick "Report Road Damage" action.
   - Quick KPI cards for "My Reports", "In Progress", and "Fixed".
   - Recent complaints list with status chips and severity badges.
4. **Multi-Step Road Damage Reporting Wizard**:
   - **Step 1 – Photo**: Capture camera photo or select from gallery with instant preview and retake support.
   - **Step 2 – Location**: Automatic GPS detection via `FusedLocationProviderClient`, geocoded street address, interactive canvas map, and coordinates adjustment.
   - **Step 3 – Details**: Selection of damage category (Pothole, Road Crack, Broken Sign, Drainage, etc.), severity rating (Low, Medium, High), and detailed description.
   - **Step 4 – Preview & Submit**: Comprehensive review of all entered details before sending.
   - **Step 5 – Success Screen**: Animated confirmation with unique Tracking ID (#SFX-XXXX), with direct links to "View My Reports" and "Go to Home".
5. **My Reports Screen**: Searchable, filterable archive of all reports submitted by the citizen with status chips (Reported, In Progress, Resolved).
6. **Report Details Screen**: Full dossier including photos, GPS coordinates, interactive 3-stage status timeline, assigned repair unit, and administrative notes.
7. **Notifications Screen**: Real-time log of report submissions, repair team assignments, and resolution notices.
8. **User Profile**: Account details, report statistics, Help & Support guide, About StreetFix, and testing role switcher.

---

### 6. Admin Panel Workflow
1. **Admin Authorization**: Verified supervisor access opens the Admin Command Center automatically.
2. **Admin Dashboard**:
   - Real-time KPIs for Total, Reported, In Progress, Resolved, and Severity counts.
   - Reports by Severity Doughnut Chart.
   - Weekly Damage Inflow Trend Line Chart.
   - Recent complaints feed with quick review access.
3. **Complaint Management Screen**:
   - Full search by report ID, street name, or citizen name.
   - Dual-row filtering by status (Reported, In Progress, Resolved) and severity (High, Medium, Low).
4. **Complaint Details Review**:
   - Full citizen contact info (Name, Email, Phone, UID).
   - High-resolution road damage photo and exact coordinates.
   - Interactive status buttons: "Mark as Reported", "Mark as In Progress", "Mark as Resolved".
   - Repair Team Assignment dialog to assign specialized units.
   - Supervisor dispatch notes.
5. **Admin GIS Map View**:
   - Stylized city map canvas placing real-time road damage pins.
   - Color-coded severity pins: Red (High), Orange (Medium), Green (Low).
   - Category filtering chips and inspection bottom card.
6. **Repair Team Management**:
   - Active units list with status (Available, On Site, Busy) and assigned complaint count.
   - Add new repair team with dispatch contact phone.
7. **User Management**:
   - Registered citizens and administrators list with report counts.

---

### 7. Firebase Authentication Setup
- **Google Sign-In**: Integrated using Jetpack `CredentialManager` with `GetSignInWithGoogleOption` utilizing the client ID configured in `app/google-services.json`.
- **Role Verification**: On successful login, the app checks the user's document in Firestore (`/users/{uid}`) to extract the `role` field ("user" vs "admin").
- **Interactive Switcher**: A demo switcher button is built into the top app bar and profile screen to allow instant evaluation and testing of both User and Admin interfaces.

---

### 8. Firestore Database Setup
- Database ID: `ai-studio-android-streetfi-e51378cf-bc6e-4a36-b09e-c180fb3d7c40`
- Configured in `app/src/main/res/values/firebase_applet_config.xml` and initialized via `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), dbId)`.

---

### 9. Firebase Storage Setup
- Cloud bucket configured in `google-services.json` (`gen-lang-client-0857187310.firebasestorage.app`).
- Captured photos are stored in app cache and uploaded with download URLs recorded in Firestore.

---

### 10. Firebase Messaging Setup
- Notification records are persisted in Firestore under `/notifications/{notificationId}` and streamed via real-time listeners.
- Android 13+ `POST_NOTIFICATIONS` runtime permission is configured in `AndroidManifest.xml`.

---

### 11. Google Maps & Location Integration
- **FusedLocationProviderClient**: High-accuracy GPS fixes requested via `getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY)`.
- **Geocoder**: Reverse geocodes coordinates to street names and municipal districts.
- **GIS Map**: Custom canvas-rendered map showing road networks and colored severity markers.

---

### 12. Camera Integration
- Camera permission requested via `rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission())`.
- Image capture performed via `ActivityResultContracts.TakePicturePreview()` and Gallery picking via `ActivityResultContracts.PickVisualMedia()`.
- FileProvider declared in `AndroidManifest.xml` with `res/xml/file_paths.xml`.

---

### 13. Firestore Collection Structure
```
/users/{userId}
  ├── uid: String
  ├── fullName: String
  ├── email: String
  ├── phone: String
  ├── role: "user" | "admin"
  ├── profileImage: String
  └── createdAt: Timestamp

/reports/{reportId}
  ├── reportId: String (e.g. "SFX-8921")
  ├── userId: String
  ├── userName: String
  ├── userEmail: String
  ├── photoUrl: String
  ├── description: String
  ├── category: String ("Pothole", "Road Crack", etc.)
  ├── severity: "Low" | "Medium" | "High"
  ├── latitude: Double
  ├── longitude: Double
  ├── address: String
  ├── status: "Reported" | "In Progress" | "Resolved"
  ├── assignedTeamId: String
  ├── assignedTeamName: String
  ├── adminNotes: String
  ├── createdAt: Timestamp
  └── updatedAt: Timestamp

/notifications/{notificationId}
  ├── notificationId: String
  ├── userId: String
  ├── reportId: String
  ├── title: String
  ├── message: String
  ├── isRead: Boolean
  └── createdAt: Timestamp

/repairTeams/{teamId}
  ├── teamId: String (e.g. "TEAM-01")
  ├── teamName: String
  ├── contactNumber: String
  ├── assignedReports: Int
  ├── status: "Available" | "On Site" | "Busy"
  └── createdAt: Timestamp
```

---

### 14. Security Rules (`firestore.rules`)
```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    function isAuthenticated() { return request.auth != null; }
    function isOwner(userId) { return isAuthenticated() && request.auth.uid == userId; }
    function isAdmin() {
      return isAuthenticated() && (
        request.auth.token.admin == true ||
        (exists(/databases/$(database)/documents/users/$(request.auth.uid)) &&
         get(/databases/$(database)/documents/users/$(request.auth.uid)).data.role == 'admin')
      );
    }

    match /users/{userId} {
      allow read: if isOwner(userId) || isAdmin();
      allow create: if isOwner(userId);
      allow update: if isOwner(userId) || isAdmin();
      allow delete: if isAdmin();
    }

    match /reports/{reportId} {
      allow read: if isAuthenticated();
      allow create: if isAuthenticated() && request.resource.data.userId == request.auth.uid;
      allow update: if isAdmin() || (isAuthenticated() && resource.data.userId == request.auth.uid);
      allow delete: if isAdmin() || (isAuthenticated() && resource.data.userId == request.auth.uid);
    }

    match /notifications/{notificationId} {
      allow read: if isAuthenticated() && (resource.data.userId == request.auth.uid || isAdmin());
      allow create: if isAuthenticated();
      allow update: if isAuthenticated() && (resource.data.userId == request.auth.uid || isAdmin());
    }

    match /repairTeams/{teamId} {
      allow read: if isAuthenticated();
      allow write: if isAdmin();
    }
  }
}
```

---

### 15. Android Permissions
Declared in `AndroidManifest.xml`:
- `android.permission.INTERNET`
- `android.permission.ACCESS_NETWORK_STATE`
- `android.permission.ACCESS_FINE_LOCATION`
- `android.permission.ACCESS_COARSE_LOCATION`
- `android.permission.CAMERA`
- `android.permission.POST_NOTIFICATIONS`

---

### 16. Complete Project Folder Structure
```
StreetFix/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/
│   │   │   │   ├── MainActivity.kt
│   │   │   │   ├── data/
│   │   │   │   │   ├── firebase/FirebaseManager.kt
│   │   │   │   │   ├── model/Models.kt
│   │   │   │   │   └── repository/
│   │   │   │   │       ├── AuthRepository.kt
│   │   │   │   │       ├── ReportRepository.kt
│   │   │   │   │       ├── RepairTeamRepository.kt
│   │   │   │   │       └── NotificationRepository.kt
│   │   │   │   └── ui/
│   │   │   │       ├── components/CommonComponents.kt
│   │   │   │       ├── navigation/NavigationState.kt
│   │   │   │       ├── screens/
│   │   │   │       │   ├── SplashScreen.kt
│   │   │   │       │   ├── AuthScreens.kt
│   │   │   │       │   ├── UserHomeScreen.kt
│   │   │   │       │   ├── CreateReportScreen.kt
│   │   │   │       │   ├── MyReportsScreen.kt
│   │   │   │       │   ├── ReportDetailsScreen.kt
│   │   │   │       │   ├── NotificationsScreen.kt
│   │   │   │       │   ├── UserProfileScreen.kt
│   │   │   │       │   ├── AdminDashboardScreen.kt
│   │   │   │       │   ├── AdminComplaintsScreen.kt
│   │   │   │       │   ├── AdminComplaintDetailsScreen.kt
│   │   │   │       │   ├── AdminMapViewScreen.kt
│   │   │   │       │   ├── AdminRepairTeamsScreen.kt
│   │   │   │       │   └── AdminUsersScreen.kt
│   │   │   │       ├── theme/
│   │   │   │       │   ├── Color.kt
│   │   │   │       │   ├── Theme.kt
│   │   │   │       │   └── Type.kt
│   │   │   │       └── viewmodel/StreetFixViewModel.kt
│   │   │   ├── res/
│   │   │   │   ├── drawable/ (App icons & hero illustrations)
│   │   │   │   ├── mipmap-* / (Adaptive & raster icons)
│   │   │   │   ├── values/ (colors.xml, strings.xml, firebase_applet_config.xml)
│   │   │   │   └── xml/ (file_paths.xml, backup rules)
│   │   │   └── AndroidManifest.xml
│   │   └── test/java/com/example/ (Unit and Robolectric tests)
│   ├── build.gradle.kts
│   └── google-services.json
├── gradle/libs.versions.toml
├── firebase.json
├── firebase-blueprint.json
├── firestore.rules
└── settings.gradle.kts
```

---

### 17. How to Build and Run in Android Studio
1. Open Android Studio (Ladybug / Iguana or later).
2. Select **File -> Open** and choose the project root folder.
3. Wait for Gradle sync to complete.
4. Ensure an Android Virtual Device (AVD) running API 34+ or physical device with Developer Options and USB Debugging enabled is selected.
5. Click **Run 'app'** (Shift + F10).
6. To build APK: **Build -> Build Bundle(s) / APK(s) -> Build APK(s)**.
