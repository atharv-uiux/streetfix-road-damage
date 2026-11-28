# StreetFix – Report, Track, Fixed

StreetFix is a modern, responsive, and robust civic infrastructure reporting and road damage management Android application built with Kotlin, Jetpack Compose, and Material Design 3, backed by Firebase Cloud Firestore and Authentication.

## Features Overview

### 1. Citizen User Application
- **Live Splash Screen**: Brand animation with tagline "Report. Track. Fixed." and road repair illustration.
- **Flexible Authentication**: Google Sign-In with Credential Manager, email/password registration, and phone OTP verification flow.
- **Home Dashboard**: Quick overview cards (My Reports, In Progress, Fixed), prominent "Report Road Damage" action, and recent complaints list.
- **5-Step Damage Reporting Wizard**:
  - **Step 1: Photo**: Camera capture or gallery selection with immediate photo preview and retake option.
  - **Step 2: Location**: Automated high-precision GPS detection via `FusedLocationProviderClient`, geocoded street address, interactive coordinates adjustment, and vector road map preview.
  - **Step 3: Details**: Category selection (Pothole, Road Crack, Broken Sign, Drainage, etc.), severity rating (Low, Medium, High), and detailed description.
  - **Step 4: Preview & Submit**: Comprehensive review of all inputs before submission.
  - **Step 5: Confirmation**: Success animation with unique Tracking ID (#SFX-XXXX).
- **My Reports**: Searchable and filterable archive with status chips (Reported, In Progress, Resolved).
- **Report Details**: Real-time status timeline (Reported -> In Progress -> Resolved), photos, GPS coordinates, and assigned municipal repair crew details.
- **Notifications**: Updates delivered when report status changes or repair teams are dispatched.
- **User Profile**: Account management, civic report stats, Help & Support, and demo role switcher.

### 2. Municipal Admin Command Center
- **Executive Dashboard**: Real-time KPIs (Total, Reported, In Progress, Resolved, Severity Breakdown).
- **Interactive Visualizations**:
  - **Severity Doughnut Chart**: High (Red), Medium (Orange), Low (Green).
  - **Weekly Damage Trend Line Chart**: Dynamic curve showing inflow of daily citizen reports.
- **Complaints Management**: Search by ID, street name, or reporter with dual-axis filtering by status and severity.
- **Complaint Details & Dispatch**: Full citizen details, damage photo, GPS coordinates, repair unit assignment dialog, supervisor dispatch notes, and 1-tap status updates.
- **GIS Damage Map View**: Stylized city map canvas with color-coded severity markers and tap-to-inspect bottom cards.
- **Repair Teams Management**: Manage specialized road maintenance units (Alpha Rapid Repair, Drainage Specialists) with contact info and assignment tracking.
- **User Management**: View registered citizens and system administrators.

## Getting Started

### Prerequisites
- Android Studio Ladybug (2024.2+) or later.
- JDK 17 or later.
- Android SDK Platform 34 or higher.

### Running in Android Studio
1. Clone or extract the project.
2. Open Android Studio and select **Open**, navigating to the project directory.
3. Gradle will automatically sync all dependencies.
4. Select an Android emulator (API 34+) or connected physical device.
5. Click the green **Run (Play)** button or press `Shift + F10`.

### Testing User and Admin Views
You can toggle between **Citizen View** and **Admin View** seamlessly at any time using the quick role switch button in the top app bar or inside the Profile tab.
