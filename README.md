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
## Screenshots

### Citizen User Application

| Splash Screen || Login Screen |
| :---: | :---: | :---: |
| ![Splash Screen](screenshots/splash-screen.png) |  | ![Login Screen](screenshots/login-screen.png) |

| GPS Permission | Home Screen | Location Screen |
| :---: | :---: | :---: |
| ![GPS Permission](screenshots/gps-permission.png) | ![Home Screen](screenshots/home-screen.png) | ![Location Screen](screenshots/location-screen.png) |

| Report Photo Capture | Report Preview Submit | Submission Confirmation |
| :---: | :---: | :---: |
| ![Report Photo Capture](screenshots/report-photo-capture.png) | ![Report Preview Submit](screenshots/report-preview-submit.png) | ![Submission Confirmation](screenshots/submission-confirmation.png) |

| My Reports | Complaint Details | Notifications |
| :---: | :---: | :---: |
| ![My Reports](screenshots/my-reports.png) | ![Complaint Details](screenshots/complaint-details.png) | ![Notifications](screenshots/notifications.png) |

| User Profile | App Installation Scan | App Installation Complete |
| :---: | :---: | :---: |
| ![User Profile](screenshots/user-profile.png) | ![App Installation Scan](screenshots/app-installation-scan.png) | ![App Installation Complete](screenshots/app-installation-complete.png) |

### Municipal Admin Command Center

| Admin Login | Admin Dashboard | Admin Dashboard Overview |
| :---: | :---: | :---: |
| ![Admin Login](screenshots/admin-login.png) | ![Admin Dashboard](screenshots/admin-dashboard.png) | ![Admin Dashboard Overview](screenshots/admin-dashboard-overview.png) |

| Admin Dashboard KPIs | Admin Complaints List | Admin Review Complaint Left |
| :---: | :---: | :---: |
| ![Admin Dashboard KPIs](screenshots/admin-dashboard-kpis.png) | ![Admin Complaints List](screenshots/admin-complaints-list.png) | ![Admin Review Complaint Left](screenshots/admin-review-complaint-left.png) |

| Admin Review Complaint Right | Admin Complaint Tracking | Admin Damage Map |
| :---: | :---: | :---: |
| ![Admin Review Complaint Right](screenshots/admin-review-complaint-right.png) | ![Admin Complaint Tracking](screenshots/admin-complaint-tracking.png) | ![Admin Damage Map](screenshots/admin-damage-map.png) |

| Admin GIS Map View | Admin Repair Teams | Admin Users |
| :---: | :---: | :---: |
| ![Admin GIS Map View](screenshots/admin-gis-map-view.png) | ![Admin Repair Teams](screenshots/admin-repair-teams.png) | ![Admin Users](screenshots/admin-users.png) |

| Admin Weekly Trend |
| :---: |
| ![Admin Weekly Trend](screenshots/admin-weekly-trend.png) |
```[cite: 2]

`screenshots/` folder GitHub var push zala ahe ka, ki adhi folder push karaycha ahe?
