# Fitness Tracker - Android Application

A modern Android fitness tracking application built with Jetpack Compose and following clean architecture principles. This portfolio project demonstrates professional Android development practices and modern tech stack implementation.

## 📱 Screenshots

<p align="center">
  <img src="c1.png" width="400" alt="App Screenshot 1"/>
  <img src="c2.png" width="400" alt="App Screenshot 2"/>
</p>

## 🚀 Features

- **Workout Tracking**: Create, manage, and track workout sessions in real-time
- **Exercise Management**: Add exercises with sets, reps, and weights
- **Progress History**: View workout history and track fitness progress over time
- **Streak Tracking**: Monitor workout consistency with streak data
- **Google Sign-In**: Secure authentication using Google OAuth
- **Cloud Sync**: Seamless data synchronization across devices using Firebase
- **Offline Support**: Local database caching with Room for offline access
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
│   └── HomeScreenViewModel.kt # Main ViewModel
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

3. **Configure Firebase**
   - Create a Firebase project at [Firebase Console](https://console.firebase.google.com/)
   - Add an Android app to your Firebase project
   - Download `google-services.json`
   - Place it in the `app/` directory
   - Enable Firebase Authentication (Google Sign-In)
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

The project includes:
- Unit tests with JUnit
- Instrumented tests with Espresso
- Compose UI tests

Run tests:
```bash
./gradlew test              # Unit tests
./gradlew connectedAndroidTest  # Instrumented tests
```

## 📦 Build Variants

- **Debug**: Development build with debugging enabled
- **Release**: Optimized production build with ProGuard

## 🔐 Security Features

- Secure authentication with Firebase
- Encrypted data storage with Room
- ProGuard/R8 code obfuscation for release builds
- No hardcoded credentials (uses google-services.json)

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
