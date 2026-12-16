# TRENVO - Train & Evolve
 A Modern, minimal workout tracking application.


<p align="center">
  <img src="c1.png" height="300" alt="App Screenshot 1"/>
  <img src="c2.png" height="300" alt="App Screenshot 2"/>
</p>

## 🚀 Features

- **Workout Tracking**: Create, manage, and track workout sessions in real-time
- **Exercise Management**: Add exercises with sets, reps, and weights
- **Progress History**: View workout history and track fitness progress over time
- **Streak Tracking**: Monitor workout consistency with streak data
- **Google Sign-In**: Secure authentication using Google OAuth
- **Firebase Integration**: Firestore-backed user and workout data
- **Local Persistence**: Room database for on-device workout data
- **Modern UI**: Beautiful, responsive interface built with Material Design 3

## 🛠️ Technologies & Tools

### Tech Stack
- **Kotlin**, **Jetpack Compose**, **Material Design 3**
- **MVVM** & **Clean Architecture**
- **Repository Pattern** with **Hilt** (Dependency Injection)
- **Room**, **Navigation Compose**, **ViewModel**
- **Firebase Authentication (Google Sign-In)** & **Cloud Firestore**
- **Kotlin Coroutines**, **Coil**, **Material Icons**
- **Gradle (Kotlin DSL)** & **Version Catalogs**


## 🏗️ Project Structure

```
app/src/main/java/com/example/fitness/
├── data/                    # Data layer
│   ├── dao/                # Room DAOs for database operations
│   ├── entity/             # Database entities
│   ├── relations/          # Database relations
│   ├── AppDatabase.kt      # Room database configuration
│   ├── Auth.kt             # Firebase authentication logic
│   ├── UserRepository.kt   # User data repository
│   └── WorkoutRepository.kt # Workout data repository
├── di/                      # Dependency injection
│   └── AppModule.kt        # Hilt dependency providers
├── model/                   # Domain models
│   ├── User.kt
│   ├── Workout.kt
│   └── Streak.kt
├── ui/                      # UI layer
│   ├── screens/            # Compose screens
│   │   ├── HomeScreen.kt
│   │   ├── WorkoutSelectScreen.kt
│   │   ├── ActiveWorkoutScreen.kt
│   │   ├── WorkoutDetailScreen.kt
│   │   ├── WorkoutListScreen.kt
│   │   └── Login.kt
│   ├── theme/              # Material Design theme
│   │   ├── Color.kt
│   │   ├── Theme.kt
│   │   └── Type.kt
│   ├── MainViewModel.kt      # Main ViewModel
│   └── Navigation.kt         # Compose navigation
├── MainActivity.kt          # Main activity with navigation
└── MyApp.kt                # Application class with Hilt
```
## 🔧 Setup Instructions

1. **Clone the repository**
   ```bash
   git clone https://github.com/mee-lan/trenvo.git
   cd trenvo
   ```

2. **Open in Android Studio**
   - Open Android Studio
   - Select "Open an existing project"
   - Navigate to the cloned directory
   - Use JDK 17 or 21 for Gradle and install Android SDK Platform 36

3. **Configure Firebase**
   - Create a Firebase project at [Firebase Console](https://console.firebase.google.com/)
   - Add an Android app to your Firebase project
   - Use package name `com.example.fitness`
   - Download `google-services.json`
   - Place it in the `app/` directory
   - Enable Firebase Authentication (Google Sign-In)
   - Register your signing certificate's SHA-1 and download the updated configuration
   - Enable Cloud Firestore

4. **Build and Run**
   ```bash
   ./gradlew build
   ./gradlew installDebug
   ```

## 📱 Minimum Requirements

- **Min SDK**: 31 (Android 12)
- **Target SDK**: 36
- **Compile SDK**: 36

## 🧪 Testing

The Gradle unit and instrumented test folders currently contain generated example
tests. Use the ADB functional smoke test below for workout flows, and verify
authentication and cloud synchronization separately before distributing an APK.

Run tests:
```bash
./gradlew test              # Unit tests
./gradlew connectedAndroidTest  # Instrumented tests
./gradlew :app:lintRelease     # Release static analysis
```

An ADB-driven functional smoke test is available in
[`tools/workout_smoke.py`](tools/workout_smoke.py). With Python 3.12+, install
`tools/smoke-requirements.txt` in a virtual environment, then run:

```bash
python tools/workout_smoke.py \
  --adb /path/to/Android/Sdk/platform-tools/adb \
  --serial DEVICE_SERIAL \
  --output /private/path/outside-this-checkout/new-test-run
```

The phone must be unlocked with the debug app signed in and no active workout.
The test backs up the app privately, creates one uniquely named QA workout and
custom exercise, tests search, six sets, decimal weights, notes, history, and
restart persistence, and verifies that existing database rows remain unchanged.
It leaves the QA records for review. Results and snapshots stay in the private
output directory. Google sign-in prompts, account switching, offline sync, and
release-certificate authentication require separate checks.

## 📦 Build Variants

- **Debug**: Development build with debugging enabled
- **Release**: Release build with minification disabled. APK signing is performed locally through Android Studio.

See [Signed APK preparation](docs/release.md) for signing, Firebase setup, and the manual verification checklist.

## 🔐 Security Features

- Secure authentication with Firebase
- Room stores data in the app's private storage; database encryption is not configured
- Release code obfuscation is not enabled
- Firebase configuration and release signing files are excluded from Git
- Room currently uses destructive migration fallback; a schema upgrade may reset local data

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

```
MIT License

Copyright (c) 2025 Milan Gyawali

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction...
```

## 👨‍💻 Author

**Milan Gyawali**
