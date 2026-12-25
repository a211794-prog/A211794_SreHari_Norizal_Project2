# A211794_SreHari_Norizal_Project2 — Hi-Res Acoustic Wellness Player

**Course:** TTTM2213 Mobile Application Programming (FTSM, Universiti Kebangsaan Malaysia)  
**Student:** Sre Hari A/L Vallyappan (`A211794`)  
**Lecturer:** Dr. Norizal  
**SDG Theme:** **SDG 3 — Good Health and Well-being** (Preventing noise-induced hearing loss from prolonged listening above 85 dB)

## Problem Statement
University students frequently use earphones during noisy commutes, rain, or long study sessions and turn playback past the WHO safe threshold of **85 dB**. Extending Project 1 into a connected, hardware-aware app helps listeners monitor movement-induced volume risk, factor in outdoor wind/rain ambient noise, keep offline exposure logs, and share safe-listening pledges with peers.

## Key Features (8 Screens)
1. **Home Dashboard** — SDG 3 summary, local SQLite metrics, live status of all 4 pillars, and quick navigation.
2. **Log Listening Session** — Add tracks/focus goals, EQ preset, output gear, duration, and estimated dB with optional cloud sync.
3. **WHO 85 dB Safety Calculator** — Computes max safe listening duration and daily noise dose using the 3 dB exchange rate (`480 * 2^((85 - dB)/3)`).
4. **Room Session History** — Offline SQLite list backed by reactive `Flow` -> `StateFlow` with filters, completion checkbox, delete, and 1-tap demo seeding.
5. **Session Details** — Edit/update Room records, delete locally, or push any saved session to Firebase Firestore.
6. **Motion Risk Sensor (`TYPE_ACCELEROMETER`)** — Real-time X/Y/Z acceleration, magnitude, dynamic delta above gravity, and Stationary / Moderate / High motion warnings.
7. **Live Ambient API (`Open-Meteo` via Retrofit)** — Fetches live temperature, humidity, wind speed, rain, and weather code for UKM Bangi, Bukit Mertajam, or Suria KLCC and recommends a safe volume cap.
8. **Community Cloud Feed (Firebase Firestore)** — Real-time listener (`addSnapshotListener`) displaying shared safe-listening pledges, cheer counter, publish form, and delete.

## Tech Stack
- **Language & UI:** Kotlin 2.2.10, Jetpack Compose (BOM `2026.02.01`), Material 3, Navigation Compose `2.8.9`
- **Architecture:** MVVM (`AndroidViewModel`, `StateFlow`, `Flow`, Repository pattern)
- **Local Persistence:** Room `2.7.1` (`@Entity`, `@Dao`, Singleton `RoomDatabase`)
- **REST API:** Retrofit `2.11.0` + Gson Converter (`https://api.open-meteo.com/v1/forecast`, no API key needed)
- **Hardware Sensor:** Android `SensorManager` (`Sensor.TYPE_ACCELEROMETER`, lifecycle-aware `DisposableEffect`)
- **Cloud Database:** Firebase Cloud Firestore (Firebase BoM `34.6.0`, collection `community_sessions`)
- **Build Tools:** AGP `9.5.3`, `com.android.legacy-kapt` `9.5.3`, Google Services `4.4.4`, `compileSdk 37`, `minSdk 24`

## Setup Instructions
1. Create a new **Empty Activity** project in Android Studio named `A211794_SreHari_Norizal_Project2` using package name:
   `com.example.a211794_srehari_norizal_project2`
2. Unzip the source pack directly on top of that project folder (replacing `gradle/libs.versions.toml`, `build.gradle.kts`, `app/build.gradle.kts`, and `app/src/main/...`).
3. Create a Firebase project in the [Firebase Console](https://console.firebase.google.com/), register an Android app with package name `com.example.a211794_srehari_norizal_project2`, download **`google-services.json`**, and place it at **`app/google-services.json`**.
4. Enable **Cloud Firestore** in **Test Mode** during evaluation, with collection name `community_sessions`.
5. Sync Gradle and run on **POCO X5 Pro 5G** (primary) or Android Emulator **Medium Phone** (backup; use *Extended Controls → Virtual Sensors* to test accelerometer motion).

## Quick Live-Edit Reference
- **Room query / schema:** `data/local/AcousticSessionDao.kt`, `data/local/AcousticSessionEntity.kt`
- **Sensor thresholds:** `sensor/MotionSensorManager.kt` (`MODERATE_MOTION_THRESHOLD`, `HIGH_MOTION_THRESHOLD`)
- **Open-Meteo endpoint / coordinates:** `data/remote/WeatherApiService.kt`, `data/remote/WeatherResponse.kt`
- **Firestore collection / payload:** `data/cloud/FirestoreRepository.kt` (`COLLECTION_NAME`)

## AI Assistance Acknowledgement
Portions of UI scaffolding, architecture layout, and documentation were drafted with assistance from Google Gemini and reviewed, integrated, and tested by Sre Hari A/L Vallyappan (A211794).
