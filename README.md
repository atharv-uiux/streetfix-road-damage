# StreetFix – Road Damage Complaint System

A dual-interface civic infrastructure reporting and municipal resolution platform built with an **Android mobile application (Java & XML)** for citizens and an **administrator command/dashboard interface** backed by **Firebase Authentication, Cloud Firestore, and Firebase Cloud Storage**.

---

## 📌 Overview

Road infrastructure issues such as potholes, broken pavements, surface cracks, drainage/flooding, and damaged street fixtures create safety hazards and commuter delays. Manual complaint registers or uncoordinated phone calls make tracking and prioritization difficult for municipal authorities.

**StreetFix** bridges citizens and municipal repair teams by enabling location-aware photo reporting, severity tagging, live status tracking, GIS map visualization, and repair crew dispatch.

---

## 🛠️ Tech Stack

* **Mobile Frontend:** Android (Java, XML)
* **Backend & Auth:** Firebase Authentication (Login / OTP verification)
* **Database:** Firebase Cloud Firestore (NoSQL document collections)
* **Media Storage:** Firebase Cloud Storage (Road damage photographs)
* **IDE:** Android Studio (JDK)

---

## ✨ Key Features

### Citizen Mobile App
* **User Authentication:** Sign up / log in with OTP verification and profile management.
* **4-Step Road Damage Reporting:**
  1. Capture photo via camera or select from gallery.
  2. Automatically fetch GPS coordinates (latitude/longitude) and detected street address.
  3. Select damage category (e.g., *Pothole, Road Crack, Drainage / Flooding, Broken Sign, Street Light, Damaged Curb, Debris / Hazard*), severity level (*Low, Medium, High*), and description.
  4. Preview details, submit complaint, and receive a tracking ID.
* **Complaint Tracking & History:** View submitted complaints in **My Reports**, filter by status (*Reported, In Progress, Resolved*), and inspect report details.
* **Real-Time Notifications:** Receive updates when a complaint is logged, assigned to a repair crew, or resolved.

### Municipal Admin & Supervisor Interface
* **Command Dashboard:** View real-time complaint counts, status overview (*Total, Reported, In Progress, Resolved*), severity breakdown (*High, Medium, Low*), and damage inflow trends.
* **Complaint Management:** Search and filter complaints by ID, street, reporter, status, or severity, and review full complaint evidence.
* **GIS Damage Map:** Visualize reported damage locations on a map with severity/category legends.
* **Repair Teams & User Management:** Manage municipal repair units (*On Site, Busy, Available*), assign crews with dispatch notes, update complaint statuses, and view registered accounts.

---

## 🗄️ Firestore Database Collections

| Collection | Purpose |
| :--- | :--- |
| `admins` | Administrator accounts, roles, permissions, and login metadata |
| `users` | Citizen reporter profiles and account status |
| `reports` | Road damage complaints, GPS coordinates, photo URLs, severity, and status |
| `repairTeams` | Municipal repair units, contact info, availability, and assigned reports |
| `reportUpdates` | Audit/status history logs for complaint updates |
| `notifications` | In-app notifications and read states |
| `fcmTokens` | Device push-notification tokens |
| `appSettings` | Global application configuration and maintenance mode |

---

## 📸 Application Screenshots

### 1. App Installation, Splash & Login
| App Install (Scan) | App Install (Complete) | Splash Screen |
| :---: | :---: | :---: |
| ![App Install Scan](docs/screenshots/03_app_install_scan.png) | ![App Install Complete](docs/screenshots/04_app_install_complete.png) | ![Splash Screen](docs/screenshots/05_splash_screen.png) |

| User Login | Citizen Home Screen | User Profile |
| :---: | :---: | :---: |
| ![User Login](docs/screenshots/01_login_screen.png) | ![Citizen Home](docs/screenshots/06_citizen_home_screen.png) | ![User Profile](docs/screenshots/14_user_profile_screen.png) |

### 2. 4-Step Road Damage Reporting Flow
| Step 1: Photo Capture | Step 2: GPS Permission | Step 2: Location Detected |
| :---: | :---: | :---: |
| ![Photo Capture](docs/screenshots/07_report_step1_photo.png) | ![GPS Permission](docs/screenshots/08_report_step2_gps_permission.png) | ![Location Detected](docs/screenshots/09_report_step2_location_detected.png) |

| Step 3: Damage Details | Step 4: Preview & Submit | Report Submitted |
| :---: | :---: | :---: |
| ![Damage Details](docs/screenshots/10_report_step3_damage_details.png) | ![Preview & Submit](docs/screenshots/11_report_step4_preview_submit.png) | ![Report Submitted](docs/screenshots/12_report_submitted_confirmation.png) |

### 3. Reports History & Notifications
| My Reports | Notifications |
| :---: | :---: |
| ![My Reports](docs/screenshots/13_my_reports_list.png) | ![Notifications](docs/screenshots/15_notifications_screen.png) |

### 4. Admin Command Center, GIS Map & Dispatch
| Admin Login | Admin Dashboard Overview | Admin Command Center |
| :---: | :---: | :---: |
| ![Admin Login](docs/screenshots/16_admin_login_screen.png) | ![Admin Dashboard Overview](docs/screenshots/02_admin_dashboard_overview.png) | ![Admin Command Center](docs/screenshots/17_admin_command_center.png) |

| Complaint Manager | GIS Damage Map | Active Reports Dashboard |
| :---: | :---: | :---: |
| ![Complaint Manager](docs/screenshots/18_admin_complaint_manager.png) | ![GIS Damage Map](docs/screenshots/19_gis_damage_map.png) | ![Active Reports Dashboard](docs/screenshots/22_active_reports_dashboard.png) |

| Repair Teams Management | User Management | Active GIS Map Pins |
| :---: | :---: | :---: |
| ![Repair Teams](docs/screenshots/20_repair_teams_management.png) | ![User Management](docs/screenshots/21_user_management_screen.png) | ![Active GIS Map Pins](docs/screenshots/23_active_gis_map_pins.png) |

| Review Complaint & Dispatch |
| :---: |
| ![Review Complaint & Dispatch](docs/screenshots/24_review_complaint_dispatch.png) |
---

## 🚀 Getting Started (Android Studio + Firebase)

1. Clone or extract the project repository and open it in **Android Studio**.
2. Create a Firebase project in the **Firebase Console** and enable:
   * **Firebase Authentication**
   * **Cloud Firestore**
   * **Firebase Cloud Storage**
3. Download `google-services.json` from Firebase and place it inside the `app/` directory.
4. Enable Location/GPS and Camera permissions on your test Android device or emulator, sync Gradle, and run the app.

---

## 🎓 Academic Context

Developed as a Mini Project for **MCA (Master of Computer Applications)** at **KIT's Institute of Management Education and Research (Autonomous), Kolhapur** (2026–2027).
