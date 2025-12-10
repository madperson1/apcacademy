# APC Academy - Android App

A native Android application for APC Academy built with Kotlin and Jetpack Compose.

## Features

- 🎨 Modern Material 3 UI with Jetpack Compose
- 🔐 Firebase Authentication (Email & Google Sign-In)
- 📚 Offline-first architecture with Room Database
- 🎥 Video lecture streaming
- 💬 Comments and interaction system
- 🛒 Session-based content access

## Tech Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose + Material 3
- **Architecture**: MVVM with Clean Architecture
- **DI**: Hilt (Dagger)
- **Database**: Room (local cache)
- **Backend**: Firebase Realtime Database
- **Authentication**: Firebase Auth
- **Image Loading**: Coil
- **Async**: Kotlin Coroutines + Flow

## Building

### Using GitHub Actions (Recommended)
Push to the `main` or `master` branch and the APK will be built automatically.
Download from the "Actions" tab → Select the latest workflow → Download "APC-Academy-Debug-APK"

### Local Build
```bash
./gradlew assembleDebug
```

## Requirements

- Android 7.0 (API 24) or higher
- Internet connection for initial login and video streaming

## License

Proprietary - APC Academy
